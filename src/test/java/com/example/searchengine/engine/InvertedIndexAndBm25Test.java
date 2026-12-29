package com.example.searchengine.engine;

import com.example.searchengine.engine.Bm25Scorer.ScoredDocument;
import com.example.searchengine.model.DocumentEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class InvertedIndexAndBm25Test {

    private TextAnalyzer analyzer;
    private InvertedIndex index;
    private Bm25Scorer scorer;
    private SnippetGenerator snippetGenerator;

    @BeforeEach
    void setUp() {
        analyzer = new TextAnalyzer();
        index = new InvertedIndex(analyzer);
        scorer = new Bm25Scorer();
        snippetGenerator = new SnippetGenerator();
    }

    @Test
    void analyzerNormalizesCaseStripsPunctuationAndRemovesStopWords() {
        List<String> tokens = analyzer.analyze("The Spring Boot! is fast, and Java 27 rocks.");
        assertThat(tokens).containsExactly("spring", "boot", "fast", "java", "27", "rocks");
    }

    @Test
    void bm25RanksTitleMatchesAndFocusedDocsHigher() {
        DocumentEntity doc1 = doc(1L, "Introduction to Gardening", "Water plants daily. Sometimes people mention java coffee.");
        DocumentEntity doc2 = doc(2L, "Java Backend Search Engine", "Java powers fast Spring Boot search backends.");

        index.indexDocument(doc1);
        index.indexDocument(doc2);

        List<String> query = analyzer.analyze("java search");
        List<ScoredDocument> results = index.readSnapshot(snap -> scorer.score(query, snap, true));

        assertThat(results).hasSize(2);
        assertThat(results.get(0).document().id()).isEqualTo(2L);
        assertThat(results.get(0).score()).isGreaterThan(results.get(1).score());
        assertThat(results.get(0).explanation()).isNotEmpty();
    }

    @Test
    void removingDocumentRemovesItsPostingsFromIndex() {
        index.indexDocument(doc(10L, "UniqueTitle", "quantumcomputing is fascinating"));
        assertThat(index.inspectTerm("quantumcomputing").documentFrequency()).isEqualTo(1);

        index.removeDocument(10L);
        assertThat(index.inspectTerm("quantumcomputing").documentFrequency()).isZero();
        assertThat(index.getStats().totalDocuments()).isZero();
    }

    @Test
    void snippetGeneratorEscapesHtmlAndHighlightsMatches() {
        String snippet = snippetGenerator.generate(
                "Learn <script>alert(1)</script> Spring Boot today.",
                List.of("spring")
        );

        assertThat(snippet).contains("<mark>Spring</mark>");
        assertThat(snippet).contains("&lt;script&gt;");
        assertThat(snippet).doesNotContain("<script>");
    }

    private static DocumentEntity doc(Long id, String title, String content) {
        DocumentEntity entity = new DocumentEntity(title, null, "test", content);
        entity.setId(id);
        return entity;
    }
}
