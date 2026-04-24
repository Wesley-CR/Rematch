# API Documentation

Base URL: `http://localhost:8080`

## Authentication

### POST /api/auth/login
Login user.

**Request:**
```json
{
  "username": "string",
  "password": "string"
}
```

**Response:**
```json
{
  "username": "string",
  "rol": "ORGANIZADOR|ARBITRO|ESPECTADOR"
}
```

### POST /api/auth/logout
Logout current user. No body required.

### GET /api/auth/me
Get current authenticated user.

**Response:**
```json
{
  "idUsuario": 1,
  "username": "string",
  "rol": "ORGANIZADOR|ARBITRO|ESPECTADOR"
}
```

## Torneos

### GET /api/torneos
List all tournaments.

### GET /api/torneos/{id}
Get tournament by ID.

### POST /api/torneos
Create tournament. **Requires role: ORGANIZADOR**

**Request:**
```json
{
  "nombre": "string",
  "idJuego": 1,
  "fechaInicio": "YYYY-MM-DD",
  "fechaFin": "YYYY-MM-DD",
  "formato": "string",
  "maxEquipos": 8,
  "prizePoolTotal": 1000.00
}
```

### PUT /api/torneos/{id}
Update tournament.

**Request:**
```json
{
  "nombre": "string",
  "idJuego": 1,
  "fechaInicio": "YYYY-MM-DD",
  "fechaFin": "YYYY-MM-DD",
  "formato": "string",
  "maxEquipos": 8,
  "estado": "BORRADOR|INSCRIPCIONES_ABIERTAS|LISTO_PARA_INICIAR|EN_CURSO|FINALIZADO|PREMIOS_DISTRIBUIDOS",
  "prizePoolTotal": 1000.00
}
```

### DELETE /api/torneos/{id}
Delete tournament. **Requires role: ORGANIZADOR**

### POST /api/torneos/{id}/inscripciones
Register team to tournament.

**Request:**
```json
{
  "idEquipo": 1
}
```

### POST /api/torneos/{id}/bracket
Generate tournament bracket. **Requires role: ORGANIZADOR**

### PATCH /api/torneos/{idTorneo}/inscripciones/{idInscripcion}/descalificar
Disqualify team. **Requires role: ORGANIZADOR or ARBITRO**

### PATCH /api/torneos/{idTorneo}/inscripciones/{idInscripcion}/reconfirmar
Reconfirm team registration. **Requires role: ORGANIZADOR or ARBITRO**

## Equipos

### GET /api/equipos
List all teams.

### GET /api/equipos/{id}
Get team by ID.

### POST /api/equipos
Create team. **Requires role: ORGANIZADOR**

**Request:**
```json
{
  "nombre": "string",
  "idOrganizacion": 1,
  "idJuego": 1,
  "fechaCreacion": "YYYY-MM-DD"
}
```

### PUT /api/equipos/{id}
Update team. **Requires role: ORGANIZADOR**

### DELETE /api/equipos/{id}
Delete team. **Requires role: ORGANIZADOR**

## Jugadores

### GET /api/jugadores/{id}
Get player by ID.

## Videojuegos

### GET /api/videojuegos
List all video games.

## Partidas

### POST /api/partidas/{id}/resultado
Register match result. **Requires role: ORGANIZADOR or ARBITRO**

**Request:**
```json
{
  "marcadorLocal": 2,
  "marcadorVisitante": 1,
  "idGanador": 1,
  "estadisticas": [
    {
      "idJugador": 1,
      "kills": 10,
      "deaths": 3,
      "assists": 5,
      "danoInfligido": 15000,
      "danoRecibido": 8000,
      "tiempoJugadoSeg": 1800
    }
  ]
}
```

> `idGanador` is optional — if omitted, winner is inferred from scores.

**Response:**
```json
{
  "idPartida": 1,
  "estado": "FINALIZADA",
  "marcadorLocal": 2,
  "marcadorVisitante": 1
}
```

## Roles

| Role | Description |
|------|-------------|
| ORGANIZADOR | Can create/update/delete tournaments, teams, and manage brackets |
| ARBITRO | Can register match results and manage team inscriptions |
| ESPECTADOR | Read-only access |

## Error Responses

- `400 Bad Request` - Invalid request body
- `401 Unauthorized` - Not authenticated
- `403 Forbidden` - Not authorized
- `404 Not Found` - Resource not found
