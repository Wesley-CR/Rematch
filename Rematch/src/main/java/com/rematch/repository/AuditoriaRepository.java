package com.rematch.repository;

import com.rematch.model.Auditoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {
    List<Auditoria> findByUsuarioIdUsuario(Long idUsuario);
    List<Auditoria> findByUsuarioIdUsuarioOrderByFechaHoraDesc(Long idUsuario);
    List<Auditoria> findByTablaAfectada(String tablaAfectada);
    
    @Query("SELECT a FROM Auditoria a WHERE a.usuario.idUsuario = :idUsuario AND a.fechaHora BETWEEN :start AND :end")
    List<Auditoria> findByUsuarioIdAndFechaBetween(@Param("idUsuario") Long idUsuario, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}