package com.lezki.activity_tracker.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI activityTrackerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Daily Activity & Calorie Tracker API")
                        .description("REST API for tracking daily meals, workouts, calorie balance, and weekly progress.")
                        .version("1.0.0"));
    }
}
