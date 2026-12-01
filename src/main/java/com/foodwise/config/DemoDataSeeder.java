package com.foodwise.config;

import com.foodwise.repository.FoodItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

/**
 * Fills an empty pantry with sample data so every screen has something to show,
 * by running the INSERT statements in {@code db/demo-data.sql}.
 * Turn off with {@code foodwise.demo-data=false}.
 */
@Component
@ConditionalOnProperty(name = "foodwise.demo-data", havingValue = "true")
public class DemoDataSeeder implements ApplicationRunner {

    static final String SCRIPT = "db/demo-data.sql";
    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final FoodItemRepository repository;
    private final DataSource dataSource;

    public DemoDataSeeder(FoodItemRepository repository, DataSource dataSource) {
        this.repository = repository;
        this.dataSource = dataSource;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repository.count() > 0) {
            return;
        }
        new ResourceDatabasePopulator(new ClassPathResource(SCRIPT)).execute(dataSource);
        log.info("Loaded demo data from {}", SCRIPT);
    }
}
