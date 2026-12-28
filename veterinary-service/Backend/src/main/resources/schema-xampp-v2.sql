-- MS3 v2 : migration additive MariaDB 10.4+, relançable.
ALTER TABLE veterinaire ADD COLUMN IF NOT EXISTS email VARCHAR(255) NULL;
ALTER TABLE veterinaire ADD COLUMN IF NOT EXISTS ville VARCHAR(255) NULL;
ALTER TABLE veterinaire ADD COLUMN IF NOT EXISTS description VARCHAR(1000) NULL;
ALTER TABLE rendez_vous ADD COLUMN IF NOT EXISTS planning_envoye_le DATETIME(6) NULL;
ALTER TABLE consultation ADD COLUMN IF NOT EXISTS note_avis INT NULL;
ALTER TABLE consultation ADD COLUMN IF NOT EXISTS commentaire_avis VARCHAR(1000) NULL;
ALTER TABLE consultation ADD COLUMN IF NOT EXISTS date_avis DATETIME(6) NULL;
UPDATE veterinaire SET ville=TRIM(SUBSTRING(adresse,LOCATE('—',adresse)+1)) WHERE ville IS NULL AND adresse LIKE '%—%';

-- Les profils de démonstration déjà importés reçoivent des coordonnées clairement fictives.
UPDATE veterinaire SET email=CONCAT(compte_id,'@petconnect.example')
WHERE email IS NULL AND adresse LIKE 'Cabinet démo%' AND compte_id IN ('vet1','vet2','vet3','vet4','vet5','vet6','vet7','vet8','vet9','vet10');
UPDATE veterinaire SET description='Cabinet de démonstration : soins et suivi des animaux de compagnie.'
WHERE description IS NULL AND adresse LIKE 'Cabinet démo%' AND compte_id IN ('vet1','vet2','vet3','vet4','vet5','vet6','vet7','vet8','vet9','vet10');


-- V4.2 : marqueur additif, initialise une seule fois le planning de démonstration.
ALTER TABLE veterinaire ADD COLUMN IF NOT EXISTS planning_initialise BOOLEAN NOT NULL DEFAULT FALSE;
