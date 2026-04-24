package com.rematch.repository;

import com.rematch.model.InscripcionTorneo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InscripcionTorneoRepository extends JpaRepository<InscripcionTorneo, Long> {

    @Query("SELECT i FROM InscripcionTorneo i WHERE i.torneo.idTorneo = :idTorneo AND i.estado = :estado")
    List<InscripcionTorneo> findByTorneoIdAndEstado(@Param("idTorneo") Long idTorneo, @Param("estado") String estado);

    @Query("SELECT i FROM InscripcionTorneo i WHERE i.torneo.idTorneo = :idTorneo AND i.equipo.idEquipo = :idEquipo")
    Optional<InscripcionTorneo> findByTorneoIdAndEquipoId(@Param("idTorneo") Long idTorneo, @Param("idEquipo") Long idEquipo);

    @Query("SELECT COUNT(i) FROM InscripcionTorneo i WHERE i.torneo.idTorneo = :idTorneo AND i.estado = 'CONFIRMADO'")
    Integer countByTorneoIdAndEstadoConfirmado(@Param("idTorneo") Long idTorneo);

    @Query("SELECT i FROM InscripcionTorneo i WHERE i.torneo.idTorneo = :idTorneo")
    List<InscripcionTorneo> findByTorneoId(@Param("idTorneo") Long idTorneo);

    @Query("SELECT i.torneo.idTorneo, COUNT(i) FROM InscripcionTorneo i WHERE i.estado = 'CONFIRMADO' AND i.torneo.idTorneo IN :ids GROUP BY i.torneo.idTorneo")
    List<Object[]> countConfirmadasByTorneoIds(@Param("ids") List<Long> ids);

    @Modifying
    @Query(value = "DELETE FROM rematch.inscripcion_torneo WHERE id_torneo = :idTorneo", nativeQuery = true)
    void deleteByTorneoId(@Param("idTorneo") Long idTorneo);
}