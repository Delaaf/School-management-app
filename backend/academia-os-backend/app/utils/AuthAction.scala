package utils

import javax.inject._
import play.api.mvc._
import play.api.libs.json._
import services.AuthService
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class AuthAction @Inject()(
  val parser:  BodyParsers.Default,
  authService: AuthService
)(implicit val executionContext: ExecutionContext)
  extends ActionBuilder[Request, AnyContent] {

  override def invokeBlock[A](
    request: Request[A],
    block:   Request[A] => Future[Result]
  ): Future[Result] = {

    // Lire le token directement depuis le header — pas besoin de Request[AnyContent]
    val tokenOpt = request.headers
      .get("Authorization")
      .map(_.replace("Bearer ", "").trim)
      .filter(_.nonEmpty)

    tokenOpt match {
      case None =>
        Future.successful(Results.Unauthorized(Json.obj(
          "succes"  -> false,
          "message" -> "Token manquant"
        )))
      case Some(token) =>
        // Appel à verifierTokenString — prend une String, pas une Request
        authService.verifierTokenString(token) match {
          case None =>
            Future.successful(Results.Unauthorized(Json.obj(
              "succes"  -> false,
              "message" -> "Token invalide ou expiré"
            )))
          case Some(_) =>
            block(request)
        }
    }
  }
}