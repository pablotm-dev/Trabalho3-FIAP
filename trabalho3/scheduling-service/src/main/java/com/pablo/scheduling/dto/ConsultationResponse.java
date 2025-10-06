package com.pablo.scheduling.dto;

import com.pablo.scheduling.model.Consultation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO for consultation response in GraphQL
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsultationResponse {
    
    private Consultation consultation;
    
    @Builder.Default
    private List<String> errors = new ArrayList<>();
    
    /**
     * Create a successful response with a consultation
     * @param consultation the consultation
     * @return a successful response
     */
    public static ConsultationResponse success(Consultation consultation) {
        return ConsultationResponse.builder()
                .consultation(consultation)
                .build();
    }
    
    /**
     * Create an error response
     * @param errorMessage the error message
     * @return an error response
     */
    public static ConsultationResponse error(String errorMessage) {
        return ConsultationResponse.builder()
                .errors(List.of(errorMessage))
                .build();
    }
    
    /**
     * Create an error response with multiple error messages
     * @param errors the error messages
     * @return an error response
     */
    public static ConsultationResponse errors(List<String> errors) {
        return ConsultationResponse.builder()
                .errors(errors)
                .build();
    }
}