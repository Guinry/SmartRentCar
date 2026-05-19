package com.smartrentcar.dto.content;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ArticleCreateRequest {
    @NotBlank
    private String title;
    private String category = "ACTIVITY";
    private String summary;
    private String coverUrl;
}

