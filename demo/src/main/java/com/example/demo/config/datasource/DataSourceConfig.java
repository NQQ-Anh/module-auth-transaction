package com.example.demo.config.datasource;

import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class DataSourceConfig {

    @Bean
    @Primary
    public DataSource dataSource(MultiDataSourceProperties properties) {
        RoutingDataSource routingDataSource = new RoutingDataSource();
        Map<Object, Object> targetDataSources = new HashMap<>();

        targetDataSources.put(DbContextHolder.MASTER, buildDataSource(properties.getMaster()));

        properties.getBranches().forEach((key, nodeProperties) -> {
            if (key != null && !key.isBlank()) {
                targetDataSources.put(key.trim().toUpperCase(), buildDataSource(nodeProperties));
            }
        });

        routingDataSource.setDefaultTargetDataSource(targetDataSources.get(DbContextHolder.MASTER));
        routingDataSource.setTargetDataSources(targetDataSources);
        routingDataSource.afterPropertiesSet();
        return routingDataSource;
    }

    private DataSource buildDataSource(MultiDataSourceProperties.NodeProperties nodeProperties) {
        if (nodeProperties == null || nodeProperties.getUrl() == null || nodeProperties.getUrl().isBlank()) {
            throw new IllegalStateException("Database URL is missing in app.datasource configuration.");
        }

        return DataSourceBuilder.create()
            .driverClassName(nodeProperties.getDriverClassName())
            .url(nodeProperties.getUrl())
            .username(nodeProperties.getUsername())
            .password(nodeProperties.getPassword())
            .build();
    }
}
