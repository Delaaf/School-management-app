package controllers

import javax.inject._
import play.api.mvc._
import play.api.libs.json._
import models._
import services.AbsenceService
import scala.concurrent.{ExecutionContext, Future}
import java.util.UUID

@Singleton
class AbsenceController @Inject()(
  cc:             ControllerComponents,
  absenceService: AbsenceService
)(implicit ec: ExecutionContext)
  extends AbstractController(cc) {

  def parEtudiant(id: String): Action[AnyContent] = Action.async {
    absenceService.parEtudiant(id).map { absences =>
      Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(absences)))
    }
  }

  def alertes(): Action[AnyContent] = Action.async {
    absenceService.etudiantsEnAlerte().map { alertes =>
      Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(alertes)))
    }
  }

  def creer(): Action[JsValue] = Action(parse.json).async { request =>
    request.body.validate[CreerAbsenceRequest] match {
      case JsError(_) =>
        Future.successful(BadRequest(Json.obj("succes" -> false, "message" -> "Données invalides")))
      case JsSuccess(req, _) =>
        val absence = Absence(
          id          = UUID.randomUUID().toString,
          etudiantId  = req.etudiantId,
          matiereId   = req.matiereId,
          dateAbsence = req.dateAbsence,
          typeAbsence = req.typeAbsence,
          motif       = req.motif
        )
        absenceService.creer(absence).map { a =>
          Created(Json.obj("succes" -> true, "donnees" -> Json.toJson(a)))
        }
    }
  }

  def justifier(id: String): Action[JsValue] = Action(parse.json).async { request =>
    val motif = (request.body \ "motif").asOpt[String].getOrElse("")
    absenceService.justifier(id, motif).map {
      case Right(a)    => Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(a)))
      case Left(erreur) => NotFound(Json.obj("succes" -> false, "message" -> erreur))
    }
  }
}