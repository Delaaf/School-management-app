package repositories

import javax.inject._
import models._
import models.Tables._
import play.api.db.slick.DatabaseConfigProvider
import slick.jdbc.PostgresProfile
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class UtilisateurRepository @Inject()(dbConfigProvider: DatabaseConfigProvider)(implicit ec: ExecutionContext) {

  private val dbConfig = dbConfigProvider.get[PostgresProfile]
  import dbConfig._
  import profile.api._

  def trouverParEmail(email: String): Future[Option[Utilisateur]] =
    db.run(utilisateurs.filter(_.email === email).result.headOption)
}