package com.quran.ontology.controller;

import com.quran.ontology.model.QuranVerse;
import com.quran.ontology.model.SearchResponse;
import com.quran.ontology.service.QuranSearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/search")
@CrossOrigin(origins = "*")
public class QuranSearchController {
    
    @Autowired
    private QuranSearchService searchService;
    
    /**
     * Semantic search with ontology-based query expansion
     */
    @GetMapping("/semantic")
    public ResponseEntity<SearchResponse> semanticSearch(
            @RequestParam String query,
            @RequestParam(defaultValue = "20") int maxResults) {
        
        SearchResponse response = searchService.semanticSearch(query, maxResults);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Enhanced semantic search with Tanzil integration
     */
    @GetMapping("/enhanced")
    public ResponseEntity<SearchResponse> enhancedSemanticSearch(
            @RequestParam String query,
            @RequestParam(defaultValue = "20") int maxResults,
            @RequestParam(defaultValue = "true") boolean includeTanzilData) {
        
        SearchResponse response = searchService.enhancedSemanticSearch(query, maxResults, includeTanzilData);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Simple text-based search
     */
    @GetMapping("/simple")
    public ResponseEntity<SearchResponse> simpleSearch(
            @RequestParam String query,
            @RequestParam(defaultValue = "20") int maxResults) {
        
        SearchResponse response = searchService.simpleSearch(query, maxResults);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Search by chapter
     */
    @GetMapping("/chapter/{chapterIndex}")
    public ResponseEntity<List<QuranVerse>> searchByChapter(
            @PathVariable int chapterIndex) {
        
        List<QuranVerse> verses = searchService.searchByChapter(chapterIndex);
        return ResponseEntity.ok(verses);
    }
    
    /**
     * Get specific verse
     */
    @GetMapping("/verse/{chapterIndex}/{verseIndex}")
    public ResponseEntity<QuranVerse> getVerse(
            @PathVariable int chapterIndex,
            @PathVariable int verseIndex) {
        
        QuranVerse verse = searchService.getVerse(chapterIndex, verseIndex);
        if (verse != null) {
            return ResponseEntity.ok(verse);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Get search suggestions
     */
    @GetMapping("/suggestions")
    public ResponseEntity<Set<String>> getSearchSuggestions(
            @RequestParam String query) {
        
        Set<String> suggestions = searchService.getSearchSuggestions(query);
        return ResponseEntity.ok(suggestions);
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Quran Search API is running");
    }
}
