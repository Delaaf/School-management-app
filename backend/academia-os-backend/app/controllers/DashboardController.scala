package controllers

import javax.inject._
import play.api.mvc._
import play.api.libs.json._
import services.DashboardService
import scala.concurrent.ExecutionContext

@Singleton
class DashboardController @Inject()(
  cc:               ControllerComponents,
  dashboardService: DashboardService
)(implicit ec: ExecutionContext)
  extends AbstractController(cc) {

  def snapshot(): Action[AnyContent] = Action.async {
    dashboardService.snapshot().map { snap =>
      Ok(Json.obj("succes" -> true, "donnees" -> snap))
    }
  }

  def statsPromotion(fil: String, niv: String, sem: String): Action[AnyContent] = Action.async {
    dashboardService.statsPromotion(fil, niv, sem).map { stats =>
      Ok(Json.obj("succes" -> true, "donnees" -> stats))
    }
  }

  def alertes(): Action[AnyContent] = Action.async {
    dashboardService.alertes().map { alertes =>
      Ok(Json.obj("succes" -> true, "donnees" -> alertes))
    }
  }
}