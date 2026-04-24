package com.rematch.repository;

import com.rematch.model.Jugador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JugadorRepository extends JpaRepository<Jugador, Long> {
    Optional<Jugador> findByNickname(String nickname);
    
    @Query("SELECT j FROM Jugador j WHERE j.equipo.idEquipo = :idEquipo")
    List<Jugador> findByEquipoId(@Param("idEquipo") Long idEquipo);
}