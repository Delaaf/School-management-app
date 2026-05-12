package repositories

import javax.inject._
import models._
import models.Tables._
import play.api.db.slick.DatabaseConfigProvider
import slick.jdbc.PostgresProfile
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class FiliereRepository @Inject()(
  dbConfigProvider: DatabaseConfigProvider
)(implicit ec: ExecutionContext) {

  private val dbConfig = dbConfigProvider.get[PostgresProfile]
  import dbConfig._
  import profile.api._

  def listerTous(): Future[List[Filiere]] =
    db.run(filieres.sortBy(_.nom).result).map(_.toList)

  def trouverParId(id: String): Future[Option[Filiere]] =
    db.run(filieres.filter(_.id === id).result.headOption)

  def codeExiste(code: String, excludeId: Option[String] = None): Future[Boolean] = {
    val q = excludeId match {
      case Some(excl) => filieres.filter(f => f.code === code && f.id =!= excl)
      case None       => filieres.filter(_.code === code)
    }
    db.run(q.exists.result)
  }

  def creer(f: Filiere): Future[Filiere] =
    db.run(filieres += f).map(_ => f)

  def modifier(f: Filiere): Future[Filiere] =
    db.run(filieres.filter(_.id === f.id).update(f)).map(_ => f)

  def supprimer(id: String): Future[Boolean] =
    db.run(filieres.filter(_.id === id).delete).map(_ > 0)
}