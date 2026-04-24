package com.rematch.repository;

import com.rematch.model.Fase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FaseRepository extends JpaRepository<Fase, Long> {
    List<Fase> findByTorneoIdTorneoOrderByOrden(Long idTorneo);

    @Modifying
    @Query(value = "DELETE FROM rematch.fase WHERE id_torneo = :idTorneo", nativeQuery = true)
    void deleteByTorneoIdTorneo(@Param("idTorneo") Long idTorneo);
}