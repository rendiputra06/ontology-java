package com.quran.ontology.model;

import java.util.List;
import java.util.Set;

public class SearchResult {
    private QuranVerse verse;
    private double relevanceScore;
    private Set<String> matchedTerms;
    private Set<String> expandedTerms;
    private String matchType; // EXACT, SEMANTIC, TOPIC, LOCATION, PERSON

    public SearchResult() {}

    public SearchResult(QuranVerse verse, double relevanceScore, Set<String> matchedTerms, 
                       Set<String> expandedTerms, String matchType) {
        this.verse = verse;
        this.relevanceScore = relevanceScore;
        this.matchedTerms = matchedTerms;
        this.expandedTerms = expandedTerms;
        this.matchType = matchType;
    }

    // Getters and Setters
    public QuranVerse getVerse() { return verse; }
    public void setVerse(QuranVerse verse) { this.verse = verse; }

    public double getRelevanceScore() { return relevanceScore; }
    public void setRelevanceScore(double relevanceScore) { this.relevanceScore = relevanceScore; }

    public Set<String> getMatchedTerms() { return matchedTerms; }
    public void setMatchedTerms(Set<String> matchedTerms) { this.matchedTerms = matchedTerms; }

    public Set<String> getExpandedTerms() { return expandedTerms; }
    public void setExpandedTerms(Set<String> expandedTerms) { this.expandedTerms = expandedTerms; }

    public String getMatchType() { return matchType; }
    public void setMatchType(String matchType) { this.matchType = matchType; }
}

