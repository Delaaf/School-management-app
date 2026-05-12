package controllers

import javax.inject._
import play.api.mvc._
import play.api.libs.json._
import models._
import services.EnseignantService
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class EnseignantController @Inject()(
  cc:                ControllerComponents,
  enseignantService: EnseignantService
)(implicit ec: ExecutionContext) extends AbstractController(cc) {

  def listerTous(): Action[AnyContent] = Action.async {
    enseignantService.listerTous().map { liste =>
      Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(liste), "total" -> liste.size))
    }
  }

  def trouverParId(id: String): Action[AnyContent] = Action.async {
    enseignantService.trouverParId(id).map {
      case Some(e) => Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(e)))
      case None    => NotFound(Json.obj("succes" -> false, "message" -> s"Enseignant $id introuvable"))
    }
  }

  def rechercher(q: String): Action[AnyContent] = Action.async {
    enseignantService.rechercher(q).map { resultats =>
      Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(resultats), "total" -> resultats.size))
    }
  }

  def creer(): Action[JsValue] = Action(parse.json).async { request =>
    request.body.validate[CreerEnseignantRequest] match {
      case JsError(_) =>
        Future.successful(BadRequest(Json.obj("succes" -> false, "message" -> "Données invalides")))
      case JsSuccess(req, _) =>
        enseignantService.creer(req).map {
          case Right(e)  => Created(Json.obj("succes" -> true, "donnees" -> Json.toJson(e)))
          case Left(err) => Conflict(Json.obj("succes" -> false, "message" -> err))
        }
    }
  }

  def modifier(id: String): Action[JsValue] = Action(parse.json).async { request =>
    val body = request.body
    enseignantService.modifier(
      id         = id,
      nom        = (body \ "nom").asOpt[String],
      prenom     = (body \ "prenom").asOpt[String],
      email      = (body \ "email").asOpt[String],
      telephone  = (body \ "telephone").asOpt[String],
      specialite = (body \ "specialite").asOpt[String],
      grade      = (body \ "grade").asOpt[String],
      statut     = (body \ "statut").asOpt[String]
    ).map {
      case Right(e)  => Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(e)))
      case Left(err) => BadRequest(Json.obj("succes" -> false, "message" -> err))
    }
  }

  def supprimer(id: String): Action[AnyContent] = Action.async {
    enseignantService.supprimer(id).map {
      case Right(msg) => Ok(Json.obj("succes" -> true, "message" -> msg))
      case Left(err)  => NotFound(Json.obj("succes" -> false, "message" -> err))
    }
  }
}