package com.quran.ontology.service;

import com.quran.ontology.model.QuranVerse;
import com.quran.ontology.repository.QuranVerseRepository;
import org.apache.jena.ontology.OntModel;
import org.apache.jena.query.*;
import org.apache.jena.rdf.model.Literal;
import org.apache.jena.rdf.model.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Service untuk memuat data Al-Quran lengkap dari file ontologi
 */
@Service
public class OntologyDataLoader {
    
    @Autowired
    private OntologyService ontologyService;
    
    @Autowired
    private QuranVerseRepository verseRepository;
    
    /**
     * Memuat semua ayat dari ontologi dengan batch processing
     */
    public void loadAllVersesFromOntology() {
        System.out.println("Memulai pemuatan data Al-Quran lengkap dari ontologi...");
        
        try {
            // Query untuk mendapatkan semua ayat dengan informasi lengkap
            String sparqlQuery = """
                PREFIX qur: <http://quranontology.com/Resource/>
                PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
                
                SELECT DISTINCT ?verse ?arabicText ?englishText ?chapterIndex ?verseIndex 
                               ?chapterNameAr ?chapterNameEn WHERE {
                    ?verse a qur:Verse .
                    ?verse rdfs:label ?arabicText .
                    ?verse qur:ChapterIndex ?chapterIndex .
                    ?verse qur:VerseIndex ?verseIndex .
                    
                    # Teks bahasa Inggris (opsional)
                    OPTIONAL {
                        ?verse rdfs:label ?englishText .
                        FILTER(LANG(?englishText) = "en")
                    }
                    
                    # Nama surat dalam bahasa Arab
                    OPTIONAL {
                        ?chapter a qur:Chapter .
                        ?chapter qur:ChapterIndex ?chapterIndex .
                        ?chapter rdfs:label ?chapterNameAr .
                        FILTER(LANG(?chapterNameAr) = "ar")
                    }
                    
                    # Nama surat dalam bahasa Inggris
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
            
            executeQueryAndLoadVerses(sparqlQuery);
            
        } catch (Exception e) {
            System.err.println("Error loading verses from ontology: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Memuat ayat berdasarkan surat tertentu
     */
    public void loadVersesByChapter(int chapterIndex) {
        System.out.println("Memuat ayat dari surat ke-" + chapterIndex);
        
        String sparqlQuery = String.format("""
            PREFIX qur: <http://quranontology.com/Resource/>
            PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
            
            SELECT DISTINCT ?verse ?arabicText ?englishText ?chapterIndex ?verseIndex 
                           ?chapterNameAr ?chapterNameEn WHERE {
                ?verse a qur:Verse .
                ?verse rdfs:label ?arabicText .
                ?verse qur:ChapterIndex %d .
                ?verse qur:VerseIndex ?verseIndex .
                
                OPTIONAL {
                    ?verse rdfs:label ?englishText .
                    FILTER(LANG(?englishText) = "en")
                }
                
                OPTIONAL {
                    ?chapter a qur:Chapter .
                    ?chapter qur:ChapterIndex %d .
                    ?chapter rdfs:label ?chapterNameAr .
                    FILTER(LANG(?chapterNameAr) = "ar")
                }
                
                OPTIONAL {
                    ?chapter a qur:Chapter .
                    ?chapter qur:ChapterIndex %d .
                    ?chapter rdfs:label ?chapterNameEn .
                    FILTER(LANG(?chapterNameEn) = "en")
                }
                
                FILTER(LANG(?arabicText) = "ar")
            }
            ORDER BY ?verseIndex
            """, chapterIndex, chapterIndex, chapterIndex);
        
        executeQueryAndLoadVerses(sparqlQuery);
    }
    
    /**
     * Eksekusi query SPARQL dan muat ayat ke database
     */
    private void executeQueryAndLoadVerses(String sparqlQuery) {
        try {
            // Dapatkan model ontologi dari OntologyService
            OntModel model = getOntologyModel();
            if (model == null) {
                System.err.println("Model ontologi tidak tersedia");
                return;
            }
            
            Query query = QueryFactory.create(sparqlQuery);
            QueryExecution qexec = QueryExecutionFactory.create(query, model);
            ResultSet results = qexec.execSelect();
            
            List<QuranVerse> verses = new ArrayList<>();
            int batchSize = 100;
            
            while (results.hasNext()) {
                QuerySolution solution = results.nextSolution();
                
                QuranVerse verse = createVerseFromQuerySolution(solution);
                if (verse != null) {
                    // Tambahkan metadata semantik
                    enrichVerseWithSemanticData(verse, solution.getResource("verse").getURI());
                    verses.add(verse);
                }
                
                // Batch processing untuk performa
                if (verses.size() >= batchSize) {
                    verseRepository.saveAll(verses);
                    System.out.println("Disimpan " + verses.size() + " ayat...");
                    verses.clear();
                }
            }
            
            // Simpan sisa ayat
            if (!verses.isEmpty()) {
                verseRepository.saveAll(verses);
                System.out.println("Disimpan " + verses.size() + " ayat terakhir.");
            }
            
            qexec.close();
            System.out.println("Selesai memuat data dari ontologi.");
            
        } catch (Exception e) {
            System.err.println("Error executing SPARQL query: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Membuat objek QuranVerse dari hasil query SPARQL
     */
    private QuranVerse createVerseFromQuerySolution(QuerySolution solution) {
        try {
            Resource verseResource = solution.getResource("verse");
            Literal arabicText = solution.getLiteral("arabicText");
            Literal englishText = solution.getLiteral("englishText");
            Literal chapterIndex = solution.getLiteral("chapterIndex");
            Literal verseIndex = solution.getLiteral("verseIndex");
            Literal chapterNameAr = solution.getLiteral("chapterNameAr");
            Literal chapterNameEn = solution.getLiteral("chapterNameEn");
            
            if (verseResource == null || arabicText == null || chapterIndex == null || verseIndex == null) {
                return null;
            }
            
            QuranVerse verse = new QuranVerse(
                chapterIndex.getInt(),
                verseIndex.getInt(),
                arabicText.getString(),
                englishText != null ? englishText.getString() : "",
                verseResource.getURI()
            );
            
            if (chapterNameAr != null) {
                verse.setChapterNameArabic(chapterNameAr.getString());
            }
            if (chapterNameEn != null) {
                verse.setChapterNameEnglish(chapterNameEn.getString());
            }
            
            return verse;
            
        } catch (Exception e) {
            System.err.println("Error creating verse from query solution: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Menambahkan data semantik (topik, lokasi, tokoh) ke ayat
     */
    private void enrichVerseWithSemanticData(QuranVerse verse, String verseUri) {
        try {
            // Query untuk mendapatkan topik yang dibahas dalam ayat
            String topicQuery = String.format("""
                PREFIX qur: <http://quranontology.com/Resource/>
                PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
                
                SELECT DISTINCT ?topicLabel WHERE {
                    <%s> qur:DiscussTopic ?topic .
                    ?topic rdfs:label ?topicLabel .
                    FILTER(LANG(?topicLabel) = "en")
                }
                """, verseUri);
            
            Set<String> topics = executeSemanticQuery(topicQuery, "topicLabel");
            verse.setTopics(topics);
            
            // Query untuk lokasi yang disebutkan
            String locationQuery = String.format("""
                PREFIX qur: <http://quranontology.com/Resource/>
                PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
                
                SELECT DISTINCT ?locationLabel WHERE {
                    <%s> qur:ContainsMentionOf ?location .
                    ?location a qur:Location .
                    ?location rdfs:label ?locationLabel .
                    FILTER(LANG(?locationLabel) = "en")
                }
                """, verseUri);
            
            Set<String> locations = executeSemanticQuery(locationQuery, "locationLabel");
            verse.setLocations(locations);
            
            // Query untuk tokoh yang disebutkan
            String personQuery = String.format("""
                PREFIX qur: <http://quranontology.com/Resource/>
                PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
                
                SELECT DISTINCT ?personLabel WHERE {
                    <%s> qur:ContainsMentionOf ?person .
                    ?person a qur:Person .
                    ?person rdfs:label ?personLabel .
                    FILTER(LANG(?personLabel) = "en")
                }
                """, verseUri);
            
            Set<String> persons = executeSemanticQuery(personQuery, "personLabel");
            verse.setPersons(persons);
            
        } catch (Exception e) {
            System.err.println("Error enriching verse with semantic data: " + e.getMessage());
        }
    }
    
    /**
     * Eksekusi query semantik dan kembalikan hasil sebagai Set
     */
    private Set<String> executeSemanticQuery(String sparqlQuery, String variableName) {
        Set<String> results = new HashSet<>();
        
        try {
            OntModel model = getOntologyModel();
            if (model == null) return results;
            
            Query query = QueryFactory.create(sparqlQuery);
            QueryExecution qexec = QueryExecutionFactory.create(query, model);
            ResultSet resultSet = qexec.execSelect();
            
            while (resultSet.hasNext()) {
                QuerySolution solution = resultSet.nextSolution();
                Literal literal = solution.getLiteral(variableName);
                if (literal != null) {
                    results.add(literal.getString().toLowerCase());
                }
            }
            
            qexec.close();
            
        } catch (Exception e) {
            System.err.println("Error executing semantic query: " + e.getMessage());
        }
        
        return results;
    }
    
    /**
     * Mendapatkan model ontologi dari OntologyService
     */
    private OntModel getOntologyModel() {
        try {
            // Akses model ontologi melalui reflection atau public method
            // Untuk saat ini, return null karena model belum tersedia secara publik
            return null;
        } catch (Exception e) {
            System.err.println("Error getting ontology model: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Statistik data yang dimuat
     */
    public void printLoadingStatistics() {
        long totalVerses = verseRepository.count();
        System.out.println("=== Statistik Data Al-Quran ===");
        System.out.println("Total ayat dimuat: " + totalVerses);
        
        // Statistik per surat (contoh untuk 5 surat pertama)
        for (int i = 1; i <= 5; i++) {
            List<QuranVerse> chapterVerses = verseRepository.findByChapter(i);
            if (!chapterVerses.isEmpty()) {
                QuranVerse firstVerse = chapterVerses.get(0);
                System.out.println("Surat " + i + " (" + firstVerse.getChapterNameEnglish() + "): " + 
                                 chapterVerses.size() + " ayat");
            }
        }
    }
}
