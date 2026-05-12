package repositories

import javax.inject._
import models._
import models.Tables._
import play.api.db.slick.DatabaseConfigProvider
import slick.jdbc.PostgresProfile
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class MatiereRepository @Inject()(
  dbConfigProvider: DatabaseConfigProvider
)(implicit ec: ExecutionContext) {

  private val dbConfig = dbConfigProvider.get[PostgresProfile]
  import dbConfig._
  import profile.api._

  def listerToutes(): Future[List[Matiere]] =
    db.run(matieres.sortBy(_.nom).result).map(_.toList)

  def trouverParId(id: String): Future[Option[Matiere]] =
    db.run(matieres.filter(_.id === id).result.headOption)

  def parFiliere(filiereId: String): Future[List[Matiere]] =
    db.run(matieres.filter(_.filiereId === filiereId).result).map(_.toList)

  def parNiveau(niveauId: String): Future[List[Matiere]] =
    db.run(matieres.filter(_.niveauId === niveauId).result).map(_.toList)

  def parFiliereEtNiveau(filiereId: String, niveauId: String): Future[List[Matiere]] =
    db.run(matieres.filter(m =>
      m.filiereId === filiereId && m.niveauId === niveauId
    ).result).map(_.toList)

  def parEnseignant(enseignantId: String): Future[List[Matiere]] =
    db.run(matieres.filter(_.enseignantId === enseignantId).result).map(_.toList)

  def codeExiste(code: String): Future[Boolean] =
    db.run(matieres.filter(_.code === code).exists.result)

  def creer(m: Matiere): Future[Matiere] =
    db.run(matieres += m).map(_ => m)

  def modifier(m: Matiere): Future[Matiere] =
    db.run(matieres.filter(_.id === m.id).update(m)).map(_ => m)

  def supprimer(id: String): Future[Boolean] =
    db.run(matieres.filter(_.id === id).delete).map(_ > 0)
}