package com.example.searchengine.config;

import com.example.searchengine.dto.IndexDocumentRequest;
import com.example.searchengine.repository.DocumentRepository;
import com.example.searchengine.service.SearchEngineService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds sample educational documents on first startup when the database is empty.
 * This lets you test searching and BM25 ranking immediately after running the app.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final DocumentRepository documentRepository;
    private final SearchEngineService searchEngineService;

    public DataSeeder(DocumentRepository documentRepository, SearchEngineService searchEngineService) {
        this.documentRepository = documentRepository;
        this.searchEngineService = searchEngineService;
    }

    @Override
    public void run(String... args) {
        if (documentRepository.count() > 0) {
            return;
        }

        List<IndexDocumentRequest> starterDocs = List.of(
                new IndexDocumentRequest(
                        "How Spring Boot Request Lifecycle Works",
                        "https://example.local/spring-boot-lifecycle",
                        "backend",
                        "When a browser sends an HTTP request to a Spring Boot backend, the embedded Tomcat server receives it and hands it to DispatcherServlet. DispatcherServlet routes the URL to the matching @RestController method, which calls a @Service class containing business logic, which talks to a @Repository to read or write rows in a SQL database."
                ),
                new IndexDocumentRequest(
                        "What Is an Inverted Index in a Search Engine?",
                        "https://example.local/inverted-index",
                        "search",
                        "Instead of scanning every document from top to bottom on every query, a search engine builds an inverted index. An inverted index maps each normalized word to a postings list of document IDs, term frequencies, and word positions. That is why full-text search stays fast even across millions of pages."
                ),
                new IndexDocumentRequest(
                        "Understanding BM25 Relevance Ranking",
                        "https://example.local/bm25-ranking",
                        "search",
                        "BM25 improves on basic TF-IDF by saturating term frequency and normalizing for document length. Rare words across the corpus earn a higher inverse document frequency (IDF), while repeated occurrences in a short focused document score higher than casual mentions in a massive article."
                ),
                new IndexDocumentRequest(
                        "REST APIs and HTTP Status Codes for Beginners",
                        "https://example.local/rest-api-basics",
                        "backend",
                        "REST APIs expose resources over HTTP using standard methods: GET reads data, POST creates a new resource and returns 201 Created, PUT replaces data, and DELETE removes a resource with 204 No Content. JSON is the most common payload format between frontend JavaScript and Java Spring Boot."
                ),
                new IndexDocumentRequest(
                        "Spring Data JPA and Hibernate Explained",
                        "https://example.local/spring-data-jpa",
                        "database",
                        "Spring Data JPA lets Java developers map classes annotated with @Entity to relational database tables without writing repetitive JDBC boilerplate. Hibernate generates SQL queries behind the scenes while JpaRepository gives you save, findById, findAll, and deleteById out of the box."
                ),
                new IndexDocumentRequest(
                        "Text Tokenization and Stop Words in Search",
                        "https://example.local/tokenization-stopwords",
                        "search",
                        "Before indexing text, a search engine runs tokenization and normalization. Punctuation is stripped, uppercase letters become lowercase, and stop words such as the, is, and, or with are filtered out so the index stays compact and queries match regardless of capitalization."
                ),
                new IndexDocumentRequest(
                        "Java Records and Modern Backend DTOs",
                        "https://example.local/java-records-dto",
                        "java",
                        "Java records provide concise, immutable data carriers ideal for Data Transfer Objects (DTOs) in Spring Boot controllers. Using separate request and response DTOs protects your database @Entity models from exposing internal fields directly in REST API responses."
                ),
                new IndexDocumentRequest(
                        "H2 Embedded Database vs PostgreSQL in Production",
                        "https://example.local/h2-vs-postgres",
                        "database",
                        "H2 is a lightweight Java SQL database great for local learning, rapid prototyping, and automated tests because it runs inside the same JVM process. When deploying a backend to production with multiple servers or concurrent users, teams typically switch Spring datasource properties to PostgreSQL."
                )
        );

        starterDocs.forEach(searchEngineService::addDocument);
    }
}
