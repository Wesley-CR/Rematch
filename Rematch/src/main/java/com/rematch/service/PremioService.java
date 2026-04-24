package com.rematch.service;

import com.rematch.exception.BusinessRuleException;
import com.rematch.exception.ResourceNotFoundException;
import com.rematch.model.Equipo;
import com.rematch.model.Partida;
import com.rematch.model.PremioEquipo;
import com.rematch.model.Torneo;
import com.rematch.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class PremioService {

    private final PremioEquipoRepository premioRepository;
    private final TorneoRepository torneoRepository;
    private final PartidaRepository partidaRepository;
    private final EquipoRepository equipoRepository;

    private static final BigDecimal[] PORCENTAJES_PREMIO = {
            new BigDecimal("0.50"),
            new BigDecimal("0.25"),
            new BigDecimal("0.15"),
            new BigDecimal("0.10")
    };

    public PremioService(PremioEquipoRepository premioRepository, TorneoRepository torneoRepository,
                         PartidaRepository partidaRepository, EquipoRepository equipoRepository) {
        this.premioRepository = premioRepository;
        this.torneoRepository = torneoRepository;
        this.partidaRepository = partidaRepository;
        this.equipoRepository = equipoRepository;
    }

    @Transactional
    public List<PremioEquipo> distribuirPremios(Long idTorneo, Long idUsuario) {
        Optional<Torneo> optTorneo = torneoRepository.findById(idTorneo);
        if (optTorneo.isEmpty()) {
            throw new ResourceNotFoundException("Torneo no encontrado");
        }
        Torneo tournament = optTorneo.get();

        if (!"FINALIZADO".equals(tournament.getEstado())) {
            throw new BusinessRuleException("El torneo debe estar finalizado para distribuir premios");
        }

        if (tournament.getPrizePoolTotal() == null || tournament.getPrizePoolTotal().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("El torneo no tiene prize pool configurado");
        }

        List<Partida> partidasFinales = partidaRepository.findFinalizadasByTorneoId(idTorneo);
        if (partidasFinales.isEmpty()) {
            throw new BusinessRuleException("No hay partidas finalizadas en este torneo");
        }

        Integer maximaRonda = Integer.MIN_VALUE;
        for (Partida p : partidasFinales) {
            if (p.getRonda() != null && p.getRonda() > maximaRonda) {
                maximaRonda = p.getRonda();
            }
        }

        final int rondaFinal = maximaRonda;

        List<Partida> todasLasPartidas = partidaRepository.findByFaseIdTorneoIdTorneo(idTorneo);
        Partida finalPartida = null;
        for (Partida p : todasLasPartidas) {
            if (p.getRonda() != null && p.getRonda() == rondaFinal && "FINALIZADA".equals(p.getEstado())) {
                finalPartida = p;
                break;
            }
        }

        if (finalPartida == null) {
            throw new BusinessRuleException("No se encontró la partida final");
        }

        Equipo equipoGanador = finalPartida.getEquipoGanador();
        if (equipoGanador == null) {
            throw new BusinessRuleException("La final no tiene equipo ganador registrado");
        }

        Equipo subcampeon = null;
        if (finalPartida.getEquipoLocal() != null && 
                finalPartida.getEquipoLocal().getIdEquipo() != null &&
                !finalPartida.getEquipoLocal().getIdEquipo().equals(equipoGanador.getIdEquipo())) {
            subcampeon = finalPartida.getEquipoLocal();
        } else if (finalPartida.getEquipoVisitante() != null && 
                finalPartida.getEquipoVisitante().getIdEquipo() != null) {
            subcampeon = finalPartida.getEquipoVisitante();
        }

        List<PremioEquipo> premios = new ArrayList<>();

        PremioEquipo premio1 = new PremioEquipo();
        premio1.setTorneo(tournament);
        premio1.setEquipo(equipoGanador);
        premio1.setPosicionFinal(1);
        premio1.setMontoPremio(tournament.getPrizePoolTotal().multiply(PORCENTAJES_PREMIO[0]));
        premioRepository.save(premio1);
        premios.add(premio1);

        int posiciones = 4;
        for (int i = 1; i < posiciones && i < PORCENTAJES_PREMIO.length; i++) {
            PremioEquipo premio = new PremioEquipo();
            premio.setTorneo(tournament);
            premio.setPosicionFinal(i + 1);
            premio.setMontoPremio(tournament.getPrizePoolTotal().multiply(PORCENTAJES_PREMIO[i]));

            if (i == 1 && subcampeon != null) {
                premio.setEquipo(subcampeon);
            }

            if (premio.getEquipo() != null) {
                premioRepository.save(premio);
                premios.add(premio);
            }
        }

        tournament.setEstado("PREMIOS_DISTRIBUIDOS");
        torneoRepository.save(tournament);

        return premios;
    }

    public List<PremioEquipo> listarPremiosPorTorneo(Long idTorneo) {
        return premioRepository.findByTorneoIdTorneo(idTorneo);
    }
}