package com.rematch.repository;

import com.rematch.model.EstadisticaPartida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EstadisticaPartidaRepository extends JpaRepository<EstadisticaPartida, Long> {
    List<EstadisticaPartida> findByPartidaIdPartida(Long idPartida);
    List<EstadisticaPartida> findByJugadorIdJugador(Long idJugador);

    @Query("SELECT e FROM EstadisticaPartida e WHERE e.jugador.idJugador = :idJugador AND e.partida.idPartida = :idPartida")
    List<EstadisticaPartida> findByJugadorIdAndPartidaId(@Param("idJugador") Long idJugador, @Param("idPartida") Long idPartida);

    @Query("SELECT AVG(e.ratingCalculado) FROM EstadisticaPartida e WHERE e.jugador.idJugador = :idJugador")
    Double findAverageRatingByJugadorId(@Param("idJugador") Long idJugador);

    @Query("SELECT AVG((e.kills + e.assists) * 1.0 / CASE WHEN e.deaths = 0 THEN 1 ELSE e.deaths END) FROM EstadisticaPartida e WHERE e.jugador.idJugador = :idJugador")
    Double findAverageKdaByJugadorId(@Param("idJugador") Long idJugador);

    @Query("SELECT COUNT(DISTINCT e.partida.idPartida) FROM EstadisticaPartida e WHERE e.jugador.idJugador = :idJugador")
    Long countPartidasByJugadorId(@Param("idJugador") Long idJugador);

    @Query("SELECT COUNT(DISTINCT e.partida.fase.torneo.idTorneo) FROM EstadisticaPartida e WHERE e.jugador.idJugador = :idJugador")
    Long countTorneosByJugadorId(@Param("idJugador") Long idJugador);

    @Modifying
    @Query(value = "DELETE FROM rematch.estadistica_partida WHERE id_partida = :idPartida", nativeQuery = true)
    void deleteByPartidaIdPartida(@Param("idPartida") Long idPartida);
}