package controllers

import javax.inject._
import play.api.mvc._
import play.api.libs.json._
import models._
import services.PaiementService
import scala.concurrent.{ExecutionContext, Future}
import java.util.UUID

@Singleton
class PaiementController @Inject()(
  cc:              ControllerComponents,
  paiementService: PaiementService
)(implicit ec: ExecutionContext)
  extends AbstractController(cc) {

  def parEtudiant(id: String): Action[AnyContent] = Action.async {
    paiementService.parEtudiant(id).map { paiements =>
      Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(paiements)))
    }
  }

  def rapport(annee: String): Action[AnyContent] = Action.async {
    paiementService.rapport(annee).map { rapport =>
      Ok(Json.obj("succes" -> true, "donnees" -> rapport))
    }
  }

  def creer(): Action[JsValue] = Action(parse.json).async { request =>
    request.body.validate[CreerPaiementRequest] match {
      case JsError(_) =>
        Future.successful(BadRequest(Json.obj("succes" -> false, "message" -> "Données invalides")))
      case JsSuccess(req, _) =>
        val paiement = Paiement(
          id           = UUID.randomUUID().toString,
          etudiantId   = req.etudiantId,
          montant      = req.montant,
          datePaiement = req.datePaiement,
          statut       = "paye",
          description  = req.description,
          anneeUniv    = req.anneeUniv
        )
        paiementService.creer(paiement).map { p =>
          Created(Json.obj("succes" -> true, "donnees" -> Json.toJson(p)))
        }
    }
  }
}