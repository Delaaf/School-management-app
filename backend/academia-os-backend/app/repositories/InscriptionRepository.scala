package repositories

import javax.inject._
import models._
import models.Tables._
import play.api.db.slick.DatabaseConfigProvider
import slick.jdbc.PostgresProfile
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class InscriptionRepository @Inject()(
  dbConfigProvider: DatabaseConfigProvider
)(implicit ec: ExecutionContext) {

  private val dbConfig = dbConfigProvider.get[PostgresProfile]
  import dbConfig._
  import profile.api._

  def listerToutes(): Future[List[Inscription]] =
    db.run(inscriptions.result).map(_.toList)

  def trouverParId(id: String): Future[Option[Inscription]] =
    db.run(inscriptions.filter(_.id === id).result.headOption)

  def parEtudiant(etudiantId: String): Future[List[Inscription]] =
    db.run(inscriptions.filter(_.etudiantId === etudiantId).result).map(_.toList)

  def parFiliere(filiereId: String): Future[List[Inscription]] =
    db.run(inscriptions.filter(_.filiereId === filiereId).result).map(_.toList)

  def parAnnee(anneeUniv: String): Future[List[Inscription]] =
    db.run(inscriptions.filter(_.anneeUniv === anneeUniv).result).map(_.toList)

  def existeDeja(
    etudiantId: String,
    filiereId:  String,
    niveauId:   String,
    anneeUniv:  String
  ): Future[Boolean] =
    db.run(inscriptions.filter(i =>
      i.etudiantId === etudiantId &&
      i.filiereId  === filiereId  &&
      i.niveauId   === niveauId   &&
      i.anneeUniv  === anneeUniv
    ).exists.result)

  def creer(i: Inscription): Future[Inscription] =
    db.run(inscriptions += i).map(_ => i)

  def modifier(i: Inscription): Future[Inscription] =
    db.run(inscriptions.filter(_.id === i.id).update(i)).map(_ => i)

  def supprimer(id: String): Future[Boolean] =
    db.run(inscriptions.filter(_.id === id).delete).map(_ > 0)
}