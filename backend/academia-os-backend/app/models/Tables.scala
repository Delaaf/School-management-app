package models

import slick.jdbc.PostgresProfile.api._

// ============================================================
// Tables.scala — Mapping Slick vers PostgreSQL
// Règle : toute colonne DATE en PostgreSQL est mappée en
// column[Option[java.sql.Date]] ou column[java.sql.Date],
// puis convertie vers/depuis String via <> dans le mapping *.
// ============================================================

// ── Utilitaires de conversion date ───────────────────────────
private object DateConv {
  def toDate(s: String): java.sql.Date         = java.sql.Date.valueOf(s)
  def toStr(d: java.sql.Date): String           = d.toString
  def toDateOpt(s: String): java.sql.Date       = java.sql.Date.valueOf(s)
  def toStrOpt(d: java.sql.Date): String        = d.toString
}

// ── Table utilisateurs ────────────────────────────────────────
class UtilisateurTable(tag: Tag)
  extends Table[Utilisateur](tag, "utilisateurs") {

  def id         = column[String]("id", O.PrimaryKey)
  def email      = column[String]("email")
  def motDePasse = column[String]("mot_de_passe")
  def role       = column[String]("role")
  def nom        = column[String]("nom")
  def prenom     = column[String]("prenom")
  def actif      = column[Boolean]("actif")

  def * = (id, email, motDePasse, role, nom, prenom, actif).mapTo[Utilisateur]
}

// ── Table filieres ────────────────────────────────────────────
class FiliereTable(tag: Tag)
  extends Table[Filiere](tag, "filieres") {

  def id   = column[String]("id", O.PrimaryKey)
  def nom  = column[String]("nom")
  def code = column[String]("code")

  def * = (id, nom, code).mapTo[Filiere]
}

// ── Table niveaux ─────────────────────────────────────────────
class NiveauTable(tag: Tag)
  extends Table[Niveau](tag, "niveaux") {

  def id        = column[String]("id", O.PrimaryKey)
  def libelle   = column[String]("libelle")
  def filiereId = column[String]("filiere_id")

  def * = (id, libelle, filiereId).mapTo[Niveau]
}

// ── Table etudiants ───────────────────────────────────────────
// date_naissance : DATE PostgreSQL, mappé Option[java.sql.Date] <-> Option[String]
class EtudiantTable(tag: Tag)
  extends Table[Etudiant](tag, "etudiants") {

  def id               = column[String]("id", O.PrimaryKey)
  def matricule        = column[String]("matricule")
  def nom              = column[String]("nom")
  def prenom           = column[String]("prenom")
  def email            = column[String]("email")
  def telephone        = column[Option[String]]("telephone")
  def dateNaissance    = column[Option[java.sql.Date]]("date_naissance")
  def adresse          = column[Option[String]]("adresse")
  def filiereId        = column[String]("filiere_id")
  def niveauId         = column[String]("niveau_id")
  def statut           = column[String]("statut")
  def anneeInscription = column[String]("annee_inscription")

  type EtudiantRow = (String, String, String, String, String,
                      Option[String], Option[java.sql.Date], Option[String],
                      String, String, String, String)

  def * = (
    id, matricule, nom, prenom, email,
    telephone, dateNaissance, adresse,
    filiereId, niveauId, statut, anneeInscription
  ).shaped <> (
    (row: EtudiantRow) => Etudiant(
      id               = row._1,
      matricule        = row._2,
      nom              = row._3,
      prenom           = row._4,
      email            = row._5,
      telephone        = row._6,
      dateNaissance    = row._7.map(_.toString),
      adresse          = row._8,
      filiereId        = row._9,
      niveauId         = row._10,
      statut           = row._11,
      anneeInscription = row._12
    ),
    (e: Etudiant) => Some((
      e.id, e.matricule, e.nom, e.prenom, e.email,
      e.telephone,
      e.dateNaissance.map(java.sql.Date.valueOf),
      e.adresse,
      e.filiereId, e.niveauId, e.statut, e.anneeInscription
    ))
  )
}

// ── Table notes ───────────────────────────────────────────────
// Pas de colonne DATE ici (annee_univ est VARCHAR)
class NoteTable(tag: Tag)
  extends Table[Note](tag, "notes") {

  def id         = column[String]("id", O.PrimaryKey)
  def etudiantId = column[String]("etudiant_id")
  def matiereId  = column[String]("matiere_id")
  def semestreId = column[String]("semestre_id")
  def noteCC     = column[Double]("note_cc")
  def noteExamen = column[Double]("note_examen")
  def anneeUniv  = column[String]("annee_univ")

  def * = (id, etudiantId, matiereId, semestreId,
           noteCC, noteExamen, anneeUniv).mapTo[Note]
}

// ── Table absences ────────────────────────────────────────────
// date_absence : DATE PostgreSQL, mappé java.sql.Date <-> String
class AbsenceTable(tag: Tag)
  extends Table[Absence](tag, "absences") {

  def id          = column[String]("id", O.PrimaryKey)
  def etudiantId  = column[String]("etudiant_id")
  def matiereId   = column[String]("matiere_id")
  def dateAbsence = column[java.sql.Date]("date_absence")
  def typeAbsence = column[String]("type_absence")
  def motif       = column[Option[String]]("motif")

  type AbsenceRow = (String, String, String, java.sql.Date, String, Option[String])

  def * = (
    id, etudiantId, matiereId, dateAbsence, typeAbsence, motif
  ).shaped <> (
    (row: AbsenceRow) => Absence(
      id          = row._1,
      etudiantId  = row._2,
      matiereId   = row._3,
      dateAbsence = row._4.toString,
      typeAbsence = row._5,
      motif       = row._6
    ),
    (a: Absence) => Some((
      a.id, a.etudiantId, a.matiereId,
      java.sql.Date.valueOf(a.dateAbsence),
      a.typeAbsence, a.motif
    ))
  )
}

// ── Table paiements ───────────────────────────────────────────
// date_paiement : DATE PostgreSQL, mappé java.sql.Date <-> String
class PaiementTable(tag: Tag)
  extends Table[Paiement](tag, "paiements") {

  def id           = column[String]("id", O.PrimaryKey)
  def etudiantId   = column[String]("etudiant_id")
  def montant      = column[Double]("montant")
  def datePaiement = column[java.sql.Date]("date_paiement")
  def statut       = column[String]("statut")
  def description  = column[Option[String]]("description")
  def anneeUniv    = column[String]("annee_univ")

  type PaiementRow = (String, String, Double, java.sql.Date, String, Option[String], String)

  def * = (
    id, etudiantId, montant, datePaiement, statut, description, anneeUniv
  ).shaped <> (
    (row: PaiementRow) => Paiement(
      id           = row._1,
      etudiantId   = row._2,
      montant      = row._3,
      datePaiement = row._4.toString,
      statut       = row._5,
      description  = row._6,
      anneeUniv    = row._7
    ),
    (p: Paiement) => Some((
      p.id, p.etudiantId, p.montant,
      java.sql.Date.valueOf(p.datePaiement),
      p.statut, p.description, p.anneeUniv
    ))
  )
}

// ── Table enseignants ─────────────────────────────────────────
class EnseignantTable(tag: Tag)
  extends Table[Enseignant](tag, "enseignants") {

  def id         = column[String]("id", O.PrimaryKey)
  def matricule  = column[String]("matricule")
  def nom        = column[String]("nom")
  def prenom     = column[String]("prenom")
  def email      = column[String]("email")
  def telephone  = column[Option[String]]("telephone")
  def specialite = column[Option[String]]("specialite")
  def grade      = column[Option[String]]("grade")
  def statut     = column[String]("statut")

  def * = (id, matricule, nom, prenom, email,
           telephone, specialite, grade, statut).mapTo[Enseignant]
}

// ── Table matieres ────────────────────────────────────────────
class MatiereTable(tag: Tag)
  extends Table[Matiere](tag, "matieres") {

  def id            = column[String]("id", O.PrimaryKey)
  def nom           = column[String]("nom")
  def code          = column[String]("code")
  def coefficient   = column[Double]("coefficient")
  def volumeHoraire = column[Int]("volume_horaire")
  def enseignantId  = column[Option[String]]("enseignant_id")
  def filiereId     = column[String]("filiere_id")
  def niveauId      = column[String]("niveau_id")

  def * = (id, nom, code, coefficient, volumeHoraire,
           enseignantId, filiereId, niveauId).mapTo[Matiere]
}

// ── Table salles ──────────────────────────────────────────────
class SalleTable(tag: Tag)
  extends Table[Salle](tag, "salles") {

  def id        = column[String]("id", O.PrimaryKey)
  def nom       = column[String]("nom")
  def code      = column[String]("code")
  def capacite  = column[Int]("capacite")
  def batiment  = column[String]("batiment")
  def typeSalle = column[String]("type_salle")

  def * = (id, nom, code, capacite, batiment, typeSalle).mapTo[Salle]
}

// ── Table seances_cours ───────────────────────────────────────
class SeanceCoursTable(tag: Tag)
  extends Table[SeanceCours](tag, "seances_cours") {

  def id           = column[String]("id", O.PrimaryKey)
  def matiereId    = column[String]("matiere_id")
  def enseignantId = column[String]("enseignant_id")
  def salleId      = column[String]("salle_id")
  def jour         = column[String]("jour")
  def heureDebut   = column[String]("heure_debut")
  def heureFin     = column[String]("heure_fin")
  def semestreId   = column[String]("semestre_id")
  def anneeUniv    = column[String]("annee_univ")
  def typeSeance   = column[String]("type_seance")

  def * = (id, matiereId, enseignantId, salleId, jour,
           heureDebut, heureFin, semestreId, anneeUniv, typeSeance).mapTo[SeanceCours]
}

// ── Table inscriptions ────────────────────────────────────────
// date_inscription : DATE PostgreSQL, mappé java.sql.Date <-> String
class InscriptionTable(tag: Tag)
  extends Table[Inscription](tag, "inscriptions") {

  def id              = column[String]("id", O.PrimaryKey)
  def etudiantId      = column[String]("etudiant_id")
  def filiereId       = column[String]("filiere_id")
  def niveauId        = column[String]("niveau_id")
  def semestreId      = column[String]("semestre_id")
  def anneeUniv       = column[String]("annee_univ")
  def dateInscription = column[java.sql.Date]("date_inscription")
  def statut          = column[String]("statut")

  type InscriptionRow = (String, String, String, String, String, String, java.sql.Date, String)

  def * = (
    id, etudiantId, filiereId, niveauId,
    semestreId, anneeUniv, dateInscription, statut
  ).shaped <> (
    (row: InscriptionRow) => Inscription(
      id              = row._1,
      etudiantId      = row._2,
      filiereId       = row._3,
      niveauId        = row._4,
      semestreId      = row._5,
      anneeUniv       = row._6,
      dateInscription = row._7.toString,
      statut          = row._8
    ),
    (i: Inscription) => Some((
      i.id, i.etudiantId, i.filiereId, i.niveauId,
      i.semestreId, i.anneeUniv,
      java.sql.Date.valueOf(i.dateInscription),
      i.statut
    ))
  )
}

// ── Objet central : accès à toutes les tables ─────────────────
object Tables {
  val utilisateurs = TableQuery[UtilisateurTable]
  val filieres     = TableQuery[FiliereTable]
  val niveaux      = TableQuery[NiveauTable]
  val etudiants    = TableQuery[EtudiantTable]
  val notes        = TableQuery[NoteTable]
  val absences     = TableQuery[AbsenceTable]
  val paiements    = TableQuery[PaiementTable]
  val enseignants  = TableQuery[EnseignantTable]
  val matieres     = TableQuery[MatiereTable]
  val salles       = TableQuery[SalleTable]
  val seancesCours = TableQuery[SeanceCoursTable]
  val inscriptions = TableQuery[InscriptionTable]
}