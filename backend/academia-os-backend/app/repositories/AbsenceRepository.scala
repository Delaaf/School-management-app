package repositories

import javax.inject._
import models._
import models.Tables._
import play.api.db.slick.DatabaseConfigProvider
import slick.jdbc.PostgresProfile
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class AbsenceRepository @Inject()(dbConfigProvider: DatabaseConfigProvider)(implicit ec: ExecutionContext) {

  private val dbConfig = dbConfigProvider.get[PostgresProfile]
  import dbConfig._
  import profile.api._

  def parEtudiant(etudiantId: String): Future[List[Absence]] =
    db.run(absences.filter(_.etudiantId === etudiantId).result).map(_.toList)

  def trouverParId(id: String): Future[Option[Absence]] =
    db.run(absences.filter(_.id === id).result.headOption)

  def creer(a: Absence): Future[Absence] =
    db.run(absences += a).map(_ => a)

  def modifier(a: Absence): Future[Absence] =
    db.run(absences.filter(_.id === a.id).update(a)).map(_ => a)

  def etudiantsEnAlerte(seuil: Int): Future[List[String]] =
    db.run(
      absences
        .filter(_.typeAbsence === "non_justifiee")
        .groupBy(_.etudiantId)
        .map { case (id, rows) => (id, rows.length) }
        .filter(_._2 > seuil)
        .map(_._1)
        .result
    ).map(_.toList)
}