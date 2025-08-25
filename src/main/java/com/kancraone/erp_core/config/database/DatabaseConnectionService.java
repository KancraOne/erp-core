package com.kancraone.erp_core.config.database;

import com.kancraone.erp_core.config.properties.DatabaseProperties;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@ConditionalOnProperty(name = "spring.profiles.active", havingValue = "prod")
@RequiredArgsConstructor
public class DatabaseConnectionService {

    private final DatabaseProperties databaseProperties;
    private final ConcurrentHashMap<String, DataSource> dataSources = new ConcurrentHashMap<>();

    public DataSource getWriteDataSource() {
        return dataSources.computeIfAbsent("WRITE", key -> createWriteDataSource());
    }

    public DataSource getReadDataSource() {
        return dataSources.computeIfAbsent("READ", key -> createReadDataSource());
    }

    private DataSource createWriteDataSource() {
        log.info("Creating write datasource connection");
        
        HikariConfig config = new HikariConfig();
        DatabaseProperties.WriteDatabase writeDb = databaseProperties.getWrite();
        DatabaseProperties.ConnectionPool pool = databaseProperties.getConnectionPool();
        DatabaseProperties.Timeout timeout = databaseProperties.getTimeout();

        // Database connection settings
        config.setJdbcUrl(buildJdbcUrl(writeDb.getHost(), writeDb.getPort(), writeDb.getName()));
        config.setUsername(writeDb.getUsername());
        config.setPassword(writeDb.getPassword());
        config.setDriverClassName("org.postgresql.Driver");

        // Connection pool settings
        config.setMinimumIdle(pool.getWriteMinPoolSize());
        config.setMaximumPoolSize(pool.getWriteMaxPoolSize());
        
        // Timeout settings
        config.setConnectionTimeout(timeout.getConnectionTimeout());
        config.setIdleTimeout(timeout.getIdleTimeout());
        config.setMaxLifetime(timeout.getMaxLifetime());

        // Additional settings for write operations
        config.setPoolName("WriteHikariPool");
        config.setAutoCommit(false);
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        return new HikariDataSource(config);
    }

    private DataSource createReadDataSource() {
        log.info("Creating read datasource connection");
        
        HikariConfig config = new HikariConfig();
        DatabaseProperties.ReadDatabase readDb = databaseProperties.getRead();
        DatabaseProperties.ConnectionPool pool = databaseProperties.getConnectionPool();
        DatabaseProperties.Timeout timeout = databaseProperties.getTimeout();

        // Database connection settings
        config.setJdbcUrl(buildJdbcUrl(readDb.getHost(), readDb.getPort(), readDb.getName()));
        config.setUsername(readDb.getUsername());
        config.setPassword(readDb.getPassword());
        config.setDriverClassName("org.postgresql.Driver");

        // Connection pool settings
        config.setMinimumIdle(pool.getReadMinPoolSize());
        config.setMaximumPoolSize(pool.getReadMaxPoolSize());
        
        // Timeout settings
        config.setConnectionTimeout(timeout.getConnectionTimeout());
        config.setIdleTimeout(timeout.getIdleTimeout());
        config.setMaxLifetime(timeout.getMaxLifetime());

        // Additional settings for read operations
        config.setPoolName("ReadHikariPool");
        config.setReadOnly(true);
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        return new HikariDataSource(config);
    }

    private String buildJdbcUrl(String host, int port, String databaseName) {
        return String.format("jdbc:postgresql://%s:%d/%s", host, port, databaseName);
    }

    public void closeConnections() {
        log.info("Closing all database connections");
        dataSources.values().forEach(dataSource -> {
            if (dataSource instanceof HikariDataSource hikariDataSource) {
                hikariDataSource.close();
            }
        });
        dataSources.clear();
    }
}
