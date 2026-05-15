package com.legacy.ordermanagement.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * JPA configuration with auditing enabled.
 */
@Configuration
@EnableJpaAuditing
public class JpaConfig {
}
