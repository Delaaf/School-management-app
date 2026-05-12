package repositories

import javax.inject._
import models._
import models.Tables._
import play.api.db.slick.DatabaseConfigProvider
import play.api.libs.json._
import slick.jdbc.PostgresProfile
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class NoteRepository @Inject()(
  dbConfigProvider:  DatabaseConfigProvider,
  etudiantRepo:      EtudiantRepository
)(implicit ec: ExecutionContext) {

  private val dbConfig = dbConfigProvider.get[PostgresProfile]
  import dbConfig._
  import profile.api._

  def listerToutes(): Future[List[Note]] =
    db.run(notes.result).map(_.toList)

  def trouverParId(id: String): Future[Option[Note]] =
    db.run(notes.filter(_.id === id).result.headOption)

  def parEtudiant(etudiantId: String): Future[List[Note]] =
    db.run(notes.filter(_.etudiantId === etudiantId).result).map(_.toList)

  def parEtudiantEtSemestre(etudiantId: String, semestreId: String): Future[List[Note]] =
    db.run(notes.filter(n => n.etudiantId === etudiantId && n.semestreId === semestreId).result).map(_.toList)

  def parSemestre(semestreId: String): Future[List[Note]] =
    db.run(notes.filter(_.semestreId === semestreId).result).map(_.toList)

  def existeDeja(etudiantId: String, matiereId: String, semestreId: String): Future[Boolean] =
    db.run(notes.filter(n =>
      n.etudiantId === etudiantId &&
      n.matiereId  === matiereId  &&
      n.semestreId === semestreId
    ).exists.result)

  def creer(n: Note): Future[Note] =
    db.run(notes += n).map(_ => n)

  def modifier(n: Note): Future[Note] =
    db.run(notes.filter(_.id === n.id).update(n)).map(_ => n)

  def classement(filiereId: String, niveauId: String, semestreId: String): Future[List[JsObject]] =
  for {
    etudiants  <- etudiantRepo.parFiliereEtNiveau(filiereId, niveauId)
    notesPromo <- parSemestre(semestreId)
  } yield {
    val idsPromo = etudiants.map(_.id).toSet
    val moyParEtud = notesPromo
      .filter(n => idsPromo.contains(n.etudiantId))
      .groupBy(_.etudiantId)
      .map { case (id, ns) => (id, ns.map(_.moyenne).sum / ns.size) }
      .toList
      .sortBy(-_._2)
      .zipWithIndex
      .map { case ((id, moy), idx) =>
        val etudiantOpt = etudiants.find(_.id == id)
        val nomComplet  = etudiantOpt.map(e => s"${e.prenom} ${e.nom}").getOrElse("")
        val matricule   = etudiantOpt.map(_.matricule).getOrElse("")
        val moyArrondie = BigDecimal(moy).setScale(2, BigDecimal.RoundingMode.HALF_UP).toDouble

        Json.obj(
          "rang"       -> JsNumber(idx + 1),
          "etudiantId" -> JsString(id),
          "nomComplet" -> JsString(nomComplet),
          "matricule"  -> JsString(matricule),
          "moyenne"    -> JsNumber(moyArrondie)
        )
      }
    moyParEtud
  }
}