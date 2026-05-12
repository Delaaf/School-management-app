package services

import javax.inject._
import models._
import repositories.EtudiantRepository
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class EtudiantService @Inject()(
  repo: EtudiantRepository
)(implicit ec: ExecutionContext) {

  def listerTous(): Future[List[Etudiant]] = repo.listerTous()

  def trouverParId(id: String): Future[Option[Etudiant]] = repo.trouverParId(id)

  def rechercher(terme: String): Future[List[Etudiant]] = repo.rechercher(terme)

  def creer(e: Etudiant): Future[Either[String, Etudiant]] =
    repo.matriculeExiste(e.matricule).flatMap {
      case true  => Future.successful(Left(s"Le matricule ${e.matricule} est déjà utilisé"))
      case false => repo.creer(e).map(Right(_))
    }

  def modifier(e: Etudiant): Future[Either[String, Etudiant]] =
    repo.modifier(e).map(Right(_))

  def supprimer(id: String): Future[Boolean] = repo.supprimer(id)
}