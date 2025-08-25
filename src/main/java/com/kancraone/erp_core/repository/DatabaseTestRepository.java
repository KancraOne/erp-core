package com.kancraone.erp_core.repository;

import com.kancraone.erp_core.annotation.ReadOnlyRepository;
import com.kancraone.erp_core.annotation.WriteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Slf4j
@Repository
@RequiredArgsConstructor
public class DatabaseTestRepository {

    private final JdbcTemplate writeJdbcTemplate;
    private final JdbcTemplate readJdbcTemplate;

    @ReadOnlyRepository
    public List<Map<String, Object>> getAllTables() {
        log.info("Getting all tables from READ database");
        String sql = "SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'";
        return readJdbcTemplate.queryForList(sql);
    }

    @WriteRepository
    public void createTestTable() {
        log.info("Creating test table in WRITE database");
        String sql = """
            CREATE TABLE IF NOT EXISTS test_connection (
                id SERIAL PRIMARY KEY,
                message VARCHAR(255),
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;
        writeJdbcTemplate.execute(sql);
    }

    @WriteRepository
    public int insertTestData(String message) {
        log.info("Inserting test data into WRITE database");
        String sql = "INSERT INTO test_connection (message) VALUES (?)";
        return writeJdbcTemplate.update(sql, message);
    }

    @ReadOnlyRepository
    public List<Map<String, Object>> getTestData() {
        log.info("Getting test data from READ database");
        String sql = "SELECT * FROM test_connection ORDER BY created_at DESC LIMIT 10";
        return readJdbcTemplate.queryForList(sql);
    }

    @ReadOnlyRepository
    public int countTestData() {
        log.info("Counting test data from READ database");
        String sql = "SELECT COUNT(*) FROM test_connection";
        return readJdbcTemplate.queryForObject(sql, Integer.class);
    }
}
