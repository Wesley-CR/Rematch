-- ─── Seed masivo de estadisticas históricas ──────────────────────────────────
-- Objetivo: >500,000 filas en rematch.estadistica_partida
-- Estrategia: 7500 torneos x 7 partidas (SOLO_ELIM 8 equipos) x 10 stats
--             = 525,000 estadisticas
-- Ejecutar como usuario: rematch / Rematch2026!
-- ─────────────────────────────────────────────────────────────────────────────

ALTER SEQUENCE rematch.seq_torneo       CACHE 500;
ALTER SEQUENCE rematch.seq_fase         CACHE 500;
ALTER SEQUENCE rematch.seq_inscripcion  CACHE 2000;
ALTER SEQUENCE rematch.seq_partida      CACHE 5000;
ALTER SEQUENCE rematch.seq_estadistica  CACHE 10000;
ALTER SEQUENCE rematch.seq_jugador      CACHE 100;

DECLARE
  TYPE t_nums     IS TABLE OF NUMBER INDEX BY PLS_INTEGER;
  TYPE t_num_list IS TABLE OF NUMBER;
  TYPE t_eq_jugs  IS TABLE OF t_num_list INDEX BY VARCHAR2(20);

  v_equipos       t_nums;
  v_juegos        t_nums;
  v_jugadores     t_nums;
  v_jug_equipo    t_nums;
  v_eq_to_jugs    t_eq_jugs;

  v_num_equipos   PLS_INTEGER;
  v_num_juegos    PLS_INTEGER;
  v_num_jugadores PLS_INTEGER;

  v_id_torneo     NUMBER;
  v_id_fase       NUMBER;
  v_id_partida    NUMBER;
  v_t_equipos     t_nums;

  v_total_stats    NUMBER := 0;
  v_total_partidas NUMBER := 0;
  v_already_seeded NUMBER;

  -- Returns a random jugador from the given equipo; falls back to any jugador.
  FUNCTION get_jugador(p_equipo NUMBER) RETURN NUMBER IS
    v_key  VARCHAR2(20) := TO_CHAR(p_equipo);
    v_list t_num_list;
  BEGIN
    IF v_eq_to_jugs.EXISTS(v_key) AND v_eq_to_jugs(v_key).COUNT > 0 THEN
      v_list := v_eq_to_jugs(v_key);
      RETURN v_list(TRUNC(DBMS_RANDOM.VALUE(1, v_list.COUNT + 1)));
    END IF;
    RETURN v_jugadores(TRUNC(DBMS_RANDOM.VALUE(1, v_num_jugadores + 1)));
  END;

  -- Inserts one partida with 10 stats (5 per team) and returns the winner.
  PROCEDURE insert_game(
    p_fase    NUMBER,
    p_local   NUMBER,
    p_visit   NUMBER,
    p_ronda   NUMBER,
    p_offset  NUMBER,
    p_ganador OUT NUMBER)
  IS
    v_k NUMBER; v_d NUMBER; v_a NUMBER; v_r NUMBER; v_jug NUMBER;
    v_marc_l NUMBER; v_marc_v NUMBER;
  BEGIN
    IF DBMS_RANDOM.VALUE > 0.5 THEN p_ganador := p_local; ELSE p_ganador := p_visit; END IF;
    v_marc_l := TRUNC(DBMS_RANDOM.VALUE(0, 3));
    v_marc_v := TRUNC(DBMS_RANDOM.VALUE(0, 3));

    INSERT INTO rematch.partida (
      id_partida, id_fase,
      id_equipo_local, id_equipo_visitante, id_equipo_ganador,
      fecha_programada, fecha_realizada,
      estado, ronda, marcador_local, marcador_visitante)
    VALUES (
      rematch.seq_partida.NEXTVAL, p_fase,
      p_local, p_visit, p_ganador,
      DATE '2022-01-01' + MOD(p_offset, 700) + (p_ronda - 1) * 3,
      DATE '2022-01-01' + MOD(p_offset, 700) + (p_ronda - 1) * 3,
      'FINALIZADA', p_ronda, v_marc_l, v_marc_v)
    RETURNING id_partida INTO v_id_partida;

    -- 5 stats from local team, 5 from visitante
    FOR j IN 1..10 LOOP
      v_k := TRUNC(DBMS_RANDOM.VALUE(0, 25));
      v_d := TRUNC(DBMS_RANDOM.VALUE(0, 15));
      v_a := TRUNC(DBMS_RANDOM.VALUE(0, 20));
      v_r := LEAST(ROUND((v_k + v_a * 0.5) / GREATEST(v_d, 1) * 2, 3), 10);
      IF j <= 5 THEN v_jug := get_jugador(p_local); ELSE v_jug := get_jugador(p_visit); END IF;

      INSERT INTO rematch.estadistica_partida (
        id_estadistica, id_partida, id_jugador,
        kills, deaths, assists,
        dano_infligido, dano_recibido,
        tiempo_jugado_seg, rating_calculado)
      VALUES (
        rematch.seq_estadistica.NEXTVAL, v_id_partida, v_jug,
        v_k, v_d, v_a,
        TRUNC(DBMS_RANDOM.VALUE(5000, 40000)),
        TRUNC(DBMS_RANDOM.VALUE(3000, 25000)),
        TRUNC(DBMS_RANDOM.VALUE(1200, 2400)),
        v_r);

      v_total_stats := v_total_stats + 1;
    END LOOP;

    v_total_partidas := v_total_partidas + 1;
  END;

BEGIN
  SELECT COUNT(*) INTO v_already_seeded FROM rematch.estadistica_partida;
  IF v_already_seeded >= 500000 THEN
    DBMS_OUTPUT.PUT_LINE('Ya tiene ' || v_already_seeded || ' estadisticas. Seed omitido.');
    RETURN;
  END IF;

  -- Load juegos
  SELECT id_juego BULK COLLECT INTO v_juegos FROM rematch.videojuego;
  v_num_juegos := v_juegos.COUNT;

  -- Load equipos
  SELECT id_equipo BULK COLLECT INTO v_equipos FROM rematch.equipo WHERE estado = 'ACTIVO';
  v_num_equipos := v_equipos.COUNT;

  -- Ensure at least 8 equipos
  IF v_num_equipos < 8 THEN
    FOR i IN (v_num_equipos + 1)..8 LOOP
      INSERT INTO rematch.equipo (id_equipo, nombre, id_juego, fecha_creacion, estado)
      VALUES (rematch.seq_equipo.NEXTVAL, 'Seed Equipo ' || i,
              v_juegos(MOD(i - 1, v_num_juegos) + 1), DATE '2024-01-01', 'ACTIVO');
    END LOOP;
    COMMIT;
    SELECT id_equipo BULK COLLECT INTO v_equipos FROM rematch.equipo WHERE estado = 'ACTIVO';
    v_num_equipos := v_equipos.COUNT;
  END IF;

  -- Ensure each equipo has at least 5 active jugadores
  FOR eq_i IN 1..v_num_equipos LOOP
    DECLARE v_cnt NUMBER; BEGIN
      SELECT COUNT(*) INTO v_cnt FROM rematch.jugador
      WHERE id_equipo = v_equipos(eq_i) AND estado = 'ACTIVO';
      FOR j IN (v_cnt + 1)..5 LOOP
        INSERT INTO rematch.jugador (id_jugador, nickname, nombre_real, pais, id_equipo, rol, estado)
        VALUES (rematch.seq_jugador.NEXTVAL,
                'seed_e' || v_equipos(eq_i) || 'j' || j,
                'Seed E' || v_equipos(eq_i) || ' J' || j,
                'AR', v_equipos(eq_i),
                CASE MOD(j, 5) WHEN 1 THEN 'CAPITAN' WHEN 0 THEN 'SUPLENTE' ELSE 'JUGADOR' END,
                'ACTIVO');
      END LOOP;
    END;
  END LOOP;
  COMMIT;

  -- Load jugadores with parallel equipo array, then build equipo→jugadores map
  SELECT id_jugador BULK COLLECT INTO v_jugadores
  FROM rematch.jugador WHERE estado = 'ACTIVO' ORDER BY id_jugador;
  SELECT id_equipo BULK COLLECT INTO v_jug_equipo
  FROM rematch.jugador WHERE estado = 'ACTIVO' ORDER BY id_jugador;
  v_num_jugadores := v_jugadores.COUNT;

  FOR i IN 1..v_num_jugadores LOOP
    DECLARE v_key VARCHAR2(20) := TO_CHAR(v_jug_equipo(i)); BEGIN
      IF NOT v_eq_to_jugs.EXISTS(v_key) THEN
        v_eq_to_jugs(v_key) := t_num_list();
      END IF;
      v_eq_to_jugs(v_key).EXTEND;
      v_eq_to_jugs(v_key)(v_eq_to_jugs(v_key).LAST) := v_jugadores(i);
    END;
  END LOOP;

  DBMS_OUTPUT.PUT_LINE('Iniciando seed: ' || v_num_equipos || ' equipos, '
                       || v_num_jugadores || ' jugadores');

  -- ─── Loop principal: 7500 torneos x 7 partidas (SOLO_ELIM 8 equipos) x 10 stats
  FOR t IN 1..7500 LOOP

    INSERT INTO rematch.torneo (id_torneo, nombre, id_juego, fecha_inicio, fecha_fin,
                                formato, max_equipos, estado, prize_pool_total)
    VALUES (rematch.seq_torneo.NEXTVAL,
            'Torneo Hist ' || t,
            v_juegos(MOD(t - 1, v_num_juegos) + 1),
            DATE '2022-01-01' + MOD(t, 700),
            DATE '2022-01-10' + MOD(t, 700),
            'SOLO_ELIM', 8, 'FINALIZADO',
            ROUND(DBMS_RANDOM.VALUE(1000, 50000), 2))
    RETURNING id_torneo INTO v_id_torneo;

    INSERT INTO rematch.fase (id_fase, id_torneo, nombre, tipo, orden)
    VALUES (rematch.seq_fase.NEXTVAL, v_id_torneo, 'Eliminacion', 'ELIMINACION', 1)
    RETURNING id_fase INTO v_id_fase;

    -- Pick 8 consecutive unique equipos (offset by prime step to vary per torneo)
    DECLARE v_base PLS_INTEGER := MOD((t - 1) * 7, v_num_equipos); BEGIN
      FOR i IN 1..8 LOOP
        v_t_equipos(i) := v_equipos(MOD(v_base + i - 1, v_num_equipos) + 1);
      END LOOP;
    END;

    -- Register all 8 teams
    FOR i IN 1..8 LOOP
      INSERT INTO rematch.inscripcion_torneo (id_inscripcion, id_torneo, id_equipo,
                                              fecha_inscripcion, estado)
      VALUES (rematch.seq_inscripcion.NEXTVAL, v_id_torneo, v_t_equipos(i),
              CAST(DATE '2022-01-01' + MOD(t, 700) - 7 AS TIMESTAMP), 'CONFIRMADO');
    END LOOP;

    -- SOLO_ELIM bracket: 4 QF → 2 SF → 1 Final = 7 partidas
    DECLARE
      v_w1 NUMBER; v_w2 NUMBER; v_w3 NUMBER; v_w4 NUMBER;
      v_w5 NUMBER; v_w6 NUMBER; v_w7 NUMBER;
    BEGIN
      -- Round 1 (QF): pairs (1,2) (3,4) (5,6) (7,8)
      insert_game(v_id_fase, v_t_equipos(1), v_t_equipos(2), 1, t, v_w1);
      insert_game(v_id_fase, v_t_equipos(3), v_t_equipos(4), 1, t, v_w2);
      insert_game(v_id_fase, v_t_equipos(5), v_t_equipos(6), 1, t, v_w3);
      insert_game(v_id_fase, v_t_equipos(7), v_t_equipos(8), 1, t, v_w4);
      -- Round 2 (SF): winners of QF pairs
      insert_game(v_id_fase, v_w1, v_w2, 2, t, v_w5);
      insert_game(v_id_fase, v_w3, v_w4, 2, t, v_w6);
      -- Round 3 (Final)
      insert_game(v_id_fase, v_w5, v_w6, 3, t, v_w7);
    END;

    IF MOD(t, 500) = 0 THEN
      COMMIT;
      DBMS_OUTPUT.PUT_LINE('Torneos: ' || t || ' | Partidas: ' || v_total_partidas
                           || ' | Stats: ' || v_total_stats);
    END IF;
  END LOOP;

  COMMIT;
  DBMS_OUTPUT.PUT_LINE('COMPLETADO: ' || v_total_partidas
                       || ' partidas, ' || v_total_stats || ' estadisticas.');

EXCEPTION
  WHEN OTHERS THEN
    ROLLBACK;
    DBMS_OUTPUT.PUT_LINE('ERROR en torneo ~' || (v_total_partidas / 7) || ': ' || SQLERRM);
    RAISE;
END;
/

-- Restaurar NOCACHE
ALTER SEQUENCE rematch.seq_torneo       NOCACHE;
ALTER SEQUENCE rematch.seq_fase         NOCACHE;
ALTER SEQUENCE rematch.seq_inscripcion  NOCACHE;
ALTER SEQUENCE rematch.seq_partida      NOCACHE;
ALTER SEQUENCE rematch.seq_estadistica  NOCACHE;
ALTER SEQUENCE rematch.seq_jugador      NOCACHE;

-- Verificacion
SELECT COUNT(*) AS total_estadisticas  FROM rematch.estadistica_partida;
SELECT COUNT(*) AS partidas_finalizadas FROM rematch.partida WHERE estado = 'FINALIZADA';
SELECT COUNT(*) AS inscripciones        FROM rematch.inscripcion_torneo;
