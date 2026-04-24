package com.rematch.service;

import com.rematch.model.Auditoria;
import com.rematch.model.UsuarioSistema;
import com.rematch.repository.AuditoriaRepository;
import com.rematch.repository.UsuarioSistemaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;
    private final UsuarioSistemaRepository usuarioRepository;

    public AuditoriaService(AuditoriaRepository auditoriaRepository, UsuarioSistemaRepository usuarioRepository) {
        this.auditoriaRepository = auditoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public void registrar(Long idUsuario, String accion, String tablaAfectada) {
        UsuarioSistema usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        
        Auditoria auditoria = new Auditoria();
        auditoria.setUsuario(usuario);
        auditoria.setAccion(accion);
        auditoria.setTablaAfectada(tablaAfectada);
        auditoria.setFechaHora(LocalDateTime.now());
        
        auditoriaRepository.save(auditoria);
    }

    public List<Auditoria> findByUsuario(Long idUsuario) {
        return auditoriaRepository.findByUsuarioIdUsuarioOrderByFechaHoraDesc(idUsuario);
    }
}