package com.example.searchengine.dto;

import java.util.List;

/**
 * Single ranked hit returned by GET /api/search.
 */
public record SearchResultDto(
        Long id,
        String title,
        String url,
        String category,
        String snippet,
        double score,
        List<TermScoreBreakdown> explanation
) {
    /**
     * Shows exactly how one query term contributed to the document's BM25 score.
     */
    public record TermScoreBreakdown(
            String term,
            int titleMatches,
            int bodyMatches,
            int documentFrequency,
            double idf,
            double bm25Contribution
    ) {
    }
}
