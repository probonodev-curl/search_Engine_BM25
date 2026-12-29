package com.example.searchengine.dto;

import java.util.List;

/**
 * High-level view of the inverted index for learning and debugging.
 */
public record IndexStatsDto(
        int totalDocuments,
        int uniqueTerms,
        double averageDocumentLength,
        List<TermSummary> topTerms
) {
    public record TermSummary(String term, int documentFrequency, int totalOccurrences) {
    }
}
