package com.shoppingcart.demo.config;

import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

@Configuration
public class DatabaseConfig {
    // No enlazar variables de conexión heredadas a la base temporal.
    @Bean
    @Profile("!externo")
    EmbeddedDatabase dataSource() {
        return new EmbeddedDatabaseBuilder().setType(EmbeddedDatabaseType.H2)
                .generateUniqueName(true).build();
    }

    @Bean
    @Profile("externo")
    HibernatePropertiesCustomizer validateExistingSchema() {
        return properties -> properties.put("hibernate.hbm2ddl.auto", "validate");
    }
}
