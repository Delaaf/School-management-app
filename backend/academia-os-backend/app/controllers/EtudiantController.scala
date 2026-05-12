package controllers

import javax.inject._
import play.api.mvc._
import play.api.libs.json._
import models._
import services.{EtudiantService, AuthService}
import scala.concurrent.{ExecutionContext, Future}
import java.util.UUID

@Singleton
class EtudiantController @Inject()(
  cc:              ControllerComponents,
  etudiantService: EtudiantService,
  authService:     AuthService
)(implicit ec: ExecutionContext)
  extends AbstractController(cc) {

  // ── Lister tous les étudiants ─────────────────────────────
  def listerTous(): Action[AnyContent] = Action.async {
    etudiantService.listerTous().map { etudiants =>
      Ok(Json.obj(
        "succes"  -> true,
        "donnees" -> Json.toJson(etudiants),
        "total"   -> etudiants.size
      ))
    }
  }

  // ── Trouver par ID ────────────────────────────────────────
  def trouverParId(id: String): Action[AnyContent] = Action.async {
    etudiantService.trouverParId(id).map {
      case Some(e) => Ok(Json.obj("succes" -> true, "donnees" -> Json.toJson(e)))
      case None    => NotFound(Json.obj("succes" -> false, "message" -> s"Étudiant $id introuvable"))
    }
  }

  // ── Rechercher ────────────────────────────────────────────
  def rechercher(q: String): Action[AnyContent] = Action.async {
    etudiantService.rechercher(q).map { resultats =>
      Ok(Json.obj(
        "succes"  -> true,
        "donnees" -> Json.toJson(resultats),
        "total"   -> resultats.size
      ))
    }
  }

  // ── Créer un étudiant ─────────────────────────────────────
  def creer(): Action[JsValue] = Action(parse.json).async { request =>
    request.body.validate[CreerEtudiantRequest] match {
      case JsError(_) =>
        Future.successful(BadRequest(Json.obj("succes" -> false, "message" -> "Données invalides")))

      case JsSuccess(req, _) =>
        val nouvelEtudiant = Etudiant(
          id               = UUID.randomUUID().toString,
          matricule        = req.matricule,
          nom              = req.nom,
          prenom           = req.prenom,
          email            = req.email,
          telephone        = req.telephone,
          dateNaissance    = req.dateNaissance,
          adresse          = req.adresse,
          filiereId        = req.filiereId,
          niveauId         = req.niveauId,
          statut           = "actif",
          anneeInscription = req.anneeInscription
        )
        etudiantService.creer(nouvelEtudiant).map {
          case Right(e)    => Created(Json.obj("succes" -> true, "message" -> "Étudiant créé", "donnees" -> Json.toJson(e)))
          case Left(erreur) => Conflict(Json.obj("succes" -> false, "message" -> erreur))
        }
    }
  }

  // ── Modifier un étudiant ──────────────────────────────────
  def modifier(id: String): Action[JsValue] = Action(parse.json).async { request =>
    etudiantService.trouverParId(id).flatMap {
      case None =>
        Future.successful(NotFound(Json.obj("succes" -> false, "message" -> s"Étudiant $id introuvable")))
      case Some(existant) =>
        val body = request.body
        val modifie = existant.copy(
          nom       = (body \ "nom").asOpt[String].getOrElse(existant.nom),
          prenom    = (body \ "prenom").asOpt[String].getOrElse(existant.prenom),
          email     = (body \ "email").asOpt[String].getOrElse(existant.email),
          telephone = (body \ "telephone").asOpt[String].orElse(existant.telephone),
          statut    = (body \ "statut").asOpt[String].getOrElse(existant.statut),
          adresse   = (body \ "adresse").asOpt[String].orElse(existant.adresse)
        )
        etudiantService.modifier(modifie).map {
          case Right(e)    => Ok(Json.obj("succes" -> true, "message" -> "Étudiant modifié", "donnees" -> Json.toJson(e)))
          case Left(erreur) => BadRequest(Json.obj("succes" -> false, "message" -> erreur))
        }
    }
  }

  // ── Supprimer un étudiant ─────────────────────────────────
  def supprimer(id: String): Action[AnyContent] = Action.async {
    etudiantService.supprimer(id).map {
      case true  => Ok(Json.obj("succes" -> true, "message" -> s"Étudiant $id supprimé"))
      case false => NotFound(Json.obj("succes" -> false, "message" -> s"Étudiant $id introuvable"))
    }
  }
}