# --- !Ups

CREATE TABLE IF NOT EXISTS enseignants (
  id          VARCHAR(36)  PRIMARY KEY,
  matricule   VARCHAR(50)  UNIQUE NOT NULL,
  nom         VARCHAR(100) NOT NULL,
  prenom      VARCHAR(100) NOT NULL,
  email       VARCHAR(255) UNIQUE NOT NULL,
  telephone   VARCHAR(20),
  specialite  VARCHAR(100),
  grade       VARCHAR(100),
  statut      VARCHAR(30)  NOT NULL DEFAULT 'actif',
  cree_le     TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS matieres (
  id             VARCHAR(36)   PRIMARY KEY,
  nom            VARCHAR(100)  NOT NULL,
  code           VARCHAR(20)   UNIQUE NOT NULL,
  coefficient    DECIMAL(4,2)  NOT NULL DEFAULT 1.0,
  volume_horaire INTEGER       NOT NULL DEFAULT 30,
  enseignant_id  VARCHAR(36)   REFERENCES enseignants(id) ON DELETE SET NULL,
  filiere_id     VARCHAR(36)   REFERENCES filieres(id)    ON DELETE CASCADE,
  niveau_id      VARCHAR(36)   REFERENCES niveaux(id)     ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS salles (
  id        VARCHAR(36)  PRIMARY KEY,
  nom       VARCHAR(100) NOT NULL,
  code      VARCHAR(20)  UNIQUE NOT NULL,
  capacite  INTEGER      NOT NULL DEFAULT 30,
  batiment  VARCHAR(100) NOT NULL,
  type_salle VARCHAR(50) NOT NULL DEFAULT 'cours'
);

CREATE TABLE IF NOT EXISTS seances_cours (
  id            VARCHAR(36) PRIMARY KEY,
  matiere_id    VARCHAR(36) NOT NULL REFERENCES matieres(id)    ON DELETE CASCADE,
  enseignant_id VARCHAR(36) NOT NULL REFERENCES enseignants(id) ON DELETE CASCADE,
  salle_id      VARCHAR(36) NOT NULL REFERENCES salles(id)      ON DELETE CASCADE,
  jour          VARCHAR(20) NOT NULL,
  heure_debut   VARCHAR(5)  NOT NULL,
  heure_fin     VARCHAR(5)  NOT NULL,
  semestre_id   VARCHAR(10) NOT NULL,
  annee_univ    VARCHAR(9)  NOT NULL DEFAULT '2024-2025',
  type_seance   VARCHAR(20) NOT NULL DEFAULT 'cours'
);

CREATE TABLE IF NOT EXISTS inscriptions (
  id               VARCHAR(36) PRIMARY KEY,
  etudiant_id      VARCHAR(36) NOT NULL REFERENCES etudiants(id)  ON DELETE CASCADE,
  filiere_id       VARCHAR(36) NOT NULL REFERENCES filieres(id)   ON DELETE CASCADE,
  niveau_id        VARCHAR(36) NOT NULL REFERENCES niveaux(id)    ON DELETE CASCADE,
  semestre_id      VARCHAR(10) NOT NULL,
  annee_univ       VARCHAR(9)  NOT NULL,
  date_inscription DATE        NOT NULL DEFAULT CURRENT_DATE,
  statut           VARCHAR(30) NOT NULL DEFAULT 'actif',
  UNIQUE(etudiant_id, filiere_id, niveau_id, annee_univ)
);

-- Données de démonstration enseignants
INSERT INTO enseignants VALUES
  ('ENS001','PROF-001','Dupuis','Michel','m.dupuis@academia.edu','0601010101','Informatique','Professeur','actif',NOW()),
  ('ENS002','PROF-002','Leblanc','Claire','c.leblanc@academia.edu','0602020202','Mathématiques','Maître de conférences','actif',NOW()),
  ('ENS003','PROF-003','Martin','Paul','p.martin@academia.edu','0603030303','Économie','Professeur associé','actif',NOW()),
  ('ENS004','PROF-004','Bernard','Anne','a.bernard@academia.edu','0604040404','Génie Civil','Professeur','actif',NOW())
ON CONFLICT DO NOTHING;

-- Matières
INSERT INTO matieres VALUES
  ('MAT001','Algorithmique','ALGO',3.0,45,'ENS001','FIL001','NIV001'),
  ('MAT002','Base de données','BDD',2.0,30,'ENS001','FIL001','NIV001'),
  ('MAT003','Mathématiques','MATH',2.0,30,'ENS002','FIL001','NIV001'),
  ('MAT004','Microéconomie','MICRO',3.0,45,'ENS003','FIL002','NIV005'),
  ('MAT005','Résistance des matériaux','RDM',3.0,45,'ENS004','FIL003','NIV006')
ON CONFLICT DO NOTHING;

-- Salles
INSERT INTO salles VALUES
  ('SAL001','Amphi A','AMP-A',200,'Bâtiment Principal','amphi'),
  ('SAL002','Salle 101','S-101',40,'Bâtiment A','cours'),
  ('SAL003','Salle 102','S-102',40,'Bâtiment A','cours'),
  ('SAL004','Labo Informatique','LABO-INFO',25,'Bâtiment B','labo'),
  ('SAL005','Salle 201','S-201',35,'Bâtiment B','cours')
ON CONFLICT DO NOTHING;

-- Séances
INSERT INTO seances_cours VALUES
  ('SEA001','MAT001','ENS001','SAL004','Lundi','08:00','10:00','SEM001','2024-2025','cours'),
  ('SEA002','MAT002','ENS001','SAL004','Mercredi','10:00','12:00','SEM001','2024-2025','cours'),
  ('SEA003','MAT003','ENS002','SAL002','Mardi','08:00','10:00','SEM001','2024-2025','cours'),
  ('SEA004','MAT004','ENS003','SAL002','Jeudi','14:00','16:00','SEM001','2024-2025','cours'),
  ('SEA005','MAT005','ENS004','SAL003','Vendredi','08:00','10:00','SEM001','2024-2025','cours')
ON CONFLICT DO NOTHING;

-- Inscriptions
INSERT INTO inscriptions VALUES
  ('INS001','ETU001','FIL001','NIV001','SEM001','2024-2025',CURRENT_DATE,'actif'),
  ('INS002','ETU002','FIL002','NIV005','SEM001','2024-2025',CURRENT_DATE,'actif'),
  ('INS003','ETU004','FIL001','NIV001','SEM001','2024-2025',CURRENT_DATE,'actif'),
  ('INS004','ETU005','FIL004','NIV007','SEM001','2024-2025',CURRENT_DATE,'actif')
ON CONFLICT DO NOTHING;

# --- !Downs
DROP TABLE IF EXISTS inscriptions;
DROP TABLE IF EXISTS seances_cours;
DROP TABLE IF EXISTS salles;
DROP TABLE IF EXISTS matieres;
DROP TABLE IF EXISTS enseignants;