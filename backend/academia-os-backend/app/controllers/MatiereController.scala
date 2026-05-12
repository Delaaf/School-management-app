package controllers

import javax.inject._
import play.api.mvc._
import play.api.libs.json._
import models._
import services.MatiereService
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class MatiereController @Inject()(
  cc:      ControllerComponents,
  service: MatiereService
)(implicit ec: ExecutionContext) extends AbstractController(cc) {

  def listerToutes(): Action[AnyContent] = Action.async {
    service.listerToutes().map { liste =>
      Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(liste)))
    }
  }

  def parFiliere(filiereId: String): Action[AnyContent] = Action.async {
    service.parFiliere(filiereId).map { liste =>
      Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(liste)))
    }
  }

  def parFiliereEtNiveau(fId: String, nId: String): Action[AnyContent] = Action.async {
    service.parFiliereEtNiveau(fId, nId).map { liste =>
      Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(liste)))
    }
  }

  def creer(): Action[JsValue] = Action(parse.json).async { request =>
    request.body.validate[CreerMatiereRequest] match {
      case JsError(errors) =>
        Future.successful(BadRequest(Json.obj(
          "succes"  -> false,
          "message" -> "Données invalides",
          "details" -> JsError.toJson(errors)
        )))

      case JsSuccess(req, _) =>
        // Validation métier : filiereId et niveauId ne peuvent pas être vides
        if (req.filiereId.trim.isEmpty || req.niveauId.trim.isEmpty)
          Future.successful(BadRequest(Json.obj(
            "succes"  -> false,
            "message" -> "La filière et le niveau sont obligatoires"
          )))
        else
          service.creer(req).map {
            case Right(m)  => Created(Json.obj("succes" -> true, "donnees" -> Json.toJson(m)))
            case Left(err) => Conflict(Json.obj("succes" -> false, "message" -> err))
          }
    }
  }

  def modifier(id: String): Action[JsValue] = Action(parse.json).async { request =>
    request.body.validate[CreerMatiereRequest] match {
      case JsError(errors) =>
        Future.successful(BadRequest(Json.obj(
          "succes"  -> false,
          "message" -> "Données invalides",
          "details" -> JsError.toJson(errors)
        )))

      case JsSuccess(req, _) =>
        if (req.filiereId.trim.isEmpty || req.niveauId.trim.isEmpty)
          Future.successful(BadRequest(Json.obj(
            "succes"  -> false,
            "message" -> "La filière et le niveau sont obligatoires"
          )))
        else
          service.modifier(id, req).map {
            case Right(m)  => Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(m)))
            case Left(err) => BadRequest(Json.obj("succes" -> false, "message" -> err))
          }
    }
  }

  def supprimer(id: String): Action[AnyContent] = Action.async {
    service.supprimer(id).map {
      case true  => Ok(Json.obj("succes" -> true, "message" -> "Matière supprimée"))
      case false => NotFound(Json.obj("succes" -> false, "message" -> "Matière introuvable"))
    }
  }
}