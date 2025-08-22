package com.kancraone.erp_core.controller;

import com.kancraone.erp_core.service.cache.RedisCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@RestController
@RequestMapping("/api/test/redis")
@RequiredArgsConstructor
public class RedisTestController {

    private final RedisCacheService redisCacheService;

    @PostMapping("/set")
    public ResponseEntity<Map<String, Object>> setValue(@RequestBody Map<String, Object> request) {
        try {
            String key = request.get("key").toString();
            Object value = request.get("value");
            Long ttl = request.containsKey("ttl") ? Long.parseLong(request.get("ttl").toString()) : null;

            if (ttl != null) {
                redisCacheService.set(key, value, ttl);
            } else {
                redisCacheService.set(key, value);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Value set successfully");
            response.put("key", key);
            response.put("value", value);
            response.put("ttl", ttl);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to set Redis value", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to set value: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/get/{key}")
    public ResponseEntity<Map<String, Object>> getValue(@PathVariable String key) {
        try {
            Object value = redisCacheService.get(key);
            long ttl = redisCacheService.getTtl(key);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("key", key);
            response.put("value", value);
            response.put("exists", value != null);
            response.put("ttl", ttl);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to get Redis value", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get value: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @DeleteMapping("/delete/{key}")
    public ResponseEntity<Map<String, Object>> deleteValue(@PathVariable String key) {
        try {
            boolean existed = redisCacheService.exists(key);
            redisCacheService.delete(key);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Value deleted successfully");
            response.put("key", key);
            response.put("existed", existed);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to delete Redis value", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to delete value: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/hash/set")
    public ResponseEntity<Map<String, Object>> setHashValue(@RequestBody Map<String, Object> request) {
        try {
            String key = request.get("key").toString();
            String field = request.get("field").toString();
            Object value = request.get("value");

            redisCacheService.hset(key, field, value);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Hash value set successfully");
            response.put("key", key);
            response.put("field", field);
            response.put("value", value);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to set Redis hash value", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to set hash value: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/hash/{key}")
    public ResponseEntity<Map<String, Object>> getHashValues(@PathVariable String key) {
        try {
            Map<Object, Object> hash = redisCacheService.hgetall(key);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("key", key);
            response.put("hash", hash);
            response.put("size", hash.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to get Redis hash values", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get hash values: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/list/push")
    public ResponseEntity<Map<String, Object>> pushToList(@RequestBody Map<String, Object> request) {
        try {
            String key = request.get("key").toString();
            Object value = request.get("value");
            String direction = request.getOrDefault("direction", "left").toString();

            if ("right".equalsIgnoreCase(direction)) {
                redisCacheService.rpush(key, value);
            } else {
                redisCacheService.lpush(key, value);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Value pushed to list successfully");
            response.put("key", key);
            response.put("value", value);
            response.put("direction", direction);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to push to Redis list", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to push to list: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/list/{key}")
    public ResponseEntity<Map<String, Object>> getListValues(@PathVariable String key,
                                                           @RequestParam(defaultValue = "0") long start,
                                                           @RequestParam(defaultValue = "-1") long end) {
        try {
            List<Object> list = redisCacheService.lrange(key, start, end);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("key", key);
            response.put("list", list);
            response.put("size", list.size());
            response.put("start", start);
            response.put("end", end);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to get Redis list values", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get list values: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/set/add")
    public ResponseEntity<Map<String, Object>> addToSet(@RequestBody Map<String, Object> request) {
        try {
            String key = request.get("key").toString();
            Object member = request.get("member");

            redisCacheService.sadd(key, member);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Member added to set successfully");
            response.put("key", key);
            response.put("member", member);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to add to Redis set", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to add to set: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/set/{key}")
    public ResponseEntity<Map<String, Object>> getSetMembers(@PathVariable String key) {
        try {
            Set<Object> members = redisCacheService.smembers(key);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("key", key);
            response.put("members", members);
            response.put("size", members.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to get Redis set members", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get set members: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/keys")
    public ResponseEntity<Map<String, Object>> getKeys(@RequestParam(defaultValue = "*") String pattern) {
        try {
            Set<String> keys = redisCacheService.keys(pattern);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("pattern", pattern);
            response.put("keys", keys);
            response.put("count", keys.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to get Redis keys", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to get keys: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/cacheable-test/{id}")
    @Cacheable(value = "testCache", key = "#id")
    public ResponseEntity<Map<String, Object>> getCacheableTest(@PathVariable String id) {
        // Simulate expensive operation
        try {
            Thread.sleep(2000); // 2 second delay
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Map<String, Object> data = new HashMap<>();
        data.put("id", id);
        data.put("message", "This is cached data for ID: " + id);
        data.put("timestamp", LocalDateTime.now());
        data.put("cached", false); // First time, not cached

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", data);

        log.info("Generated new data for cache test - ID: {}", id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/cacheable-test/{id}")
    @CacheEvict(value = "testCache", key = "#id")
    public ResponseEntity<Map<String, Object>> evictCacheableTest(@PathVariable String id) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Cache evicted for ID: " + id);
        response.put("id", id);

        log.info("Cache evicted for ID: {}", id);
        return ResponseEntity.ok(response);
    }
}
