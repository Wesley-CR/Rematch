-- Videojuegos
INSERT INTO rematch.videojuego VALUES (rematch.seq_videojuego.NEXTVAL, 'League of Legends', 'MOBA', 5, 5);
INSERT INTO rematch.videojuego VALUES (rematch.seq_videojuego.NEXTVAL, 'Valorant', 'FPS', 5, 5);
INSERT INTO rematch.videojuego VALUES (rematch.seq_videojuego.NEXTVAL, 'CS2', 'FPS', 5, 5);

-- Organizaciones
INSERT INTO rematch.organizacion VALUES (rematch.seq_organizacion.NEXTVAL, 'Team Liquid', 'US', DATE '2000-01-01', 'Org profesional de esports');
INSERT INTO rematch.organizacion VALUES (rematch.seq_organizacion.NEXTVAL, 'Fnatic', 'GB', DATE '2004-01-01', 'Org europea de esports');

-- Equipos
INSERT INTO rematch.equipo VALUES (rematch.seq_equipo.NEXTVAL, 'Liquid LoL', 1, 1, DATE '2015-01-01', 'ACTIVO');
INSERT INTO rematch.equipo VALUES (rematch.seq_equipo.NEXTVAL, 'Fnatic LoL', 2, 1, DATE '2011-01-01', 'ACTIVO');
INSERT INTO rematch.equipo VALUES (rematch.seq_equipo.NEXTVAL, 'Liquid Valorant', 1, 2, DATE '2020-01-01', 'ACTIVO');
INSERT INTO rematch.equipo VALUES (rematch.seq_equipo.NEXTVAL, 'Fnatic Valorant', 2, 2, DATE '2020-01-01', 'ACTIVO');

-- Torneos
INSERT INTO rematch.torneo VALUES (rematch.seq_torneo.NEXTVAL, 'Copa REMATCH 2026', 1, DATE '2026-04-01', DATE '2026-04-30', 'GRUPOS_ELIM', 8, 'INSCRIPCIONES_ABIERTAS', 10000);
INSERT INTO rematch.torneo VALUES (rematch.seq_torneo.NEXTVAL, 'Valorant Open 2026', 2, DATE '2026-05-01', DATE '2026-05-15', 'SOLO_ELIM', 16, 'BORRADOR', 5000);
INSERT INTO rematch.torneo VALUES (rematch.seq_torneo.NEXTVAL, 'CS2 Masters', 3, DATE '2026-03-01', DATE '2026-03-20', 'DOBLE_ELIM', 8, 'FINALIZADO', 8000);

-- Passwords hasheados con BCrypt cost 10
-- Passwords: organizador1/org123, arbitro1/arbitro123, espectador1/espectador123
INSERT INTO rematch.usuario_sistema VALUES (rematch.seq_usuario.NEXTVAL, 'organizador1', '$2b$10$NGQMBE570EzRWjilXcT/n.VfpGYlGPW9iX7as0k/DwLRIm5ucx.X6', NULL, 'ORGANIZADOR', 'ACTIVO');
INSERT INTO rematch.usuario_sistema VALUES (rematch.seq_usuario.NEXTVAL, 'arbitro1', '$2b$10$tQn0foYRuUdS0Aw7AGilHeKB35sRmC4ckrgFt6/6gda6SZqoRPjjW', NULL, 'ARBITRO', 'ACTIVO');
INSERT INTO rematch.usuario_sistema VALUES (rematch.seq_usuario.NEXTVAL, 'espectador1', '$2b$10$D.0dcge9lNAyVcD8foNjyuZ3nm/mNlnOSbqdUUQnHEfFhtM0Lni9.', NULL, 'ESPECTADOR', 'ACTIVO');

COMMIT;