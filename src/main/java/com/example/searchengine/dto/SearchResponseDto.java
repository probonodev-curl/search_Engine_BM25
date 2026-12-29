package com.example.searchengine.dto;

import java.util.List;

/**
 * Top-level response returned by GET /api/search.
 */
public record SearchResponseDto(
        String query,
        List<String> analyzedTokens,
        int totalHits,
        double tookMs,
        List<SearchResultDto> results
) {
}
