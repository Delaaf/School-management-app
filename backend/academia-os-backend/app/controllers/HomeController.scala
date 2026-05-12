package controllers

import javax.inject._
import play.api.mvc._

@Singleton
class HomeController @Inject()(cc: ControllerComponents)
  extends AbstractController(cc) {

  def index(): Action[AnyContent] = Action {
    Ok("AcademiaOS API — v1.0.0")
  }
} 