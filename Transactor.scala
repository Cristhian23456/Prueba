

import doobie.hikari.HikariTransactor
import doobie.util.ExecutionContexts
import cats.effect.{IO, Resource}
import cats.effect.kernel.Async

object Transactor {
  def makeTransactor[F[_]: Async](config: DatabaseConfig): Resource[F, HikariTransactor[F]] = {
    for {
      ce <- ExecutionContexts.fixedThreadPool[F](config.poolSize)
      xa <- HikariTransactor.newHikariTransactor[F](
        driverClassName = config.driver,
        url = config.url,
        user = config.user,
        pass = config.password,
        connectEC = ce
      )
    } yield xa
  }

  def makeTransactorIO(config: DatabaseConfig): Resource[IO, HikariTransactor[IO]] = {
    makeTransactor[IO](config)
  }
}