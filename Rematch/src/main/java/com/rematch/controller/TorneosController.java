package com.rematch.controller;

import com.rematch.dto.torneo.InscripcionDTO;
import com.rematch.dto.torneo.TorneoCreateDTO;
import com.rematch.dto.torneo.TorneoDTO;
import com.rematch.dto.torneo.TorneoUpdateDTO;
import com.rematch.service.PremioService;
import com.rematch.service.TorneoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/torneos")
public class TorneosController {

    private final TorneoService servicio;
    private final PremioService premioService;

    public TorneosController(TorneoService servicio, PremioService premioService) {
        this.servicio = servicio;
        this.premioService = premioService;
    }

    @GetMapping
    public ResponseEntity<Page<TorneoDTO>> listarTodos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("fechaInicio"), Sort.Order.desc("id")));
        return ResponseEntity.ok(servicio.listarTodos(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TorneoDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(servicio.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ORGANIZADOR')")
    public ResponseEntity<TorneoDTO> crear(@RequestBody TorneoCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(dto));
    }

    @GetMapping("/{id}/inscripciones")
    public ResponseEntity<List<InscripcionDTO>> listarInscripciones(@PathVariable Long id) {
        return ResponseEntity.ok(servicio.listarInscripciones(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TorneoDTO> actualizar(@PathVariable Long id, @RequestBody TorneoUpdateDTO dto) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String rol = auth.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse("USER");
        return ResponseEntity.ok(servicio.actualizar(id, dto, rol));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ORGANIZADOR')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/inscripciones")
    public ResponseEntity<Void> inscribirEquipo(@PathVariable Long id, @RequestBody Map<String, Long> body) {
        Long idEquipo = body.get("idEquipo");
        servicio.inscribirEquipo(id, idEquipo);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PatchMapping("/{idTorneo}/inscripciones/{idInscripcion}/descalificar")
    @PreAuthorize("hasRole('ORGANIZADOR') or hasRole('ARBITRO')")
    public ResponseEntity<Void> descalificar(@PathVariable Long idTorneo, @PathVariable Long idInscripcion) {
        servicio.descalificarInscripcion(idTorneo, idInscripcion);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{idTorneo}/inscripciones/{idInscripcion}/reconfirmar")
    @PreAuthorize("hasRole('ORGANIZADOR') or hasRole('ARBITRO')")
    public ResponseEntity<Void> reconfirmar(@PathVariable Long idTorneo, @PathVariable Long idInscripcion) {
        servicio.reconfirmarInscripcion(idTorneo, idInscripcion);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/bracket")
    @PreAuthorize("hasRole('ORGANIZADOR')")
    public ResponseEntity<Void> generarBracket(@PathVariable Long id) {
        servicio.generarBracket(id);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/{id}/distribuir-premios")
    @PreAuthorize("hasRole('ORGANIZADOR')")
    public ResponseEntity<Void> distribuirPremios(@PathVariable Long id) {
        premioService.distribuirPremios(id, null);
        return ResponseEntity.ok().build();
    }
}