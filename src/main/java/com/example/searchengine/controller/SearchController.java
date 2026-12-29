package com.example.searchengine.controller;

import com.example.searchengine.dto.IndexStatsDto;
import com.example.searchengine.dto.SearchResponseDto;
import com.example.searchengine.dto.TermInspectionDto;
import com.example.searchengine.service.SearchEngineService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller for running searches and inspecting the inverted index.
 */
@RestController
@RequestMapping("/api")
public class SearchController {

    private final SearchEngineService searchEngineService;

    public SearchController(SearchEngineService searchEngineService) {
        this.searchEngineService = searchEngineService;
    }

    /**
     * Example: GET /api/search?q=spring+boot&explain=true&limit=10
     */
    @GetMapping("/search")
    public SearchResponseDto search(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "true") boolean explain,
            @RequestParam(defaultValue = "20") int limit
    ) {
        return searchEngineService.search(q, explain, limit);
    }

    @GetMapping("/index/stats")
    public IndexStatsDto getStats() {
        return searchEngineService.getIndexStats();
    }

    @GetMapping("/index/terms/{term}")
    public TermInspectionDto inspectTerm(@PathVariable String term) {
        return searchEngineService.inspectTerm(term);
    }
}
