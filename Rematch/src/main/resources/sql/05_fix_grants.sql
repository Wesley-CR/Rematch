-- Idempotent: re-applies CREATE SESSION grants in case 02_roles_users.sql
-- had a silent failure. Runs in CDB$ROOT context (same as all init scripts).
-- Oracle ignores duplicate grants silently.
GRANT CREATE SESSION TO usr_organizador_rematch;
GRANT CREATE SESSION TO usr_arbitro_rematch;
GRANT CREATE SESSION TO usr_espectador_rematch;

GRANT rol_organizador_rematch TO usr_organizador_rematch;
GRANT rol_arbitro_rematch     TO usr_arbitro_rematch;
GRANT rol_espectador_rematch  TO usr_espectador_rematch;

-- Auth fix: espectador/arbitro pools need to read usuario_sistema for login/me endpoints
GRANT SELECT ON rematch.usuario_sistema TO rol_espectador_rematch;
GRANT SELECT ON rematch.usuario_sistema TO rol_arbitro_rematch;
