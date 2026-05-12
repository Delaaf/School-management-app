package controllers

import javax.inject._
import play.api.mvc._
import play.api.libs.json._
import models._
import services.EmploiDuTempsService
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class EmploiDuTempsController @Inject()(
  cc:      ControllerComponents,
  service: EmploiDuTempsService
)(implicit ec: ExecutionContext) extends AbstractController(cc) {

  def parSemestre(semestreId: String): Action[AnyContent] = Action.async {
    service.parSemestre(semestreId).map { seances =>
      Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(seances)))
    }
  }

  def parEnseignant(enseignantId: String): Action[AnyContent] = Action.async {
    service.parEnseignant(enseignantId).map { seances =>
      Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(seances)))
    }
  }

  def listerSalles(): Action[AnyContent] = Action.async {
    service.listerSalles().map { salles =>
      Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(salles)))
    }
  }

  def creerSeance(): Action[JsValue] = Action(parse.json).async { request =>
    request.body.validate[CreerSeanceRequest] match {
      case JsError(_) =>
        Future.successful(BadRequest(Json.obj("succes" -> false, "message" -> "Données invalides")))
      case JsSuccess(req, _) =>
        service.ajouterSeance(req).map {
          case Right(s)  => Created(Json.obj("succes" -> true, "donnees" -> Json.toJson(s)))
          case Left(err) => Conflict(Json.obj("succes" -> false, "message" -> err))
        }
    }
  }

  def modifierSeance(id: String): Action[JsValue] = Action(parse.json).async { request =>
    request.body.validate[CreerSeanceRequest] match {
      case JsError(_) =>
        Future.successful(BadRequest(Json.obj("succes" -> false, "message" -> "Données invalides")))
      case JsSuccess(req, _) =>
        service.modifierSeance(id, req).map {
          case Right(s)  => Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(s)))
          case Left(err) => BadRequest(Json.obj("succes" -> false, "message" -> err))
        }
    }
  }

  def supprimerSeance(id: String): Action[AnyContent] = Action.async {
    service.supprimerSeance(id).map {
      case true  => Ok(Json.obj("succes" -> true, "message" -> "Séance supprimée"))
      case false => NotFound(Json.obj("succes" -> false, "message" -> "Séance introuvable"))
    }
  }

  def creerSalle(): Action[JsValue] = Action(parse.json).async { request =>
    request.body.validate[CreerSalleRequest] match {
      case JsError(_) =>
        Future.successful(BadRequest(Json.obj("succes" -> false, "message" -> "Données invalides")))
      case JsSuccess(req, _) =>
        service.creerSalle(req).map {
          case Right(s)  => Created(Json.obj("succes" -> true, "donnees" -> Json.toJson(s)))
          case Left(err) => Conflict(Json.obj("succes" -> false, "message" -> err))
        }
    }
  }
}