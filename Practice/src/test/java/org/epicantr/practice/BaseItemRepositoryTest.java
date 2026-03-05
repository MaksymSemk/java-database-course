package org.epicantr.practice;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
@SpringBootTest
@Testcontainers
public class BaseItemRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @BeforeAll
    static void beforeAll() {
        postgres.start();
    }

    @AfterAll
    static void afterAll() {
        postgres.stop();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @Sql({"/test-schema.sql", "/test-data.sql"})
    void testInheritanceDataRetrieval() {
        // UNION to see everything across the hierarchy
        String sql = "SELECT name FROM base_items " +
                "UNION ALL SELECT name FROM pipes " +
                "UNION ALL SELECT name FROM blocks";

        List<String> allNames = jdbcTemplate.queryForList(sql, String.class);

        // We expect 3 names because we inserted one in each table
        assertEquals(3, allNames.size());
        assertTrue(allNames.contains("Industrial Pipe"));
        assertTrue(allNames.contains("Foundation Block"));
    }

    @Test
    @Sql("/test-schema.sql")
    void testNativeInsertIntoSpecificTable() {
        // Verifying correctness of specific table work
        String sql = "INSERT INTO pipes (name, price, max_pressure_bar) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, "New Pipe", new BigDecimal("15.00"), 100);

        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM pipes", Integer.class);
        assertEquals(1, count);
    }
}