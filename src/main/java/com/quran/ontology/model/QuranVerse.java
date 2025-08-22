package com.quran.ontology.model;

import jakarta.persistence.*;
import java.util.Set;

@Entity
@Table(name = "quran_verses")
public class QuranVerse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "chapter_index", nullable = false)
    private Integer chapterIndex;

    @Column(name = "verse_index", nullable = false)
    private Integer verseIndex;

    @Column(name = "arabic_text", nullable = false, columnDefinition = "TEXT")
    private String arabicText;

    @Column(name = "english_translation", nullable = false, columnDefinition = "TEXT")
    private String englishTranslation;

    @Column(name = "chapter_name_arabic")
    private String chapterNameArabic;

    @Column(name = "chapter_name_english")
    private String chapterNameEnglish;

    @ElementCollection
    @CollectionTable(name = "verse_topics", joinColumns = @JoinColumn(name = "verse_id"))
    @Column(name = "topic")
    private Set<String> topics;

    @ElementCollection
    @CollectionTable(name = "verse_locations", joinColumns = @JoinColumn(name = "verse_id"))
    @Column(name = "location")
    private Set<String> locations;

    @ElementCollection
    @CollectionTable(name = "verse_persons", joinColumns = @JoinColumn(name = "verse_id"))
    @Column(name = "person")
    private Set<String> persons;

    @Column(name = "ontology_uri")
    private String ontologyUri;

    @Column(name = "transliteration")
    private String transliteration;

    @Column(name = "revelation_type")
    private String revelationType;

    // Constructors
    public QuranVerse() {}

    public QuranVerse(Integer chapterIndex, Integer verseIndex, String arabicText, 
                     String englishTranslation, String ontologyUri) {
        this.chapterIndex = chapterIndex;
        this.verseIndex = verseIndex;
        this.arabicText = arabicText;
        this.englishTranslation = englishTranslation;
        this.ontologyUri = ontologyUri;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getChapterIndex() { return chapterIndex; }
    public void setChapterIndex(Integer chapterIndex) { this.chapterIndex = chapterIndex; }

    public Integer getVerseIndex() { return verseIndex; }
    public void setVerseIndex(Integer verseIndex) { this.verseIndex = verseIndex; }

    public String getArabicText() { return arabicText; }
    public void setArabicText(String arabicText) { this.arabicText = arabicText; }

    public String getEnglishTranslation() { return englishTranslation; }
    public void setEnglishTranslation(String englishTranslation) { this.englishTranslation = englishTranslation; }

    public String getChapterNameArabic() { return chapterNameArabic; }
    public void setChapterNameArabic(String chapterNameArabic) { this.chapterNameArabic = chapterNameArabic; }

    public String getChapterNameEnglish() { return chapterNameEnglish; }
    public void setChapterNameEnglish(String chapterNameEnglish) { this.chapterNameEnglish = chapterNameEnglish; }

    public Set<String> getTopics() { return topics; }
    public void setTopics(Set<String> topics) { this.topics = topics; }

    public Set<String> getLocations() { return locations; }
    public void setLocations(Set<String> locations) { this.locations = locations; }

    public Set<String> getPersons() { return persons; }
    public void setPersons(Set<String> persons) { this.persons = persons; }

    public String getOntologyUri() { return ontologyUri; }
    public void setOntologyUri(String ontologyUri) { this.ontologyUri = ontologyUri; }

    public String getTransliteration() { return transliteration; }
    public void setTransliteration(String transliteration) { this.transliteration = transliteration; }

    public String getRevelationType() { return revelationType; }
    public void setRevelationType(String revelationType) { this.revelationType = revelationType; }

    public String getVerseReference() {
        return chapterIndex + ":" + verseIndex;
    }
}
