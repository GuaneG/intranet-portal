package com.jforce.backend;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlConfig;

@SpringBootTest
@ActiveProfiles("test")
@Import(SharedControllerIntegrationTest.MySqlConfig.class)
// Testin rollback işlemi önceki testten kalan kayıtları geri getirmemeli.
@Sql(config = @SqlConfig(transactionMode = SqlConfig.TransactionMode.ISOLATED), statements = {
        "DELETE FROM audit_log",
        "DELETE FROM refresh_token",
        "UPDATE personel SET yonetici_id = NULL WHERE yonetici_id IS NOT NULL",
        "DELETE FROM personel",
        "DELETE FROM departman",
        "DELETE FROM rol"
})
abstract class SharedBackendIntegrationTest {
}
