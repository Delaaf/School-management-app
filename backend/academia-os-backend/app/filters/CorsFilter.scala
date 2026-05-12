package filters

import javax.inject._
import play.api.mvc._
import play.api.http.DefaultHttpFilters
import scala.concurrent.{ExecutionContext, Future}
import akka.stream.Materializer

// Filtre qui ajoute les headers CORS à TOUTES les réponses
class ManualCorsFilter @Inject()(implicit val mat: Materializer, ec: ExecutionContext)
  extends Filter {

  override def apply(
    nextFilter: RequestHeader => Future[Result]
  )(rh: RequestHeader): Future[Result] = {

    // Pour les requêtes OPTIONS (preflight), on répond directement
    if (rh.method == "OPTIONS") {
      Future.successful(
        Results.Ok("").withHeaders(corsHeaders: _*)
      )
    } else {
      nextFilter(rh).map { result =>
        result.withHeaders(corsHeaders: _*)
      }
    }
  }

  private val corsHeaders = Seq(
    "Access-Control-Allow-Origin"  -> "http://localhost:3000",
    "Access-Control-Allow-Methods" -> "GET, POST, PUT, DELETE, OPTIONS, PATCH",
    "Access-Control-Allow-Headers" -> "Accept, Content-Type, Authorization, X-Requested-With",
    "Access-Control-Max-Age"       -> "3600"
  )
}