package controllers

import javax.inject._
import play.api.mvc._

@Singleton
class ApplicationController @Inject()(cc: ControllerComponents)
  extends AbstractController(cc) {

  // Répond aux requêtes OPTIONS (CORS preflight)
  def options(path: String): Action[AnyContent] = Action {
    Ok("").withHeaders(
      "Access-Control-Allow-Origin"  -> "http://localhost:3000",
      "Access-Control-Allow-Methods" -> "GET, POST, PUT, DELETE, OPTIONS",
      "Access-Control-Allow-Headers" -> "Accept, Content-Type, Authorization"
    )
  }
}