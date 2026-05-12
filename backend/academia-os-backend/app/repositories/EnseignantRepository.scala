package repositories

import javax.inject._
import models._
import models.Tables._
import play.api.db.slick.DatabaseConfigProvider
import slick.jdbc.PostgresProfile
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class EnseignantRepository @Inject()(
  dbConfigProvider: DatabaseConfigProvider
)(implicit ec: ExecutionContext) {

  private val dbConfig = dbConfigProvider.get[PostgresProfile]
  import dbConfig._
  import profile.api._

  def listerTous(): Future[List[Enseignant]] =
    db.run(enseignants.sortBy(_.nom).result).map(_.toList)

  def trouverParId(id: String): Future[Option[Enseignant]] =
    db.run(enseignants.filter(_.id === id).result.headOption)

  def trouverParEmail(email: String): Future[Option[Enseignant]] =
    db.run(enseignants.filter(_.email === email).result.headOption)

  def matriculeExiste(matricule: String): Future[Boolean] =
    db.run(enseignants.filter(_.matricule === matricule).exists.result)

  def rechercher(terme: String): Future[List[Enseignant]] = {
    val t = s"%${terme.toLowerCase}%"
    db.run(enseignants.filter(e =>
      (e.nom.toLowerCase       like t) ||
      (e.prenom.toLowerCase    like t) ||
      (e.matricule.toLowerCase like t) ||
      (e.specialite.toLowerCase like t)
    ).result).map(_.toList)
  }

  def parSpecialite(specialite: String): Future[List[Enseignant]] =
    db.run(enseignants.filter(
      _.specialite.toLowerCase === specialite.toLowerCase
    ).result).map(_.toList)

  def creer(e: Enseignant): Future[Enseignant] =
    db.run(enseignants += e).map(_ => e)

  def modifier(e: Enseignant): Future[Enseignant] =
    db.run(enseignants.filter(_.id === e.id).update(e)).map(_ => e)

  def supprimer(id: String): Future[Boolean] =
    db.run(enseignants.filter(_.id === id).delete).map(_ > 0)
}