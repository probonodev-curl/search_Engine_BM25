package com.example.searchengine.controller;

import com.example.searchengine.dto.IndexDocumentRequest;
import com.example.searchengine.model.DocumentEntity;
import com.example.searchengine.service.SearchEngineService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST Controller for managing indexed documents (CRUD).
 *
 * Spring Boot automatically serializes returned Java objects/records to JSON
 * and deserializes incoming JSON request bodies into Java objects.
 */
@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final SearchEngineService searchEngineService;

    public DocumentController(SearchEngineService searchEngineService) {
        this.searchEngineService = searchEngineService;
    }

    @GetMapping
    public List<DocumentEntity> listDocuments() {
        return searchEngineService.getAllDocuments();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentEntity> getDocument(@PathVariable Long id) {
        return searchEngineService.getDocumentById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<DocumentEntity> createDocument(@Valid @RequestBody IndexDocumentRequest request) {
        DocumentEntity created = searchEngineService.addDocument(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long id) {
        boolean deleted = searchEngineService.deleteDocument(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
