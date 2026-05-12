package services

import javax.inject._
import models._
import repositories.AbsenceRepository
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class AbsenceService @Inject()(repo: AbsenceRepository)(implicit ec: ExecutionContext) {

  def parEtudiant(id: String): Future[List[Absence]] = repo.parEtudiant(id)

  def creer(a: Absence): Future[Absence] = repo.creer(a)

  def justifier(id: String, motif: String): Future[Either[String, Absence]] =
    repo.trouverParId(id).flatMap {
      case None    => Future.successful(Left(s"Absence $id introuvable"))
      case Some(a) => repo.modifier(a.copy(typeAbsence = "justifiee", motif = Some(motif))).map(Right(_))
    }

  def etudiantsEnAlerte(seuil: Int = 3): Future[List[String]] =
    repo.etudiantsEnAlerte(seuil)
}