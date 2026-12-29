package com.example.searchengine.engine;

import com.example.searchengine.dto.SearchResultDto.TermScoreBreakdown;
import com.example.searchengine.engine.InvertedIndex.IndexSnapshot;
import com.example.searchengine.engine.InvertedIndex.IndexedDocument;
import com.example.searchengine.engine.InvertedIndex.Posting;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class Bm25Scorer {

    private static final double K1 = 1.5;
    private static final double B = 0.75;
    private static final double TITLE_WEIGHT = 2.5;

    public List<ScoredDocument> score(List<String> queryTokens, IndexSnapshot snapshot, boolean includeExplanation) {
        if (queryTokens.isEmpty() || snapshot.documents().isEmpty()) {
            return List.of();
        }

        int totalDocs = snapshot.documents().size();
        double avgDocLength = snapshot.documents().values().stream()
                .mapToInt(IndexedDocument::effectiveLength)
                .average()
                .orElse(1.0);

        // Deduplicate query terms while preserving query order
        Set<String> uniqueQueryTerms = new LinkedHashSet<>(queryTokens);

        Map<Long, Double> scoresByDoc = new HashMap<>();
        Map<Long, List<TermScoreBreakdown>> explanationsByDoc = new HashMap<>();

        for (String term : uniqueQueryTerms) {
            Map<Long, Posting> postings = snapshot.index().get(term);
            if (postings == null || postings.isEmpty()) {
                continue;
            }

            int df = postings.size();
            double idf = Math.log(1.0 + (totalDocs - df + 0.5) / (df + 0.5));

            for (Map.Entry<Long, Posting> entry : postings.entrySet()) {
                Long docId = entry.getKey();
                Posting posting = entry.getValue();
                IndexedDocument doc = snapshot.documents().get(docId);
                if (doc == null) {
                    continue;
                }

                double weightedTf = (posting.titleFrequency() * TITLE_WEIGHT) + posting.bodyFrequency();
                double docLenRatio = doc.effectiveLength() / Math.max(1.0, avgDocLength);
                double numerator = weightedTf * (K1 + 1.0);
                double denominator = weightedTf + K1 * (1.0 - B + B * docLenRatio);
                double termScore = idf * (numerator / denominator);

                scoresByDoc.merge(docId, termScore, Double::sum);

                if (includeExplanation) {
                    explanationsByDoc
                            .computeIfAbsent(docId, k -> new ArrayList<>())
                            .add(new TermScoreBreakdown(
                                    term,
                                    posting.titleFrequency(),
                                    posting.bodyFrequency(),
                                    df,
                                    round(idf),
                                    round(termScore)
                            ));
                }
            }
        }

        return scoresByDoc.entrySet().stream()
                .map(entry -> new ScoredDocument(
                        snapshot.documents().get(entry.getKey()),
                        round(entry.getValue()),
                        explanationsByDoc.getOrDefault(entry.getKey(), List.of())
                ))
                .sorted(Comparator.comparingDouble(ScoredDocument::score).reversed()
                        .thenComparing(s -> s.document().id()))
                .toList();
    }

    private static double round(double value) {
        return Math.round(value * 10000.0) / 10000.0;
    }

    public record ScoredDocument(
            IndexedDocument document,
            double score,
            List<TermScoreBreakdown> explanation
    ) {
    }
}
