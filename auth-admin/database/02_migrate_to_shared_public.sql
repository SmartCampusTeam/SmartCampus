-- Run once in Supabase SQL Editor after confirming a database backup.
-- This preserves the legacy etudiant table and reservation records.
-- Requires postgres to be able to SET ROLE nouhaila, the current utilisateur owner.

BEGIN;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM public.etudiant e
        JOIN public.utilisateur u
          ON lower(trim(e.email)) = lower(trim(u.email))
    ) THEN
        RAISE EXCEPTION 'A student email already exists in utilisateur; migration stopped.';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM public.utilisateur
        WHERE email IS NULL OR btrim(email) = ''
           OR mot_de_passe IS NULL OR btrim(mot_de_passe) = ''
           OR role IS NULL OR btrim(role) = ''
    ) THEN
        RAISE EXCEPTION 'utilisateur contains incomplete credentials; migration stopped.';
    END IF;

    IF EXISTS (
        SELECT lower(trim(email))
        FROM public.utilisateur
        GROUP BY lower(trim(email))
        HAVING count(*) > 1
    ) THEN
        RAISE EXCEPTION 'Duplicate emails exist in utilisateur; migration stopped.';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND table_name = 'reservation'
          AND column_name = 'utilisateur_id'
    ) THEN
        RAISE EXCEPTION 'reservation.utilisateur_id already exists; migration stopped.';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM public.reservation
        WHERE char_length(raison) > 1000
    ) THEN
        RAISE EXCEPTION 'A reservation reason exceeds 1000 characters; migration stopped.';
    END IF;
END $$;

SET ROLE nouhaila;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conrelid = 'public.utilisateur'::regclass
          AND contype = 'p'
    ) THEN
        ALTER TABLE public.utilisateur
            ADD CONSTRAINT utilisateur_pkey PRIMARY KEY (id);
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conrelid = 'public.utilisateur'::regclass
          AND contype = 'u'
          AND conkey = ARRAY[
              (SELECT attnum
               FROM pg_attribute
               WHERE attrelid = 'public.utilisateur'::regclass
                 AND attname = 'email')
          ]::smallint[]
    ) THEN
        ALTER TABLE public.utilisateur
            ADD CONSTRAINT utilisateur_email_key UNIQUE (email);
    END IF;
END $$;

SELECT setval(
    pg_get_serial_sequence('public.utilisateur', 'id'),
    COALESCE(MAX(id), 1),
    MAX(id) IS NOT NULL
)
FROM public.utilisateur;

ALTER TABLE public.utilisateur
    ALTER COLUMN role SET NOT NULL,
    ALTER COLUMN mot_de_passe SET NOT NULL;

INSERT INTO public.utilisateur (
    nom,
    prenom,
    email,
    mot_de_passe,
    role,
    actif,
    notif_auto
)
SELECT
    e.nom,
    e.prenom,
    e.email,
    e.password,
    CASE
        WHEN e.chef_de_club THEN 'ETUDIANT_RESPONSABLE'
        ELSE 'ETUDIANT'
    END,
    TRUE,
    TRUE
FROM public.etudiant e;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conrelid = 'public.utilisateur'::regclass
          AND conname = 'utilisateur_role_check'
    ) THEN
        ALTER TABLE public.utilisateur
            ADD CONSTRAINT utilisateur_role_check
            CHECK (role IN (
                'ADMIN',
                'ENSEIGNANT',
                'ETUDIANT',
                'ETUDIANT_RESPONSABLE'
            ));
    END IF;
END $$;

GRANT REFERENCES ON TABLE public.utilisateur TO postgres;
RESET ROLE;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM public.reservation r
        JOIN public.etudiant e ON e.id = r.etudiant_id
        LEFT JOIN public.utilisateur u
          ON lower(trim(u.email)) = lower(trim(e.email))
        WHERE u.id IS NULL
    ) THEN
        RAISE EXCEPTION 'A reservation requester cannot be mapped to utilisateur; migration stopped.';
    END IF;
END $$;

ALTER TABLE public.salle
    ADD COLUMN IF NOT EXISTS active BOOLEAN NOT NULL DEFAULT TRUE;

ALTER TABLE public.reservation
    ADD COLUMN IF NOT EXISTS traite_par BIGINT
        REFERENCES public.utilisateur(id);

ALTER TABLE public.reservation
    ALTER COLUMN raison TYPE VARCHAR(1000);

ALTER TABLE public.reservation
    DROP CONSTRAINT IF EXISTS fkqwdv2gx3ndmld285umw2rek8d;

UPDATE public.reservation r
SET etudiant_id = u.id
FROM public.etudiant e
JOIN public.utilisateur u
  ON lower(trim(u.email)) = lower(trim(e.email))
WHERE r.etudiant_id = e.id;

ALTER TABLE public.reservation
    RENAME COLUMN etudiant_id TO utilisateur_id;

ALTER TABLE public.reservation
    ADD CONSTRAINT reservation_utilisateur_id_fkey
    FOREIGN KEY (utilisateur_id) REFERENCES public.utilisateur(id);

COMMIT;
