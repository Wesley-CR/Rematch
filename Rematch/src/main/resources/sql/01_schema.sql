-- Creacion de usuario schema
CREATE USER rematch IDENTIFIED BY "Rematch2026!";
ALTER USER rematch QUOTA UNLIMITED ON USERS;

-- Secuencias
CREATE SEQUENCE rematch.seq_videojuego   START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE rematch.seq_organizacion START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE rematch.seq_torneo       START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE rematch.seq_equipo       START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE rematch.seq_jugador      START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE rematch.seq_inscripcion  START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE rematch.seq_fase         START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE rematch.seq_grupo        START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE rematch.seq_partida      START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE rematch.seq_estadistica  START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE rematch.seq_premio       START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE rematch.seq_usuario      START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE rematch.seq_auditoria    START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

-- Tablas
CREATE TABLE rematch.videojuego (
    id_juego         NUMBER(10)    DEFAULT rematch.seq_videojuego.NEXTVAL PRIMARY KEY,
    nombre           VARCHAR2(200) NOT NULL UNIQUE,
    genero           VARCHAR2(50),
    max_jugadores_eq NUMBER(3)     NOT NULL,
    min_jugadores_eq NUMBER(3)     NOT NULL
);

CREATE TABLE rematch.organizacion (
    id_organizacion NUMBER(10)    DEFAULT rematch.seq_organizacion.NEXTVAL PRIMARY KEY,
    nombre          VARCHAR2(200) NOT NULL UNIQUE,
    pais            CHAR(2),
    fecha_fundacion DATE,
    descripcion     VARCHAR2(1000)
);

CREATE TABLE rematch.torneo (
    id_torneo        NUMBER(10)    DEFAULT rematch.seq_torneo.NEXTVAL PRIMARY KEY,
    nombre           VARCHAR2(200) NOT NULL UNIQUE,
    id_juego         NUMBER(10)    NOT NULL REFERENCES rematch.videojuego(id_juego),
    fecha_inicio     DATE          NOT NULL,
    fecha_fin        DATE          NOT NULL,
    formato          VARCHAR2(30)  NOT NULL CHECK (formato IN ('GRUPOS_ELIM','SOLO_ELIM','DOBLE_ELIM')),
    max_equipos      NUMBER(4)     NOT NULL CHECK (max_equipos > 1),
    estado           VARCHAR2(25)  DEFAULT 'BORRADOR' NOT NULL
                         CHECK (estado IN ('BORRADOR','INSCRIPCIONES_ABIERTAS','LISTO_PARA_INICIAR',
                                           'EN_CURSO','FINALIZADO','PREMIOS_DISTRIBUIDOS')),
    prize_pool_total NUMBER(12,2)  CHECK (prize_pool_total >= 0),
    CONSTRAINT chk_torneo_fechas CHECK (fecha_fin > fecha_inicio)
);

CREATE TABLE rematch.equipo (
    id_equipo       NUMBER(10)    DEFAULT rematch.seq_equipo.NEXTVAL PRIMARY KEY,
    nombre          VARCHAR2(100) NOT NULL,
    id_organizacion NUMBER(10)    REFERENCES rematch.organizacion(id_organizacion),
    id_juego        NUMBER(10)    NOT NULL REFERENCES rematch.videojuego(id_juego),
    fecha_creacion  DATE          NOT NULL,
    estado          VARCHAR2(20)  DEFAULT 'ACTIVO' NOT NULL CHECK (estado IN ('ACTIVO','INACTIVO'))
);

CREATE TABLE rematch.jugador (
    id_jugador       NUMBER(10)    DEFAULT rematch.seq_jugador.NEXTVAL PRIMARY KEY,
    nickname         VARCHAR2(50)  NOT NULL UNIQUE,
    nombre_real      VARCHAR2(200),
    fecha_nacimiento DATE,
    pais             CHAR(2),
    id_equipo        NUMBER(10)    REFERENCES rematch.equipo(id_equipo),
    rol              VARCHAR2(50),
    estado           VARCHAR2(20)  DEFAULT 'ACTIVO' NOT NULL CHECK (estado IN ('ACTIVO','INACTIVO','RETIRADO'))
);

CREATE TABLE rematch.inscripcion_torneo (
    id_inscripcion    NUMBER(10)   DEFAULT rematch.seq_inscripcion.NEXTVAL PRIMARY KEY,
    id_torneo         NUMBER(10)   NOT NULL REFERENCES rematch.torneo(id_torneo),
    id_equipo         NUMBER(10)   NOT NULL REFERENCES rematch.equipo(id_equipo),
    fecha_inscripcion TIMESTAMP    DEFAULT SYSTIMESTAMP NOT NULL,
    estado            VARCHAR2(20) DEFAULT 'CONFIRMADO' NOT NULL CHECK (estado IN ('CONFIRMADO','DESCALIFICADO')),
    CONSTRAINT uq_torneo_equipo UNIQUE (id_torneo, id_equipo)
);

CREATE TABLE rematch.fase (
    id_fase   NUMBER(10)    DEFAULT rematch.seq_fase.NEXTVAL PRIMARY KEY,
    id_torneo NUMBER(10)    NOT NULL REFERENCES rematch.torneo(id_torneo),
    nombre    VARCHAR2(100) NOT NULL,
    tipo      VARCHAR2(15)  NOT NULL CHECK (tipo IN ('GRUPOS','ELIMINACION')),
    orden     NUMBER(3)     NOT NULL
);

CREATE TABLE rematch.grupo (
    id_grupo    NUMBER(10)   DEFAULT rematch.seq_grupo.NEXTVAL PRIMARY KEY,
    id_fase     NUMBER(10)   NOT NULL REFERENCES rematch.fase(id_fase),
    nombre      VARCHAR2(50) NOT NULL,
    max_equipos NUMBER(3)    NOT NULL
);

CREATE TABLE rematch.grupo_equipo (
    id_grupo  NUMBER(10) NOT NULL REFERENCES rematch.grupo(id_grupo),
    id_equipo NUMBER(10) NOT NULL REFERENCES rematch.equipo(id_equipo),
    CONSTRAINT pk_grupo_equipo PRIMARY KEY (id_grupo, id_equipo)
);

CREATE TABLE rematch.partida (
    id_partida          NUMBER(10)   DEFAULT rematch.seq_partida.NEXTVAL PRIMARY KEY,
    id_fase             NUMBER(10)   NOT NULL REFERENCES rematch.fase(id_fase),
    id_grupo            NUMBER(10)   REFERENCES rematch.grupo(id_grupo),
    id_equipo_local     NUMBER(10)   REFERENCES rematch.equipo(id_equipo),
    id_equipo_visitante NUMBER(10)   REFERENCES rematch.equipo(id_equipo),
    id_equipo_ganador   NUMBER(10)   REFERENCES rematch.equipo(id_equipo),
    fecha_programada    TIMESTAMP    NOT NULL,
    fecha_realizada     TIMESTAMP,
    estado              VARCHAR2(20) DEFAULT 'PROGRAMADA' NOT NULL CHECK (estado IN ('PROGRAMADA','EN_CURSO','FINALIZADA')),
    ronda               NUMBER(3)    NOT NULL CHECK (ronda > 0),
    marcador_local      NUMBER(3)    DEFAULT 0 CHECK (marcador_local >= 0),
    marcador_visitante  NUMBER(3)    DEFAULT 0 CHECK (marcador_visitante >= 0)
);

CREATE TABLE rematch.estadistica_partida (
    id_estadistica    NUMBER(15)  DEFAULT rematch.seq_estadistica.NEXTVAL PRIMARY KEY,
    id_partida        NUMBER(10)  NOT NULL REFERENCES rematch.partida(id_partida),
    id_jugador        NUMBER(10)  NOT NULL REFERENCES rematch.jugador(id_jugador),
    kills             NUMBER(5)   DEFAULT 0 NOT NULL CHECK (kills >= 0),
    deaths            NUMBER(5)   DEFAULT 0 NOT NULL CHECK (deaths >= 0),
    assists           NUMBER(5)   DEFAULT 0 NOT NULL CHECK (assists >= 0),
    dano_infligido    NUMBER(10)  CHECK (dano_infligido >= 0),
    dano_recibido     NUMBER(10)  CHECK (dano_recibido >= 0),
    tiempo_jugado_seg NUMBER(8)   CHECK (tiempo_jugado_seg > 0),
    rating_calculado  NUMBER(6,3) CHECK (rating_calculado BETWEEN 0 AND 100)
);

CREATE TABLE rematch.premio_equipo (
    id_premio      NUMBER(10)   DEFAULT rematch.seq_premio.NEXTVAL PRIMARY KEY,
    id_torneo      NUMBER(10)   NOT NULL REFERENCES rematch.torneo(id_torneo),
    id_equipo      NUMBER(10)   NOT NULL REFERENCES rematch.equipo(id_equipo),
    posicion_final NUMBER(3)    NOT NULL CHECK (posicion_final > 0),
    monto_premio   NUMBER(12,2) NOT NULL CHECK (monto_premio >= 0)
);

CREATE TABLE rematch.usuario_sistema (
    id_usuario    NUMBER(10)    DEFAULT rematch.seq_usuario.NEXTVAL PRIMARY KEY,
    username      VARCHAR2(50)  NOT NULL UNIQUE,
    password_hash VARCHAR2(255) NOT NULL,
    id_jugador    NUMBER(10)    REFERENCES rematch.jugador(id_jugador),
    rol           VARCHAR2(20)  NOT NULL CHECK (rol IN ('ORGANIZADOR','ARBITRO','ESPECTADOR')),
    estado        VARCHAR2(20)  DEFAULT 'ACTIVO' NOT NULL CHECK (estado IN ('ACTIVO','INACTIVO'))
);

CREATE TABLE rematch.auditoria (
    id_auditoria   NUMBER(15)    DEFAULT rematch.seq_auditoria.NEXTVAL PRIMARY KEY,
    id_usuario     NUMBER(10)    NOT NULL REFERENCES rematch.usuario_sistema(id_usuario),
    accion         VARCHAR2(100) NOT NULL,
    tabla_afectada VARCHAR2(50),
    fecha_hora     TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
    ip_origen      VARCHAR2(45)
);

-- Índices
CREATE INDEX rematch.idx_estpart_partida  ON rematch.estadistica_partida(id_partida);
CREATE INDEX rematch.idx_estpart_jugador  ON rematch.estadistica_partida(id_jugador);
CREATE INDEX rematch.idx_estpart_jug_part ON rematch.estadistica_partida(id_jugador, id_partida);
CREATE INDEX rematch.idx_partida_fase_est ON rematch.partida(id_fase, estado);
CREATE INDEX rematch.idx_partida_equipos  ON rematch.partida(id_equipo_local, id_equipo_visitante);
CREATE INDEX rematch.idx_torneo_estado    ON rematch.torneo(estado, fecha_inicio);
CREATE INDEX rematch.idx_jugador_equipo   ON rematch.jugador(id_equipo, estado);
CREATE INDEX rematch.idx_inscripcion_tor  ON rematch.inscripcion_torneo(id_torneo, estado);
CREATE INDEX rematch.idx_auditoria_fecha  ON rematch.auditoria(fecha_hora);