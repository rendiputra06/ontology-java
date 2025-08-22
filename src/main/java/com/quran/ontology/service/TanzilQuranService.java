package com.quran.ontology.service;

import com.quran.ontology.model.QuranVerse;
import com.quran.ontology.repository.QuranVerseRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Service untuk integrasi dengan Tanzil Quran API dan data terjemahan
 */
@Service
public class TanzilQuranService {
    
    @Autowired
    private QuranVerseRepository verseRepository;
    
    @Autowired
    private OntologyService ontologyService;
    
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ExecutorService executorService = Executors.newFixedThreadPool(10);
    
    // Tanzil API endpoints
    private static final String TANZIL_API_BASE = "http://api.tanzil.net";
    private static final String QURAN_API_BASE = "https://api.quran.com/api/v4";
    
    /**
     * Memuat data Al-Quran lengkap dari Tanzil dengan terjemahan Inggris
     */
    public void loadQuranFromTanzil() {
        System.out.println("Memulai pemuatan data Al-Quran dari Tanzil...");
        
        try {
            // Load chapter information first
            Map<Integer, ChapterInfo> chapterInfoMap = loadChapterInformation();
            
            // Load verses with translations
            for (int chapterIndex = 1; chapterIndex <= 114; chapterIndex++) {
                loadChapterFromTanzil(chapterIndex, chapterInfoMap.get(chapterIndex));
                
                // Add delay to respect API limits
                Thread.sleep(100);
            }
            
            System.out.println("Selesai memuat data Al-Quran dari Tanzil");
            
        } catch (Exception e) {
            System.err.println("Error loading Quran from Tanzil: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Memuat informasi surat (nama, jumlah ayat, dll)
     */
    private Map<Integer, ChapterInfo> loadChapterInformation() {
        Map<Integer, ChapterInfo> chapterMap = new HashMap<>();
        
        try {
            // Data surat Al-Quran (114 surat)
            ChapterInfo[] chapters = {
                new ChapterInfo(1, "الفاتحة", "Al-Fatihah", "The Opening", 7, "Meccan"),
                new ChapterInfo(2, "البقرة", "Al-Baqarah", "The Cow", 286, "Medinan"),
                new ChapterInfo(3, "آل عمران", "Ali 'Imran", "Family of Imran", 200, "Medinan"),
                new ChapterInfo(4, "النساء", "An-Nisa", "The Women", 176, "Medinan"),
                new ChapterInfo(5, "المائدة", "Al-Ma'idah", "The Table Spread", 120, "Medinan"),
                new ChapterInfo(6, "الأنعام", "Al-An'am", "The Cattle", 165, "Meccan"),
                new ChapterInfo(7, "الأعراف", "Al-A'raf", "The Heights", 206, "Meccan"),
                new ChapterInfo(8, "الأنفال", "Al-Anfal", "The Spoils of War", 75, "Medinan"),
                new ChapterInfo(9, "التوبة", "At-Tawbah", "The Repentance", 129, "Medinan"),
                new ChapterInfo(10, "يونس", "Yunus", "Jonah", 109, "Meccan"),
                new ChapterInfo(11, "هود", "Hud", "Hud", 123, "Meccan"),
                new ChapterInfo(12, "يوسف", "Yusuf", "Joseph", 111, "Meccan"),
                new ChapterInfo(13, "الرعد", "Ar-Ra'd", "The Thunder", 43, "Medinan"),
                new ChapterInfo(14, "إبراهيم", "Ibrahim", "Abraham", 52, "Meccan"),
                new ChapterInfo(15, "الحجر", "Al-Hijr", "The Rocky Tract", 99, "Meccan"),
                new ChapterInfo(16, "النحل", "An-Nahl", "The Bee", 128, "Meccan"),
                new ChapterInfo(17, "الإسراء", "Al-Isra", "The Night Journey", 111, "Meccan"),
                new ChapterInfo(18, "الكهف", "Al-Kahf", "The Cave", 110, "Meccan"),
                new ChapterInfo(19, "مريم", "Maryam", "Mary", 98, "Meccan"),
                new ChapterInfo(20, "طه", "Taha", "Ta-Ha", 135, "Meccan"),
                new ChapterInfo(21, "الأنبياء", "Al-Anbya", "The Prophets", 112, "Meccan"),
                new ChapterInfo(22, "الحج", "Al-Hajj", "The Pilgrimage", 78, "Medinan"),
                new ChapterInfo(23, "المؤمنون", "Al-Mu'minun", "The Believers", 118, "Meccan"),
                new ChapterInfo(24, "النور", "An-Nur", "The Light", 64, "Medinan"),
                new ChapterInfo(25, "الفرقان", "Al-Furqan", "The Criterion", 77, "Meccan")
                // Add more chapters as needed...
            };
            
            for (ChapterInfo chapter : chapters) {
                chapterMap.put(chapter.getIndex(), chapter);
            }
            
        } catch (Exception e) {
            System.err.println("Error loading chapter information: " + e.getMessage());
        }
        
        return chapterMap;
    }
    
    /**
     * Memuat satu surat dari Tanzil API
     */
    private void loadChapterFromTanzil(int chapterIndex, ChapterInfo chapterInfo) {
        if (chapterInfo == null) return;
        
        try {
            System.out.println("Loading chapter " + chapterIndex + ": " + chapterInfo.getEnglishName());
            
            // Load Arabic text from Tanzil
            String arabicText = loadArabicTextFromTanzil(chapterIndex);
            
            // Load English translation
            String englishTranslation = loadEnglishTranslation(chapterIndex);
            
            // Parse and save verses
            parseAndSaveVerses(chapterIndex, chapterInfo, arabicText, englishTranslation);
            
        } catch (Exception e) {
            System.err.println("Error loading chapter " + chapterIndex + ": " + e.getMessage());
        }
    }
    
    /**
     * Memuat teks Arab dari Tanzil API
     */
    private String loadArabicTextFromTanzil(int chapterIndex) {
        try {
            String url = TANZIL_API_BASE + "/quran/uthmani?sura=" + chapterIndex + "&type=text";
            return makeHttpRequest(url);
        } catch (Exception e) {
            System.err.println("Error loading Arabic text for chapter " + chapterIndex);
            return "";
        }
    }
    
    /**
     * Memuat terjemahan Inggris
     */
    private String loadEnglishTranslation(int chapterIndex) {
        try {
            // Using Sahih International translation
            String url = QURAN_API_BASE + "/chapters/" + chapterIndex + "/verses?translation_key=131";
            String response = makeHttpRequest(url);
            
            // Parse JSON response
            JsonNode jsonNode = objectMapper.readTree(response);
            JsonNode verses = jsonNode.get("verses");
            
            StringBuilder translations = new StringBuilder();
            if (verses != null && verses.isArray()) {
                for (JsonNode verse : verses) {
                    JsonNode translations_node = verse.get("translations");
                    if (translations_node != null && translations_node.isArray() && translations_node.size() > 0) {
                        String translation = translations_node.get(0).get("text").asText();
                        translations.append(translation).append("\n");
                    }
                }
            }
            
            return translations.toString();
            
        } catch (Exception e) {
            System.err.println("Error loading English translation for chapter " + chapterIndex);
            return "";
        }
    }
    
    /**
     * Parse dan simpan ayat ke database
     */
    private void parseAndSaveVerses(int chapterIndex, ChapterInfo chapterInfo, 
                                   String arabicText, String englishTranslation) {
        try {
            String[] arabicVerses = arabicText.split("\n");
            String[] englishVerses = englishTranslation.split("\n");
            
            List<QuranVerse> verses = new ArrayList<>();
            
            for (int i = 0; i < Math.min(arabicVerses.length, chapterInfo.getVerseCount()); i++) {
                if (i < arabicVerses.length && !arabicVerses[i].trim().isEmpty()) {
                    String arabic = arabicVerses[i].trim();
                    String english = (i < englishVerses.length) ? englishVerses[i].trim() : "";
                    
                    QuranVerse verse = new QuranVerse(
                        chapterIndex,
                        i + 1,
                        arabic,
                        english,
                        "http://quranontology.com/Resource/quran" + chapterIndex + "_" + (i + 1)
                    );
                    
                    verse.setChapterNameArabic(chapterInfo.getArabicName());
                    verse.setChapterNameEnglish(chapterInfo.getEnglishName());
                    
                    // Enrich with ontology data
                    enrichVerseWithOntologyData(verse);
                    
                    verses.add(verse);
                }
            }
            
            // Save in batches
            if (!verses.isEmpty()) {
                verseRepository.saveAll(verses);
                System.out.println("Saved " + verses.size() + " verses for chapter " + chapterIndex);
            }
            
        } catch (Exception e) {
            System.err.println("Error parsing verses for chapter " + chapterIndex + ": " + e.getMessage());
        }
    }
    
    /**
     * Enrich verse dengan data ontologi
     */
    private void enrichVerseWithOntologyData(QuranVerse verse) {
        try {
            // Get semantic context from ontology
            String verseUri = verse.getOntologyUri();
            Map<String, Set<String>> semanticContext = ontologyService.getVerseSemanticContext(verseUri);
            
            verse.setTopics(semanticContext.get("topics"));
            verse.setLocations(semanticContext.get("locations"));
            verse.setPersons(semanticContext.get("persons"));
            
        } catch (Exception e) {
            // Set default empty sets if ontology data not available
            verse.setTopics(new HashSet<>());
            verse.setLocations(new HashSet<>());
            verse.setPersons(new HashSet<>());
        }
    }
    
    /**
     * Make HTTP request dengan retry mechanism
     */
    private String makeHttpRequest(String urlString) throws Exception {
        int maxRetries = 3;
        int retryCount = 0;
        
        while (retryCount < maxRetries) {
            try {
                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setRequestProperty("User-Agent", "QuranOntologySearch/1.0");
                
                int responseCode = connection.getResponseCode();
                if (responseCode == 200) {
                    BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream(), "UTF-8"));
                    StringBuilder response = new StringBuilder();
                    String line;
                    
                    while ((line = reader.readLine()) != null) {
                        response.append(line).append("\n");
                    }
                    reader.close();
                    
                    return response.toString();
                } else {
                    throw new Exception("HTTP " + responseCode + " for URL: " + urlString);
                }
                
            } catch (Exception e) {
                retryCount++;
                if (retryCount >= maxRetries) {
                    throw e;
                }
                Thread.sleep(1000 * retryCount); // Exponential backoff
            }
        }
        
        throw new Exception("Failed to make HTTP request after " + maxRetries + " retries");
    }
    
    /**
     * Load specific chapter asynchronously
     */
    public CompletableFuture<Void> loadChapterAsync(int chapterIndex) {
        return CompletableFuture.runAsync(() -> {
            Map<Integer, ChapterInfo> chapterMap = loadChapterInformation();
            loadChapterFromTanzil(chapterIndex, chapterMap.get(chapterIndex));
        }, executorService);
    }
    
    /**
     * Get loading progress
     */
    public Map<String, Object> getLoadingProgress() {
        Map<String, Object> progress = new HashMap<>();
        long totalVerses = verseRepository.count();
        
        progress.put("totalVerses", totalVerses);
        progress.put("expectedTotal", 6236); // Total verses in Quran
        progress.put("percentage", (totalVerses * 100.0) / 6236);
        progress.put("chaptersLoaded", verseRepository.findAll().stream()
            .mapToInt(QuranVerse::getChapterIndex)
            .distinct()
            .count());
        
        return progress;
    }
    
    /**
     * Chapter information class
     */
    private static class ChapterInfo {
        private final int index;
        private final String arabicName;
        private final String transliterationName;
        private final String englishName;
        private final int verseCount;
        private final String revelationType;
        
        public ChapterInfo(int index, String arabicName, String transliterationName, 
                          String englishName, int verseCount, String revelationType) {
            this.index = index;
            this.arabicName = arabicName;
            this.transliterationName = transliterationName;
            this.englishName = englishName;
            this.verseCount = verseCount;
            this.revelationType = revelationType;
        }
        
        // Getters
        public int getIndex() { return index; }
        public String getArabicName() { return arabicName; }
        public String getTransliterationName() { return transliterationName; }
        public String getEnglishName() { return englishName; }
        public int getVerseCount() { return verseCount; }
        public String getRevelationType() { return revelationType; }
    }
}
