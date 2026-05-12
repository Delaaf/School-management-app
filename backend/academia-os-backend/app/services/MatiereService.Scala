package services

import javax.inject._
import models._
import repositories.MatiereRepository
import scala.concurrent.{ExecutionContext, Future}
import java.util.UUID

@Singleton
class MatiereService @Inject()(
  repo: MatiereRepository
)(implicit ec: ExecutionContext) {

  def listerToutes(): Future[List[Matiere]] = repo.listerToutes()

  def trouverParId(id: String): Future[Option[Matiere]] = repo.trouverParId(id)

  def parFiliere(filiereId: String): Future[List[Matiere]] =
    repo.parFiliere(filiereId)

  def parFiliereEtNiveau(filiereId: String, niveauId: String): Future[List[Matiere]] =
    repo.parFiliereEtNiveau(filiereId, niveauId)

  def creer(req: CreerMatiereRequest): Future[Either[String, Matiere]] =
    repo.codeExiste(req.code).flatMap {
      case true => Future.successful(Left(s"Le code ${req.code} est déjà utilisé"))
      case false =>
        val matiere = Matiere(
          id            = UUID.randomUUID().toString,
          nom           = req.nom,
          code          = req.code,
          coefficient   = req.coefficient,
          volumeHoraire = req.volumeHoraire,
          enseignantId  = req.enseignantId,
          filiereId     = req.filiereId,
          niveauId      = req.niveauId
        )
        repo.creer(matiere).map(Right(_))
    }

  def modifier(id: String, req: CreerMatiereRequest): Future[Either[String, Matiere]] =
    repo.trouverParId(id).flatMap {
      case None => Future.successful(Left(s"Matière $id introuvable"))
      case Some(_) =>
        val modifiee = Matiere(id, req.nom, req.code, req.coefficient,
          req.volumeHoraire, req.enseignantId, req.filiereId, req.niveauId)
        repo.modifier(modifiee).map(Right(_))
    }

  def supprimer(id: String): Future[Boolean] = repo.supprimer(id)
}