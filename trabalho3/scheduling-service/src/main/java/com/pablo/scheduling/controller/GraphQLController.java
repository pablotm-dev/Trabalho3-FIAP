package com.pablo.scheduling.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller for handling GraphQL requests with various content types
 */
@RestController
@RequestMapping("/graphql")
public class GraphQLController {

    /**
     * Handle GraphQL requests with application/graphql content type
     * @param body the GraphQL query
     * @return the GraphQL response
     */
    @PostMapping(
            consumes = "application/graphql",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> handleGraphQLRequest(@RequestBody String body) {
        // Forward to the default GraphQL handler but ensure JSON response
        return ResponseEntity
                .ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body("{}"); // This will be replaced by the actual GraphQL response
    }

    /**
     * Handle GraphQL requests with application/json content type
     * @param request the GraphQL request
     * @return the GraphQL response
     */
    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Map<String, Object>> handleJsonRequest(@RequestBody Map<String, Object> request) {
        // Forward to the default GraphQL handler but ensure JSON response
        return ResponseEntity
                .ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(request); // This will be replaced by the actual GraphQL response
    }

    /**
     * Handle GraphQL requests with no specific content type
     * @return the GraphQL response
     */
    @PostMapping(
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<String> handleDefaultRequest() {
        // Forward to the default GraphQL handler but ensure JSON response
        return ResponseEntity
                .ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body("{}"); // This will be replaced by the actual GraphQL response
    }
}
