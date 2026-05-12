package services

import javax.inject._
import models._
import repositories.PaiementRepository
import play.api.libs.json._
import play.api.Configuration
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class PaiementService @Inject()(
  repo:   PaiementRepository,
  config: Configuration
)(implicit ec: ExecutionContext) {

  private val fraisAnnuels = config.get[Double]("academique.fraisAnnuels")

  def parEtudiant(id: String): Future[List[Paiement]] = repo.parEtudiant(id)

  def creer(p: Paiement): Future[Paiement] = repo.creer(p)

  def rapport(anneeUniv: String): Future[JsObject] =
    repo.listerTous().map { paiements =>
      val filtre    = paiements.filter(_.anneeUniv == anneeUniv)
      val totalPercu = filtre.filter(_.statut == "paye").map(_.montant).sum
      val nbDebiteurs = filtre.groupBy(_.etudiantId).count {
        case (_, ps) => ps.filter(_.statut == "paye").map(_.montant).sum < fraisAnnuels
      }
      Json.obj(
        "anneeUniv"        -> anneeUniv,
        "totalPercu"       -> totalPercu,
        "nbDebiteurs"      -> nbDebiteurs,
        "fraisAnnuels"     -> fraisAnnuels
      )
    }
}