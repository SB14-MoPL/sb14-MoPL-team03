package com.sprint.mopl.support;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

@IntegrationTest
class IntegrationTestInfraTest {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("MySQL 컨테이너에 연결된다")
    void mysqlConnected() {
        String version = jdbcTemplate.queryForObject("select version()", String.class);

        assertThat(version).startsWith("8.4");
    }
}
