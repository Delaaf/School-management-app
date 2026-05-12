package services

import javax.inject._
import repositories._
import play.api.libs.json._
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class DashboardService @Inject()(
  etudiantRepo: EtudiantRepository,
  noteRepo:     NoteRepository,
  absenceRepo:  AbsenceRepository,
  paiementRepo: PaiementRepository
)(implicit ec: ExecutionContext) {

  def snapshot(): Future[JsObject] =
    for {
      etudiants  <- etudiantRepo.listerTous()
      notes      <- noteRepo.listerToutes()
      paiements  <- paiementRepo.listerTous()
    } yield {
      val actifs      = etudiants.filter(_.statut == "actif").size
      val moyennes    = notes.map(_.moyenne)
      val moyGlobale  = if (moyennes.isEmpty) 0.0 else moyennes.sum / moyennes.size
      val tauxReuss   = if (moyennes.isEmpty) 0.0
                        else moyennes.count(_ >= 10).toDouble / moyennes.size * 100
      val totalPercu  = paiements.filter(_.statut == "paye").map(_.montant).sum

      Json.obj(
        "totalEtudiants"    -> etudiants.size,
        "etudiantsActifs"   -> actifs,
        "etudiantsEnAttente" -> etudiants.count(_.statut == "en_attente"),
        "diplomes"          -> etudiants.count(_.statut == "diplome"),
        "moyenneGlobale"    -> BigDecimal(moyGlobale).setScale(2, BigDecimal.RoundingMode.HALF_UP),
        "tauxReussite"      -> BigDecimal(tauxReuss).setScale(1, BigDecimal.RoundingMode.HALF_UP),
        "totalPercu"        -> totalPercu,
        "totalNotes"        -> notes.size
      )
    }

  def statsPromotion(filiereId: String, niveauId: String, semestreId: String): Future[JsObject] =
    for {
      etudiants <- etudiantRepo.parFiliereEtNiveau(filiereId, niveauId)
      notes     <- noteRepo.parSemestre(semestreId)
    } yield {
      val idsPromo  = etudiants.map(_.id).toSet
      val notesPromo = notes.filter(n => idsPromo.contains(n.etudiantId))
      val moyennes  = notesPromo.map(_.moyenne)
      val admis     = moyennes.count(_ >= 10)
      Json.obj(
        "filiereId"      -> filiereId,
        "niveauId"       -> niveauId,
        "semestreId"     -> semestreId,
        "totalEtudiants" -> etudiants.size,
        "nbAdmis"        -> admis,
        "nbAjournes"     -> moyennes.count(m => m >= 7 && m < 10),
        "nbRedoublants"  -> moyennes.count(_ < 7),
        "tauxReussite"   -> (if (moyennes.isEmpty) 0.0 else admis.toDouble / moyennes.size * 100),
        "moyennePromo"   -> (if (moyennes.isEmpty) 0.0 else moyennes.sum / moyennes.size)
      )
    }

  def alertes(): Future[JsObject] =
    absenceRepo.etudiantsEnAlerte(3).map { ids =>
      Json.obj("etudiantsEnAlerte" -> ids, "total" -> ids.size)
    }
}