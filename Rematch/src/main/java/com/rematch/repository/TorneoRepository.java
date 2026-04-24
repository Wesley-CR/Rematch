package com.rematch.repository;

import com.rematch.model.Torneo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;

@Repository
public interface TorneoRepository extends JpaRepository<Torneo, Long> {
    Optional<Torneo> findByNombre(String nombre);

    @Query(value = "SELECT t FROM Torneo t JOIN FETCH t.videojuego ORDER BY t.fechaInicio DESC",
           countQuery = "SELECT COUNT(t) FROM Torneo t")
    Page<Torneo> findPageWithVideojuego(Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Torneo t WHERE t.idTorneo = :id")
    Optional<Torneo> findByIdWithLock(@Param("id") Long id);
}