
import cats.effect.IO
import java.time.LocalDate
import scala.io.Source
import scala.util.Try
import fs2.io.file.{Files, Path}
import fs2.text
import fs2.Stream

trait Lectura {
  def readCSV(filePath: String): IO[List[futbol]]
  def readCSVStream(filePath: String): Stream[IO, futbol]
  def validatePartido(partido: futbol): Boolean
}

object CSVService extends Lectura {
  override def readCSV(filePath: String): IO[List[futbol]] = IO {
    val source = Source.fromFile(filePath)
    try {
      source
        .getLines()
        .drop(1)
        .flatMap(parseLine)
        .filter(validatePartido)
        .toList
    } finally {
      source.close()
    }
  }

  private def parseLine(line: String): Option[futbol] = {
    val cols = line.split(";").map(_.trim)
    if (cols.length != 8) None
    else Try {
      futbol(
        id = cols(0).toInt,
        equipoLocal = cols(1),
        equipoVisitante = cols(2),
        fechaPartido = LocalDate.parse(cols(3)),
        estadio = cols(4),
        golesLocal = cols(5).toInt,
        golesVisitante = cols(6).toInt,
        partidoJugado = cols(7).toBoolean
      )
    }.toOption
  }

  override def readCSVStream(filePath: String): Stream[IO, futbol] = {
    Files[IO]
      .readAll(Path(filePath))
      .through(text.utf8.decode)
      .through(text.lines)
      .drop(1)
      .map(parseLine)
      .collect { case Some(partido) => partido }
      .filter(validatePartido)
  }

  override def validatePartido(partido: futbol): Boolean = {
    futbol.isValid(partido)
  }

  def printStats(partidos: List[futbol]): IO[Unit] = IO {
    val total = partidos.length
    val jugados = partidos.count(_.partidoJugado)
    val porJugar = total - jugados

    println("=" * 50)
    println(s"Total de partidos: $total")
    println(s"Partidos jugados: $jugados")
    println(s"Partidos por jugar: $porJugar")
    println("=" * 50)
  }
}