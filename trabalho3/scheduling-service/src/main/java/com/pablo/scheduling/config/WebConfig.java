package com.pablo.scheduling.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.ContentNegotiationConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Web configuration for the scheduling service
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final GraphQLHttpMessageConverter graphQLHttpMessageConverter;

    /**
     * Constructor that injects the GraphQLHttpMessageConverter
     * @param graphQLHttpMessageConverter the GraphQLHttpMessageConverter
     */
    public WebConfig(GraphQLHttpMessageConverter graphQLHttpMessageConverter) {
        this.graphQLHttpMessageConverter = graphQLHttpMessageConverter;
    }

    /**
     * Configure content negotiation to support application/json and application/graphql
     * @param configurer the ContentNegotiationConfigurer
     */
    @Override
    public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
        configurer
                .favorParameter(false)
                .ignoreAcceptHeader(false)
                .defaultContentType(MediaType.APPLICATION_JSON)
                .mediaType("json", MediaType.APPLICATION_JSON)
                .mediaType("graphql", MediaType.valueOf("application/graphql"));
    }

    /**
     * Extend message converters to support application/json and application/graphql
     * @param converters the list of HttpMessageConverter
     */
    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        // Add our custom GraphQL converter at the beginning of the list to give it priority
        // This ensures it's used before any other converters
        converters.add(0, graphQLHttpMessageConverter);
    }
}
