package controllers

import javax.inject._
import play.api.mvc._
import play.api.libs.json._
import services.ReferentielService
import scala.concurrent.ExecutionContext

@Singleton
class ReferentielController @Inject()(
  cc:                 ControllerComponents,
  referentielService: ReferentielService
)(implicit ec: ExecutionContext)
  extends AbstractController(cc) {

  def filieres(): Action[AnyContent] = Action.async {
    referentielService.filieres().map { filieres =>
      Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(filieres)))
    }
  }

  def niveaux(filiereId: String): Action[AnyContent] = Action.async {
    referentielService.niveaux(filiereId).map { niveaux =>
      Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(niveaux)))
    }
  }
}