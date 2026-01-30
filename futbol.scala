
import java.time.LocalDate

case class futbol(
                   id: Int,
                   equipoLocal: String,
                   equipoVisitante: String,
                   fechaPartido: LocalDate,
                   estadio: String,
                   golesLocal: Int,
                   golesVisitante: Int,
                   partidoJugado: Boolean
                 )

object futbol {
  def isValid(partido: futbol): Boolean = {
    partido.id > 0 &&
      partido.equipoLocal.nonEmpty &&
      partido.equipoVisitante.nonEmpty &&
      partido.estadio.nonEmpty &&
      partido.golesLocal >= 0 &&
      partido.golesVisitante >= 0
  }
}