package com.example.searchengine;

import com.example.searchengine.dto.IndexDocumentRequest;
import com.example.searchengine.dto.SearchResponseDto;
import com.example.searchengine.service.SearchEngineService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:integrationtest;DB_CLOSE_DELAY=-1"
})
class SearchEngineIntegrationTest {

    @Autowired
    private SearchEngineService searchEngineService;

    @Test
    void contextLoadsSeedsStarterDocsAndIndexesNewDocuments() {
        // DataSeeder should have populated the 8 starter documents on startup
        assertThat(searchEngineService.getAllDocuments()).hasSize(8);

        SearchResponseDto initialSearch = searchEngineService.search("inverted index", true, 10);
        assertThat(initialSearch.totalHits()).isGreaterThan(0);
        assertThat(initialSearch.results().getFirst().title()).contains("Inverted Index");

        // Add a brand-new document and confirm it is immediately searchable
        var created = searchEngineService.addDocument(new IndexDocumentRequest(
                "ZebraSearch Integration",
                "https://example.local/zebra",
                "test",
                "ZebraSearch verifies end-to-end persistence and indexing."
        ));

        SearchResponseDto customSearch = searchEngineService.search("zebrasearch", false, 10);
        assertThat(customSearch.totalHits()).isEqualTo(1);
        assertThat(customSearch.results().getFirst().id()).isEqualTo(created.getId());
    }
}
