package services

import javax.inject._
import models._
import repositories.{NoteRepository, EtudiantRepository}
import play.api.libs.json._
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class NoteService @Inject()(
  noteRepo:     NoteRepository,
  etudiantRepo: EtudiantRepository
)(implicit ec: ExecutionContext) {

  def parEtudiant(id: String): Future[List[NoteAvecMoyenne]] =
    noteRepo.parEtudiant(id).map(_.map(NoteAvecMoyenne.fromNote))

  def creer(note: Note): Future[Either[String, Note]] =
    noteRepo.existeDeja(note.etudiantId, note.matiereId, note.semestreId).flatMap {
      case true  => Future.successful(Left("Une note existe déjà pour cet étudiant/matière/semestre"))
      case false => noteRepo.creer(note).map(Right(_))
    }

  def modifier(id: String, cc: Option[Double], examen: Option[Double]): Future[Either[String, Note]] =
    noteRepo.trouverParId(id).flatMap {
      case None    => Future.successful(Left(s"Note $id introuvable"))
      case Some(n) =>
        val modifiee = n.copy(
          noteCC     = cc.getOrElse(n.noteCC),
          noteExamen = examen.getOrElse(n.noteExamen)
        )
        noteRepo.modifier(modifiee).map(Right(_))
    }

  def genererBulletin(etudiantId: String, semestreId: String): Future[JsObject] =
    for {
      etudiantOpt <- etudiantRepo.trouverParId(etudiantId)
      notes       <- noteRepo.parEtudiantEtSemestre(etudiantId, semestreId)
    } yield {
      val notesAvecMoy = notes.map(NoteAvecMoyenne.fromNote)
      val moyGen = if (notes.isEmpty) 0.0
                   else notes.map(_.moyenne).sum / notes.size
      val decision = if (moyGen >= 10) "Admis" else if (moyGen >= 7) "Ajourné" else "Redoublement"
      Json.obj(
        "etudiant"  -> Json.toJson(etudiantOpt.map(e => Json.obj("nom" -> e.nom, "prenom" -> e.prenom, "matricule" -> e.matricule))),
        "semestre"  -> semestreId,
        "notes"     -> Json.toJson(notesAvecMoy),
        "moyenneGenerale" -> moyGen,
        "decision"  -> decision
      )
    }

  def classement(filiereId: String, niveauId: String, semestreId: String): Future[List[JsObject]] =
    noteRepo.classement(filiereId, niveauId, semestreId)
}   