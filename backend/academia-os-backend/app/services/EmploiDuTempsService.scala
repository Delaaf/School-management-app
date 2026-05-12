package services

import javax.inject._
import models._
import repositories.{SeanceRepository, MatiereRepository, EnseignantRepository, SalleRepository}
import scala.concurrent.{ExecutionContext, Future}
import java.util.UUID

@Singleton
class EmploiDuTempsService @Inject()(
  seanceRepo:     SeanceRepository,
  matiereRepo:    MatiereRepository,
  enseignantRepo: EnseignantRepository,
  salleRepo:      SalleRepository
)(implicit ec: ExecutionContext) {

  val JOURS_ORDRES = Map(
    "Lundi" -> 1, "Mardi" -> 2, "Mercredi" -> 3,
    "Jeudi" -> 4, "Vendredi" -> 5, "Samedi" -> 6
  )

  def listerSeances(): Future[List[SeanceCours]] =
    seanceRepo.listerToutes()

  def parSemestre(semestreId: String): Future[List[SeanceDetail]] =
    seanceRepo.parSemestre(semestreId).flatMap(enrichirSeances)

  def parEnseignant(enseignantId: String): Future[List[SeanceDetail]] =
    seanceRepo.parEnseignant(enseignantId).flatMap(enrichirSeances)

  // Enrichit les séances avec les noms (matière, enseignant, salle)
  private def enrichirSeances(seances: List[SeanceCours]): Future[List[SeanceDetail]] =
    for {
      matieres    <- matiereRepo.listerToutes()
      enseignants <- enseignantRepo.listerTous()
      salles      <- salleRepo.listerToutes()
    } yield {
      seances
        .sortBy(s => (JOURS_ORDRES.getOrElse(s.jour, 99), s.heureDebut))
        .map { s =>
          val matiere    = matieres.find(_.id    == s.matiereId)
          val enseignant = enseignants.find(_.id == s.enseignantId)
          val salle      = salles.find(_.id      == s.salleId)
          SeanceDetail(
            id            = s.id,
            matiereId     = s.matiereId,
            matiereNom    = matiere.map(_.nom).getOrElse(s.matiereId),
            enseignantId  = s.enseignantId,
            enseignantNom = enseignant.map(_.nomComplet).getOrElse(s.enseignantId),
            salleId       = s.salleId,
            salleNom      = salle.map(_.nom).getOrElse(s.salleId),
            jour          = s.jour,
            heureDebut    = s.heureDebut,
            heureFin      = s.heureFin,
            semestreId    = s.semestreId,
            anneeUniv     = s.anneeUniv,
            typeSeance    = s.typeSeance
          )
        }
    }

  def creerSeance(req: CreerSeanceRequest): Future[Either[String, SeanceCours]] =
    for {
      conflitsSalle      <- seanceRepo.conflitsSalle(req.salleId, req.jour, req.heureDebut, req.heureFin)
      conflitsEnseignant <- seanceRepo.conflitsEnseignant(req.enseignantId, req.jour, req.heureDebut, req.heureFin)
    } yield {
      if (conflitsSalle.nonEmpty)
        Left(s"Conflit : la salle est déjà occupée le ${req.jour} de ${req.heureDebut} à ${req.heureFin}")
      else if (conflitsEnseignant.nonEmpty)
        Left(s"Conflit : l'enseignant a déjà une séance le ${req.jour} à ce créneau")
      else {
        val seance = SeanceCours(
          id           = UUID.randomUUID().toString,
          matiereId    = req.matiereId,
          enseignantId = req.enseignantId,
          salleId      = req.salleId,
          jour         = req.jour,
          heureDebut   = req.heureDebut,
          heureFin     = req.heureFin,
          semestreId   = req.semestreId,
          anneeUniv    = req.anneeUniv,
          typeSeance   = req.typeSeance
        )
        Right(seance)
      }
    }

  def ajouterSeance(req: CreerSeanceRequest): Future[Either[String, SeanceCours]] =
    creerSeance(req).flatMap {
      case Left(err)    => Future.successful(Left(err))
      case Right(seance) => seanceRepo.creer(seance).map(Right(_))
    }

  def modifierSeance(id: String, req: CreerSeanceRequest): Future[Either[String, SeanceCours]] =
    seanceRepo.trouverParId(id).flatMap {
      case None => Future.successful(Left(s"Séance $id introuvable"))
      case Some(_) =>
        for {
          conflitsSalle <- seanceRepo.conflitsSalle(
            req.salleId, req.jour, req.heureDebut, req.heureFin, Some(id))
          conflitsEns   <- seanceRepo.conflitsEnseignant(
            req.enseignantId, req.jour, req.heureDebut, req.heureFin, Some(id))
        } yield {
          if (conflitsSalle.nonEmpty)      Left("Conflit de salle détecté")
          else if (conflitsEns.nonEmpty)   Left("Conflit enseignant détecté")
          else Right(SeanceCours(id, req.matiereId, req.enseignantId, req.salleId,
            req.jour, req.heureDebut, req.heureFin, req.semestreId, req.anneeUniv, req.typeSeance))
        }
    }

  def supprimerSeance(id: String): Future[Boolean] =
    seanceRepo.supprimer(id)

  def listerSalles(): Future[List[Salle]] = salleRepo.listerToutes()

  def creerSalle(req: CreerSalleRequest): Future[Either[String, Salle]] =
    salleRepo.codeExiste(req.code).flatMap {
      case true => Future.successful(Left(s"Le code salle ${req.code} est déjà utilisé"))
      case false =>
        val salle = Salle(UUID.randomUUID().toString, req.nom, req.code,
                          req.capacite, req.batiment, req.typeSalle)
        salleRepo.creer(salle).map(Right(_))
    }
}