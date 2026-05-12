package services

import javax.inject._
import models._
import repositories.{InscriptionRepository, EtudiantRepository}
import scala.concurrent.{ExecutionContext, Future}
import java.time.LocalDate
import java.util.UUID

@Singleton
class InscriptionService @Inject()(
  inscriptionRepo: InscriptionRepository,
  etudiantRepo:    EtudiantRepository
)(implicit ec: ExecutionContext) {

  def listerToutes(): Future[List[Inscription]] =
    inscriptionRepo.listerToutes()

  def parEtudiant(etudiantId: String): Future[List[Inscription]] =
    inscriptionRepo.parEtudiant(etudiantId)

  def inscrire(req: CreerInscriptionRequest): Future[Either[String, Inscription]] =
    etudiantRepo.trouverParId(req.etudiantId).flatMap {
      case None =>
        Future.successful(Left(s"Étudiant ${req.etudiantId} introuvable"))
      case Some(etudiant) =>
        if (etudiant.statut != "actif")
          Future.successful(Left(s"L'étudiant ${etudiant.nomComplet} n'est pas actif"))
        else
          inscriptionRepo.existeDeja(
            req.etudiantId, req.filiereId, req.niveauId, req.anneeUniv
          ).flatMap {
            case true =>
              Future.successful(Left("Cet étudiant est déjà inscrit pour cette année"))
            case false =>
              val inscription = Inscription(
                id              = UUID.randomUUID().toString,
                etudiantId      = req.etudiantId,
                filiereId       = req.filiereId,
                niveauId        = req.niveauId,
                semestreId      = req.semestreId,
                anneeUniv       = req.anneeUniv,
                dateInscription = LocalDate.now().toString,
                statut          = "actif"
              )
              inscriptionRepo.creer(inscription).map(Right(_))
          }
    }

  def annuler(id: String): Future[Either[String, Inscription]] =
    inscriptionRepo.trouverParId(id).flatMap {
      case None => Future.successful(Left(s"Inscription $id introuvable"))
      case Some(ins) =>
        val annulee = ins.copy(statut = "annule")
        inscriptionRepo.modifier(annulee).map(Right(_))
    }

  def supprimer(id: String): Future[Boolean] =
    inscriptionRepo.supprimer(id)
}