package controllers

import javax.inject._
import play.api.mvc._
import play.api.libs.json._
import models._
import services.FiliereService
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class FiliereController @Inject()(
  cc:      ControllerComponents,
  service: FiliereService
)(implicit ec: ExecutionContext) extends AbstractController(cc) {

  def listerTous(): Action[AnyContent] = Action.async {
    service.listerTous().map { liste =>
      Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(liste)))
    }
  }

  def trouverParId(id: String): Action[AnyContent] = Action.async {
    service.trouverParId(id).map {
      case Some(f) => Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(f)))
      case None    => NotFound(Json.obj("succes" -> false, "message" -> s"Filière $id introuvable"))
    }
  }

  def creer(): Action[JsValue] = Action(parse.json).async { request =>
    val nom  = (request.body \ "nom").asOpt[String].getOrElse("").trim
    val code = (request.body \ "code").asOpt[String].getOrElse("").trim.toUpperCase
    if (nom.isEmpty || code.isEmpty)
      Future.successful(BadRequest(Json.obj("succes" -> false, "message" -> "Nom et code obligatoires")))
    else
      service.creer(nom, code).map {
        case Right(f)  => Created(Json.obj("succes" -> true, "donnees" -> Json.toJson(f)))
        case Left(err) => Conflict(Json.obj("succes" -> false, "message" -> err))
      }
  }

  def modifier(id: String): Action[JsValue] = Action(parse.json).async { request =>
    val nom  = (request.body \ "nom").asOpt[String].getOrElse("").trim
    val code = (request.body \ "code").asOpt[String].getOrElse("").trim.toUpperCase
    if (nom.isEmpty || code.isEmpty)
      Future.successful(BadRequest(Json.obj("succes" -> false, "message" -> "Nom et code obligatoires")))
    else
      service.modifier(id, nom, code).map {
        case Right(f)  => Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(f)))
        case Left(err) => BadRequest(Json.obj("succes" -> false, "message" -> err))
      }
  }

  def supprimer(id: String): Action[AnyContent] = Action.async {
    service.supprimer(id).map {
      case true  => Ok(Json.obj("succes" -> true, "message" -> "Filière supprimée"))
      case false => NotFound(Json.obj("succes" -> false, "message" -> s"Filière $id introuvable"))
    }
  }
}