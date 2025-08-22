package com.kancraone.erp_core.service.cache;

import com.kancraone.erp_core.config.properties.RedisProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisCacheService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final StringRedisTemplate stringRedisTemplate;
    private final RedisProperties redisProperties;

    // ============= String Operations =============
    
    public void set(String key, Object value) {
        set(key, value, redisProperties.getCache().getDefaultTtl());
    }

    public void set(String key, Object value, long ttlSeconds) {
        try {
            String fullKey = buildCacheKey(key);
            redisTemplate.opsForValue().set(fullKey, value, Duration.ofSeconds(ttlSeconds));
            log.debug("Cache set - Key: {}, TTL: {}s", fullKey, ttlSeconds);
        } catch (Exception e) {
            log.error("Failed to set cache - Key: {}, Error: {}", key, e.getMessage());
        }
    }

    public <T> T get(String key, Class<T> clazz) {
        try {
            String fullKey = buildCacheKey(key);
            Object value = redisTemplate.opsForValue().get(fullKey);
            if (value != null) {
                log.debug("Cache hit - Key: {}", fullKey);
                return clazz.cast(value);
            }
            log.debug("Cache miss - Key: {}", fullKey);
            return null;
        } catch (Exception e) {
            log.error("Failed to get cache - Key: {}, Error: {}", key, e.getMessage());
            return null;
        }
    }

    public Object get(String key) {
        return get(key, Object.class);
    }

    public void delete(String key) {
        try {
            String fullKey = buildCacheKey(key);
            redisTemplate.delete(fullKey);
            log.debug("Cache deleted - Key: {}", fullKey);
        } catch (Exception e) {
            log.error("Failed to delete cache - Key: {}, Error: {}", key, e.getMessage());
        }
    }

    public void deletePattern(String pattern) {
        try {
            String fullPattern = buildCacheKey(pattern);
            Set<String> keys = redisTemplate.keys(fullPattern);
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.debug("Cache deleted by pattern - Pattern: {}, Count: {}", fullPattern, keys.size());
            }
        } catch (Exception e) {
            log.error("Failed to delete cache by pattern - Pattern: {}, Error: {}", pattern, e.getMessage());
        }
    }

    public boolean exists(String key) {
        try {
            String fullKey = buildCacheKey(key);
            Boolean exists = redisTemplate.hasKey(fullKey);
            return Boolean.TRUE.equals(exists);
        } catch (Exception e) {
            log.error("Failed to check cache existence - Key: {}, Error: {}", key, e.getMessage());
            return false;
        }
    }

    public boolean expire(String key, long ttlSeconds) {
        try {
            String fullKey = buildCacheKey(key);
            Boolean result = redisTemplate.expire(fullKey, Duration.ofSeconds(ttlSeconds));
            log.debug("Cache expiration set - Key: {}, TTL: {}s", fullKey, ttlSeconds);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("Failed to set cache expiration - Key: {}, Error: {}", key, e.getMessage());
            return false;
        }
    }

    public long getTtl(String key) {
        try {
            String fullKey = buildCacheKey(key);
            return redisTemplate.getExpire(fullKey, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("Failed to get cache TTL - Key: {}, Error: {}", key, e.getMessage());
            return -1;
        }
    }

    // ============= Hash Operations =============
    
    public void hset(String key, String field, Object value) {
        try {
            String fullKey = buildCacheKey(key);
            redisTemplate.opsForHash().put(fullKey, field, value);
            log.debug("Hash set - Key: {}, Field: {}", fullKey, field);
        } catch (Exception e) {
            log.error("Failed to set hash - Key: {}, Field: {}, Error: {}", key, field, e.getMessage());
        }
    }

    public void hmset(String key, Map<String, Object> hash) {
        try {
            String fullKey = buildCacheKey(key);
            redisTemplate.opsForHash().putAll(fullKey, hash);
            log.debug("Hash multi-set - Key: {}, Fields: {}", fullKey, hash.size());
        } catch (Exception e) {
            log.error("Failed to set hash map - Key: {}, Error: {}", key, e.getMessage());
        }
    }

    public <T> T hget(String key, String field, Class<T> clazz) {
        try {
            String fullKey = buildCacheKey(key);
            Object value = redisTemplate.opsForHash().get(fullKey, field);
            if (value != null) {
                return clazz.cast(value);
            }
            return null;
        } catch (Exception e) {
            log.error("Failed to get hash - Key: {}, Field: {}, Error: {}", key, field, e.getMessage());
            return null;
        }
    }

    public Map<Object, Object> hgetall(String key) {
        try {
            String fullKey = buildCacheKey(key);
            return redisTemplate.opsForHash().entries(fullKey);
        } catch (Exception e) {
            log.error("Failed to get all hash - Key: {}, Error: {}", key, e.getMessage());
            return Map.of();
        }
    }

    public void hdel(String key, String... fields) {
        try {
            String fullKey = buildCacheKey(key);
            redisTemplate.opsForHash().delete(fullKey, (Object[]) fields);
            log.debug("Hash fields deleted - Key: {}, Fields: {}", fullKey, String.join(",", fields));
        } catch (Exception e) {
            log.error("Failed to delete hash fields - Key: {}, Error: {}", key, e.getMessage());
        }
    }

    // ============= List Operations =============
    
    public void lpush(String key, Object... values) {
        try {
            String fullKey = buildCacheKey(key);
            redisTemplate.opsForList().leftPushAll(fullKey, values);
            log.debug("List left push - Key: {}, Count: {}", fullKey, values.length);
        } catch (Exception e) {
            log.error("Failed to left push to list - Key: {}, Error: {}", key, e.getMessage());
        }
    }

    public void rpush(String key, Object... values) {
        try {
            String fullKey = buildCacheKey(key);
            redisTemplate.opsForList().rightPushAll(fullKey, values);
            log.debug("List right push - Key: {}, Count: {}", fullKey, values.length);
        } catch (Exception e) {
            log.error("Failed to right push to list - Key: {}, Error: {}", key, e.getMessage());
        }
    }

    public Object lpop(String key) {
        try {
            String fullKey = buildCacheKey(key);
            return redisTemplate.opsForList().leftPop(fullKey);
        } catch (Exception e) {
            log.error("Failed to left pop from list - Key: {}, Error: {}", key, e.getMessage());
            return null;
        }
    }

    public Object rpop(String key) {
        try {
            String fullKey = buildCacheKey(key);
            return redisTemplate.opsForList().rightPop(fullKey);
        } catch (Exception e) {
            log.error("Failed to right pop from list - Key: {}, Error: {}", key, e.getMessage());
            return null;
        }
    }

    public List<Object> lrange(String key, long start, long end) {
        try {
            String fullKey = buildCacheKey(key);
            return redisTemplate.opsForList().range(fullKey, start, end);
        } catch (Exception e) {
            log.error("Failed to get list range - Key: {}, Error: {}", key, e.getMessage());
            return List.of();
        }
    }

    // ============= Set Operations =============
    
    public void sadd(String key, Object... members) {
        try {
            String fullKey = buildCacheKey(key);
            redisTemplate.opsForSet().add(fullKey, members);
            log.debug("Set add - Key: {}, Count: {}", fullKey, members.length);
        } catch (Exception e) {
            log.error("Failed to add to set - Key: {}, Error: {}", key, e.getMessage());
        }
    }

    public Set<Object> smembers(String key) {
        try {
            String fullKey = buildCacheKey(key);
            return redisTemplate.opsForSet().members(fullKey);
        } catch (Exception e) {
            log.error("Failed to get set members - Key: {}, Error: {}", key, e.getMessage());
            return Set.of();
        }
    }

    public boolean sismember(String key, Object member) {
        try {
            String fullKey = buildCacheKey(key);
            Boolean result = redisTemplate.opsForSet().isMember(fullKey, member);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("Failed to check set membership - Key: {}, Error: {}", key, e.getMessage());
            return false;
        }
    }

    public void srem(String key, Object... members) {
        try {
            String fullKey = buildCacheKey(key);
            redisTemplate.opsForSet().remove(fullKey, members);
            log.debug("Set remove - Key: {}, Count: {}", fullKey, members.length);
        } catch (Exception e) {
            log.error("Failed to remove from set - Key: {}, Error: {}", key, e.getMessage());
        }
    }

    // ============= Utility Methods =============
    
    private String buildCacheKey(String key) {
        return redisProperties.getCache().getKeyPrefix() + key;
    }

    public void flushAll() {
        try {
            redisTemplate.getConnectionFactory().getConnection().flushAll();
            log.warn("Redis cache flushed completely");
        } catch (Exception e) {
            log.error("Failed to flush cache - Error: {}", e.getMessage());
        }
    }

    public Set<String> keys(String pattern) {
        try {
            String fullPattern = buildCacheKey(pattern);
            return redisTemplate.keys(fullPattern);
        } catch (Exception e) {
            log.error("Failed to get keys by pattern - Pattern: {}, Error: {}", pattern, e.getMessage());
            return Set.of();
        }
    }
}
