package com.example.weatherbuddy.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Two RestClient objects: one for city search, one for weather.
 *
 * Spring Boot gives us a RestClient.Builder that already knows how to read JSON
 * with Jackson. We add the base URL and finite timeouts:
 *   - connect timeout: how long to wait for the connection
 *   - read timeout: how long to wait for the response data
 * When a timeout happens, RestClient throws a ResourceAccessException
 * whose cause is a java.net.SocketTimeoutException.
 *
 * PROVIDED CODE - students do not need to change it.
 */
@Configuration
public class HttpClientConfig {

    public static final String GEOCODING = "geocodingRestClient";
    public static final String WEATHER = "weatherRestClient";

    @Bean
    @Qualifier(GEOCODING)
    public RestClient geocodingRestClient(RestClient.Builder builder, OpenMeteoProperties properties) {
        return build(builder, properties.geocodingBaseUrl(), properties);
    }

    @Bean
    @Qualifier(WEATHER)
    public RestClient weatherRestClient(RestClient.Builder builder, OpenMeteoProperties properties) {
        return build(builder, properties.weatherBaseUrl(), properties);
    }

    private RestClient build(RestClient.Builder builder, String baseUrl, OpenMeteoProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.connectTimeout());
        requestFactory.setReadTimeout(properties.readTimeout());

        return builder.clone()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}
