package com.quran.ontology.service;

import com.quran.ontology.model.QuranVerse;
import com.quran.ontology.model.SearchResult;
import com.quran.ontology.repository.QuranVerseRepository;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.*;
import org.apache.lucene.index.*;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.*;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.ByteBuffersDirectory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.util.*;

/**
 * Service untuk pencarian menggunakan Apache Lucene
 */
@Service
public class LuceneSearchService {
    
    @Autowired
    private QuranVerseRepository verseRepository;
    
    private Directory index;
    private IndexSearcher searcher;
    private StandardAnalyzer analyzer;
    
    @PostConstruct
    public void initializeLuceneIndex() {
        try {
            this.analyzer = new StandardAnalyzer();
            this.index = new ByteBuffersDirectory();
            
            // Build index dari data yang ada
            buildIndex();
            
            // Initialize searcher
            DirectoryReader reader = DirectoryReader.open(index);
            this.searcher = new IndexSearcher(reader);
            
            System.out.println("Lucene index initialized successfully");
            
        } catch (Exception e) {
            System.err.println("Error initializing Lucene index: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Build Lucene index dari data QuranVerse
     */
    private void buildIndex() throws IOException {
        IndexWriterConfig config = new IndexWriterConfig(analyzer);
        config.setOpenMode(IndexWriterConfig.OpenMode.CREATE);
        
        try (IndexWriter writer = new IndexWriter(index, config)) {
            List<QuranVerse> verses = verseRepository.findAll();
            
            for (QuranVerse verse : verses) {
                Document doc = new Document();
                
                // Field untuk ID (stored, not indexed)
                doc.add(new StoredField("verseId", verse.getId()));
                
                // Field untuk referensi ayat (stored and indexed)
                doc.add(new StringField("reference", 
                    verse.getChapterIndex() + ":" + verse.getVerseIndex(), 
                    Field.Store.YES));
                
                // Field untuk teks Arab (indexed and stored)
                doc.add(new TextField("arabic", verse.getArabicText(), Field.Store.YES));
                
                // Field untuk terjemahan Inggris (indexed and stored)
                doc.add(new TextField("english", verse.getEnglishTranslation(), Field.Store.YES));
                
                // Field untuk nama surat (indexed and stored)
                if (verse.getChapterNameEnglish() != null) {
                    doc.add(new TextField("chapterName", verse.getChapterNameEnglish(), Field.Store.YES));
                }
                
                // Field gabungan untuk pencarian umum (indexed, not stored)
                String combinedContent = verse.getArabicText() + " " + 
                                       verse.getEnglishTranslation() + " " +
                                       (verse.getChapterNameEnglish() != null ? verse.getChapterNameEnglish() : "");
                doc.add(new TextField("content", combinedContent, Field.Store.NO));
                
                // Field untuk topik (jika ada)
                if (verse.getTopics() != null) {
                    for (String topic : verse.getTopics()) {
                        doc.add(new TextField("topics", topic, Field.Store.YES));
                    }
                }
                
                // Field untuk lokasi (jika ada)
                if (verse.getLocations() != null) {
                    for (String location : verse.getLocations()) {
                        doc.add(new TextField("locations", location, Field.Store.YES));
                    }
                }
                
                // Field untuk orang (jika ada)
                if (verse.getPersons() != null) {
                    for (String person : verse.getPersons()) {
                        doc.add(new TextField("persons", person, Field.Store.YES));
                    }
                }
                
                writer.addDocument(doc);
            }
            
            writer.commit();
            System.out.println("Indexed " + verses.size() + " verses in Lucene");
        }
    }
    
    /**
     * Pencarian menggunakan Lucene
     */
    public List<SearchResult> search(String queryString, int maxResults) {
        List<SearchResult> results = new ArrayList<>();
        
        try {
            // Parse query
            QueryParser parser = new QueryParser("content", analyzer);
            Query query = parser.parse(queryString);
            
            // Execute search
            TopDocs topDocs = searcher.search(query, maxResults);
            
            for (ScoreDoc scoreDoc : topDocs.scoreDocs) {
                Document doc = searcher.doc(scoreDoc.doc);
                Long verseId = doc.getField("verseId").numericValue().longValue();
                
                // Get verse from database
                Optional<QuranVerse> verseOpt = verseRepository.findById(verseId);
                if (verseOpt.isPresent()) {
                    QuranVerse verse = verseOpt.get();
                    
                    SearchResult result = new SearchResult(
                        verse,
                        scoreDoc.score,
                        Set.of(queryString),
                        Set.of(queryString),
                        "LUCENE"
                    );
                    
                    results.add(result);
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error during Lucene search: " + e.getMessage());
        }
        
        return results;
    }
    
    /**
     * Pencarian dengan highlighting
     */
    public List<SearchResult> searchWithHighlighting(String queryString, int maxResults) {
        // Implementasi highlighting bisa ditambahkan di sini
        return search(queryString, maxResults);
    }
    
    /**
     * Pencarian berdasarkan field tertentu
     */
    public List<SearchResult> searchByField(String field, String queryString, int maxResults) {
        List<SearchResult> results = new ArrayList<>();
        
        try {
            QueryParser parser = new QueryParser(field, analyzer);
            Query query = parser.parse(queryString);
            
            TopDocs topDocs = searcher.search(query, maxResults);
            
            for (ScoreDoc scoreDoc : topDocs.scoreDocs) {
                Document doc = searcher.doc(scoreDoc.doc);
                Long verseId = doc.getField("verseId").numericValue().longValue();
                
                Optional<QuranVerse> verseOpt = verseRepository.findById(verseId);
                if (verseOpt.isPresent()) {
                    QuranVerse verse = verseOpt.get();
                    
                    SearchResult result = new SearchResult(
                        verse,
                        scoreDoc.score,
                        Set.of(queryString),
                        Set.of(queryString),
                        "LUCENE_" + field.toUpperCase()
                    );
                    
                    results.add(result);
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error during field-specific search: " + e.getMessage());
        }
        
        return results;
    }
    
    /**
     * Get search suggestions
     */
    public List<String> getSuggestions(String partialQuery) {
        List<String> suggestions = new ArrayList<>();
        
        try {
            // Implementasi sederhana untuk suggestions
            // Bisa diperluas dengan SpellChecker atau FuzzyQuery
            Query query = new PrefixQuery(new Term("content", partialQuery.toLowerCase()));
            TopDocs topDocs = searcher.search(query, 10);
            
            for (ScoreDoc scoreDoc : topDocs.scoreDocs) {
                Document doc = searcher.doc(scoreDoc.doc);
                String reference = doc.get("reference");
                if (reference != null && !suggestions.contains(reference)) {
                    suggestions.add(reference);
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error getting suggestions: " + e.getMessage());
        }
        
        return suggestions;
    }
    
    /**
     * Rebuild index (untuk refresh data)
     */
    public void rebuildIndex() {
        try {
            buildIndex();
            
            // Refresh searcher
            DirectoryReader newReader = DirectoryReader.openIfChanged((DirectoryReader) searcher.getIndexReader());
            if (newReader != null) {
                searcher = new IndexSearcher(newReader);
            }
            
            System.out.println("Lucene index rebuilt successfully");
            
        } catch (Exception e) {
            System.err.println("Error rebuilding index: " + e.getMessage());
        }
    }
}
