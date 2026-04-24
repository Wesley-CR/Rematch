package com.rematch.service;

import com.rematch.model.Equipo;
import com.rematch.model.Fase;
import com.rematch.model.Partida;
import com.rematch.model.Torneo;
import com.rematch.repository.FaseRepository;
import com.rematch.repository.PartidaRepository;
import com.rematch.repository.TorneoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class BracketService {

    private final TorneoRepository tournamentRepository;
    private final FaseRepository faseRepository;
    private final PartidaRepository partidaRepository;

    public BracketService(TorneoRepository tournamentRepository, FaseRepository faseRepository,
                         PartidaRepository partidaRepository) {
        this.tournamentRepository = tournamentRepository;
        this.faseRepository = faseRepository;
        this.partidaRepository = partidaRepository;
    }

    public List<Equipo> sortearEquipos(List<Equipo> equipos) {
        List<Equipo> copia = new ArrayList<>(equipos);
        Collections.shuffle(copia);
        return copia;
    }

    public int calcularByes(int numEquipos) {
        int potencia = 1;
        while (potencia < numEquipos) {
            potencia *= 2;
        }
        return potencia - numEquipos;
    }

    @Transactional
    public void generarBracket(Torneo tournament, List<Equipo> equipos) {
        if (equipos.size() < 2) {
            throw new IllegalArgumentException("Se necesitan al menos 2 equipos para generar un bracket");
        }

        Fase fase = new Fase();
        fase.setTorneo(tournament);
        fase.setNombre("BRACKET_ELIMINACION");
        fase.setTipo("ELIMINACION");
        fase.setOrden(1);
        fase = faseRepository.save(fase);

        equipos = sortearEquipos(equipos);

        int byes = calcularByes(equipos.size());
        int numByesRonda1 = byes / 2;

        List<Partida> partidasRonda1 = new ArrayList<>();

        if (byes > 0) {
            int equiposConBye = equipos.size() - numByesRonda1;
            for (int i = 0; i < equiposConBye - 1; i += 2) {
                Partida partida = new Partida();
                partida.setFase(fase);
                partida.setEquipoLocal(equipos.get(i));
                partida.setEquipoVisitante(equipos.get(i + 1));
                partida.setRonda(1);
                partida.setEstado("PROGRAMADA");
                partida.setFechaProgramada(tournament.getFechaInicio().atStartOfDay());
                partida = partidaRepository.save(partida);
                partidasRonda1.add(partida);
            }

            for (int i = 0; i < numByesRonda1; i++) {
                Partida partida = new Partida();
                partida.setFase(fase);
                Equipo byeEquipo = equipos.get(equiposConBye - 1 - i);
                partida.setEquipoLocal(byeEquipo);
                partida.setEquipoGanador(byeEquipo);
                partida.setRonda(1);
                partida.setEstado("FINALIZADA");
                partida.setFechaProgramada(tournament.getFechaInicio().atStartOfDay());
                partida = partidaRepository.save(partida);
                partidasRonda1.add(partida);
            }
        } else {
            for (int i = 0; i < equipos.size() - 1; i += 2) {
                Partida partida = new Partida();
                partida.setFase(fase);
                partida.setEquipoLocal(equipos.get(i));
                partida.setEquipoVisitante(equipos.get(i + 1));
                partida.setRonda(1);
                partida.setEstado("PROGRAMADA");
                partida.setFechaProgramada(tournament.getFechaInicio().atStartOfDay());
                partida = partidaRepository.save(partida);
                partidasRonda1.add(partida);
            }
        }

        int rondaActual = 1;
        int numPartidas = partidasRonda1.size();
        while (numPartidas > 1) {
            numPartidas = numPartidas / 2;
            rondaActual++;
            for (int i = 0; i < numPartidas; i++) {
                Partida partida = new Partida();
                partida.setFase(fase);
                partida.setRonda(rondaActual);
                partida.setEstado("PROGRAMADA");
                partida.setFechaProgramada(tournament.getFechaInicio().plusDays(rondaActual).atStartOfDay());
                partidaRepository.save(partida);
            }
        }

        tournament.setEstado("EN_CURSO");
        tournamentRepository.save(tournament);
    }
}