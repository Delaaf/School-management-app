package repositories

import javax.inject._
import models._
import models.Tables._
import play.api.db.slick.DatabaseConfigProvider
import slick.jdbc.PostgresProfile
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class EtudiantRepository @Inject()(dbConfigProvider: DatabaseConfigProvider)(implicit ec: ExecutionContext) {

  private val dbConfig = dbConfigProvider.get[PostgresProfile]
  import dbConfig._
  import profile.api._

  def listerTous(): Future[List[Etudiant]] =
    db.run(etudiants.sortBy(_.nom).result).map(_.toList)

  def trouverParId(id: String): Future[Option[Etudiant]] =
    db.run(etudiants.filter(_.id === id).result.headOption)

  def rechercher(terme: String): Future[List[Etudiant]] = {
    val t = s"%${terme.toLowerCase}%"
    db.run(etudiants.filter(e =>
      (e.nom.toLowerCase like t) ||
      (e.prenom.toLowerCase like t) ||
      (e.matricule.toLowerCase like t)
    ).result).map(_.toList)
  }

  def parFiliereEtNiveau(filiereId: String, niveauId: String): Future[List[Etudiant]] =
    db.run(etudiants.filter(e => e.filiereId === filiereId && e.niveauId === niveauId).result).map(_.toList)

  def matriculeExiste(matricule: String): Future[Boolean] =
    db.run(etudiants.filter(_.matricule === matricule).exists.result)

  def creer(e: Etudiant): Future[Etudiant] =
    db.run(etudiants += e).map(_ => e)

  def modifier(e: Etudiant): Future[Etudiant] =
    db.run(etudiants.filter(_.id === e.id).update(e)).map(_ => e)

  def supprimer(id: String): Future[Boolean] =
    db.run(etudiants.filter(_.id === id).delete).map(_ > 0)
}