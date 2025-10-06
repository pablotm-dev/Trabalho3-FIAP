package com.pablo.scheduling.config;

import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.AbstractHttpMessageConverter;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Custom HttpMessageConverter for handling GraphQL requests
 */
@Component
public class GraphQLHttpMessageConverter extends AbstractHttpMessageConverter<Map<String, Object>> {

    /**
     * Constructor that sets the supported media types
     */
    public GraphQLHttpMessageConverter() {
        super(MediaType.APPLICATION_JSON, new MediaType("application", "graphql"));
    }

    /**
     * Check if the class is supported
     * @param clazz the class to check
     * @return true if the class is Map
     */
    @Override
    protected boolean supports(Class<?> clazz) {
        return Map.class.isAssignableFrom(clazz);
    }

    /**
     * Read the HTTP message and convert it to a Map
     * @param clazz the class to convert to
     * @param inputMessage the HTTP input message
     * @return a Map containing the GraphQL query
     * @throws HttpMessageNotReadableException if the message cannot be read
     */
    @Override
    protected Map<String, Object> readInternal(Class<? extends Map<String, Object>> clazz, HttpInputMessage inputMessage) 
            throws IOException, HttpMessageNotReadableException {

        MediaType contentType = inputMessage.getHeaders().getContentType();

        // Handle application/graphql content type
        if (contentType != null && contentType.isCompatibleWith(new MediaType("application", "graphql"))) {
            String query = toString(inputMessage.getBody());
            Map<String, Object> result = new HashMap<>();
            result.put("query", query);
            return result;
        }

        // For other content types, let Spring handle it
        return Collections.emptyMap();
    }

    /**
     * Write the Map to the HTTP message
     * @param map the Map to write
     * @param outputMessage the HTTP output message
     * @throws HttpMessageNotWritableException if the message cannot be written
     */
    @Override
    protected void writeInternal(Map<String, Object> map, HttpOutputMessage outputMessage) 
            throws IOException, HttpMessageNotWritableException {
        // Set content type to application/json for the response
        outputMessage.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        // Use Jackson to serialize the map to JSON
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            mapper.writeValue(outputMessage.getBody(), map);
        } catch (Exception e) {
            throw new HttpMessageNotWritableException("Error writing JSON output", e);
        }
    }

    /**
     * Convert an InputStream to a String
     * @param inputStream the InputStream to convert
     * @return the String representation of the InputStream
     */
    private String toString(InputStream inputStream) {
        try (Scanner scanner = new Scanner(inputStream, StandardCharsets.UTF_8.name())) {
            return scanner.useDelimiter("\\A").next();
        } catch (Exception e) {
            return "";
        }
    }
}
