package com.workouthub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class WorkoutHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(WorkoutHubApplication.class, args);
    }
}
