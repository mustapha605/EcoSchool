package com.awd.schoolclass.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@Component
public class SchoolDatabaseHealthIndicator implements HealthIndicator {

    private final DataSource dataSource;

    public SchoolDatabaseHealthIndicator(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Health health() {
        try (Connection connection = dataSource.getConnection()) {
            if (connection.isValid(2)) {
                return Health.up()
                        .withDetail("database", connection.getMetaData().getDatabaseProductName())
                        .build();
            }
            return Health.down()
                    .withDetail("database", "school database")
                    .withDetail("reason", "Database connection validation failed")
                    .build();
        } catch (SQLException exception) {
            return Health.down(exception)
                    .withDetail("database", "school database")
                    .build();
        }
    }
}
