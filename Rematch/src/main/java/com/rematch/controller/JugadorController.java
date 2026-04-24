package com.rematch.controller;

import com.rematch.dto.jugador.JugadorCreateDTO;
import com.rematch.dto.jugador.JugadorDTO;
import com.rematch.service.JugadorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jugadores")
public class JugadorController {

    private final JugadorService jugadorService;

    public JugadorController(JugadorService jugadorService) {
        this.jugadorService = jugadorService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<JugadorDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(jugadorService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ORGANIZADOR')")
    public ResponseEntity<JugadorDTO> crear(@RequestBody JugadorCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jugadorService.crear(dto));
    }
}