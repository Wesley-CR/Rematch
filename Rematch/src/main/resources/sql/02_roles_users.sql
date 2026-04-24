-- Roles Oracle
CREATE ROLE rol_organizador_rematch;
CREATE ROLE rol_arbitro_rematch;
CREATE ROLE rol_espectador_rematch;

-- ORGANIZADOR: todo + SELECT en auditoria (no INSERT directo)
GRANT SELECT, INSERT, UPDATE, DELETE ON rematch.videojuego TO rol_organizador_rematch;
GRANT SELECT, INSERT, UPDATE, DELETE ON rematch.organizacion TO rol_organizador_rematch;
GRANT SELECT, INSERT, UPDATE, DELETE ON rematch.torneo TO rol_organizador_rematch;
GRANT SELECT, INSERT, UPDATE, DELETE ON rematch.equipo TO rol_organizador_rematch;
GRANT SELECT, INSERT, UPDATE, DELETE ON rematch.jugador TO rol_organizador_rematch;
GRANT SELECT, INSERT, UPDATE, DELETE ON rematch.inscripcion_torneo TO rol_organizador_rematch;
GRANT SELECT, INSERT, UPDATE, DELETE ON rematch.fase TO rol_organizador_rematch;
GRANT SELECT, INSERT, UPDATE, DELETE ON rematch.grupo TO rol_organizador_rematch;
GRANT SELECT, INSERT, UPDATE, DELETE ON rematch.grupo_equipo TO rol_organizador_rematch;
GRANT SELECT, INSERT, UPDATE, DELETE ON rematch.partida TO rol_organizador_rematch;
GRANT SELECT, INSERT, UPDATE, DELETE ON rematch.estadistica_partida TO rol_organizador_rematch;
GRANT SELECT, INSERT, UPDATE, DELETE ON rematch.premio_equipo TO rol_organizador_rematch;
GRANT SELECT, INSERT, UPDATE, DELETE ON rematch.usuario_sistema TO rol_organizador_rematch;
GRANT SELECT, INSERT ON rematch.auditoria TO rol_organizador_rematch;

-- Secuencias para ORGANIZADOR
GRANT SELECT ON rematch.seq_videojuego TO rol_organizador_rematch;
GRANT SELECT ON rematch.seq_organizacion TO rol_organizador_rematch;
GRANT SELECT ON rematch.seq_torneo TO rol_organizador_rematch;
GRANT SELECT ON rematch.seq_equipo TO rol_organizador_rematch;
GRANT SELECT ON rematch.seq_jugador TO rol_organizador_rematch;
GRANT SELECT ON rematch.seq_inscripcion TO rol_organizador_rematch;
GRANT SELECT ON rematch.seq_fase TO rol_organizador_rematch;
GRANT SELECT ON rematch.seq_grupo TO rol_organizador_rematch;
GRANT SELECT ON rematch.seq_partida TO rol_organizador_rematch;
GRANT SELECT ON rematch.seq_estadistica TO rol_organizador_rematch;
GRANT SELECT ON rematch.seq_premio TO rol_organizador_rematch;
GRANT SELECT ON rematch.seq_usuario TO rol_organizador_rematch;
GRANT SELECT ON rematch.seq_auditoria TO rol_organizador_rematch;

-- ARBITRO: sin usuario_sistema ni auditoria
GRANT SELECT, UPDATE ON rematch.torneo TO rol_arbitro_rematch;
GRANT SELECT ON rematch.videojuego TO rol_arbitro_rematch;
GRANT SELECT ON rematch.organizacion TO rol_arbitro_rematch;
GRANT SELECT ON rematch.equipo TO rol_arbitro_rematch;
GRANT SELECT ON rematch.jugador TO rol_arbitro_rematch;
GRANT SELECT, UPDATE ON rematch.inscripcion_torneo TO rol_arbitro_rematch;
GRANT SELECT ON rematch.fase TO rol_arbitro_rematch;
GRANT SELECT ON rematch.grupo TO rol_arbitro_rematch;
GRANT SELECT ON rematch.grupo_equipo TO rol_arbitro_rematch;
GRANT SELECT, UPDATE ON rematch.partida TO rol_arbitro_rematch;
GRANT SELECT, INSERT, UPDATE ON rematch.estadistica_partida TO rol_arbitro_rematch;
GRANT SELECT ON rematch.premio_equipo    TO rol_arbitro_rematch;
GRANT SELECT ON rematch.usuario_sistema TO rol_arbitro_rematch;
GRANT SELECT ON rematch.seq_estadistica TO rol_arbitro_rematch;
GRANT SELECT ON rematch.seq_partida TO rol_arbitro_rematch;

-- ESPECTADOR: solo lectura
GRANT SELECT ON rematch.torneo TO rol_espectador_rematch;
GRANT SELECT ON rematch.videojuego TO rol_espectador_rematch;
GRANT SELECT ON rematch.organizacion TO rol_espectador_rematch;
GRANT SELECT ON rematch.equipo TO rol_espectador_rematch;
GRANT SELECT ON rematch.jugador TO rol_espectador_rematch;
GRANT SELECT ON rematch.inscripcion_torneo TO rol_espectador_rematch;
GRANT SELECT ON rematch.fase TO rol_espectador_rematch;
GRANT SELECT ON rematch.grupo TO rol_espectador_rematch;
GRANT SELECT ON rematch.grupo_equipo TO rol_espectador_rematch;
GRANT SELECT ON rematch.partida TO rol_espectador_rematch;
GRANT SELECT ON rematch.estadistica_partida TO rol_espectador_rematch;
GRANT SELECT ON rematch.premio_equipo    TO rol_espectador_rematch;
GRANT SELECT ON rematch.usuario_sistema TO rol_espectador_rematch;

-- Usuarios Oracle
CREATE USER usr_organizador_rematch IDENTIFIED BY "Organizador2026!";
CREATE USER usr_arbitro_rematch IDENTIFIED BY "Arbitro2026!";
CREATE USER usr_espectador_rematch IDENTIFIED BY "Espectador2026!";

GRANT CREATE SESSION TO usr_organizador_rematch;
GRANT CREATE SESSION TO usr_arbitro_rematch;
GRANT CREATE SESSION TO usr_espectador_rematch;

GRANT rol_organizador_rematch TO usr_organizador_rematch;
GRANT rol_arbitro_rematch TO usr_arbitro_rematch;
GRANT rol_espectador_rematch TO usr_espectador_rematch;