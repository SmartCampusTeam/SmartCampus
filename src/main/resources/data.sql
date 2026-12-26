
-- Optional demo seed; automatic SQL initialization is disabled for the shared database.
INSERT INTO public.salle (nom, capacite, batiment)
SELECT 'Salle A101', 30, 'Bâtiment A'
WHERE NOT EXISTS (
    SELECT 1 FROM public.salle
    WHERE nom = 'Salle A101' AND batiment = 'Bâtiment A'
);

INSERT INTO public.salle (nom, capacite, batiment)
SELECT 'Salle B202', 20, 'Bâtiment B'
WHERE NOT EXISTS (
    SELECT 1 FROM public.salle
    WHERE nom = 'Salle B202' AND batiment = 'Bâtiment B'
);

INSERT INTO public.salle (nom, capacite, batiment)
SELECT 'Amphi C', 120, 'Bâtiment C'
WHERE NOT EXISTS (
    SELECT 1 FROM public.salle
    WHERE nom = 'Amphi C' AND batiment = 'Bâtiment C'
);