package com.example.usermanager.dto;

import lombok.Data;
import lombok.Builder;
import java.time.LocalDateTime;

@Data
@Builder
public class DocumentDTO {
    private Long id;
    private String title;
    private String content;
    private Long userId;
    private LocalDateTime createdAt;
}