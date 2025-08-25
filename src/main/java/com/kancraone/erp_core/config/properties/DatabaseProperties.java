package com.kancraone.erp_core.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "database")
public class DatabaseProperties {

    private WriteDatabase write = new WriteDatabase();
    private ReadDatabase read = new ReadDatabase();
    private ConnectionPool connectionPool = new ConnectionPool();
    private Timeout timeout = new Timeout();

    @Data
    public static class WriteDatabase {
        private String host;
        private int port;
        private String name;
        private String username;
        private String password;
    }

    @Data
    public static class ReadDatabase {
        private String host;
        private int port;
        private String name;
        private String username;
        private String password;
    }

    @Data
    public static class ConnectionPool {
        private int writeMinPoolSize;
        private int writeMaxPoolSize;
        private int readMinPoolSize;
        private int readMaxPoolSize;
    }

    @Data
    public static class Timeout {
        private long connectionTimeout;
        private long idleTimeout;
        private long maxLifetime;
    }
}
