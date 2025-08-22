package com.quran.ontology.service;

import com.quran.ontology.model.QuranVerse;
import com.quran.ontology.repository.QuranVerseRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * Service untuk memuat data Al-Qur'an dari sumber JSON eksternal
 * Menggantikan TanzilQuranService dengan sumber data yang lebih reliable
 */
@Service
public class QuranJsonService {
    
    @Autowired
    private QuranVerseRepository verseRepository;
    
    @Autowired
    private OntologyService ontologyService;
    
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // URL sumber data JSON
    private static final String QURAN_JSON_URL = "https://cdn.jsdelivr.net/npm/quran-json@3.1.2/dist/quran_en.json";
    
    /**
     * Memuat seluruh data Al-Qur'an dari sumber JSON
     */
    public void loadQuranFromJson() {
        System.out.println("Memulai pemuatan data Al-Qur'an dari JSON...");
        
        try {
            // Ambil data JSON dari URL
            String jsonResponse = restTemplate.getForObject(QURAN_JSON_URL, String.class);
            
            if (jsonResponse == null || jsonResponse.isEmpty()) {
                throw new RuntimeException("Gagal mengambil data dari URL: " + QURAN_JSON_URL);
            }
            
            // Parse JSON
            JsonNode chapters = objectMapper.readTree(jsonResponse);
            
            if (!chapters.isArray()) {
                throw new RuntimeException("Format JSON tidak valid - expected array");
            }
            
            int totalVersesLoaded = 0;
            List<QuranVerse> allVerses = new ArrayList<>();
            
            // Proses setiap surat
            for (JsonNode chapter : chapters) {
                List<QuranVerse> chapterVerses = processChapter(chapter);
                allVerses.addAll(chapterVerses);
                totalVersesLoaded += chapterVerses.size();
                
                System.out.println("Memuat surat " + chapter.get("id").asInt() + 
                                 ": " + chapter.get("translation").asText() + 
                                 " (" + chapterVerses.size() + " ayat)");
            }
            
            // Simpan semua ayat dalam batch
            if (!allVerses.isEmpty()) {
                verseRepository.saveAll(allVerses);
                System.out.println("Berhasil menyimpan " + totalVersesLoaded + " ayat ke database");
            }
            
            System.out.println("Selesai memuat data Al-Qur'an dari JSON");
            
        } catch (Exception e) {
            System.err.println("Error loading Quran from JSON: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Gagal memuat data Al-Qur'an", e);
        }
    }
    
    /**
     * Proses satu surat dari JSON
     */
    private List<QuranVerse> processChapter(JsonNode chapter) {
        List<QuranVerse> verses = new ArrayList<>();
        
        try {
            int chapterIndex = chapter.get("id").asInt();
            String arabicName = chapter.get("name").asText();
            String transliteration = chapter.get("transliteration").asText();
            String englishName = chapter.get("translation").asText();
            String revelationType = chapter.get("type").asText();
            int totalVerses = chapter.get("total_verses").asInt();
            
            JsonNode versesArray = chapter.get("verses");
            
            if (versesArray != null && versesArray.isArray()) {
                for (JsonNode verse : versesArray) {
                    int verseNumber = verse.get("id").asInt();
                    String arabicText = verse.get("text").asText();
                    String englishTranslation = verse.get("translation").asText();
                    
                    // Buat objek QuranVerse
                    QuranVerse quranVerse = new QuranVerse(
                        chapterIndex,
                        verseNumber,
                        arabicText,
                        englishTranslation,
                        "http://quranontology.com/Resource/quran" + chapterIndex + "_" + verseNumber
                    );
                    
                    // Set informasi surat
                    quranVerse.setChapterNameArabic(arabicName);
                    quranVerse.setChapterNameEnglish(englishName);
                    quranVerse.setTransliteration(transliteration);
                    quranVerse.setRevelationType(revelationType);
                    
                    // Enrich dengan data ontologi jika tersedia
                    enrichVerseWithOntologyData(quranVerse);
                    
                    verses.add(quranVerse);
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error processing chapter: " + e.getMessage());
        }
        
        return verses;
    }
    
    /**
     * Enrich ayat dengan data ontologi
     */
    private void enrichVerseWithOntologyData(QuranVerse verse) {
        try {
            if (ontologyService != null) {
                // Dapatkan konteks semantik dari ontologi
                String verseUri = verse.getOntologyUri();
                Map<String, Set<String>> semanticContext = ontologyService.getVerseSemanticContext(verseUri);
                
                if (semanticContext != null) {
                    verse.setTopics(semanticContext.getOrDefault("topics", new HashSet<>()));
                    verse.setLocations(semanticContext.getOrDefault("locations", new HashSet<>()));
                    verse.setPersons(semanticContext.getOrDefault("persons", new HashSet<>()));
                } else {
                    setDefaultEmptyContext(verse);
                }
            } else {
                setDefaultEmptyContext(verse);
            }
        } catch (Exception e) {
            // Jika terjadi error, set default empty context
            setDefaultEmptyContext(verse);
            System.err.println("Warning: Could not enrich verse " + 
                             verse.getChapterIndex() + ":" + verse.getVerseIndex() + 
                             " with ontology data: " + e.getMessage());
        }
    }
    
    /**
     * Set default empty context untuk ayat
     */
    private void setDefaultEmptyContext(QuranVerse verse) {
        verse.setTopics(new HashSet<>());
        verse.setLocations(new HashSet<>());
        verse.setPersons(new HashSet<>());
    }
    
    /**
     * Memuat surat tertentu berdasarkan index
     */
    public void loadSpecificChapter(int chapterIndex) {
        System.out.println("Memuat surat ke-" + chapterIndex + "...");
        
        try {
            String jsonResponse = restTemplate.getForObject(QURAN_JSON_URL, String.class);
            JsonNode chapters = objectMapper.readTree(jsonResponse);
            
            for (JsonNode chapter : chapters) {
                if (chapter.get("id").asInt() == chapterIndex) {
                    List<QuranVerse> verses = processChapter(chapter);
                    
                    if (!verses.isEmpty()) {
                        verseRepository.saveAll(verses);
                        System.out.println("Berhasil memuat surat " + chapterIndex + 
                                         " dengan " + verses.size() + " ayat");
                    }
                    return;
                }
            }
            
            System.err.println("Surat dengan index " + chapterIndex + " tidak ditemukan");
            
        } catch (Exception e) {
            System.err.println("Error loading chapter " + chapterIndex + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Mendapatkan progress pemuatan data
     */
    public Map<String, Object> getLoadingProgress() {
        Map<String, Object> progress = new HashMap<>();
        long totalVerses = verseRepository.count();
        
        progress.put("totalVerses", totalVerses);
        progress.put("expectedTotal", 6236); // Total ayat dalam Al-Qur'an
        progress.put("percentage", (totalVerses * 100.0) / 6236);
        progress.put("chaptersLoaded", verseRepository.findAll().stream()
            .mapToInt(QuranVerse::getChapterIndex)
            .distinct()
            .count());
        
        return progress;
    }
    
    /**
     * Cek apakah data sudah dimuat
     */
    public boolean isDataLoaded() {
        return verseRepository.count() > 0;
    }
    
    /**
     * Hapus semua data yang ada (untuk reload)
     */
    public void clearAllData() {
        System.out.println("Menghapus semua data Al-Qur'an yang ada...");
        verseRepository.deleteAll();
        System.out.println("Data berhasil dihapus");
    }
    
    /**
     * Reload data (hapus dan muat ulang)
     */
    public void reloadData() {
        clearAllData();
        loadQuranFromJson();
    }
}
