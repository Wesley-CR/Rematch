package com.rematch.repository;

import com.rematch.model.Partida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

@Repository
public interface PartidaRepository extends JpaRepository<Partida, Long> {
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Partida p WHERE p.idPartida = :id")
    Optional<Partida> findByIdWithLock(@Param("id") Long id);
    
    List<Partida> findByFaseIdFase(Long idFase);
    List<Partida> findByFaseIdFaseAndEstado(Long idFase, String estado);
    List<Partida> findByGrupoIdGrupo(Long idGrupo);
    List<Partida> findByFaseTorneoIdTorneo(Long idTorneo);
    default List<Partida> findByFaseIdTorneoIdTorneo(Long idTorneo) {
        return findByFaseTorneoIdTorneo(idTorneo);
    }
    
    @Query("SELECT p FROM Partida p WHERE p.fase.torneo.idTorneo = :idTorneo AND p.estado = 'FINALIZADA' ORDER BY p.ronda DESC")
    List<Partida> findFinalizadasByTorneoId(@Param("idTorneo") Long idTorneo);
    
    @Query("SELECT p FROM Partida p WHERE p.fase.torneo.idTorneo = :idTorneo AND p.fase.tipo = 'ELIMINACION' AND p.ronda = :ronda AND p.equipoLocal IS NOT NULL AND p.equipoVisitante IS NOT NULL")
    Optional<Partida> findBracketByTorneoIdAndRonda(@Param("idTorneo") Long idTorneo, @Param("ronda") Integer ronda);
    
    @Query("SELECT p FROM Partida p WHERE p.fase.torneo.idTorneo = :idTorneo AND p.fase.idFase = :idFase AND p.ronda = :siguienteRonda ORDER BY p.idPartida ASC")
    List<Partida> findByTorneoAndFaseAndSiguienteRonda(@Param("idTorneo") Long idTorneo, @Param("idFase") Long idFase, @Param("siguienteRonda") Integer siguienteRonda);
    
    @Query("SELECT p.equipoLocal, p.equipoVisitante FROM Partida p WHERE p.idPartida = :idPartida")
    List<Object[]> findEquiposByPartidaId(@Param("idPartida") Long idPartida);

    @Modifying
    @Query(value = "DELETE FROM rematch.partida WHERE id_fase = :idFase", nativeQuery = true)
    void deleteByFaseIdFase(@Param("idFase") Long idFase);
}