-- Manual Supabase migration. Back up the database before running.
-- Keeps salle IDs 1, 2 and 3, repoints reservation references, and removes
-- duplicate demo rooms. This file is intentionally outside Spring SQL init.

DO $$
DECLARE
    reservations_repointed INTEGER;
    rooms_removed INTEGER;
BEGIN
    LOCK TABLE public.salle IN SHARE ROW EXCLUSIVE MODE;
    LOCK TABLE public.reservation IN SHARE ROW EXCLUSIVE MODE;
    LOCK TABLE public.seance IN SHARE ROW EXCLUSIVE MODE;

    IF NOT EXISTS (
        SELECT 1
        FROM public.salle
        WHERE id = 1 AND nom = 'Salle A101'
          AND batiment = 'Bâtiment A' AND capacite = 30 AND active
    ) OR NOT EXISTS (
        SELECT 1
        FROM public.salle
        WHERE id = 2 AND nom = 'Salle B202'
          AND batiment = 'Bâtiment B' AND capacite = 20 AND active
    ) OR NOT EXISTS (
        SELECT 1
        FROM public.salle
        WHERE id = 3 AND nom = 'Amphi C'
          AND batiment = 'Bâtiment C' AND capacite = 120 AND active
    ) THEN
        RAISE EXCEPTION 'Canonical rooms 1, 2 and 3 do not match the reviewed data; no cleanup performed.';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM public.salle
        GROUP BY nom, batiment
        HAVING COUNT(*) > 1
           AND (nom IS NULL OR batiment IS NULL)
    ) THEN
        RAISE EXCEPTION 'Duplicate rooms with a missing name or building need manual review.';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM public.salle
        GROUP BY nom, batiment
        HAVING COUNT(*) > 1
           AND NOT (
               (nom = 'Salle A101' AND batiment = 'Bâtiment A')
               OR (nom = 'Salle B202' AND batiment = 'Bâtiment B')
               OR (nom = 'Amphi C' AND batiment = 'Bâtiment C')
           )
    ) THEN
        RAISE EXCEPTION 'An unreviewed duplicate room group exists; no cleanup performed.';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM public.salle
        GROUP BY nom, batiment
        HAVING COUNT(*) > 1
           AND (COUNT(DISTINCT capacite) > 1 OR COUNT(DISTINCT active) > 1)
    ) THEN
        RAISE EXCEPTION 'Duplicate rooms have different capacities or active states; no cleanup performed.';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM information_schema.table_constraints tc
        JOIN information_schema.key_column_usage kcu
          ON tc.constraint_catalog = kcu.constraint_catalog
         AND tc.constraint_schema = kcu.constraint_schema
         AND tc.constraint_name = kcu.constraint_name
         AND tc.table_schema = kcu.table_schema
         AND tc.table_name = kcu.table_name
        JOIN information_schema.constraint_column_usage ccu
          ON tc.constraint_catalog = ccu.constraint_catalog
         AND tc.constraint_schema = ccu.constraint_schema
         AND tc.constraint_name = ccu.constraint_name
        WHERE tc.constraint_type = 'FOREIGN KEY'
          AND ccu.table_schema = 'public'
          AND ccu.table_name = 'salle'
          AND NOT (
              tc.table_schema = 'public'
              AND tc.table_name = 'reservation'
              AND kcu.column_name = 'salle_id'
              AND ccu.column_name = 'id'
          )
    ) THEN
        RAISE EXCEPTION 'An unexpected foreign key references public.salle; review it before cleanup.';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND column_name = 'salle_id'
          AND table_name NOT IN ('reservation', 'seance')
    ) THEN
        RAISE EXCEPTION 'An unexpected public table has a salle_id column; review it before cleanup.';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM public.seance se
        JOIN public.salle s ON s.id = se.salle_id
        JOIN (
            SELECT id, MIN(id) OVER (PARTITION BY nom, batiment) AS canonical_id
            FROM public.salle
            WHERE nom IS NOT NULL AND batiment IS NOT NULL
        ) m ON m.id = s.id
        WHERE s.id <> m.canonical_id
    ) THEN
        RAISE EXCEPTION 'A timetable session references a duplicate room; no cleanup performed.';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM public.reservation r1
        JOIN public.salle s1 ON s1.id = r1.salle_id
        JOIN public.reservation r2
          ON r1.id < r2.id
         AND r1.date_reservation = r2.date_reservation
         AND r1.heure_debut < r2.heure_fin
         AND r2.heure_debut < r1.heure_fin
         AND r1.statut IN ('EN_ATTENTE', 'VALIDEE')
         AND r2.statut IN ('EN_ATTENTE', 'VALIDEE')
         AND r1.salle_id <> r2.salle_id
        JOIN public.salle s2 ON s2.id = r2.salle_id
        WHERE s1.nom = s2.nom
          AND s1.batiment = s2.batiment
    ) THEN
        RAISE EXCEPTION 'Active reservations overlap across duplicate rooms; resolve the conflict before cleanup.';
    END IF;

    UPDATE public.reservation r
    SET salle_id = m.canonical_id
    FROM (
        SELECT id, MIN(id) OVER (PARTITION BY nom, batiment) AS canonical_id
        FROM public.salle
        WHERE nom IS NOT NULL AND batiment IS NOT NULL
          AND (nom, batiment) IN (
              ('Salle A101', 'Bâtiment A'),
              ('Salle B202', 'Bâtiment B'),
              ('Amphi C', 'Bâtiment C')
          )
    ) m
    WHERE r.salle_id = m.id
      AND m.id <> m.canonical_id;
    GET DIAGNOSTICS reservations_repointed = ROW_COUNT;

    DELETE FROM public.salle s
    USING (
        SELECT id, MIN(id) OVER (PARTITION BY nom, batiment) AS canonical_id
        FROM public.salle
        WHERE nom IS NOT NULL AND batiment IS NOT NULL
          AND (nom, batiment) IN (
              ('Salle A101', 'Bâtiment A'),
              ('Salle B202', 'Bâtiment B'),
              ('Amphi C', 'Bâtiment C')
          )
    ) m
    WHERE s.id = m.id
      AND m.id <> m.canonical_id;
    GET DIAGNOSTICS rooms_removed = ROW_COUNT;

    EXECUTE 'CREATE UNIQUE INDEX IF NOT EXISTS salle_nom_batiment_unique_idx
             ON public.salle (nom, batiment)
             WHERE nom IS NOT NULL AND batiment IS NOT NULL';

    RAISE NOTICE 'Repointed % reservations and removed % duplicate rooms.',
        reservations_repointed, rooms_removed;
END $$;

SELECT id, nom, batiment, capacite, active
FROM public.salle
WHERE id IN (1, 2, 3)
ORDER BY id;

SELECT nom, batiment, COUNT(*) AS remaining_rows
FROM public.salle
GROUP BY nom, batiment
HAVING COUNT(*) > 1
ORDER BY nom, batiment;
