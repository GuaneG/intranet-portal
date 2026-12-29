package com.jforce.backend;

import org.testcontainers.containers.MySQLContainer;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

final class MigrationTestDatabase {

    // Migration sınıfları yalnızca container'ı paylaşır. Yaşam döngüsünü test JVM'i yönetir.
    private static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0")
            .withUsername("root")
            .withPassword(UUID.randomUUID().toString());

    static {
        MYSQL.start();
    }

    private final String schema;
    private final String password = UUID.randomUUID().toString();
    private final String jdbcUrl;

    MigrationTestDatabase(String schema) {
        // GRANT içinde joker karakter olarak yorumlanabilecek adları da reddet.
        if (!schema.matches("[a-z][a-z0-9]{0,31}")) {
            throw new IllegalArgumentException("Geçersiz migration test schema adı.");
        }
        this.schema = schema;
        jdbcUrl = "jdbc:mysql://" + MYSQL.getHost() + ":"
                + MYSQL.getMappedPort(MySQLContainer.MYSQL_PORT) + "/" + schema;

        try (Connection admin = DriverManager.getConnection(
                MYSQL.getJdbcUrl(), MYSQL.getUsername(), MYSQL.getPassword());
             Statement sql = admin.createStatement()) {
            String account = "'" + schema + "'@'%'";
            sql.execute("CREATE DATABASE `" + schema + "`");
            sql.execute("CREATE USER " + account + " IDENTIFIED BY '" + password + "'");
            sql.execute("GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES, DROP ON `"
                    + schema + "`.* TO " + account);
        } catch (SQLException ex) {
            throw new IllegalStateException("Migration test schema kurulamadı. SQLState=" + ex.getSQLState());
        }
    }

    Connection baglan() throws SQLException {
        Connection connection = DriverManager.getConnection(jdbcUrl, schema, password);
        try (Statement sql = connection.createStatement();
             ResultSet result = sql.executeQuery("SELECT DATABASE()")) {
            if (!result.next() || !schema.equals(result.getString(1))) {
                throw new SQLException("Migration bağlantısı beklenen schema'yı kullanmıyor.");
            }
            return connection;
        } catch (SQLException ex) {
            connection.close();
            throw ex;
        }
    }
}
