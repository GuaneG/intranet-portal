package com.jforce.backend;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

@Import(FixedClockControllerIntegrationTest.SabitSaatTestConfig.class)
abstract class FixedClockControllerIntegrationTest extends SharedControllerIntegrationTest {

    @TestConfiguration(proxyBeanMethods = false)
    static class SabitSaatTestConfig {

        @Bean
        @Primary
        Clock testClock() {
            return Clock.fixed(
                    Instant.parse("2026-08-24T09:00:00Z"),
                    ZoneId.of("Europe/Istanbul")
            );
        }
    }

    @Override
    @BeforeEach
    void ortakVerileriTemizle() {
        jdbcTemplate.update("DELETE FROM rezervasyon");
        jdbcTemplate.update("DELETE FROM oda");
        super.ortakVerileriTemizle();
        jdbcTemplate.update("DELETE FROM durum_turu");
    }
}
