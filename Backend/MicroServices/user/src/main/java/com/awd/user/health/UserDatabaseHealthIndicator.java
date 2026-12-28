package com.awd.user.health;
import com.awd.user.repository.UserRepository;
import org.springframework.boot.actuate.health.AbstractHealthIndicator;
import org.springframework.boot.actuate.health.Health;
import org.springframework.stereotype.Component;
@Component
public class UserDatabaseHealthIndicator extends AbstractHealthIndicator {
    private final UserRepository repository;
    public UserDatabaseHealthIndicator(UserRepository repository) { this.repository = repository; }
    @Override protected void doHealthCheck(Health.Builder builder) { builder.up().withDetail("profiles", repository.count()); }
}
