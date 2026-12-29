package com.example.searchengine.dto;

import java.util.List;

public record TermInspectionDto(
        String rawTerm,
        String normalizedTerm,
        int documentFrequency,
        List<PostingEntry> postings
) {
    public record PostingEntry(
            Long documentId,
            String documentTitle,
            int titleFrequency,
            int bodyFrequency,
            List<Integer> bodyPositions
    ) {
    }
}
