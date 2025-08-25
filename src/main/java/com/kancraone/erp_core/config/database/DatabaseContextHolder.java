package com.kancraone.erp_core.config.database;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DatabaseContextHolder {

    private static final ThreadLocal<DatabaseType> CONTEXT = new ThreadLocal<>();

    public static void setDatabaseType(DatabaseType databaseType) {
        log.debug("Setting database type to: {}", databaseType);
        CONTEXT.set(databaseType);
    }

    public static DatabaseType getDatabaseType() {
        DatabaseType databaseType = CONTEXT.get();
        if (databaseType == null) {
            log.debug("No database type set, defaulting to WRITE");
            return DatabaseType.WRITE;
        }
        return databaseType;
    }

    public static void clearDatabaseType() {
        log.debug("Clearing database type from context");
        CONTEXT.remove();
    }
}
