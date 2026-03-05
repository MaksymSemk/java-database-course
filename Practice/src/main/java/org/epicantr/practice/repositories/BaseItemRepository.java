package org.epicantr.practice.repositories;

import org.epicantr.practice.entities.BaseItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class BaseItemRepository {

    private final JdbcTemplate jdbcTemplate;
    private final BaseItemRowMapper rowMapper = new BaseItemRowMapper();

    @Autowired
    public BaseItemRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<BaseItem> findAll() {
        String sql = "SELECT * FROM base_items";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public Optional<BaseItem> findById(Integer id) {
        String sql = "SELECT * FROM base_items WHERE id = ?";
        try {
            BaseItem baseItem = jdbcTemplate.queryForObject(sql, rowMapper, id);
            return Optional.ofNullable(baseItem);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public BaseItem save(BaseItem baseItem) {
        if (baseItem.getId() != null && existsById(baseItem.getId())) {
            // Update existing
            String sql = "UPDATE base_items SET name=?, description=?, price=?, weight=? WHERE id=?";
            jdbcTemplate.update(sql, baseItem.getName(), baseItem.getDescription(),
                    baseItem.getPrice(), baseItem.getWeight(), baseItem.getId());
        } else {
            // Insert new
            String sql = "INSERT INTO base_items (name, description, price, weight) VALUES (?, ?, ?, ?)";
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, baseItem.getName());
                ps.setString(2, baseItem.getDescription());
                ps.setBigDecimal(3, baseItem.getPrice());
                ps.setDouble(4, baseItem.getWeight());
                return ps;
            }, keyHolder);
            Map<String, Object> keys = keyHolder.getKeys();
            if (keys != null && !keys.isEmpty()) {
                baseItem.setId(((Number) keys.get("id")).intValue());
            }
        }
        return baseItem;
    }


    public void deleteById(Integer id) {
        String sql = "DELETE FROM base_items WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    public boolean existsById(Integer id) {
        String sql = "SELECT COUNT(*) FROM base_items WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }

    private static class BaseItemRowMapper implements RowMapper<BaseItem> {
        @Override
        public BaseItem mapRow(ResultSet rs, int rowNum) throws SQLException {
            BaseItem baseItem = new BaseItem();
            baseItem.setId(rs.getInt("id"));
            baseItem.setName(rs.getString("name"));
            baseItem.setDescription(rs.getString("description"));
            baseItem.setPrice(rs.getBigDecimal("price"));
            baseItem.setWeight(rs.getDouble("weight"));
            return baseItem;
        }
    }
}