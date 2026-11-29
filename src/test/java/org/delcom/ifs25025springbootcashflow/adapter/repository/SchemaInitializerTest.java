package org.delcom.ifs25025springbootcashflow.adapter.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import org.delcom.ifs25025springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25025springbootcashflow.domain.repository.IUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

class SchemaInitializerTest {

    @Test
    void createsOptionalSchemaBeforeInitializingTables() {
        JdbcTemplate jdbcTemplate = jdbcTemplate("schema_init_valid");
        SchemaInitializer initializer = new SchemaInitializer(
                jdbcTemplate,
                mock(IUserRepository.class),
                new PasswordHasher(),
                "",
                "",
                "cashflow_test");

        initializer.initialize();

        Integer schemaCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.SCHEMATA WHERE SCHEMA_NAME = ?",
                Integer.class,
                "CASHFLOW_TEST");
        Integer usersTableCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES "
                        + "WHERE TABLE_SCHEMA = 'PUBLIC' AND TABLE_NAME = 'USERS'",
                Integer.class);

        assertEquals(1, schemaCount);
        assertEquals(1, usersTableCount);
    }

    @Test
    void rejectsInvalidSchemaNameBeforeRunningSql() {
        SchemaInitializer initializer = new SchemaInitializer(
                jdbcTemplate("schema_init_invalid"),
                mock(IUserRepository.class),
                new PasswordHasher(),
                "",
                "",
                "cashflow; DROP TABLE users");

        assertThrows(IllegalArgumentException.class, initializer::initialize);
    }

    private JdbcTemplate jdbcTemplate(String databaseName) {
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                "jdbc:h2:mem:" + databaseName + ";DB_CLOSE_DELAY=-1",
                "sa",
                "");
        dataSource.setDriverClassName("org.h2.Driver");
        return new JdbcTemplate(dataSource);
    }
}
