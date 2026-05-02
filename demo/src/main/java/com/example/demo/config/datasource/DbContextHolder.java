package com.example.demo.config.datasource;

public final class DbContextHolder {

    public static final String MASTER = "MASTER";
    private static final ThreadLocal<String> DB_CONTEXT = new ThreadLocal<>();

    private DbContextHolder() {
    }

    public static void setDb(String dbKey) {
        if (dbKey == null || dbKey.isBlank()) {
            DB_CONTEXT.remove();
            return;
        }
        DB_CONTEXT.set(dbKey.trim().toUpperCase());
    }

    public static String getDb() {
        return DB_CONTEXT.get();
    }

    public static void clear() {
        DB_CONTEXT.remove();
    }
}
