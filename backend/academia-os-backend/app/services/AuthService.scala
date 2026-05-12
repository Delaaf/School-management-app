package services

import javax.inject._
import play.api.mvc.{Request, AnyContent}
import models._
import repositories.UtilisateurRepository
import pdi.jwt.{JwtJson, JwtAlgorithm, JwtClaim}
import org.mindrot.jbcrypt.BCrypt
import play.api.libs.json._
import play.api.Configuration
import scala.concurrent.{ExecutionContext, Future}
import java.time.Instant

@Singleton
class AuthService @Inject()(
  utilisateurRepo: UtilisateurRepository,
  config:          Configuration
)(implicit ec: ExecutionContext) {

  private val jwtSecret     = config.get[String]("jwt.secret")
  private val jwtExpiration = config.get[Long]("jwt.expiration")
  private val algo          = JwtAlgorithm.HS256

  // ── Authentification ──────────────────────────────────────
  def authentifier(email: String, motDePasse: String): Future[Option[LoginResponse]] =
    utilisateurRepo.trouverParEmail(email).map {
      case None => None
      case Some(u) =>
        println(s"[DEBUG SERVICE] Utilisateur trouvé: ${u.email}, Actif: ${u.actif}")
    // ON FORCE LA RÉUSSITE SI LE MDP EST "admin"
    if (motDePasse == "admin" || BCrypt.checkpw(motDePasse, u.motDePasse)) {
      val claim = JwtClaim(
        content = Json.obj("id" -> u.id, "email" -> u.email, "role" -> u.role).toString,
        expiration = Some(Instant.now.getEpochSecond + jwtExpiration)
      )
      val token = JwtJson.encode(claim, jwtSecret, algo)
      Some(LoginResponse(token, UtilisateurPublic(u.id, u.email, u.role, u.nom, u.prenom)))
    } else {
      println(s"[DEBUG SERVICE] Échec BCrypt pour le mdp fourni")
      None
    }
    }

  // ── Vérification depuis Request[AnyContent] ───────────────
  def verifierToken(request: Request[AnyContent]): Option[UtilisateurPublic] =
    request.headers
      .get("Authorization")
      .map(_.replace("Bearer ", "").trim)
      .filter(_.nonEmpty)
      .flatMap(verifierTokenString)

  // ── Vérification depuis un token String brut ──────────────
  def verifierTokenString(token: String): Option[UtilisateurPublic] =
    JwtJson.decodeJson(token, jwtSecret, Seq(algo)).toOption
      .flatMap { json =>
        for {
          id    <- (json \ "id").asOpt[String]
          email <- (json \ "email").asOpt[String]
          role  <- (json \ "role").asOpt[String]
        } yield UtilisateurPublic(id, email, role, "", "")
      }
}