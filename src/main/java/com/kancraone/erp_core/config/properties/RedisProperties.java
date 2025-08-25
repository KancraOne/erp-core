package com.kancraone.erp_core.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "redis")
public class RedisProperties {

    private String host;
    private int port;
    private String password;
    private int database;
    private int timeout;
    private boolean ssl;
    
    private Pool pool = new Pool();
    private Cache cache = new Cache();
    private Session session = new Session();

    @Data
    public static class Pool {
        private int maxActive;
        private int maxIdle;
        private int minIdle;
        private long maxWait;
        private boolean testOnBorrow = true;
        private boolean testOnReturn = false;
        private boolean testWhileIdle = true;
    }

    @Data
    public static class Cache {
        private String keyPrefix = "erp:cache:";
        private long defaultTtl = 3600; // 1 hour in seconds
        private boolean enableStatistics = true;
    }

    @Data
    public static class Session {
        private String keyPrefix = "erp:session:";
        private long timeout = 1800; // 30 minutes in seconds
        private boolean enableRedisKeyspaceNotifications = true;
    }
}
