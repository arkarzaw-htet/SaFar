package com.arkar.hotel_booking.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;

/** Updates the development schema left behind by the former GUEST/HOTEL_OWNER roles. */
@Configuration
public class RoleConstraintMigration {

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    ApplicationRunner migrateUserRoles(JdbcTemplate jdbcTemplate) {
        return args -> {
            jdbcTemplate.execute("ALTER TABLE users DROP CONSTRAINT IF EXISTS users_role_check");
            jdbcTemplate.update("UPDATE users SET role = 'USER' WHERE role = 'GUEST'");
            jdbcTemplate.update("UPDATE users SET role = 'OWNER' WHERE role = 'HOTEL_OWNER'");
            jdbcTemplate.execute("""
                    ALTER TABLE users
                    ADD CONSTRAINT users_role_check
                    CHECK (role IN ('USER', 'OWNER', 'ADMIN'))
                    """);
        };
    }
}
