package com.rematch;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Set;

public class OracleContainerInitializer
        implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final String URL       = "jdbc:oracle:thin:@localhost:1521/FREEPDB1";
    private static final String SYS_USER  = "system";
    private static final String SYS_PASS  = "rematch123";
    private static final String APP_USER  = "usr_organizador_rematch";
    private static final String APP_PASS  = "Organizador2026!";

    // Oracle error codes safe to skip on re-run (object already exists / duplicate data)
    private static final Set<Integer> SKIP_CODES = Set.of(
            955,  // ORA-00955: name already used by an existing object
            1920, // ORA-01920: user name already exists
            1921, // ORA-01921: role already exists
            1    // ORA-00001: unique constraint violated (seed data already inserted)
    );

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        if (isFullyInitialized()) return;
        try (Connection conn = DriverManager.getConnection(URL, SYS_USER, SYS_PASS)) {
            runScript(conn, "sql/01_schema.sql");
            runScript(conn, "sql/02_roles_users.sql");
            runScript(conn, "sql/03_seed_data.sql");
        } catch (Exception e) {
            throw new RuntimeException("Oracle schema init failed", e);
        }
    }

    // Fully initialized = app user can connect AND access the main table
    private boolean isFullyInitialized() {
        try (Connection conn = DriverManager.getConnection(URL, APP_USER, APP_PASS);
             var ps = conn.prepareStatement("SELECT COUNT(*) FROM rematch.torneo");
             var rs = ps.executeQuery()) {
            rs.next();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private void runScript(Connection conn, String classpathResource) throws Exception {
        try (var stream = Objects.requireNonNull(
                getClass().getClassLoader().getResourceAsStream(classpathResource),
                "Resource not found: " + classpathResource);
             var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {

            StringBuilder statement = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("--")) continue;
                statement.append(line).append("\n");
                if (trimmed.endsWith(";")) {
                    String sql = statement.toString().trim();
                    sql = sql.substring(0, sql.length() - 1).trim();
                    if (!sql.equalsIgnoreCase("COMMIT") && !sql.isBlank()) {
                        try (var stmt = conn.createStatement()) {
                            stmt.execute(sql);
                        } catch (SQLException e) {
                            if (!SKIP_CODES.contains(e.getErrorCode())) {
                                throw new RuntimeException(
                                        "SQL failed in " + classpathResource + ": " + sql, e);
                            }
                        }
                    }
                    statement.setLength(0);
                }
            }
        }
    }
}
