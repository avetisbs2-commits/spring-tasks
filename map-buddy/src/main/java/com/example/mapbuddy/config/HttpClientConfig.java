package com.example.mapbuddy.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * The RestClient for Geoapify.
 *
 * Spring Boot gives us a RestClient.Builder that already reads JSON with Jackson.
 * We add the base URL, the Accept header, and finite timeouts.
 * When a timeout happens, RestClient throws a ResourceAccessException
 * whose cause is a java.net.SocketTimeoutException.
 *
 * The API key is NOT added here. Sending it is part of your request (TODO 1 and TODO 4):
 * find in the documentation how Geoapify expects it.
 *
 * PROVIDED CODE - students do not need to change it.
 */
@Configuration
public class HttpClientConfig {

    public static final String GEOAPIFY = "geoapifyRestClient";

    @Bean(GEOAPIFY)
    public RestClient geoapifyRestClient(RestClient.Builder builder, GeoapifyProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.connectTimeout());
        requestFactory.setReadTimeout(properties.readTimeout());

        return builder.clone()
                .baseUrl(properties.baseUrl())
                .requestFactory(requestFactory)
                .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}
