package com.kancraone.erp_core.controller;

import com.kancraone.erp_core.repository.DatabaseTestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class DatabaseTestController {

    private final DatabaseTestRepository databaseTestRepository;

    @GetMapping("/tables")
    public ResponseEntity<Map<String, Object>> getAllTables() {
        try {
            List<Map<String, Object>> tables = databaseTestRepository.getAllTables();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", tables);
            response.put("message", "Successfully retrieved tables from READ database");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error getting tables", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error getting tables: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/setup")
    public ResponseEntity<Map<String, Object>> setupTestTable() {
        try {
            databaseTestRepository.createTestTable();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Test table created successfully in WRITE database");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error creating test table", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error creating test table: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/data")
    public ResponseEntity<Map<String, Object>> insertTestData(@RequestBody Map<String, String> request) {
        try {
            String message = request.getOrDefault("message", "Test message from ERP Core");
            int rows = databaseTestRepository.insertTestData(message);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("rowsAffected", rows);
            response.put("message", "Test data inserted successfully into WRITE database");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error inserting test data", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error inserting test data: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/data")
    public ResponseEntity<Map<String, Object>> getTestData() {
        try {
            List<Map<String, Object>> data = databaseTestRepository.getTestData();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", data);
            response.put("message", "Successfully retrieved data from READ database");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error getting test data", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error getting test data: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Object>> countTestData() {
        try {
            int count = databaseTestRepository.countTestData();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", count);
            response.put("message", "Successfully counted data from READ database");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error counting test data", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error counting test data: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}
