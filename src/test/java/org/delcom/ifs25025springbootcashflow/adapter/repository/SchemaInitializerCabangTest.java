package org.delcom.ifs25025springbootcashflow.adapter.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.delcom.ifs25025springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25025springbootcashflow.domain.entity.Role;
import org.delcom.ifs25025springbootcashflow.domain.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

class SchemaInitializerCabangTest {

    private JdbcTemplate jdbcTemplate;
    private InMemoryUserRepository userRepository;
    private PasswordHasher hasher;

    @BeforeEach
    void setUp() {
        String namaDb = UUID.randomUUID().toString().replace("-", "");
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                "jdbc:h2:mem:" + namaDb + ";DB_CLOSE_DELAY=-1", "sa", "");
        jdbcTemplate = new JdbcTemplate(dataSource);
        userRepository = new InMemoryUserRepository();
        hasher = new PasswordHasher();
    }

    private SchemaInitializer pembuat(String username, String password, String schema) {
        return new SchemaInitializer(
                jdbcTemplate, userRepository, hasher, username, password, schema);
    }

    @Test
    void schemaValidDibuatDiDatabase() {
        pembuat(null, null, "cashflow_uji").initialize();

        Integer jumlah = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.schemata "
                        + "WHERE schema_name = 'CASHFLOW_UJI'",
                Integer.class);
        assertEquals(1, jumlah);
    }

    @Test
    void schemaDenganSpasiDipangkasSebelumDibuat() {
        pembuat(null, null, "  cashflow_spasi  ").initialize();

        Integer jumlah = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.schemata "
                        + "WHERE schema_name = 'CASHFLOW_SPASI'",
                Integer.class);
        assertEquals(1, jumlah);
    }

    @Test
    void schemaKosongAtauSpasiSajaDiabaikan() {
        pembuat(null, null, "   ").initialize();

        assertTrue(userRepository.findAll().isEmpty());
    }

    @Test
    void namaSchemaTidakValidDitolak() {
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> pembuat(null, null, "Schema-Salah").initialize());

        assertEquals("Nama schema tidak valid", error.getMessage());
    }

    @Test
    void rootDibuatDenganDataDipangkas() {
        pembuat("  root  ", "rahasia", null).initialize();

        User root = userRepository.findByUsername("root").orElseThrow();
        assertEquals("Administrator", root.getName());
        assertEquals(Role.ADMIN, root.getRole());
        assertEquals(hasher.hash("rahasia"), root.getPasswordHash());
    }

    @Test
    void rootTidakDibuatBilaUsernameNullAtauKosong() {
        pembuat(null, "rahasia", null).initialize();
        pembuat("   ", "rahasia", null).initialize();

        assertTrue(userRepository.findAll().isEmpty());
    }

    @Test
    void rootTidakDibuatBilaPasswordNullAtauKosong() {
        pembuat("root", null, null).initialize();
        pembuat("root", "   ", null).initialize();

        assertTrue(userRepository.findAll().isEmpty());
    }

    @Test
    void rootTidakDibuatUlangBilaSudahAda() {
        pembuat("root", "rahasia", null).initialize();
        pembuat("root", "rahasia", null).initialize();

        assertEquals(1, userRepository.findAll().size());
    }
}