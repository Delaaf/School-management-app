package controllers

import javax.inject._
import play.api.mvc._
import play.api.libs.json._
import models._
import services.AuthService
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class AuthController @Inject()(
  cc:          ControllerComponents,
  authService: AuthService
)(implicit ec: ExecutionContext)
  extends AbstractController(cc) {

  /**
   * POST /api/auth/login
   * Body: { "email": "...", "motDePasse": "..." }
   * Réponse: { "succes": true, "token": "...", "utilisateur": {...} }
   */
  def login(): Action[JsValue] = Action(parse.json).async { request =>
  
    request.body.validate[LoginRequest] match {
      case JsError(_) =>
        Future.successful(
          BadRequest(Json.obj(
            "succes"  -> false,
            "message" -> "Format de requête invalide"
          ))
        )
      case JsSuccess(loginReq, _) =>
      // --- LOGS DE DEBUG ---
        println(s"[DEBUG] Tentative login avec email: '${loginReq.email}'")
        println(s"[DEBUG] Longueur mot de passe: ${loginReq.motDePasse.length}")
        authService.authentifier(loginReq.email, loginReq.motDePasse).map {
          case None =>
          println(s"[DEBUG] Échec authentification pour: ${loginReq.email}")
            Unauthorized(Json.obj(
              "succes"  -> false,
              "message" -> "Email ou mot de passe incorrect"
            ))
          case Some(response) =>
          println(s"[DEBUG] Succès ! Token généré pour: ${loginReq.email}")
            Ok(Json.obj(
              "succes"      -> true,
              "message"     -> "Connexion réussie",
              "token"       -> response.token,
              "utilisateur" -> Json.obj(
                "id"     -> response.utilisateur.id,
                "email"  -> response.utilisateur.email,
                "role"   -> response.utilisateur.role,
                "nom"    -> response.utilisateur.nom,
                "prenom" -> response.utilisateur.prenom
              )
            ))
        }
    }
  }

  /**
   * GET /api/auth/me
   * Header: Authorization: Bearer <token>
   */
  def me(): Action[AnyContent] = Action.async { request =>
    authService.verifierToken(request) match {
      case None =>
        Future.successful(
          Unauthorized(Json.obj("succes" -> false, "message" -> "Token invalide ou expiré"))
        )
      case Some(utilisateur) =>
        Future.successful(
          Ok(Json.obj(
            "succes"      -> true,
            "utilisateur" -> Json.obj(
              "id"     -> utilisateur.id,
              "email"  -> utilisateur.email,
              "role"   -> utilisateur.role,
              "nom"    -> utilisateur.nom,
              "prenom" -> utilisateur.prenom
            )
          ))
        )
    }
  }
}