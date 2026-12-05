package com.example.weatherbuddy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class WeatherBuddyApplication {
    public static void main(String[] args) {
        SpringApplication.run(WeatherBuddyApplication.class, args);
    }
}
