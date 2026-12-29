package com.jforce.backend;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

@Import(ReservationClockControllerIntegrationTest.SabitSaatTestConfig.class)
abstract class ReservationClockControllerIntegrationTest extends SharedControllerIntegrationTest {

    @TestConfiguration(proxyBeanMethods = false)
    static class SabitSaatTestConfig {

        @Bean
        @Primary
        Clock testClock() {
            return Clock.fixed(
                    Instant.parse("2026-09-10T07:20:00Z"),
                    ZoneId.of("Europe/Istanbul")
            );
        }
    }

    @Override
    @BeforeEach
    void ortakVerileriTemizle() {
        jdbcTemplate.update("DELETE FROM zimmetleme_bilgileri");
        jdbcTemplate.update("DELETE FROM ekipman_talep");
        jdbcTemplate.update("DELETE FROM ekipman_bilgileri");
        jdbcTemplate.update("DELETE FROM ekipman_tipi");
        jdbcTemplate.update("DELETE FROM rezervasyon");
        jdbcTemplate.update("DELETE FROM oda");
        super.ortakVerileriTemizle();
        jdbcTemplate.update("DELETE FROM durum_turu");
    }
}
