package services

import javax.inject._
import models._
import repositories.EnseignantRepository
import scala.concurrent.{ExecutionContext, Future}
import java.util.UUID

@Singleton
class EnseignantService @Inject()(
  repo: EnseignantRepository
)(implicit ec: ExecutionContext) {

  def listerTous(): Future[List[Enseignant]] = repo.listerTous()

  def trouverParId(id: String): Future[Option[Enseignant]] =
    repo.trouverParId(id)

  def rechercher(terme: String): Future[List[Enseignant]] =
    repo.rechercher(terme)

  def creer(req: CreerEnseignantRequest): Future[Either[String, Enseignant]] =
    repo.matriculeExiste(req.matricule).flatMap {
      case true => Future.successful(Left(s"Le matricule ${req.matricule} est déjà utilisé"))
      case false =>
        repo.trouverParEmail(req.email).flatMap {
          case Some(_) => Future.successful(Left(s"L'email ${req.email} est déjà utilisé"))
          case None =>
            val enseignant = Enseignant(
              id         = UUID.randomUUID().toString,
              matricule  = req.matricule,
              nom        = req.nom,
              prenom     = req.prenom,
              email      = req.email,
              telephone  = req.telephone,
              specialite = req.specialite,
              grade      = req.grade,
              statut     = "actif"
            )
            repo.creer(enseignant).map(Right(_))
        }
    }

  def modifier(
    id:         String,
    nom:        Option[String],
    prenom:     Option[String],
    email:      Option[String],
    telephone:  Option[String],
    specialite: Option[String],
    grade:      Option[String],
    statut:     Option[String]
  ): Future[Either[String, Enseignant]] =
    repo.trouverParId(id).flatMap {
      case None => Future.successful(Left(s"Enseignant $id introuvable"))
      case Some(existant) =>
        val modifie = existant.copy(
          nom        = nom.getOrElse(existant.nom),
          prenom     = prenom.getOrElse(existant.prenom),
          email      = email.getOrElse(existant.email),
          telephone  = telephone.orElse(existant.telephone),
          specialite = specialite.orElse(existant.specialite),
          grade      = grade.orElse(existant.grade),
          statut     = statut.getOrElse(existant.statut)
        )
        repo.modifier(modifie).map(Right(_))
    }

  def supprimer(id: String): Future[Either[String, String]] =
    repo.trouverParId(id).flatMap {
      case None => Future.successful(Left(s"Enseignant $id introuvable"))
      case Some(_) =>
        repo.supprimer(id).map {
          case true  => Right(s"Enseignant $id supprimé")
          case false => Left("Erreur lors de la suppression")
        }
    }
}