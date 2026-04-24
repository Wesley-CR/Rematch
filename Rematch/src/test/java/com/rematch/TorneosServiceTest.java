package com.rematch;

import com.rematch.dto.torneo.TorneoCreateDTO;
import com.rematch.dto.torneo.TorneoDTO;
import com.rematch.model.Videojuego;
import com.rematch.repository.VideojuegoRepository;
import com.rematch.repository.TorneoRepository;
import com.rematch.service.TorneoService;
import com.rematch.exception.BusinessRuleException;
import com.rematch.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, classes = com.rematch.RematchApplication.class)
@ActiveProfiles("test")
@ContextConfiguration(initializers = OracleContainerInitializer.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Transactional
class TorneosServiceTest {

    @Autowired
    private com.rematch.service.TorneoService service;

    @Autowired
    private com.rematch.repository.VideojuegoRepository jokeRepository;

    @Autowired
    private com.rematch.repository.TorneoRepository repo;

    @Test
    void crearTorneo_datosValidos_guardaEnBD() {
        Videojuego juego = new Videojuego();
        juego.setNombre("Test Game");
        juego.setGenero("FPS");
        juego.setMaxJugadoresEq(5);
        juego.setMinJugadoresEq(5);
        juego = jokeRepository.save(juego);

        com.rematch.dto.torneo.TorneoCreateDTO dto = new com.rematch.dto.torneo.TorneoCreateDTO();
        dto.setNombre("Torneo Test");
        dto.setIdJuego(juego.getIdJuego());
        dto.setFechaInicio(LocalDate.now().plusDays(1));
        dto.setFechaFin(LocalDate.now().plusDays(10));
        dto.setFormato("SOLO_ELIM");
        dto.setMaxEquipos(8);
        dto.setPrizePoolTotal(BigDecimal.valueOf(1000));

        com.rematch.dto.torneo.TorneoDTO resultado = service.crear(dto);

        assertNotNull(resultado.getIdTorneo());
        assertEquals("Torneo Test", resultado.getNombre());
    }

    @Test
    void crearTorneo_fechasInvalidas_lanzaExcepcion() {
        Videojuego juego = new Videojuego();
        juego.setNombre("Test Game 2");
        juego.setGenero("FPS");
        juego.setMaxJugadoresEq(5);
        juego.setMinJugadoresEq(5);
        juego = jokeRepository.save(juego);

        com.rematch.dto.torneo.TorneoCreateDTO dto = new com.rematch.dto.torneo.TorneoCreateDTO();
        dto.setNombre("Torneo Fechas Invalidas");
        dto.setIdJuego(juego.getIdJuego());
        dto.setFechaInicio(LocalDate.now().plusDays(10));
        dto.setFechaFin(LocalDate.now().plusDays(1));
        dto.setFormato("SOLO_ELIM");
        dto.setMaxEquipos(8);

        assertThrows(BusinessRuleException.class, () -> service.crear(dto));
    }

    @Test
    void obtenerTorneo_idInexistente_lanzaExcepcion() {
        assertThrows(ResourceNotFoundException.class, () -> service.obtenerPorId(99999L));
    }

    @Test
    void listarTodos_retornaLista() {
        var page = service.listarTodos(org.springframework.data.domain.PageRequest.of(0, 20));
        assertNotNull(page);
    }
}