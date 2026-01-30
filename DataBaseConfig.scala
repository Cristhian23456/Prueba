

import pureconfig._
import pureconfig.generic.auto._
import cats.effect.IO

final case class DatabaseConfig(
                                 url: String,
                                 user: String,
                                 password: String,
                                 driver: String,
                                 poolSize: Int,
                                 connectionTimeout: Long
                               )

final case class AppConfig(
                            csvPath: String,
                            logLevel: String
                          )

final case class Config(
                         database: DatabaseConfig,
                         app: AppConfig
                       )

object Config {
  def load(): IO[Config] = IO {
    ConfigSource.default.load[Config] match {
      case Right(config) => config
      case Left(error) =>
        throw new RuntimeException(s"Error cargando configuración: $error")
    }
  }
}