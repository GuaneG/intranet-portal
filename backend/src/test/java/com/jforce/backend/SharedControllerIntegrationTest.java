package com.jforce.backend;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.MySQLContainer;

import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Import(SharedControllerIntegrationTest.MySqlConfig.class)
abstract class SharedControllerIntegrationTest {

    @TestConfiguration(proxyBeanMethods = false)
    static class MySqlConfig {

        @Bean
        @ServiceConnection
        MySQLContainer<?> mysql() {
            return new MySQLContainer<>("mysql:8.0");
        }
    }

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private static final class TestRollbackException extends RuntimeException {
    }

    protected void disTransactioniGeriAl(Runnable islem) {
        assertThrowsExactly(TestRollbackException.class, () ->
                transactionTemplate.executeWithoutResult(status -> {
                    islem.run();
                    throw new TestRollbackException();
                })
        );
    }

    protected static RequestPostProcessor istemci(String ipAdresi) {
        return request -> {
            request.setRemoteAddr(ipAdresi);
            return request;
        };
    }

    @BeforeEach
    void ortakVerileriTemizle() {
        jdbcTemplate.update("DELETE FROM audit_log");
        jdbcTemplate.update("DELETE FROM refresh_token");
        jdbcTemplate.update("DELETE FROM izin_bilgileri");
        jdbcTemplate.update("DELETE FROM personel_yetenek");
        jdbcTemplate.update("UPDATE personel SET yonetici_id = NULL WHERE yonetici_id IS NOT NULL");
        jdbcTemplate.update("DELETE FROM personel");
        jdbcTemplate.update("DELETE FROM departman");
        jdbcTemplate.update("DELETE FROM rol");
        jdbcTemplate.update("DELETE FROM izin_turu");
        jdbcTemplate.update("DELETE FROM yetenek");
        jdbcTemplate.update("DELETE FROM tatil");
    }
}
