package com.buildora.backend;

import static org.assertj.core.api.Assertions.assertThat;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class DatabaseConnectivityTests {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    DatabaseConnectivityTests(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    @Test
    void normalDataSourceCanQueryPostgres() {
        Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
        String database = jdbcTemplate.queryForObject("SELECT current_database()", String.class);

        assertThat(result).isEqualTo(1);
        assertThat(database).isEqualTo("buildora_db");
    }
}
