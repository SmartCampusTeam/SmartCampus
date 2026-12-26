CREATE TABLE IF NOT EXISTS public.professeur_salle_details (
    salle_id BIGINT PRIMARY KEY
        REFERENCES public.salle(id) ON DELETE CASCADE,
    batiment_id BIGINT
        REFERENCES public.batiment(id) ON DELETE SET NULL,
    etage INTEGER,
    type VARCHAR(30),
    equipements TEXT,
    colonne INTEGER,
    ligne INTEGER,
    largeur INTEGER,
    hauteur INTEGER
);

CREATE TABLE IF NOT EXISTS public.professeur_reservation_details (
    reservation_id BIGINT PRIMARY KEY
        REFERENCES public.reservation(id) ON DELETE CASCADE,
    type VARCHAR(40) NOT NULL,
    matiere VARCHAR(120) NOT NULL,
    niveau VARCHAR(80) NOT NULL,
    objet VARCHAR(255) NOT NULL,
    motif_refus VARCHAR(1000),
    priorite INTEGER NOT NULL DEFAULT 1,
    urgent BOOLEAN NOT NULL DEFAULT FALSE,
    notifier_etudiants BOOLEAN NOT NULL DEFAULT FALSE
);