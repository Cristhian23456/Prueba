

import cats.effect._
import cats.implicits._
import doobie.implicits._

object main extends IOApp {
  private def initializeDatabase(xa: doobie.Transactor[IO]): IO[Unit] = {
    for {
      _ <- IO.println("Creando tabla de partidos...")
      _ <- PartidoRepositorio.createTable().transact(xa)
      _ <- IO.println("Tabla creada exitosamente")
    } yield ()
  }

  private def importData(
                          csvPath: String,
                          xa: doobie.Transactor[IO]
                        ): IO[Unit] = {
    for {
      _ <- IO.println(s"Leyendo datos del CSV: $csvPath")
      partidos <- CSVService.readCSV(csvPath)
      _ <- CSVService.printStats(partidos)

      _ <- IO.println("Insertando partidos en la base de datos...")
      inserted <- PartidoRepositorio.insertBatch(partidos).transact(xa)
      _ <- IO.println(s"$inserted registros insertados/actualizados")

      count <- PartidoRepositorio.count().transact(xa)
      _ <- IO.println(s"Total en base de datos: $count partidos")

      _ <- IO.println("\nPrimeros 5 partidos:")
      primeros <- PartidoRepositorio.findAll(5).transact(xa)
      _ <- primeros.traverse(p =>
        IO.println(s"  ${p.id}: ${p.equipoLocal} ${p.golesLocal}-${p.golesVisitante} ${p.equipoVisitante}")
      )
    } yield ()
  }

  override def run(args: List[String]): IO[ExitCode] = {
    val program = for {
      config <- Config.load()
      _ <- IO.println("Configuracion cargada exitosamente")

      transactorResource = Transactor.makeTransactorIO(config.database)

      exitCode <- transactorResource.use { xa =>
        for {
          _ <- initializeDatabase(xa)
          _ <- importData(config.app.csvPath, xa)
        } yield ExitCode.Success
      }

    } yield exitCode

    program.handleErrorWith { error =>
      IO.println(s"Error fatal: ${error.getMessage}").as(ExitCode.Error)
    }
  }
}