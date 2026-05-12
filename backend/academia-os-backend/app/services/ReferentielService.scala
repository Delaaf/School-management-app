package services

import javax.inject._
import models._
import repositories.{FiliereRepository, NiveauRepository}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class ReferentielService @Inject()(
  filiereRepo: FiliereRepository,
  niveauRepo:  NiveauRepository
)(implicit ec: ExecutionContext) {

  def filieres(): Future[List[Filiere]] = filiereRepo.listerTous()

  def niveaux(filiereId: String): Future[List[Niveau]] =
    if (filiereId.isEmpty) niveauRepo.listerTous()
    else niveauRepo.parFiliere(filiereId)
}