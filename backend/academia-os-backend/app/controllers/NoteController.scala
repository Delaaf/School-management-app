package controllers

import javax.inject._
import play.api.mvc._
import play.api.libs.json._
import models._
import services.NoteService
import scala.concurrent.{ExecutionContext, Future}
import java.util.UUID

@Singleton
class NoteController @Inject()(
  cc:          ControllerComponents,
  noteService: NoteService
)(implicit ec: ExecutionContext)
  extends AbstractController(cc) {

  def parEtudiant(id: String): Action[AnyContent] = Action.async {
    noteService.parEtudiant(id).map { notes =>
      Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(notes)))
    }
  }

  def bulletin(id: String, sem: String): Action[AnyContent] = Action.async {
    noteService.genererBulletin(id, sem).map { bulletin =>
      Ok(Json.obj("succes" -> true, "donnees" -> bulletin))
    }
  }

  def classement(fil: String, niv: String, sem: String): Action[AnyContent] = Action.async {
    noteService.classement(fil, niv, sem).map { classement =>
      Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(classement)))
    }
  }

  def creer(): Action[JsValue] = Action(parse.json).async { request =>
    request.body.validate[CreerNoteRequest] match {
      case JsError(_) =>
        Future.successful(BadRequest(Json.obj("succes" -> false, "message" -> "Données invalides")))
      case JsSuccess(req, _) =>
        val note = Note(
          id         = UUID.randomUUID().toString,
          etudiantId = req.etudiantId,
          matiereId  = req.matiereId,
          semestreId = req.semestreId,
          noteCC     = req.noteCC,
          noteExamen = req.noteExamen,
          anneeUniv  = req.anneeUniv
        )
        noteService.creer(note).map {
          case Right(n)    => Created(Json.obj("succes" -> true, "donnees" -> Json.toJson(NoteAvecMoyenne.fromNote(n))))
          case Left(erreur) => Conflict(Json.obj("succes" -> false, "message" -> erreur))
        }
    }
  }

  def modifier(id: String): Action[JsValue] = Action(parse.json).async { request =>
    val body       = request.body
    val nouvelleCC = (body \ "noteCC").asOpt[Double]
    val nouveauEx  = (body \ "noteExamen").asOpt[Double]

    noteService.modifier(id, nouvelleCC, nouveauEx).map {
      case Right(n)    => Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(NoteAvecMoyenne.fromNote(n))))
      case Left(erreur) => BadRequest(Json.obj("succes" -> false, "message" -> erreur))
    }
  }
}