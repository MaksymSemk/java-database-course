package org.epicantr.practice;

import org.epicantr.practice.entities.BaseItem;
import org.epicantr.practice.entities.Block;
import org.epicantr.practice.repositories.BaseItemRepository;
import org.epicantr.practice.repositories.BlockRepository;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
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

    @Autowired
    private BaseItemRepository baseItemRepository;

    @Autowired
    private BlockRepository blockRepository;

    @Test
    @Sql({"/test-schema.sql", "/test-data.sql"})
    void testFindAll() {
        // Test that findAll returns all base items
        List<BaseItem> items = baseItemRepository.findAll();

        assertNotNull(items);
        assertEquals(1, items.size());

        BaseItem item = items.get(0);
        assertEquals("Generic Tool", item.getName());
        assertEquals("Basic utility", item.getDescription());
        assertEquals(new BigDecimal("10.00"), item.getPrice());
        assertEquals(1.0, item.getWeight());
    }

    @Test
    @Sql({"/test-schema.sql", "/test-data.sql"})
    void testFindById_Existing() {
        // First, get the ID from the database
        Integer id = jdbcTemplate.queryForObject(
                "SELECT id FROM base_items WHERE name = 'Generic Tool'",
                Integer.class
        );

        Optional<BaseItem> result = baseItemRepository.findById(id);

        assertTrue(result.isPresent());
        BaseItem item = result.get();
        assertEquals(id, item.getId());
        assertEquals("Generic Tool", item.getName());
        assertEquals("Basic utility", item.getDescription());
    }

    @Test
    @Sql("/test-schema.sql")
    void testFindById_NotExisting() {
        Optional<BaseItem> result = baseItemRepository.findById(999);

        assertFalse(result.isPresent());
    }

    @Test
    @Sql("/test-schema.sql")
    void testSave_Insert() {
        // Create a new item
        BaseItem newItem = new BaseItem();
        newItem.setName("Test Item");
        newItem.setDescription("Test Description");
        newItem.setPrice(new BigDecimal("99.99"));
        newItem.setWeight(5.5);

        BaseItem savedItem = baseItemRepository.save(newItem);

        assertNotNull(savedItem.getId());
        assertEquals("Test Item", savedItem.getName());
        assertEquals("Test Description", savedItem.getDescription());
        assertEquals(new BigDecimal("99.99"), savedItem.getPrice());
        assertEquals(5.5, savedItem.getWeight());

        // Verify it's in the database
        Optional<BaseItem> foundItem = baseItemRepository.findById(savedItem.getId());
        assertTrue(foundItem.isPresent());
        assertEquals("Test Item", foundItem.get().getName());
    }

    @Test
    @Sql({"/test-schema.sql", "/test-data.sql"})
    void testSave_Update() {
        // Get existing item
        Integer id = jdbcTemplate.queryForObject(
                "SELECT id FROM base_items WHERE name = 'Generic Tool'",
                Integer.class
        );
        Optional<BaseItem> existingItem = baseItemRepository.findById(id);
        assertTrue(existingItem.isPresent());

        // Update the item
        BaseItem itemToUpdate = existingItem.get();
        itemToUpdate.setName("Updated Tool");
        itemToUpdate.setDescription("Updated Description");
        itemToUpdate.setPrice(new BigDecimal("25.50"));
        itemToUpdate.setWeight(2.5);

        BaseItem updatedItem = baseItemRepository.save(itemToUpdate);

        assertEquals(id, updatedItem.getId());
        assertEquals("Updated Tool", updatedItem.getName());
        assertEquals("Updated Description", updatedItem.getDescription());
        assertEquals(new BigDecimal("25.50"), updatedItem.getPrice());
        assertEquals(2.5, updatedItem.getWeight());

        // Verify the update persisted
        Optional<BaseItem> verifiedItem = baseItemRepository.findById(id);
        assertTrue(verifiedItem.isPresent());
        assertEquals("Updated Tool", verifiedItem.get().getName());
        assertEquals("Updated Description", verifiedItem.get().getDescription());
    }

    @Test
    @Sql({"/test-schema.sql", "/test-data.sql"})
    void testDeleteById() {
        // Get existing item
        Integer id = jdbcTemplate.queryForObject(
                "SELECT id FROM base_items WHERE name = 'Generic Tool'",
                Integer.class
        );

        // Verify it exists
        assertTrue(baseItemRepository.existsById(id));

        // Delete it
        baseItemRepository.deleteById(id);

        // Verify it's gone
        assertFalse(baseItemRepository.existsById(id));
        Optional<BaseItem> result = baseItemRepository.findById(id);
        assertFalse(result.isPresent());
    }

    @Test
    @Sql({"/test-schema.sql", "/test-data.sql"})
    void testExistsById_Existing() {
        Integer id = jdbcTemplate.queryForObject(
                "SELECT id FROM base_items WHERE name = 'Generic Tool'",
                Integer.class
        );

        boolean exists = baseItemRepository.existsById(id);

        assertTrue(exists);
    }

    @Test
    @Sql("/test-schema.sql")
    void testExistsById_NotExisting() {
        boolean exists = baseItemRepository.existsById(999);

        assertFalse(exists);
    }

    @Test
    @Sql("/test-schema.sql")
    void testSave_MultipleItems() {
        // Insert multiple items
        BaseItem item1 = new BaseItem(null, "Item 1", "Desc 1", new BigDecimal("10.00"), 1.0);
        BaseItem item2 = new BaseItem(null, "Item 2", "Desc 2", new BigDecimal("20.00"), 2.0);
        BaseItem item3 = new BaseItem(null, "Item 3", "Desc 3", new BigDecimal("30.00"), 3.0);

        baseItemRepository.save(item1);
        baseItemRepository.save(item2);
        baseItemRepository.save(item3);

        List<BaseItem> allItems = baseItemRepository.findAll();
        assertEquals(3, allItems.size());
    }

    @Test
    @Sql({"/test-schema.sql", "/test-data.sql"})
    void testFindAll_EmptyAfterDelete() {
        // Delete all items
        Integer id = jdbcTemplate.queryForObject(
                "SELECT id FROM base_items WHERE name = 'Generic Tool'",
                Integer.class
        );
        baseItemRepository.deleteById(id);

        List<BaseItem> items = baseItemRepository.findAll();
        assertTrue(items.isEmpty());
    }


    @Test
    @Sql({"/test-schema.sql", "/test-data.sql"})
    void testInheritanceDataRetrieval() {
        // add new block with base item properties
        Block bl = Block.builder()
                .name("New Block")
                .description("Test block")
                .price(new BigDecimal("50.00"))
                .weight(10.5)
                .isolation(123.0)
                .material(2)
                .build();

        // Save the block to the database
        Block savedBlock = blockRepository.save(bl);
        assertNotNull(savedBlock.getId());
        assertEquals("New Block", savedBlock.getName());

        // UNION to see everything across the hierarchy
        String sql = "SELECT name FROM base_items " +
                "UNION ALL SELECT name FROM pipes " +
                "UNION ALL SELECT name FROM blocks";

        List<String> allNames = jdbcTemplate.queryForList(sql, String.class);

        // We expect 4 names: 1 from base_items, 1 from pipes, 2 from blocks (original + new one)
        assertEquals(4, allNames.size());
        assertTrue(allNames.contains("Industrial Pipe"));
        assertTrue(allNames.contains("Foundation Block"));
        assertTrue(allNames.contains("New Block"));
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