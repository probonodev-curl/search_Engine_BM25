package com.example.searchengine.controller;

import com.example.searchengine.dto.SearchResponseDto;
import com.example.searchengine.dto.SearchResultDto;
import com.example.searchengine.service.SearchEngineService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SearchController.class)
class SearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SearchEngineService searchEngineService;

    @Test
    void searchEndpointReturnsJsonResults() throws Exception {
        SearchResponseDto stubResponse = new SearchResponseDto(
                "spring",
                List.of("spring"),
                1,
                0.42,
                List.of(new SearchResultDto(
                        1L,
                        "Spring Boot Guide",
                        "https://example.local/spring",
                        "backend",
                        "<mark>Spring</mark> Boot Guide",
                        1.85,
                        List.of()
                ))
        );

        when(searchEngineService.search("spring", true, 20)).thenReturn(stubResponse);

        mockMvc.perform(get("/api/search").param("q", "spring"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.query").value("spring"))
                .andExpect(jsonPath("$.totalHits").value(1))
                .andExpect(jsonPath("$.results[0].title").value("Spring Boot Guide"));
    }
}
