

import doobie._
import doobie.implicits._

trait Inyeccion {
  def createTable(): ConnectionIO[Int]
  def insert(partido: futbol): ConnectionIO[Int]
  def insertBatch(partidos: List[futbol]): ConnectionIO[Int]
  def count(): ConnectionIO[Int]
  def findAll(limit: Int): ConnectionIO[List[futbol]]
  def findByEquipo(equipo: String): ConnectionIO[List[futbol]]
  def deleteAll(): ConnectionIO[Int]
}

object PartidoRepositorio extends Inyeccion {
  override def createTable(): ConnectionIO[Int] = {
    sql"""
      CREATE TABLE IF NOT EXISTS partidos (
        id INT PRIMARY KEY,
        equipo_local VARCHAR(100) NOT NULL,
        equipo_visitante VARCHAR(100) NOT NULL,
        fecha_partido DATE NOT NULL,
        estadio VARCHAR(100) NOT NULL,
        goles_local INT NOT NULL,
        goles_visitante INT NOT NULL,
        partido_jugado BOOLEAN NOT NULL
      )
    """.update.run
  }

  override def insert(partido: futbol): ConnectionIO[Int] = {
    sql"""
      INSERT INTO partidos (
        id, equipo_local, equipo_visitante, fecha_partido,
        estadio, goles_local, goles_visitante, partido_jugado
      ) VALUES (
        ${partido.id}, ${partido.equipoLocal}, ${partido.equipoVisitante},
        ${partido.fechaPartido}, ${partido.estadio}, ${partido.golesLocal},
        ${partido.golesVisitante}, ${partido.partidoJugado}
      )
      ON DUPLICATE KEY UPDATE
        equipo_local = VALUES(equipo_local),
        equipo_visitante = VALUES(equipo_visitante),
        fecha_partido = VALUES(fecha_partido),
        estadio = VALUES(estadio),
        goles_local = VALUES(goles_local),
        goles_visitante = VALUES(goles_visitante),
        partido_jugado = VALUES(partido_jugado)
    """.update.run
  }

  override def insertBatch(partidos: List[futbol]): ConnectionIO[Int] = {
    val sql = """
      INSERT INTO partidos (
        id, equipo_local, equipo_visitante, fecha_partido,
        estadio, goles_local, goles_visitante, partido_jugado
      ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
      ON DUPLICATE KEY UPDATE
        equipo_local = VALUES(equipo_local),
        equipo_visitante = VALUES(equipo_visitante),
        fecha_partido = VALUES(fecha_partido),
        estadio = VALUES(estadio),
        goles_local = VALUES(goles_local),
        goles_visitante = VALUES(goles_visitante),
        partido_jugado = VALUES(partido_jugado)
    """

    Update[futbol](sql).updateMany(partidos)
  }

  override def count(): ConnectionIO[Int] = {
    sql"SELECT COUNT(*) FROM partidos".query[Int].unique
  }

  override def findAll(limit: Int = 10): ConnectionIO[List[futbol]] = {
    sql"SELECT * FROM partidos LIMIT $limit".query[futbol].to[List]
  }

  override def findByEquipo(equipo: String): ConnectionIO[List[futbol]] = {
    sql"""
      SELECT * FROM partidos
      WHERE equipo_local = $equipo OR equipo_visitante = $equipo
      ORDER BY fecha_partido DESC
    """.query[futbol].to[List]
  }

  override def deleteAll(): ConnectionIO[Int] = {
    sql"DELETE FROM partidos".update.run
  }
}