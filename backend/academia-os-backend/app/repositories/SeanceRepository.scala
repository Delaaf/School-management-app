package repositories

import javax.inject._
import models._
import models.Tables._
import play.api.db.slick.DatabaseConfigProvider
import slick.jdbc.PostgresProfile
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class SeanceRepository @Inject()(
  dbConfigProvider: DatabaseConfigProvider
)(implicit ec: ExecutionContext) {

  private val dbConfig = dbConfigProvider.get[PostgresProfile]
  import dbConfig._
  import profile.api._

  def listerToutes(): Future[List[SeanceCours]] =
    db.run(seancesCours.result).map(_.toList)

  def trouverParId(id: String): Future[Option[SeanceCours]] =
    db.run(seancesCours.filter(_.id === id).result.headOption)

  def parSemestre(semestreId: String): Future[List[SeanceCours]] =
    db.run(seancesCours.filter(_.semestreId === semestreId).result).map(_.toList)

  def parEnseignant(enseignantId: String): Future[List[SeanceCours]] =
    db.run(seancesCours.filter(_.enseignantId === enseignantId).result).map(_.toList)

  def parSalle(salleId: String): Future[List[SeanceCours]] =
    db.run(seancesCours.filter(_.salleId === salleId).result).map(_.toList)

  def parSemestreEtJour(semestreId: String, jour: String): Future[List[SeanceCours]] =
    db.run(seancesCours.filter(s =>
      s.semestreId === semestreId && s.jour === jour
    ).result).map(_.toList)

  // Détecte les conflits de salle : même salle, même jour, chevauchement horaire
  def conflitsSalle(
    salleId:    String,
    jour:       String,
    heureDebut: String,
    heureFin:   String,
    exclureId:  Option[String] = None
  ): Future[List[SeanceCours]] =
    db.run(seancesCours.filter(s =>
      s.salleId === salleId &&
      s.jour    === jour    &&
      s.heureDebut < heureFin &&
      s.heureFin   > heureDebut
    ).result).map(_.toList.filter(s => exclureId.forall(_ != s.id)))

  // Détecte les conflits enseignant : même enseignant, même créneau
  def conflitsEnseignant(
    enseignantId: String,
    jour:         String,
    heureDebut:   String,
    heureFin:     String,
    exclureId:    Option[String] = None
  ): Future[List[SeanceCours]] =
    db.run(seancesCours.filter(s =>
      s.enseignantId === enseignantId &&
      s.jour         === jour         &&
      s.heureDebut   <  heureFin      &&
      s.heureFin     >  heureDebut
    ).result).map(_.toList.filter(s => exclureId.forall(_ != s.id)))

  def creer(s: SeanceCours): Future[SeanceCours] =
    db.run(seancesCours += s).map(_ => s)

  def modifier(s: SeanceCours): Future[SeanceCours] =
    db.run(seancesCours.filter(_.id === s.id).update(s)).map(_ => s)

  def supprimer(id: String): Future[Boolean] =
    db.run(seancesCours.filter(_.id === id).delete).map(_ > 0)
}