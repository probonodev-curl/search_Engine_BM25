package com.example.searchengine.service;

import com.example.searchengine.dto.IndexDocumentRequest;
import com.example.searchengine.dto.IndexStatsDto;
import com.example.searchengine.dto.SearchResponseDto;
import com.example.searchengine.dto.SearchResultDto;
import com.example.searchengine.dto.TermInspectionDto;
import com.example.searchengine.engine.Bm25Scorer;
import com.example.searchengine.engine.Bm25Scorer.ScoredDocument;
import com.example.searchengine.engine.InvertedIndex;
import com.example.searchengine.engine.SnippetGenerator;
import com.example.searchengine.engine.TextAnalyzer;
import com.example.searchengine.model.DocumentEntity;
import com.example.searchengine.repository.DocumentRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service layer coordinating the SQL database (DocumentRepository)
 * and the in-memory search engine (InvertedIndex + Bm25Scorer).
 */
@Service
public class SearchEngineService {

    private final DocumentRepository documentRepository;
    private final TextAnalyzer textAnalyzer;
    private final InvertedIndex invertedIndex;
    private final Bm25Scorer bm25Scorer;
    private final SnippetGenerator snippetGenerator;

    public SearchEngineService(
            DocumentRepository documentRepository,
            TextAnalyzer textAnalyzer,
            InvertedIndex invertedIndex,
            Bm25Scorer bm25Scorer,
            SnippetGenerator snippetGenerator
    ) {
        this.documentRepository = documentRepository;
        this.textAnalyzer = textAnalyzer;
        this.invertedIndex = invertedIndex;
        this.bm25Scorer = bm25Scorer;
        this.snippetGenerator = snippetGenerator;
    }

    /**
     * Runs once after Spring creates this bean: loads any documents already saved
     * in the H2 database and builds the in-memory inverted index.
     */
    @PostConstruct
    public void rebuildIndexOnStartup() {
        invertedIndex.clear();
        List<DocumentEntity> allDocs = documentRepository.findAll();
        allDocs.forEach(invertedIndex::indexDocument);
    }

    @Transactional
    public DocumentEntity addDocument(IndexDocumentRequest request) {
        String cleanUrl = (request.url() == null || request.url().isBlank()) ? null : request.url().trim();
        String cleanCategory = (request.category() == null || request.category().isBlank())
                ? "general"
                : request.category().trim();

        DocumentEntity entity = new DocumentEntity(
                request.title().trim(),
                cleanUrl,
                cleanCategory,
                request.content().trim()
        );

        DocumentEntity saved = documentRepository.save(entity);
        invertedIndex.indexDocument(saved);
        return saved;
    }

    public List<DocumentEntity> getAllDocuments() {
        return documentRepository.findAll();
    }

    public Optional<DocumentEntity> getDocumentById(Long id) {
        return documentRepository.findById(id);
    }

    @Transactional
    public boolean deleteDocument(Long id) {
        if (!documentRepository.existsById(id)) {
            return false;
        }
        documentRepository.deleteById(id);
        invertedIndex.removeDocument(id);
        return true;
    }

    public SearchResponseDto search(String query, boolean explain, int limit) {
        long startNanos = System.nanoTime();
        List<String> queryTokens = textAnalyzer.analyze(query);

        List<SearchResultDto> results = invertedIndex.readSnapshot(snapshot -> {
            List<ScoredDocument> scored = bm25Scorer.score(queryTokens, snapshot, explain);
            return scored.stream()
                    .limit(Math.max(1, limit))
                    .map(hit -> new SearchResultDto(
                            hit.document().id(),
                            hit.document().title(),
                            hit.document().url(),
                            hit.document().category(),
                            snippetGenerator.generate(hit.document().content(), queryTokens),
                            hit.score(),
                            explain ? hit.explanation() : List.of()
                    ))
                    .toList();
        });

        double tookMs = Math.round(((System.nanoTime() - startNanos) / 1_000_000.0) * 100.0) / 100.0;
        return new SearchResponseDto(query == null ? "" : query, queryTokens, results.size(), tookMs, results);
    }

    public IndexStatsDto getIndexStats() {
        return invertedIndex.getStats();
    }

    public TermInspectionDto inspectTerm(String term) {
        return invertedIndex.inspectTerm(term);
    }
}
