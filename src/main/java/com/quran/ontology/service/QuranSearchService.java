package com.quran.ontology.service;

import com.quran.ontology.model.QuranVerse;
import com.quran.ontology.model.SearchResult;
import com.quran.ontology.model.SearchResponse;
import com.quran.ontology.repository.QuranVerseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class QuranSearchService {
    
    @Autowired
    private QuranVerseRepository verseRepository;
    
    @Autowired
    private OntologyService ontologyService;
    
    @Autowired
    private TanzilQuranService tanzilService;
    
    /**
     * Perform semantic search with ontology-based query expansion
     */
    public SearchResponse semanticSearch(String query, int maxResults) {
        long startTime = System.currentTimeMillis();
        
        // Expand query using ontology
        Set<String> expandedTerms = ontologyService.expandQuery(query);
        
        // Collect all search results with different match types
        Map<Long, SearchResult> allResults = new HashMap<>();
        
        // 1. Direct text search (highest priority)
        List<QuranVerse> directMatches = verseRepository.findByTextContaining(query);
        for (QuranVerse verse : directMatches) {
            SearchResult result = new SearchResult(verse, 1.0, 
                Set.of(query.toLowerCase()), Set.of(), "EXACT");
            allResults.put(verse.getId(), result);
        }
        
        // 2. Expanded term searches (medium priority)
        for (String expandedTerm : expandedTerms) {
            if (!expandedTerm.equals(query.toLowerCase())) {
                List<QuranVerse> expandedMatches = verseRepository.findByAnyFieldContaining(expandedTerm);
                for (QuranVerse verse : expandedMatches) {
                    if (!allResults.containsKey(verse.getId())) {
                        SearchResult result = new SearchResult(verse, 0.8, 
                            Set.of(expandedTerm), expandedTerms, "SEMANTIC");
                        allResults.put(verse.getId(), result);
                    } else {
                        // Update existing result with expanded terms
                        SearchResult existing = allResults.get(verse.getId());
                        existing.getMatchedTerms().add(expandedTerm);
                        existing.setExpandedTerms(expandedTerms);
                        existing.setRelevanceScore(Math.max(existing.getRelevanceScore(), 0.9));
                    }
                }
            }
        }
        
        // 3. Topic-based search
        Set<String> relatedTopics = ontologyService.findRelatedTopics(query);
        for (String topic : relatedTopics) {
            List<QuranVerse> topicMatches = verseRepository.findByTopicContaining(topic);
            for (QuranVerse verse : topicMatches) {
                if (!allResults.containsKey(verse.getId())) {
                    SearchResult result = new SearchResult(verse, 0.7, 
                        Set.of(topic), expandedTerms, "TOPIC");
                    allResults.put(verse.getId(), result);
                }
            }
        }
        
        // 4. Location-based search
        Set<String> relatedLocations = ontologyService.findRelatedLocations(query);
        for (String location : relatedLocations) {
            List<QuranVerse> locationMatches = verseRepository.findByLocationContaining(location);
            for (QuranVerse verse : locationMatches) {
                if (!allResults.containsKey(verse.getId())) {
                    SearchResult result = new SearchResult(verse, 0.6, 
                        Set.of(location), expandedTerms, "LOCATION");
                    allResults.put(verse.getId(), result);
                }
            }
        }
        
        // 5. Person-based search
        Set<String> relatedPersons = ontologyService.findRelatedPersons(query);
        for (String person : relatedPersons) {
            List<QuranVerse> personMatches = verseRepository.findByPersonContaining(person);
            for (QuranVerse verse : personMatches) {
                if (!allResults.containsKey(verse.getId())) {
                    SearchResult result = new SearchResult(verse, 0.6, 
                        Set.of(person), expandedTerms, "PERSON");
                    allResults.put(verse.getId(), result);
                }
            }
        }
        
        // Sort results by relevance score and limit
        List<SearchResult> sortedResults = allResults.values().stream()
            .sorted((a, b) -> Double.compare(b.getRelevanceScore(), a.getRelevanceScore()))
            .limit(maxResults)
            .collect(Collectors.toList());
        
        long endTime = System.currentTimeMillis();
        
        return new SearchResponse(sortedResults, query, expandedTerms, 
                                allResults.size(), endTime - startTime);
    }
    
    /**
     * Simple text-based search without ontology expansion
     */
    public SearchResponse simpleSearch(String query, int maxResults) {
        long startTime = System.currentTimeMillis();
        
        List<QuranVerse> verses = verseRepository.findByTextContaining(query);
        List<SearchResult> results = verses.stream()
            .limit(maxResults)
            .map(verse -> new SearchResult(verse, 1.0, Set.of(query.toLowerCase()), 
                                         Set.of(), "EXACT"))
            .collect(Collectors.toList());
        
        long endTime = System.currentTimeMillis();
        
        return new SearchResponse(results, query, Set.of(query.toLowerCase()), 
                                results.size(), endTime - startTime);
    }
    
    /**
     * Search by chapter
     */
    public List<QuranVerse> searchByChapter(int chapterIndex) {
        return verseRepository.findByChapter(chapterIndex);
    }
    
    /**
     * Get specific verse
     */
    public QuranVerse getVerse(int chapterIndex, int verseIndex) {
        return verseRepository.findByChapterAndVerse(chapterIndex, verseIndex);
    }
    
    /**
     * Enhanced semantic search with Tanzil integration
     */
    public SearchResponse enhancedSemanticSearch(String query, int maxResults, boolean includeTanzilData) {
        long startTime = System.currentTimeMillis();
        
        // Expand query using ontology
        Set<String> expandedTerms = ontologyService.expandQuery(query);
        
        // If Tanzil data is requested and not available, load it
        if (includeTanzilData && verseRepository.count() < 1000) {
            // Load sample chapters from Tanzil asynchronously
            tanzilService.loadChapterAsync(1); // Al-Fatihah
            tanzilService.loadChapterAsync(2); // Al-Baqarah (first 50 verses)
        }
        
        // Perform enhanced search with larger dataset
        return performEnhancedSearch(query, expandedTerms, maxResults, startTime);
    }
    
    /**
     * Perform enhanced search with ontology integration
     */
    private SearchResponse performEnhancedSearch(String query, Set<String> expandedTerms, 
                                               int maxResults, long startTime) {
        Map<Long, SearchResult> allResults = new HashMap<>();
        
        // 1. Direct text search (highest priority)
        List<QuranVerse> directMatches = verseRepository.findByTextContaining(query);
        for (QuranVerse verse : directMatches) {
            SearchResult result = new SearchResult(verse, 1.0, 
                Set.of(query.toLowerCase()), expandedTerms, "EXACT");
            allResults.put(verse.getId(), result);
        }
        
        // 2. Enhanced ontology-based search
        for (String expandedTerm : expandedTerms) {
            if (!expandedTerm.equals(query.toLowerCase())) {
                List<QuranVerse> expandedMatches = verseRepository.findByAnyFieldContaining(expandedTerm);
                for (QuranVerse verse : expandedMatches) {
                    if (!allResults.containsKey(verse.getId())) {
                        // Enrich verse with ontology data if not present
                        if (verse.getTopics() == null || verse.getTopics().isEmpty()) {
                            enrichVerseWithOntologyData(verse);
                        }
                        
                        SearchResult result = new SearchResult(verse, 0.8, 
                            Set.of(expandedTerm), expandedTerms, "SEMANTIC");
                        allResults.put(verse.getId(), result);
                    }
                }
            }
        }
        
        // 3. Topic-based search with ontology
        Set<String> relatedTopics = ontologyService.findRelatedTopics(query);
        for (String topic : relatedTopics) {
            List<QuranVerse> topicMatches = verseRepository.findByTopicContaining(topic);
            for (QuranVerse verse : topicMatches) {
                if (!allResults.containsKey(verse.getId())) {
                    SearchResult result = new SearchResult(verse, 0.7, 
                        Set.of(topic), expandedTerms, "TOPIC");
                    allResults.put(verse.getId(), result);
                }
            }
        }
        
        // Sort and return results
        List<SearchResult> sortedResults = allResults.values().stream()
            .sorted((a, b) -> Double.compare(b.getRelevanceScore(), a.getRelevanceScore()))
            .limit(maxResults)
            .collect(Collectors.toList());
        
        long endTime = System.currentTimeMillis();
        return new SearchResponse(sortedResults, query, expandedTerms, 
                                allResults.size(), endTime - startTime);
    }
    
    /**
     * Enrich verse with ontology data
     */
    private void enrichVerseWithOntologyData(QuranVerse verse) {
        try {
            Map<String, Set<String>> semanticContext = 
                ontologyService.getVerseSemanticContext(verse.getOntologyUri());
            
            if (semanticContext != null) {
                verse.setTopics(semanticContext.getOrDefault("topics", new HashSet<>()));
                verse.setLocations(semanticContext.getOrDefault("locations", new HashSet<>()));
                verse.setPersons(semanticContext.getOrDefault("persons", new HashSet<>()));
                
                // Save enriched data
                verseRepository.save(verse);
            }
        } catch (Exception e) {
            System.err.println("Error enriching verse with ontology data: " + e.getMessage());
        }
    }
    
    /**
     * Get search suggestions based on ontology
     */
    public Set<String> getSearchSuggestions(String partialQuery) {
        Set<String> suggestions = new HashSet<>();
        
        // Add related topics
        suggestions.addAll(ontologyService.findRelatedTopics(partialQuery));
        
        // Add related locations
        suggestions.addAll(ontologyService.findRelatedLocations(partialQuery));
        
        // Add related persons
        suggestions.addAll(ontologyService.findRelatedPersons(partialQuery));
        
        return suggestions.stream()
            .filter(s -> s.toLowerCase().contains(partialQuery.toLowerCase()))
            .limit(10)
            .collect(Collectors.toSet());
    }
}
