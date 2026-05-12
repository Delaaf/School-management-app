package repositories

import javax.inject._
import models._
import models.Tables._
import play.api.db.slick.DatabaseConfigProvider
import slick.jdbc.PostgresProfile
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class SalleRepository @Inject()(
  dbConfigProvider: DatabaseConfigProvider
)(implicit ec: ExecutionContext) {

  private val dbConfig = dbConfigProvider.get[PostgresProfile]
  import dbConfig._
  import profile.api._

  def listerToutes(): Future[List[Salle]] =
    db.run(salles.sortBy(_.nom).result).map(_.toList)

  def trouverParId(id: String): Future[Option[Salle]] =
    db.run(salles.filter(_.id === id).result.headOption)

  def parType(typeSalle: String): Future[List[Salle]] =
    db.run(salles.filter(_.typeSalle === typeSalle).result).map(_.toList)

  def codeExiste(code: String): Future[Boolean] =
    db.run(salles.filter(_.code === code).exists.result)

  def creer(s: Salle): Future[Salle] =
    db.run(salles += s).map(_ => s)

  def modifier(s: Salle): Future[Salle] =
    db.run(salles.filter(_.id === s.id).update(s)).map(_ => s)

  def supprimer(id: String): Future[Boolean] =
    db.run(salles.filter(_.id === id).delete).map(_ > 0)
}