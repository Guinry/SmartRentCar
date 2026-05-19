package com.smartrentcar.dto.content;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FaqCreateRequest {
    @NotBlank
    private String question;
    @NotBlank
    private String answer;
    private String category = "RENT";
    private Integer sortOrder = 0;
}

