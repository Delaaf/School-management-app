package services

import javax.inject._
import models._
import repositories.FiliereRepository
import scala.concurrent.{ExecutionContext, Future}
import java.util.UUID

@Singleton
class FiliereService @Inject()(
  repo: FiliereRepository
)(implicit ec: ExecutionContext) {

  def listerTous(): Future[List[Filiere]] = repo.listerTous()

  def trouverParId(id: String): Future[Option[Filiere]] = repo.trouverParId(id)

  def creer(nom: String, code: String): Future[Either[String, Filiere]] =
    repo.codeExiste(code).flatMap {
      case true  => Future.successful(Left(s"Le code $code est déjà utilisé"))
      case false =>
        val f = Filiere(id = UUID.randomUUID().toString, nom = nom, code = code)
        repo.creer(f).map(Right(_))
    }

  def modifier(id: String, nom: String, code: String): Future[Either[String, Filiere]] =
    repo.trouverParId(id).flatMap {
      case None => Future.successful(Left(s"Filière $id introuvable"))
      case Some(_) =>
        repo.codeExiste(code, excludeId = Some(id)).flatMap {
          case true  => Future.successful(Left(s"Le code $code est déjà utilisé"))
          case false =>
            val f = Filiere(id = id, nom = nom, code = code)
            repo.modifier(f).map(Right(_))
        }
    }

  def supprimer(id: String): Future[Boolean] = repo.supprimer(id)
}