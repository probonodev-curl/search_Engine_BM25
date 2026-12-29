package com.example.searchengine.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body for adding a new document to the search engine.
 */
public record IndexDocumentRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 300, message = "Title must be at most 300 characters")
        String title,

        @Size(max = 500, message = "URL must be at most 500 characters")
        String url,

        @Size(max = 100, message = "Category must be at most 100 characters")
        String category,

        @NotBlank(message = "Content is required")
        String content
) {
}
