package repositories

import javax.inject._
import models._
import models.Tables._
import play.api.db.slick.DatabaseConfigProvider
import slick.jdbc.PostgresProfile
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class PaiementRepository @Inject()(dbConfigProvider: DatabaseConfigProvider)(implicit ec: ExecutionContext) {

  private val dbConfig = dbConfigProvider.get[PostgresProfile]
  import dbConfig._
  import profile.api._

  def listerTous(): Future[List[Paiement]] =
    db.run(paiements.result).map(_.toList)

  def parEtudiant(etudiantId: String): Future[List[Paiement]] =
    db.run(paiements.filter(_.etudiantId === etudiantId).result).map(_.toList)

  def creer(p: Paiement): Future[Paiement] =
    db.run(paiements += p).map(_ => p)
}