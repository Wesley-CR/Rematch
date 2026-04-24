package com.rematch.repository;

import com.rematch.model.GrupoEquipo;
import com.rematch.model.GrupoEquipoPK;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GrupoEquipoRepository extends JpaRepository<GrupoEquipo, GrupoEquipoPK> {
    List<GrupoEquipo> findByGrupoIdGrupo(Long idGrupo);
    List<GrupoEquipo> findByEquipoIdEquipo(Long idEquipo);
}