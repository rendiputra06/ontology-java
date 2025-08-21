package com.quran.ontology.model;

import java.util.List;
import java.util.Set;

public class SearchResponse {
    private List<SearchResult> results;
    private String originalQuery;
    private Set<String> expandedTerms;
    private int totalResults;
    private long searchTimeMs;

    public SearchResponse() {}

    public SearchResponse(List<SearchResult> results, String originalQuery, 
                         Set<String> expandedTerms, int totalResults, long searchTimeMs) {
        this.results = results;
        this.originalQuery = originalQuery;
        this.expandedTerms = expandedTerms;
        this.totalResults = totalResults;
        this.searchTimeMs = searchTimeMs;
    }

    // Getters and Setters
    public List<SearchResult> getResults() { return results; }
    public void setResults(List<SearchResult> results) { this.results = results; }

    public String getOriginalQuery() { return originalQuery; }
    public void setOriginalQuery(String originalQuery) { this.originalQuery = originalQuery; }

    public Set<String> getExpandedTerms() { return expandedTerms; }
    public void setExpandedTerms(Set<String> expandedTerms) { this.expandedTerms = expandedTerms; }

    public int getTotalResults() { return totalResults; }
    public void setTotalResults(int totalResults) { this.totalResults = totalResults; }

    public long getSearchTimeMs() { return searchTimeMs; }
    public void setSearchTimeMs(long searchTimeMs) { this.searchTimeMs = searchTimeMs; }
}
