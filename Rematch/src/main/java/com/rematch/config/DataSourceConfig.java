package com.rematch.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

import org.springframework.context.annotation.Profile;

@Configuration
@Profile("!test")
public class DataSourceConfig {

    @Value("${oracle.datasource.url}")
    private String url;

    @Value("${oracle.datasource.organizador.username}")
    private String orgUser;
    @Value("${oracle.datasource.organizador.password}")
    private String orgPass;

    @Value("${oracle.datasource.arbitro.username}")
    private String arbUser;
    @Value("${oracle.datasource.arbitro.password}")
    private String arbPass;

    @Value("${oracle.datasource.espectador.username}")
    private String espUser;
    @Value("${oracle.datasource.espectador.password}")
    private String espPass;

    @Bean
    @Primary
    public DataSource dataSource() {
        DataSourceRouter router = new DataSourceRouter();

        Map<Object, Object> dataSources = new HashMap<>();
        dataSources.put("ORGANIZADOR", buildDataSource(orgUser, orgPass));
        dataSources.put("ARBITRO", buildDataSource(arbUser, arbPass));
        dataSources.put("ESPECTADOR", buildDataSource(espUser, espPass));

        router.setTargetDataSources(dataSources);
        router.setDefaultTargetDataSource(buildDataSource(espUser, espPass));
        router.afterPropertiesSet();
        return router;
    }

    private HikariDataSource buildDataSource(String username, String password) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(username);
        config.setPassword(password);
        config.setDriverClassName("oracle.jdbc.OracleDriver");
        config.setMaximumPoolSize(5);
        config.setMinimumIdle(1);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        config.setConnectionTestQuery("SELECT 1 FROM DUAL");
        return new HikariDataSource(config);
    }
}