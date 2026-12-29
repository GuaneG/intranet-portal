package com.jforce.backend;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.jdbc.JdbcConnectionDetails;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.MySQLContainer;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Locale;
import java.util.Properties;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Import(ConcurrencyIntegrationTest.MySqlConfig.class)
abstract class ConcurrencyIntegrationTest {

    // Container test JVM'ine ait. Spring yalnızca sınıfa özel bağlantı havuzunu kapatır.
    private static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0")
            .withUsername("root")
            .withPassword(UUID.randomUUID().toString());

    static {
        MYSQL.start();
        try (Connection connection = DriverManager.getConnection(
                MYSQL.getJdbcUrl(), MYSQL.getUsername(), MYSQL.getPassword());
             Statement sql = connection.createStatement()) {
            for (Schema schema : Schema.values()) {
                schema.kur(sql);
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Concurrency test schema kurulumu başarısız. SQLState=" + ex.getSQLState());
        }
    }

    enum Schema implements JdbcConnectionDetails {
        EKIPMAN, IZINTALEP, IZINTALEPKARAR, REZERVASYON, TATILTAKVIMI;

        private final String database = name().toLowerCase(Locale.ROOT);
        private final String password = UUID.randomUUID().toString();

        private void kur(Statement sql) throws SQLException {
            // Tanımlayıcılar yalnızca sabit enum değerlerinden, parola test JVM'inden gelir.
            String account = "'" + database + "'@'%'";
            sql.execute("CREATE DATABASE `" + database + "`");
            sql.execute("CREATE USER " + account + " IDENTIFIED BY '" + password + "'");
            sql.execute("GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES, DROP ON `"
                    + database + "`.* TO " + account);
            if (this != TATILTAKVIMI) {
                sql.execute("GRANT SELECT ON performance_schema.data_locks TO " + account);
                sql.execute("GRANT SELECT ON performance_schema.data_lock_waits TO " + account);
            }
        }

        @Override
        public String getUsername() {
            return database;
        }

        @Override
        public String getPassword() {
            return password;
        }

        @Override
        public String getJdbcUrl() {
            return MYSQL.getJdbcUrl().replace("/" + MYSQL.getDatabaseName(), "/" + database);
        }
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class MySqlConfig {
        @Bean
        Schema testSchema(@Value("${test.schema}") String name) {
            return Schema.valueOf(name);
        }
    }

    @Autowired
    private Schema schema;

    @BeforeEach
    void schemaDogrula(@Autowired JdbcTemplate jdbcTemplate) {
        assertEquals(schema.database, jdbcTemplate.queryForObject("SELECT DATABASE()", String.class));
    }

    protected Connection kilitBaglantisi(Properties ayarlar) throws SQLException {
        ayarlar.setProperty("user", schema.getUsername());
        ayarlar.setProperty("password", schema.getPassword());
        return DriverManager.getConnection(schema.getJdbcUrl(), ayarlar);
    }

    protected Connection kilitBaglantisi() throws SQLException {
        return kilitBaglantisi(new Properties());
    }
}
