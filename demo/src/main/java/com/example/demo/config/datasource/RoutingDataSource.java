package com.example.demo.config.datasource;

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

public class RoutingDataSource extends AbstractRoutingDataSource {

    @Override
    protected Object determineCurrentLookupKey() {
        String currentDb = DbContextHolder.getDb();
        if (currentDb == null || currentDb.isBlank()) {
            return DbContextHolder.MASTER;
        }
        return currentDb;
    }
}
