
INSERT INTO etudiant (nom, prenom, email, password, chef_de_club)
VALUES ('Benali', 'Amine', 'amine@ecole.ma', '{noop}password', true)
ON CONFLICT (email) DO NOTHING;

INSERT INTO salle (nom, capacite, batiment)
VALUES ('Salle A101', 30, 'Bâtiment A')
ON CONFLICT DO NOTHING;

INSERT INTO salle (nom, capacite, batiment)
VALUES ('Salle B202', 20, 'Bâtiment B')
ON CONFLICT DO NOTHING;

INSERT INTO salle (nom, capacite, batiment)
VALUES ('Amphi C', 120, 'Bâtiment C')
ON CONFLICT DO NOTHING;