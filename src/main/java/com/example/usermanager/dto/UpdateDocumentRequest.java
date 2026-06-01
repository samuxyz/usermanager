package com.example.usermanager.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateDocumentRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String content;
}