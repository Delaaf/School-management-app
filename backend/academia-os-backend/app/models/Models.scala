package models

import play.api.libs.json._
import slick.jdbc.PostgresProfile.api._
import java.time.LocalDate

// ============================================================
// Models.scala — Toutes les case classes + tables Slick
// ============================================================

// ── Utilisateur ───────────────────────────────────────────────
case class Utilisateur(
  id:          String,
  email:       String,
  motDePasse:  String,
  role:        String  = "admin",
  nom:         String,
  prenom:      String,
  actif:       Boolean = true
)

object Utilisateur {
  implicit val fmt: OFormat[Utilisateur] = Json.format[Utilisateur]
}

// ── Filière ───────────────────────────────────────────────────
case class Filiere(
  id:  String,
  nom: String,
  code: String
)

object Filiere {
  implicit val fmt: OFormat[Filiere] = Json.format[Filiere]
}

// ── Niveau ────────────────────────────────────────────────────
case class Niveau(
  id:        String,
  libelle:   String,
  filiereId: String
)

object Niveau {
  implicit val fmt: OFormat[Niveau] = Json.format[Niveau]
}

// ── Étudiant ──────────────────────────────────────────────────
case class Etudiant(
  id:               String,
  matricule:        String,
  nom:              String,
  prenom:           String,
  email:            String,
  telephone:        Option[String] = None,
  dateNaissance:    Option[String] = None,
  adresse:          Option[String] = None,
  filiereId:        String,
  niveauId:         String,
  statut:           String         = "actif",
  anneeInscription: String         = "2024-2025"
) {
  def nomComplet: String = s"$prenom $nom"
}

object Etudiant {
  implicit val fmt: OFormat[Etudiant] = Json.format[Etudiant]
}

// ── Note ──────────────────────────────────────────────────────
case class Note(
  id:         String,
  etudiantId: String,
  matiereId:  String,
  semestreId: String,
  noteCC:     Double,
  noteExamen: Double,
  anneeUniv:  String
) {
  // Formule : 40% CC + 60% Examen
  def moyenne: Double =
    BigDecimal(noteCC * 0.40 + noteExamen * 0.60)
      .setScale(2, BigDecimal.RoundingMode.HALF_UP)
      .toDouble

  def mention: String = moyenne match {
    case m if m >= 16 => "Très Bien"
    case m if m >= 14 => "Bien"
    case m if m >= 12 => "Assez Bien"
    case m if m >= 10 => "Passable"
    case _             => "Insuffisant"
  }

  def decision: String = moyenne match {
    case m if m >= 10 => "Admis"
    case m if m >= 7  => "Ajourné"
    case _             => "Redoublement"
  }
}

object Note {
  implicit val fmt: OFormat[Note] = Json.format[Note]
}

// ── Note enrichie (avec moyenne calculée) pour l'API ─────────
case class NoteAvecMoyenne(
  id:         String,
  etudiantId: String,
  matiereId:  String,
  semestreId: String,
  noteCC:     Double,
  noteExamen: Double,
  anneeUniv:  String,
  moyenne:    Double,
  mention:    String,
  decision:   String
)

object NoteAvecMoyenne {
  implicit val fmt: OFormat[NoteAvecMoyenne] = Json.format[NoteAvecMoyenne]

  def fromNote(n: Note): NoteAvecMoyenne = NoteAvecMoyenne(
    id         = n.id,
    etudiantId = n.etudiantId,
    matiereId  = n.matiereId,
    semestreId = n.semestreId,
    noteCC     = n.noteCC,
    noteExamen = n.noteExamen,
    anneeUniv  = n.anneeUniv,
    moyenne    = n.moyenne,
    mention    = n.mention,
    decision   = n.decision
  )
}

// ── Absence ───────────────────────────────────────────────────
case class Absence(
  id:          String,
  etudiantId:  String,
  matiereId:   String,
  dateAbsence: String,
  typeAbsence: String = "non_justifiee",
  motif:       Option[String] = None
) {
  def estJustifiee: Boolean = typeAbsence == "justifiee"
}

object Absence {
  implicit val fmt: OFormat[Absence] = Json.format[Absence]
}

// ── Paiement ──────────────────────────────────────────────────
case class Paiement(
  id:           String,
  etudiantId:   String,
  montant:      Double,
  datePaiement: String,
  statut:       String        = "paye",
  description:  Option[String] = None,
  anneeUniv:    String        = "2024-2025"
)

object Paiement {
  implicit val fmt: OFormat[Paiement] = Json.format[Paiement]
}

// ── DTOs (objets de transfert pour les requêtes POST/PUT) ─────
case class LoginRequest(email: String, motDePasse: String)
object LoginRequest { implicit val fmt: OFormat[LoginRequest] = Json.format[LoginRequest] }

case class LoginResponse(token: String, utilisateur: UtilisateurPublic)
object LoginResponse { implicit val fmt: OFormat[LoginResponse] = Json.format[LoginResponse] }

case class UtilisateurPublic(id: String, email: String, role: String, nom: String, prenom: String)
object UtilisateurPublic { implicit val fmt: OFormat[UtilisateurPublic] = Json.format[UtilisateurPublic] }

case class CreerEtudiantRequest(
  matricule:      String,
  nom:            String,
  prenom:         String,
  email:          String,
  telephone:      Option[String],
  dateNaissance:  Option[String],
  adresse:        Option[String],
  filiereId:      String,
  niveauId:       String,
  anneeInscription: String
)
object CreerEtudiantRequest { implicit val fmt: OFormat[CreerEtudiantRequest] = Json.format[CreerEtudiantRequest] }

case class CreerNoteRequest(
  etudiantId: String,
  matiereId:  String,
  semestreId: String,
  noteCC:     Double,
  noteExamen: Double,
  anneeUniv:  String
)
object CreerNoteRequest { implicit val fmt: OFormat[CreerNoteRequest] = Json.format[CreerNoteRequest] }

case class CreerAbsenceRequest(
  etudiantId:  String,
  matiereId:   String,
  dateAbsence: String,
  typeAbsence: String,
  motif:       Option[String]
)
object CreerAbsenceRequest { implicit val fmt: OFormat[CreerAbsenceRequest] = Json.format[CreerAbsenceRequest] }

case class CreerPaiementRequest(
  etudiantId:   String,
  montant:      Double,
  datePaiement: String,
  description:  Option[String],
  anneeUniv:    String
)
object CreerPaiementRequest { implicit val fmt: OFormat[CreerPaiementRequest] = Json.format[CreerPaiementRequest] }

// ── Réponse API générique ─────────────────────────────────────
case class ApiResponse[A](
  succes:  Boolean,
  message: String,
  donnees: Option[A] = None
)

// ── Enseignant ────────────────────────────────────────────────
case class Enseignant(
  id:         String,
  matricule:  String,
  nom:        String,
  prenom:     String,
  email:      String,
  telephone:  Option[String] = None,
  specialite: Option[String] = None,
  grade:      Option[String] = None,
  statut:     String         = "actif"
) {
  def nomComplet: String = s"$prenom $nom"
}

object Enseignant {
  implicit val fmt: OFormat[Enseignant] = Json.format[Enseignant]
}

// ── Matière ───────────────────────────────────────────────────
case class Matiere(
  id:            String,
  nom:           String,
  code:          String,
  coefficient:   Double,
  volumeHoraire: Int,
  enseignantId:  Option[String] = None,
  filiereId:     String,
  niveauId:      String
)

object Matiere {
  implicit val fmt: OFormat[Matiere] = Json.format[Matiere]
}

// ── Salle ─────────────────────────────────────────────────────
case class Salle(
  id:        String,
  nom:       String,
  code:      String,
  capacite:  Int,
  batiment:  String,
  typeSalle: String = "cours"
)

object Salle {
  implicit val fmt: OFormat[Salle] = Json.format[Salle]
}

// ── Séance de cours ───────────────────────────────────────────
case class SeanceCours(
  id:           String,
  matiereId:    String,
  enseignantId: String,
  salleId:      String,
  jour:         String,
  heureDebut:   String,
  heureFin:     String,
  semestreId:   String,
  anneeUniv:    String  = "2024-2025",
  typeSeance:   String  = "cours"
)

object SeanceCours {
  implicit val fmt: OFormat[SeanceCours] = Json.format[SeanceCours]
}

// ── Séance enrichie (avec noms) ───────────────────────────────
case class SeanceDetail(
  id:             String,
  matiereId:      String,
  matiereNom:     String,
  enseignantId:   String,
  enseignantNom:  String,
  salleId:        String,
  salleNom:       String,
  jour:           String,
  heureDebut:     String,
  heureFin:       String,
  semestreId:     String,
  anneeUniv:      String,
  typeSeance:     String
)

object SeanceDetail {
  implicit val fmt: OFormat[SeanceDetail] = Json.format[SeanceDetail]
}

// ── Inscription ───────────────────────────────────────────────
case class Inscription(
  id:              String,
  etudiantId:      String,
  filiereId:       String,
  niveauId:        String,
  semestreId:      String,
  anneeUniv:       String,
  dateInscription: String,
  statut:          String = "actif"
)

object Inscription {
  implicit val fmt: OFormat[Inscription] = Json.format[Inscription]
}

// ── DTOs supplémentaires ──────────────────────────────────────
case class CreerEnseignantRequest(
  matricule:  String,
  nom:        String,
  prenom:     String,
  email:      String,
  telephone:  Option[String],
  specialite: Option[String],
  grade:      Option[String]
)
object CreerEnseignantRequest {
  implicit val fmt: OFormat[CreerEnseignantRequest] = Json.format[CreerEnseignantRequest]
}

case class CreerMatiereRequest(
  nom:           String,
  code:          String,
  coefficient:   Double,
  volumeHoraire: Int,
  enseignantId:  Option[String],
  filiereId:     String,
  niveauId:      String
)
object CreerMatiereRequest {
  implicit val fmt: OFormat[CreerMatiereRequest] = Json.format[CreerMatiereRequest]
}

case class CreerSalleRequest(
  nom:       String,
  code:      String,
  capacite:  Int,
  batiment:  String,
  typeSalle: String
)
object CreerSalleRequest {
  implicit val fmt: OFormat[CreerSalleRequest] = Json.format[CreerSalleRequest]
}

case class CreerSeanceRequest(
  matiereId:    String,
  enseignantId: String,
  salleId:      String,
  jour:         String,
  heureDebut:   String,
  heureFin:     String,
  semestreId:   String,
  anneeUniv:    String,
  typeSeance:   String
)
object CreerSeanceRequest {
  implicit val fmt: OFormat[CreerSeanceRequest] = Json.format[CreerSeanceRequest]
}

case class CreerInscriptionRequest(
  etudiantId:  String,
  filiereId:   String,
  niveauId:    String,
  semestreId:  String,
  anneeUniv:   String
)
object CreerInscriptionRequest {
  implicit val fmt: OFormat[CreerInscriptionRequest] = Json.format[CreerInscriptionRequest]
}