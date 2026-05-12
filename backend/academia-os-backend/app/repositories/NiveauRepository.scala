package repositories

import javax.inject._
import models._
import models.Tables._
import play.api.db.slick.DatabaseConfigProvider
import slick.jdbc.PostgresProfile
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class NiveauRepository @Inject()(dbConfigProvider: DatabaseConfigProvider)(implicit ec: ExecutionContext) {

  private val dbConfig = dbConfigProvider.get[PostgresProfile]
  import dbConfig._
  import profile.api._

  def listerTous(): Future[List[Niveau]] =
    db.run(niveaux.result).map(_.toList)

  def parFiliere(filiereId: String): Future[List[Niveau]] =
    db.run(niveaux.filter(_.filiereId === filiereId).result).map(_.toList)
}