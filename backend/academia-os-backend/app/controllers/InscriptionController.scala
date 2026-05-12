package controllers

import javax.inject._
import play.api.mvc._
import play.api.libs.json._
import models._
import services.InscriptionService
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class InscriptionController @Inject()(
  cc:      ControllerComponents,
  service: InscriptionService
)(implicit ec: ExecutionContext) extends AbstractController(cc) {

  def listerToutes(): Action[AnyContent] = Action.async {
    service.listerToutes().map { liste =>
      Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(liste), "total" -> liste.size))
    }
  }

  def parEtudiant(etudiantId: String): Action[AnyContent] = Action.async {
    service.parEtudiant(etudiantId).map { liste =>
      Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(liste)))
    }
  }

  def inscrire(): Action[JsValue] = Action(parse.json).async { request =>
    request.body.validate[CreerInscriptionRequest] match {
      case JsError(errors) =>
        Future.successful(BadRequest(Json.obj(
          "succes"  -> false,
          "message" -> "Données invalides",
          "details" -> JsError.toJson(errors)
        )))

      case JsSuccess(req, _) =>
        // Validation métier : tous les champs FK doivent être non vides
        val champsVides = List(
          req.etudiantId -> "étudiant",
          req.filiereId  -> "filière",
          req.niveauId   -> "niveau",
          req.semestreId -> "semestre",
          req.anneeUniv  -> "année universitaire"
        ).filter { case (v, _) => v.trim.isEmpty }.map(_._2)

        if (champsVides.nonEmpty)
          Future.successful(BadRequest(Json.obj(
            "succes"  -> false,
            "message" -> s"Champs obligatoires manquants : ${champsVides.mkString(", ")}"
          )))
        else
          service.inscrire(req).map {
            case Right(i)  => Created(Json.obj("succes" -> true, "donnees" -> Json.toJson(i)))
            case Left(err) => Conflict(Json.obj("succes" -> false, "message" -> err))
          }
    }
  }

  def annuler(id: String): Action[AnyContent] = Action.async {
    service.annuler(id).map {
      case Right(i)  => Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(i)))
      case Left(err) => NotFound(Json.obj("succes" -> false, "message" -> err))
    }
  }

  def supprimer(id: String): Action[AnyContent] = Action.async {
    service.supprimer(id).map {
      case true  => Ok(Json.obj("succes" -> true, "message" -> "Inscription supprimée"))
      case false => NotFound(Json.obj("succes" -> false, "message" -> "Inscription introuvable"))
    }
  }
}