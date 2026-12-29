package com.example.searchengine.engine;

import com.example.searchengine.dto.IndexStatsDto;
import com.example.searchengine.dto.TermInspectionDto;
import com.example.searchengine.model.DocumentEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;


@Component
public class InvertedIndex {

    private final TextAnalyzer analyzer;
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    private final Map<String, Map<Long, Posting>> index = new HashMap<>();
    private final Map<Long, IndexedDocument> documents = new HashMap<>();

    public InvertedIndex(TextAnalyzer analyzer) {
        this.analyzer = analyzer;
    }

    public void indexDocument(DocumentEntity entity) {
        List<String> titleTokens = analyzer.analyze(entity.getTitle());
        List<String> bodyTokens = analyzer.analyze(entity.getContent());

        lock.writeLock().lock();
        try {
            // If updating an existing document, remove its old postings first
            if (documents.containsKey(entity.getId())) {
                removeDocumentInternal(entity.getId());
            }

            IndexedDocument indexedDoc = new IndexedDocument(
                    entity.getId(),
                    entity.getTitle(),
                    entity.getUrl(),
                    entity.getCategory(),
                    entity.getContent(),
                    titleTokens.size(),
                    bodyTokens.size()
            );
            documents.put(entity.getId(), indexedDoc);

            for (String token : titleTokens) {
                Posting posting = getOrCreatePosting(token, entity.getId());
                posting.incrementTitleFrequency();
            }

            for (int pos = 0; pos < bodyTokens.size(); pos++) {
                String token = bodyTokens.get(pos);
                Posting posting = getOrCreatePosting(token, entity.getId());
                posting.addBodyOccurrence(pos);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void removeDocument(Long docId) {
        lock.writeLock().lock();
        try {
            removeDocumentInternal(docId);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void clear() {
        lock.writeLock().lock();
        try {
            index.clear();
            documents.clear();
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Executes a read operation under a consistent snapshot lock.
     */
    public <T> T readSnapshot(SnapshotReader<T> reader) {
        lock.readLock().lock();
        try {
            return reader.read(new IndexSnapshot(
                    Collections.unmodifiableMap(index),
                    Collections.unmodifiableMap(documents)
            ));
        } finally {
            lock.readLock().unlock();
        }
    }

    public IndexStatsDto getStats() {
        return readSnapshot(snapshot -> {
            int docCount = snapshot.documents().size();
            double avgDocLen = docCount == 0 ? 0.0 :
                    snapshot.documents().values().stream()
                            .mapToInt(IndexedDocument::effectiveLength)
                            .average()
                            .orElse(0.0);

            List<IndexStatsDto.TermSummary> topTerms = snapshot.index().entrySet().stream()
                    .map(entry -> {
                        int df = entry.getValue().size();
                        int totalOcc = entry.getValue().values().stream()
                                .mapToInt(p -> p.titleFrequency() + p.bodyFrequency())
                                .sum();
                        return new IndexStatsDto.TermSummary(entry.getKey(), df, totalOcc);
                    })
                    .sorted(Comparator.comparingInt(IndexStatsDto.TermSummary::documentFrequency).reversed()
                            .thenComparingInt(IndexStatsDto.TermSummary::totalOccurrences).reversed()
                            .thenComparing(IndexStatsDto.TermSummary::term))
                    .limit(20)
                    .toList();

            return new IndexStatsDto(docCount, snapshot.index().size(), round(avgDocLen), topTerms);
        });
    }

    public TermInspectionDto inspectTerm(String rawTerm) {
        String normalized = analyzer.normalizeSingleTerm(rawTerm);
        return readSnapshot(snapshot -> {
            if (normalized.isEmpty()) {
                return new TermInspectionDto(rawTerm, "", 0, List.of());
            }
            Map<Long, Posting> postings = snapshot.index().getOrDefault(normalized, Map.of());
            List<TermInspectionDto.PostingEntry> entries = postings.entrySet().stream()
                    .map(entry -> {
                        IndexedDocument doc = snapshot.documents().get(entry.getKey());
                        Posting p = entry.getValue();
                        return new TermInspectionDto.PostingEntry(
                                entry.getKey(),
                                doc != null ? doc.title() : "(unknown)",
                                p.titleFrequency(),
                                p.bodyFrequency(),
                                List.copyOf(p.bodyPositions())
                        );
                    })
                    .sorted(Comparator.comparingLong(TermInspectionDto.PostingEntry::documentId))
                    .toList();

            return new TermInspectionDto(rawTerm, normalized, entries.size(), entries);
        });
    }

    private Posting getOrCreatePosting(String term, Long docId) {
        return index
                .computeIfAbsent(term, k -> new HashMap<>())
                .computeIfAbsent(docId, k -> new Posting());
    }

    private void removeDocumentInternal(Long docId) {
        documents.remove(docId);
        List<String> emptyTerms = new ArrayList<>();
        for (Map.Entry<String, Map<Long, Posting>> entry : index.entrySet()) {
            entry.getValue().remove(docId);
            if (entry.getValue().isEmpty()) {
                emptyTerms.add(entry.getKey());
            }
        }
        emptyTerms.forEach(index::remove);
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    @FunctionalInterface
    public interface SnapshotReader<T> {
        T read(IndexSnapshot snapshot);
    }

    public record IndexSnapshot(
            Map<String, Map<Long, Posting>> index,
            Map<Long, IndexedDocument> documents
    ) {
    }

    public record IndexedDocument(
            Long id,
            String title,
            String url,
            String category,
            String content,
            int titleTokenCount,
            int bodyTokenCount
    ) {
        public int effectiveLength() {
            return Math.max(1, titleTokenCount + bodyTokenCount);
        }
    }

    public static final class Posting {
        private int titleFrequency = 0;
        private int bodyFrequency = 0;
        private final List<Integer> bodyPositions = new ArrayList<>();

        public void incrementTitleFrequency() {
            this.titleFrequency++;
        }

        public void addBodyOccurrence(int position) {
            this.bodyFrequency++;
            this.bodyPositions.add(position);
        }

        public int titleFrequency() {
            return titleFrequency;
        }

        public int bodyFrequency() {
            return bodyFrequency;
        }

        public List<Integer> bodyPositions() {
            return bodyPositions;
        }
    }
}
