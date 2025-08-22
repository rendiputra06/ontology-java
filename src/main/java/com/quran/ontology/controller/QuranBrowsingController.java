package com.quran.ontology.controller;

import com.quran.ontology.model.QuranVerse;
import com.quran.ontology.service.QuranBrowsingService;
import com.quran.ontology.service.TanzilQuranService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/browse")
@CrossOrigin(origins = "*")
public class QuranBrowsingController {
    
    @Autowired
    private QuranBrowsingService browsingService;
    
    @Autowired
    private TanzilQuranService tanzilService;
    
    /**
     * Mendapatkan daftar semua surat
     */
    @GetMapping("/chapters")
    public ResponseEntity<List<QuranBrowsingService.ChapterSummary>> getAllChapters() {
        List<QuranBrowsingService.ChapterSummary> chapters = browsingService.getAllChapters();
        return ResponseEntity.ok(chapters);
    }
    
    /**
     * Mendapatkan detail surat dengan semua ayat
     */
    @GetMapping("/chapters/{chapterIndex}")
    public ResponseEntity<QuranBrowsingService.ChapterDetail> getChapterDetail(
            @PathVariable int chapterIndex) {
        
        QuranBrowsingService.ChapterDetail chapterDetail = browsingService.getChapterDetail(chapterIndex);
        if (chapterDetail != null) {
            return ResponseEntity.ok(chapterDetail);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Mendapatkan ayat tertentu dengan konteks
     */
    @GetMapping("/verses/{chapterIndex}/{verseIndex}")
    public ResponseEntity<QuranBrowsingService.VerseWithContext> getVerseWithContext(
            @PathVariable int chapterIndex,
            @PathVariable int verseIndex,
            @RequestParam(defaultValue = "2") int contextSize) {
        
        QuranBrowsingService.VerseWithContext verseWithContext = 
            browsingService.getVerseWithContext(chapterIndex, verseIndex, contextSize);
        
        if (verseWithContext != null) {
            return ResponseEntity.ok(verseWithContext);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Navigasi ke ayat berikutnya
     */
    @GetMapping("/verses/{chapterIndex}/{verseIndex}/next")
    public ResponseEntity<QuranVerse> getNextVerse(
            @PathVariable int chapterIndex,
            @PathVariable int verseIndex) {
        
        QuranVerse nextVerse = browsingService.getNextVerse(chapterIndex, verseIndex);
        if (nextVerse != null) {
            return ResponseEntity.ok(nextVerse);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Navigasi ke ayat sebelumnya
     */
    @GetMapping("/verses/{chapterIndex}/{verseIndex}/previous")
    public ResponseEntity<QuranVerse> getPreviousVerse(
            @PathVariable int chapterIndex,
            @PathVariable int verseIndex) {
        
        QuranVerse previousVerse = browsingService.getPreviousVerse(chapterIndex, verseIndex);
        if (previousVerse != null) {
            return ResponseEntity.ok(previousVerse);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Pencarian dalam surat tertentu
     */
    @GetMapping("/chapters/{chapterIndex}/search")
    public ResponseEntity<List<QuranVerse>> searchInChapter(
            @PathVariable int chapterIndex,
            @RequestParam String query) {
        
        List<QuranVerse> results = browsingService.searchInChapter(chapterIndex, query);
        return ResponseEntity.ok(results);
    }
    
    /**
     * Mendapatkan ayat acak (Verse of the Day)
     */
    @GetMapping("/random")
    public ResponseEntity<QuranVerse> getRandomVerse() {
        QuranVerse randomVerse = browsingService.getRandomVerse();
        if (randomVerse != null) {
            return ResponseEntity.ok(randomVerse);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Mendapatkan statistik browsing
     */
    @GetMapping("/statistics")
    public ResponseEntity<QuranBrowsingService.BrowsingStatistics> getBrowsingStatistics() {
        QuranBrowsingService.BrowsingStatistics stats = browsingService.getBrowsingStatistics();
        return ResponseEntity.ok(stats);
    }
    
    /**
     * Load data dari Tanzil API
     */
    @PostMapping("/load/tanzil")
    public ResponseEntity<Map<String, String>> loadFromTanzil() {
        try {
            // Run asynchronously to avoid timeout
            CompletableFuture.runAsync(() -> tanzilService.loadQuranFromTanzil());
            
            return ResponseEntity.ok(Map.of(
                "status", "started",
                "message", "Loading Quran data from Tanzil API in background"
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                "status", "error",
                "message", e.getMessage()
            ));
        }
    }
    
    /**
     * Load surat tertentu dari Tanzil
     */
    @PostMapping("/load/tanzil/chapters/{chapterIndex}")
    public ResponseEntity<Map<String, String>> loadChapterFromTanzil(
            @PathVariable int chapterIndex) {
        
        try {
            tanzilService.loadChapterAsync(chapterIndex);
            
            return ResponseEntity.ok(Map.of(
                "status", "started",
                "message", "Loading chapter " + chapterIndex + " from Tanzil API"
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of(
                "status", "error",
                "message", e.getMessage()
            ));
        }
    }
    
    /**
     * Mendapatkan progress loading data
     */
    @GetMapping("/load/progress")
    public ResponseEntity<Map<String, Object>> getLoadingProgress() {
        Map<String, Object> progress = tanzilService.getLoadingProgress();
        return ResponseEntity.ok(progress);
    }
}
