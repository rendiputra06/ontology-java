package com.quran.ontology.repository;

import com.quran.ontology.model.QuranVerse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuranVerseRepository extends JpaRepository<QuranVerse, Long> {
    
    @Query("SELECT v FROM QuranVerse v WHERE " +
           "LOWER(v.arabicText) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(v.englishTranslation) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<QuranVerse> findByTextContaining(@Param("searchTerm") String searchTerm);
    
    @Query("SELECT v FROM QuranVerse v WHERE v.chapterIndex = :chapterIndex")
    List<QuranVerse> findByChapter(@Param("chapterIndex") Integer chapterIndex);
    
    @Query("SELECT v FROM QuranVerse v WHERE v.chapterIndex = :chapterIndex AND v.verseIndex = :verseIndex")
    QuranVerse findByChapterAndVerse(@Param("chapterIndex") Integer chapterIndex, 
                                    @Param("verseIndex") Integer verseIndex);
    
    @Query("SELECT v FROM QuranVerse v JOIN v.topics t WHERE LOWER(t) LIKE LOWER(CONCAT('%', :topic, '%'))")
    List<QuranVerse> findByTopicContaining(@Param("topic") String topic);
    
    @Query("SELECT v FROM QuranVerse v JOIN v.locations l WHERE LOWER(l) LIKE LOWER(CONCAT('%', :location, '%'))")
    List<QuranVerse> findByLocationContaining(@Param("location") String location);
    
    @Query("SELECT v FROM QuranVerse v JOIN v.persons p WHERE LOWER(p) LIKE LOWER(CONCAT('%', :person, '%'))")
    List<QuranVerse> findByPersonContaining(@Param("person") String person);
    
    @Query("SELECT DISTINCT v FROM QuranVerse v WHERE " +
           "LOWER(v.arabicText) LIKE LOWER(CONCAT('%', :term, '%')) OR " +
           "LOWER(v.englishTranslation) LIKE LOWER(CONCAT('%', :term, '%')) OR " +
           "EXISTS (SELECT 1 FROM v.topics t WHERE LOWER(t) LIKE LOWER(CONCAT('%', :term, '%'))) OR " +
           "EXISTS (SELECT 1 FROM v.locations l WHERE LOWER(l) LIKE LOWER(CONCAT('%', :term, '%'))) OR " +
           "EXISTS (SELECT 1 FROM v.persons p WHERE LOWER(p) LIKE LOWER(CONCAT('%', :term, '%')))")
    List<QuranVerse> findByAnyFieldContaining(@Param("term") String term);
}
