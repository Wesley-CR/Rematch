package com.rematch.repository;

import com.rematch.model.PremioEquipo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PremioEquipoRepository extends JpaRepository<PremioEquipo, Long> {
    List<PremioEquipo> findByTorneoIdTorneo(Long idTorneo);
    
    @Query("SELECT COUNT(p) FROM PremioEquipo p WHERE p.torneo.idTorneo = :idTorneo")
    Integer countByTorneoId(@Param("idTorneo") Long idTorneo);
    
    @Query("SELECT p.equipo, p.posicionFinal FROM PremioEquipo p WHERE p.torneo.idTorneo = :idTorneo ORDER BY p.posicionFinal")
    List<Object[]> findPosicionesByTorneoId(@Param("idTorneo") Long idTorneo);
}