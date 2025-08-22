package com.quran.ontology.service;

import com.quran.ontology.model.QuranVerse;
import com.quran.ontology.repository.QuranVerseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service untuk browsing dan navigasi Al-Quran
 */
@Service
public class QuranBrowsingService {
    
    @Autowired
    private QuranVerseRepository verseRepository;
    
    /**
     * Mendapatkan daftar semua surat
     */
    public List<ChapterSummary> getAllChapters() {
        List<QuranVerse> allVerses = verseRepository.findAll();
        
        Map<Integer, List<QuranVerse>> chapterGroups = allVerses.stream()
            .collect(Collectors.groupingBy(QuranVerse::getChapterIndex));
        
        return chapterGroups.entrySet().stream()
            .map(entry -> {
                int chapterIndex = entry.getKey();
                List<QuranVerse> verses = entry.getValue();
                QuranVerse firstVerse = verses.get(0);
                
                return new ChapterSummary(
                    chapterIndex,
                    firstVerse.getChapterNameArabic(),
                    firstVerse.getChapterNameEnglish(),
                    verses.size(),
                    getChapterRevelationType(chapterIndex)
                );
            })
            .sorted(Comparator.comparing(ChapterSummary::getIndex))
            .collect(Collectors.toList());
    }
    
    /**
     * Mendapatkan semua ayat dari surat tertentu
     */
    public ChapterDetail getChapterDetail(int chapterIndex) {
        List<QuranVerse> verses = verseRepository.findByChapter(chapterIndex);
        
        if (verses.isEmpty()) {
            return null;
        }
        
        QuranVerse firstVerse = verses.get(0);
        
        return new ChapterDetail(
            chapterIndex,
            firstVerse.getChapterNameArabic(),
            firstVerse.getChapterNameEnglish(),
            verses.size(),
            getChapterRevelationType(chapterIndex),
            verses
        );
    }
    
    /**
     * Mendapatkan ayat tertentu dengan konteks (ayat sebelum dan sesudah)
     */
    public VerseWithContext getVerseWithContext(int chapterIndex, int verseIndex, int contextSize) {
        QuranVerse targetVerse = verseRepository.findByChapterAndVerse(chapterIndex, verseIndex);
        
        if (targetVerse == null) {
            return null;
        }
        
        // Get verses before and after
        List<QuranVerse> chapterVerses = verseRepository.findByChapter(chapterIndex);
        
        List<QuranVerse> contextVerses = new ArrayList<>();
        int targetIndex = -1;
        
        for (int i = 0; i < chapterVerses.size(); i++) {
            if (chapterVerses.get(i).getVerseIndex() == verseIndex) {
                targetIndex = i;
                break;
            }
        }
        
        if (targetIndex != -1) {
            int start = Math.max(0, targetIndex - contextSize);
            int end = Math.min(chapterVerses.size(), targetIndex + contextSize + 1);
            contextVerses = chapterVerses.subList(start, end);
        }
        
        return new VerseWithContext(targetVerse, contextVerses, targetIndex);
    }
    
    /**
     * Navigasi ke ayat berikutnya
     */
    public QuranVerse getNextVerse(int chapterIndex, int verseIndex) {
        List<QuranVerse> chapterVerses = verseRepository.findByChapter(chapterIndex);
        
        // Cari ayat berikutnya dalam surat yang sama
        for (QuranVerse verse : chapterVerses) {
            if (verse.getVerseIndex() == verseIndex + 1) {
                return verse;
            }
        }
        
        // Jika tidak ada, cari ayat pertama dari surat berikutnya
        if (chapterIndex < 114) {
            List<QuranVerse> nextChapterVerses = verseRepository.findByChapter(chapterIndex + 1);
            if (!nextChapterVerses.isEmpty()) {
                return nextChapterVerses.get(0);
            }
        }
        
        return null;
    }
    
    /**
     * Navigasi ke ayat sebelumnya
     */
    public QuranVerse getPreviousVerse(int chapterIndex, int verseIndex) {
        List<QuranVerse> chapterVerses = verseRepository.findByChapter(chapterIndex);
        
        // Cari ayat sebelumnya dalam surat yang sama
        for (QuranVerse verse : chapterVerses) {
            if (verse.getVerseIndex() == verseIndex - 1) {
                return verse;
            }
        }
        
        // Jika tidak ada, cari ayat terakhir dari surat sebelumnya
        if (chapterIndex > 1) {
            List<QuranVerse> prevChapterVerses = verseRepository.findByChapter(chapterIndex - 1);
            if (!prevChapterVerses.isEmpty()) {
                return prevChapterVerses.get(prevChapterVerses.size() - 1);
            }
        }
        
        return null;
    }
    
    /**
     * Pencarian dalam surat tertentu
     */
    public List<QuranVerse> searchInChapter(int chapterIndex, String query) {
        List<QuranVerse> chapterVerses = verseRepository.findByChapter(chapterIndex);
        
        return chapterVerses.stream()
            .filter(verse -> 
                verse.getArabicText().toLowerCase().contains(query.toLowerCase()) ||
                verse.getEnglishTranslation().toLowerCase().contains(query.toLowerCase())
            )
            .collect(Collectors.toList());
    }
    
    /**
     * Mendapatkan ayat acak untuk "Verse of the Day"
     */
    public QuranVerse getRandomVerse() {
        long count = verseRepository.count();
        if (count == 0) return null;
        
        Random random = new Random();
        int randomIndex = random.nextInt((int) count);
        
        Pageable pageable = PageRequest.of(randomIndex, 1);
        Page<QuranVerse> versePage = verseRepository.findAll(pageable);
        
        return versePage.hasContent() ? versePage.getContent().get(0) : null;
    }
    
    /**
     * Mendapatkan statistik browsing
     */
    public BrowsingStatistics getBrowsingStatistics() {
        long totalVerses = verseRepository.count();
        long totalChapters = verseRepository.findAll().stream()
            .mapToInt(QuranVerse::getChapterIndex)
            .distinct()
            .count();
        
        // Hitung distribusi ayat per surat
        Map<Integer, Long> versesPerChapter = verseRepository.findAll().stream()
            .collect(Collectors.groupingBy(
                QuranVerse::getChapterIndex,
                Collectors.counting()
            ));
        
        return new BrowsingStatistics(totalVerses, totalChapters, versesPerChapter);
    }
    
    /**
     * Mendapatkan jenis wahyu surat (Makkiyah/Madaniyah)
     */
    private String getChapterRevelationType(int chapterIndex) {
        // Data jenis wahyu berdasarkan urutan surat
        Set<Integer> meccanChapters = Set.of(
            1, 6, 7, 10, 11, 12, 14, 15, 16, 17, 18, 19, 20, 21, 23, 25, 26, 27, 28, 29, 30,
            31, 32, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 46, 50, 51, 52, 53, 54,
            55, 56, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 84,
            85, 86, 87, 88, 89, 90, 91, 92, 93, 94, 95, 96, 97, 100, 101, 102, 103, 104, 105,
            106, 107, 108, 109, 111, 112, 113, 114
        );
        
        return meccanChapters.contains(chapterIndex) ? "Meccan" : "Medinan";
    }
    
    // Inner classes untuk response objects
    
    public static class ChapterSummary {
        private final int index;
        private final String arabicName;
        private final String englishName;
        private final int verseCount;
        private final String revelationType;
        
        public ChapterSummary(int index, String arabicName, String englishName, 
                             int verseCount, String revelationType) {
            this.index = index;
            this.arabicName = arabicName;
            this.englishName = englishName;
            this.verseCount = verseCount;
            this.revelationType = revelationType;
        }
        
        // Getters
        public int getIndex() { return index; }
        public String getArabicName() { return arabicName; }
        public String getEnglishName() { return englishName; }
        public int getVerseCount() { return verseCount; }
        public String getRevelationType() { return revelationType; }
    }
    
    public static class ChapterDetail {
        private final int index;
        private final String arabicName;
        private final String englishName;
        private final int verseCount;
        private final String revelationType;
        private final List<QuranVerse> verses;
        
        public ChapterDetail(int index, String arabicName, String englishName, 
                           int verseCount, String revelationType, List<QuranVerse> verses) {
            this.index = index;
            this.arabicName = arabicName;
            this.englishName = englishName;
            this.verseCount = verseCount;
            this.revelationType = revelationType;
            this.verses = verses;
        }
        
        // Getters
        public int getIndex() { return index; }
        public String getArabicName() { return arabicName; }
        public String getEnglishName() { return englishName; }
        public int getVerseCount() { return verseCount; }
        public String getRevelationType() { return revelationType; }
        public List<QuranVerse> getVerses() { return verses; }
    }
    
    public static class VerseWithContext {
        private final QuranVerse targetVerse;
        private final List<QuranVerse> contextVerses;
        private final int targetIndex;
        
        public VerseWithContext(QuranVerse targetVerse, List<QuranVerse> contextVerses, int targetIndex) {
            this.targetVerse = targetVerse;
            this.contextVerses = contextVerses;
            this.targetIndex = targetIndex;
        }
        
        // Getters
        public QuranVerse getTargetVerse() { return targetVerse; }
        public List<QuranVerse> getContextVerses() { return contextVerses; }
        public int getTargetIndex() { return targetIndex; }
    }
    
    public static class BrowsingStatistics {
        private final long totalVerses;
        private final long totalChapters;
        private final Map<Integer, Long> versesPerChapter;
        
        public BrowsingStatistics(long totalVerses, long totalChapters, Map<Integer, Long> versesPerChapter) {
            this.totalVerses = totalVerses;
            this.totalChapters = totalChapters;
            this.versesPerChapter = versesPerChapter;
        }
        
        // Getters
        public long getTotalVerses() { return totalVerses; }
        public long getTotalChapters() { return totalChapters; }
        public Map<Integer, Long> getVersesPerChapter() { return versesPerChapter; }
    }
}
