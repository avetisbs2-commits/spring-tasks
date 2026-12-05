package com.example.mapbuddy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class MapBuddyApplication {
    public static void main(String[] args) {
        SpringApplication.run(MapBuddyApplication.class, args);
    }
}
