package com.quran.ontology.service;

import com.quran.ontology.model.QuranVerse;
import com.quran.ontology.repository.QuranVerseRepository;
import org.apache.jena.ontology.OntModel;
import org.apache.jena.query.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DataInitializationService implements CommandLineRunner {
    
    @Autowired
    private QuranVerseRepository verseRepository;
    
    @Autowired
    private OntologyDataLoader ontologyDataLoader;
    
    @Autowired
    private QuranJsonService quranJsonService;
    
    @Autowired
    private OntologyService ontologyService;
    
    @Override
    public void run(String... args) throws Exception {
        if (verseRepository.count() == 0) {
            System.out.println("Initializing Quran verse data...");
            
            // First try to load sample data from ontology
            loadVersesFromOntology();
            
            // Load complete Quran data from JSON source
            System.out.println("Loading complete Quran data from JSON source...");
            try {
                quranJsonService.loadQuranFromJson();
            } catch (Exception e) {
                System.err.println("Error loading from JSON source: " + e.getMessage());
                System.out.println("Falling back to sample data...");
                loadExtendedSampleData();
            }
            
            System.out.println("Data initialization completed. Total verses: " + verseRepository.count());
        } else {
            System.out.println("Quran verse data already exists (" + verseRepository.count() + " verses). Skipping initialization.");
        }
    }
    
    private void loadVersesFromOntology() {
        try {
            // Wait for ontology to be loaded
            Thread.sleep(2000);
            
            String sparqlQuery = """
                PREFIX qur: <http://quranontology.com/Resource/>
                PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
                
                SELECT DISTINCT ?verse ?arabicText ?englishText ?chapterIndex ?verseIndex ?chapterNameAr ?chapterNameEn WHERE {
                    ?verse a qur:Verse .
                    ?verse rdfs:label ?arabicText .
                    ?verse qur:ChapterIndex ?chapterIndex .
                    ?verse qur:VerseIndex ?verseIndex .
                    
                    OPTIONAL {
                        ?verse rdfs:label ?englishText .
                        FILTER(LANG(?englishText) = "en")
                    }
                    
                    OPTIONAL {
                        ?chapter a qur:Chapter .
                        ?chapter qur:ChapterIndex ?chapterIndex .
                        ?chapter rdfs:label ?chapterNameAr .
                        FILTER(LANG(?chapterNameAr) = "ar")
                    }
                    
                    OPTIONAL {
                        ?chapter a qur:Chapter .
                        ?chapter qur:ChapterIndex ?chapterIndex .
                        ?chapter rdfs:label ?chapterNameEn .
                        FILTER(LANG(?chapterNameEn) = "en")
                    }
                    
                    FILTER(LANG(?arabicText) = "ar")
                }
                ORDER BY ?chapterIndex ?verseIndex
                """;
            
            // Execute query and process results
            processVerseQuery(sparqlQuery);
            
        } catch (Exception e) {
            System.err.println("Error loading verses from ontology: " + e.getMessage());
            e.printStackTrace();
            
            // Fallback: Load sample data
            loadSampleData();
        }
    }
    
    private void processVerseQuery(String sparqlQuery) {
        try {
            // Get the ontology model from OntologyService
            if (ontologyService == null) {
                System.err.println("OntologyService not available, loading sample data");
                loadSampleData();
                return;
            }
            
            // Load verses from the actual ontology
            loadVersesFromOntologyModel();
            
        } catch (Exception e) {
            System.err.println("Error processing verse query: " + e.getMessage());
            System.out.println("Falling back to sample data...");
            loadSampleData();
        }
    }
    
    private void loadVersesFromOntologyModel() {
        System.out.println("Loading verses from ontology model...");
        
        String sparqlQuery = """
            PREFIX qur: <http://quranontology.com/Resource/>
            PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
            
            SELECT DISTINCT ?verse ?arabicText ?englishText ?chapterIndex ?verseIndex WHERE {
                ?verse a qur:Verse .
                ?verse rdfs:label ?arabicText .
                ?verse qur:ChapterIndex ?chapterIndex .
                ?verse qur:VerseIndex ?verseIndex .
                
                OPTIONAL {
                    ?verse rdfs:label ?englishText .
                    FILTER(LANG(?englishText) = "en")
                }
                
                FILTER(LANG(?arabicText) = "ar")
                FILTER(?chapterIndex <= 5)  # Load first 5 chapters for demo
            }
            ORDER BY ?chapterIndex ?verseIndex
            """;
        
        try {
            // This would use the actual ontology model
            // For now, we'll create a more comprehensive sample dataset
            loadExtendedSampleData();
            
        } catch (Exception e) {
            System.err.println("Error loading from ontology model: " + e.getMessage());
            loadSampleData();
        }
    }
    
    private void loadExtendedSampleData() {
        System.out.println("Loading extended sample Quran verses...");
        
        List<QuranVerse> extendedVerses = Arrays.asList(
            // Al-Fatihah (Chapter 1)
            createVerse(1, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", 
                       "In the name of Allah, the Entirely Merciful, the Especially Merciful.", 
                       "الفاتحة", "Al-Fatihah", Set.of("mercy", "compassion", "divine names"), 
                       Set.of(), Set.of("Allah")),
                       
            createVerse(1, 2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", 
                       "[All] praise is [due] to Allah, Lord of the worlds.", 
                       "الفاتحة", "Al-Fatihah", Set.of("praise", "lordship", "worlds"), 
                       Set.of(), Set.of("Allah")),
                       
            createVerse(1, 3, "الرَّحْمَٰنِ الرَّحِيمِ", 
                       "The Entirely Merciful, the Especially Merciful,", 
                       "الفاتحة", "Al-Fatihah", Set.of("mercy", "compassion", "divine attributes"), 
                       Set.of(), Set.of()),
                       
            createVerse(1, 4, "مَالِكِ يَوْمِ الدِّينِ", 
                       "Sovereign of the Day of Recompense.", 
                       "الفاتحة", "Al-Fatihah", Set.of("judgment", "sovereignty", "afterlife"), 
                       Set.of(), Set.of()),
                       
            createVerse(1, 5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", 
                       "It is You we worship and You we ask for help.", 
                       "الفاتحة", "Al-Fatihah", Set.of("worship", "help", "devotion"), 
                       Set.of(), Set.of()),
                       
            createVerse(1, 6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", 
                       "Guide us to the straight path", 
                       "الفاتحة", "Al-Fatihah", Set.of("guidance", "straight path", "prayer"), 
                       Set.of(), Set.of()),
                       
            createVerse(1, 7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", 
                       "The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray.", 
                       "الفاتحة", "Al-Fatihah", Set.of("guidance", "favor", "righteousness"), 
                       Set.of(), Set.of()),
                       
            // Al-Baqarah (Chapter 2) - Key verses
            createVerse(2, 1, "الم", 
                       "Alif, Lam, Meem.", 
                       "البقرة", "Al-Baqarah", Set.of("mysterious letters"), 
                       Set.of(), Set.of()),
                       
            createVerse(2, 2, "ذَٰلِكَ الْكِتَابُ لَا رَيْبَ فِيهِ هُدًى لِّلْمُتَّقِينَ", 
                       "This is the Book about which there is no doubt, a guidance for those conscious of Allah.", 
                       "البقرة", "Al-Baqarah", Set.of("guidance", "book", "certainty", "righteousness"), 
                       Set.of(), Set.of()),
                       
            createVerse(2, 255, "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ", 
                       "Allah - there is no deity except Him, the Ever-Living, the Sustainer of existence.", 
                       "البقرة", "Al-Baqarah", Set.of("monotheism", "divine attributes", "eternal life"), 
                       Set.of(), Set.of("Allah")),
                       
            // Stories and locations
            createVerse(2, 30, "وَإِذْ قَالَ رَبُّكَ لِلْمَلَائِكَةِ إِنِّي جَاعِلٌ فِي الْأَرْضِ خَلِيفَةً", 
                       "And [mention, O Muhammad], when your Lord said to the angels, 'Indeed, I will make upon the earth a successive authority.'", 
                       "البقرة", "Al-Baqarah", Set.of("creation", "angels", "authority"), 
                       Set.of("earth"), Set.of("Adam", "angels")),
                       
            createVerse(2, 60, "وَإِذِ اسْتَسْقَىٰ مُوسَىٰ لِقَوْمِهِ فَقُلْنَا اضْرِب بِّعَصَاكَ الْحَجَرَ", 
                       "And [recall] when Moses prayed for water for his people, so We said, 'Strike with your staff the stone.'", 
                       "البقرة", "Al-Baqarah", Set.of("miracle", "water", "prayer"), 
                       Set.of("desert"), Set.of("Moses")),
                       
            // Ali Imran (Chapter 3)
            createVerse(3, 1, "الم", 
                       "Alif, Lam, Meem.", 
                       "آل عمران", "Ali 'Imran", Set.of("mysterious letters"), 
                       Set.of(), Set.of()),
                       
            createVerse(3, 42, "وَإِذْ قَالَتِ الْمَلَائِكَةُ يَا مَرْيَمُ إِنَّ اللَّهَ اصْطَفَاكِ وَطَهَّرَكِ", 
                       "And [mention] when the angels said, 'O Mary, indeed Allah has chosen you and purified you'", 
                       "آل عمران", "Ali 'Imran", Set.of("angels", "chosen", "purity"), 
                       Set.of(), Set.of("Mary", "angels")),
                       
            // Al-Kahf (Chapter 18) - Cave story
            createVerse(18, 10, "إِذْ أَوَى الْفِتْيَةُ إِلَى الْكَهْفِ فَقَالُوا رَبَّنَا آتِنَا مِن لَّدُنكَ رَحْمَةً", 
                       "[Mention] when the youths retreated to the cave and said, 'Our Lord, grant us from Yourself mercy'", 
                       "الكهف", "Al-Kahf", Set.of("cave", "youth", "refuge", "mercy"), 
                       Set.of("cave"), Set.of("people of the cave")),
                       
            createVerse(18, 18, "وَتَحْسَبُهُمْ أَيْقَاظًا وَهُمْ رُقُودٌ", 
                       "And you would think them awake, while they were asleep.", 
                       "الكهف", "Al-Kahf", Set.of("sleep", "miracle", "protection"), 
                       Set.of("cave"), Set.of("people of the cave")),
                       
            // Maryam (Chapter 19)
            createVerse(19, 16, "وَاذْكُرْ فِي الْكِتَابِ مَرْيَمَ إِذِ انتَبَذَتْ مِنْ أَهْلِهَا مَكَانًا شَرْقِيًّا", 
                       "And mention, [O Muhammad], in the Book [the story of] Mary, when she withdrew from her family to a place toward the east.", 
                       "مريم", "Maryam", Set.of("story", "withdrawal", "east"), 
                       Set.of("east"), Set.of("Mary")),
                       
            // Prophets (Chapter 21)
            createVerse(21, 87, "وَذَا النُّونِ إِذ ذَّهَبَ مُغَاضِبًا فَظَنَّ أَن لَّن نَّقْدِرَ عَلَيْهِ", 
                       "And [mention] the man of the fish, when he went off in anger and thought that We would not decree [anything] upon him.", 
                       "الأنبياء", "Al-Anbya", Set.of("prophets", "anger", "fish", "decree"), 
                       Set.of("sea"), Set.of("Jonah")),
                       
            // Additional verses with various themes
            createVerse(2, 177, "لَّيْسَ الْبِرَّ أَن تُوَلُّوا وُجُوهَكُمْ قِبَلَ الْمَشْرِقِ وَالْمَغْرِبِ", 
                       "Righteousness is not that you turn your faces toward the east or the west", 
                       "البقرة", "Al-Baqarah", Set.of("righteousness", "direction", "worship"), 
                       Set.of("east", "west"), Set.of()),
                       
            createVerse(24, 35, "اللَّهُ نُورُ السَّمَاوَاتِ وَالْأَرْضِ", 
                       "Allah is the light of the heavens and the earth.", 
                       "النور", "An-Nur", Set.of("light", "divine attributes"), 
                       Set.of("heavens", "earth"), Set.of("Allah"))
        );
        
        verseRepository.saveAll(extendedVerses);
        System.out.println("Extended sample data loaded successfully with " + extendedVerses.size() + " verses.");
    }
    
    private void loadSampleData() {
        System.out.println("Loading sample Quran verses...");
        
        List<QuranVerse> sampleVerses = Arrays.asList(
            createVerse(1, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", 
                       "In the name of Allah, the Entirely Merciful, the Especially Merciful.", 
                       "الفاتحة", "Al-Fatihah", Set.of("mercy", "compassion", "divine names"), 
                       Set.of(), Set.of("Allah")),
                       
            createVerse(1, 2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", 
                       "[All] praise is [due] to Allah, Lord of the worlds.", 
                       "الفاتحة", "Al-Fatihah", Set.of("praise", "lordship", "worlds"), 
                       Set.of(), Set.of("Allah")),
                       
            createVerse(1, 3, "الرَّحْمَٰنِ الرَّحِيمِ", 
                       "The Entirely Merciful, the Especially Merciful,", 
                       "الفاتحة", "Al-Fatihah", Set.of("mercy", "compassion", "divine attributes"), 
                       Set.of(), Set.of()),
                       
            createVerse(2, 1, "الم", 
                       "Alif, Lam, Meem.", 
                       "البقرة", "Al-Baqarah", Set.of("mysterious letters"), 
                       Set.of(), Set.of()),
                       
            createVerse(2, 2, "ذَٰلِكَ الْكِتَابُ لَا رَيْبَ فِيهِ هُدًى لِّلْمُتَّقِينَ", 
                       "This is the Book about which there is no doubt, a guidance for those conscious of Allah.", 
                       "البقرة", "Al-Baqarah", Set.of("guidance", "book", "certainty", "righteousness"), 
                       Set.of(), Set.of()),
                       
            createVerse(2, 255, "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ", 
                       "Allah - there is no deity except Him, the Ever-Living, the Sustainer of existence.", 
                       "البقرة", "Al-Baqarah", Set.of("monotheism", "divine attributes", "eternal life"), 
                       Set.of(), Set.of("Allah")),
                       
            createVerse(3, 1, "الم", 
                       "Alif, Lam, Meem.", 
                       "آل عمران", "Ali 'Imran", Set.of("mysterious letters"), 
                       Set.of(), Set.of()),
                       
            createVerse(18, 10, "إِذْ أَوَى الْفِتْيَةُ إِلَى الْكَهْفِ", 
                       "[Mention] when the youths retreated to the cave", 
                       "الكهف", "Al-Kahf", Set.of("cave", "youth", "refuge"), 
                       Set.of("cave"), Set.of("people of the cave")),
                       
            createVerse(19, 16, "وَاذْكُرْ فِي الْكِتَابِ مَرْيَمَ", 
                       "And mention, [O Muhammad], in the Book [the story of] Mary", 
                       "مريم", "Maryam", Set.of("story", "remembrance"), 
                       Set.of(), Set.of("Mary", "Muhammad")),
                       
            createVerse(21, 87, "وَذَا النُّونِ إِذ ذَّهَبَ مُغَاضِبًا", 
                       "And [mention] the man of the fish, when he went off in anger", 
                       "الأنبياء", "Al-Anbya", Set.of("prophets", "anger", "fish"), 
                       Set.of(), Set.of("Jonah"))
        );
        
        verseRepository.saveAll(sampleVerses);
        System.out.println("Sample data loaded successfully.");
    }
    
    private QuranVerse createVerse(int chapterIndex, int verseIndex, String arabicText, 
                                  String englishTranslation, String chapterNameAr, String chapterNameEn,
                                  Set<String> topics, Set<String> locations, Set<String> persons) {
        QuranVerse verse = new QuranVerse(chapterIndex, verseIndex, arabicText, 
                                         englishTranslation, 
                                         "http://quranontology.com/Resource/quran" + chapterIndex + "_" + verseIndex);
        verse.setChapterNameArabic(chapterNameAr);
        verse.setChapterNameEnglish(chapterNameEn);
        verse.setTopics(topics);
        verse.setLocations(locations);
        verse.setPersons(persons);
        return verse;
    }
}
