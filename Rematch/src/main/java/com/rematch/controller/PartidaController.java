package com.rematch.controller;

import com.rematch.dto.partida.PartidaDTO;
import com.rematch.dto.partida.ResultadoDTO;
import com.rematch.service.PartidaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/partidas")
public class PartidaController {

    private final PartidaService partidaService;

    public PartidaController(PartidaService partidaService) {
        this.partidaService = partidaService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<PartidaDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(partidaService.obtenerDTOPorId(id));
    }

    @PostMapping("/{id}/resultado")
    @PreAuthorize("hasRole('ORGANIZADOR') or hasRole('ARBITRO')")
    public ResponseEntity<PartidaDTO> registrarResultado(@PathVariable Long id, @RequestBody ResultadoDTO dto) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String rol = auth.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse("USER");
        
        var partida = partidaService.registrarResultado(id, dto, rol);
        
        PartidaDTO response = new PartidaDTO();
        response.setIdPartida(partida.getIdPartida());
        response.setEstado(partida.getEstado());
        response.setMarcadorLocal(partida.getMarcadorLocal());
        response.setMarcadorVisitante(partida.getMarcadorVisitante());
        
        return ResponseEntity.ok(response);
    }
}