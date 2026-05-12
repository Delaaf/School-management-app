# --- !Ups

CREATE TABLE IF NOT EXISTS utilisateurs (
  id           VARCHAR(36)  PRIMARY KEY,
  email        VARCHAR(255) UNIQUE NOT NULL,
  mot_de_passe VARCHAR(255) NOT NULL,
  role         VARCHAR(50)  NOT NULL DEFAULT 'admin',
  nom          VARCHAR(100) NOT NULL,
  prenom       VARCHAR(100) NOT NULL,
  actif        BOOLEAN      NOT NULL DEFAULT TRUE,
  cree_le      TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS filieres (
  id   VARCHAR(36)  PRIMARY KEY,
  nom  VARCHAR(100) NOT NULL,
  code VARCHAR(20)  UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS niveaux (
  id         VARCHAR(36)  PRIMARY KEY,
  libelle    VARCHAR(100) NOT NULL,
  filiere_id VARCHAR(36)  REFERENCES filieres(id)
);

CREATE TABLE IF NOT EXISTS etudiants (
  id                VARCHAR(36)  PRIMARY KEY,
  matricule         VARCHAR(50)  UNIQUE NOT NULL,
  nom               VARCHAR(100) NOT NULL,
  prenom            VARCHAR(100) NOT NULL,
  email             VARCHAR(255) UNIQUE NOT NULL,
  telephone         VARCHAR(20),
  date_naissance    DATE,
  adresse           TEXT,
  filiere_id        VARCHAR(36)  REFERENCES filieres(id),
  niveau_id         VARCHAR(36)  REFERENCES niveaux(id),
  statut            VARCHAR(30)  NOT NULL DEFAULT 'actif',
  annee_inscription VARCHAR(9)   NOT NULL DEFAULT '2024-2025',
  cree_le           TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS notes (
  id          VARCHAR(36)   PRIMARY KEY,
  etudiant_id VARCHAR(36)   NOT NULL REFERENCES etudiants(id),
  matiere_id  VARCHAR(36)   NOT NULL,
  semestre_id VARCHAR(10)   NOT NULL,
  note_cc     DECIMAL(5,2)  NOT NULL CHECK (note_cc     BETWEEN 0 AND 20),
  note_examen DECIMAL(5,2)  NOT NULL CHECK (note_examen BETWEEN 0 AND 20),
  annee_univ  VARCHAR(9)    NOT NULL,
  UNIQUE(etudiant_id, matiere_id, semestre_id)
);

CREATE TABLE IF NOT EXISTS absences (
  id           VARCHAR(36) PRIMARY KEY,
  etudiant_id  VARCHAR(36) NOT NULL REFERENCES etudiants(id),
  matiere_id   VARCHAR(36) NOT NULL,
  date_absence DATE        NOT NULL,
  type_absence VARCHAR(30) NOT NULL DEFAULT 'non_justifiee',
  motif        TEXT
);

CREATE TABLE IF NOT EXISTS paiements (
  id            VARCHAR(36)   PRIMARY KEY,
  etudiant_id   VARCHAR(36)   NOT NULL REFERENCES etudiants(id),
  montant       DECIMAL(12,2) NOT NULL CHECK (montant > 0),
  date_paiement DATE          NOT NULL,
  statut        VARCHAR(30)   NOT NULL DEFAULT 'paye',
  description   TEXT,
  annee_univ    VARCHAR(9)    NOT NULL
);

-- Données initiales
INSERT INTO utilisateurs VALUES (
  'admin-001',
  'admin@academia.edu',
  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhy2',
  'admin', 'Principal', 'Admin', TRUE, NOW()
) ON CONFLICT DO NOTHING;

INSERT INTO filieres VALUES
  ('FIL001', 'Informatique', 'INFO'),
  ('FIL002', 'Économie',     'ECO'),
  ('FIL003', 'Génie Civil',  'GC'),
  ('FIL004', 'Médecine',     'MED')
ON CONFLICT DO NOTHING;

INSERT INTO niveaux VALUES
  ('NIV001', 'Licence 1', 'FIL001'),
  ('NIV002', 'Licence 2', 'FIL001'),
  ('NIV003', 'Master 1',  'FIL001'),
  ('NIV004', 'Master 2',  'FIL001'),
  ('NIV005', 'Licence 1', 'FIL002'),
  ('NIV006', 'Licence 1', 'FIL003'),
  ('NIV007', 'Master 1',  'FIL004')
ON CONFLICT DO NOTHING;

INSERT INTO etudiants VALUES
  ('ETU001','STD-2024-001','Dupont','Jean','jean.dupont@academia.edu','0101010101','2002-05-14','Paris','FIL001','NIV001','actif','2024-2025',NOW()),
  ('ETU002','STD-2024-002','Martin','Sophie','sophie.m@academia.edu','0202020202','2003-03-22','Lyon','FIL002','NIV005','actif','2024-2025',NOW()),
  ('ETU003','STD-2023-003','Rousseau','Lucas','lucas.r@academia.edu','0303030303','2001-11-08','Marseille','FIL003','NIV006','diplome','2023-2024',NOW()),
  ('ETU004','STD-2024-004','Bernard','Emma','emma.b@academia.edu','0404040404','2004-07-19','Bordeaux','FIL001','NIV001','actif','2024-2025',NOW()),
  ('ETU005','STD-2024-005','Leroy','Marc','marc.l@academia.edu','0505050505','2000-09-30','Nantes','FIL004','NIV007','actif','2024-2025',NOW())
ON CONFLICT DO NOTHING;

INSERT INTO notes VALUES
  ('NOTE001','ETU001','MAT001','SEM001',14.5,12.0,'2024-2025'),
  ('NOTE002','ETU001','MAT002','SEM001',11.0,13.5,'2024-2025'),
  ('NOTE003','ETU002','MAT001','SEM001',8.0,9.5,'2024-2025'),
  ('NOTE004','ETU004','MAT001','SEM001',7.0,6.5,'2024-2025'),
  ('NOTE005','ETU005','MAT002','SEM001',15.0,16.0,'2024-2025')
ON CONFLICT DO NOTHING;

INSERT INTO absences VALUES
  ('ABS001','ETU001','MAT001','2024-10-05','justifiee','Certificat médical'),
  ('ABS002','ETU002','MAT002','2024-10-07','non_justifiee',NULL),
  ('ABS003','ETU004','MAT001','2024-10-10','non_justifiee',NULL)
ON CONFLICT DO NOTHING;

INSERT INTO paiements VALUES
  ('PAY001','ETU001',150000,'2024-09-01','paye','Frais S1','2024-2025'),
  ('PAY002','ETU002',75000,'2024-09-05','paye','Acompte','2024-2025'),
  ('PAY003','ETU004',30000,'2024-09-01','en_retard','Non réglé','2024-2025'),
  ('PAY004','ETU005',150000,'2024-09-10','paye','Frais S1','2024-2025')
ON CONFLICT DO NOTHING;

# --- !Downs
DROP TABLE IF EXISTS paiements;
DROP TABLE IF EXISTS absences;
DROP TABLE IF EXISTS notes;
DROP TABLE IF EXISTS etudiants;
DROP TABLE IF EXISTS niveaux;
DROP TABLE IF EXISTS filieres;
DROP TABLE IF EXISTS utilisateurs;