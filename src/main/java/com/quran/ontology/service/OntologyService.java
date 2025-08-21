package com.quran.ontology.service;

import org.apache.jena.ontology.OntModel;
import org.apache.jena.ontology.OntModelSpec;
import org.apache.jena.query.*;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.rdf.model.Statement;
import org.apache.jena.rdf.model.StmtIterator;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OntologyService {
    
    private OntModel ontologyModel;
    private final String QURAN_NAMESPACE = "http://quranontology.com/Resource/";
    
    @PostConstruct
    public void initializeOntology() {
        try {
            ontologyModel = ModelFactory.createOntologyModel(OntModelSpec.OWL_MEM);
            ClassPathResource resource = new ClassPathResource("quran_data_full.owl");
            
            try (InputStream inputStream = resource.getInputStream()) {
                ontologyModel.read(inputStream, null, "RDF/XML");
                System.out.println("Ontology loaded successfully with " + 
                                 ontologyModel.size() + " statements");
            }
        } catch (Exception e) {
            System.err.println("Error loading ontology: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Expand query terms using ontological relationships
     */
    public Set<String> expandQuery(String originalQuery) {
        Set<String> expandedTerms = new HashSet<>();
        expandedTerms.add(originalQuery.toLowerCase());
        
        // Split query into individual terms
        String[] queryTerms = originalQuery.toLowerCase().split("\\s+");
        
        for (String term : queryTerms) {
            // Find related topics
            expandedTerms.addAll(findRelatedTopics(term));
            // Find related locations
            expandedTerms.addAll(findRelatedLocations(term));
            // Find related persons
            expandedTerms.addAll(findRelatedPersons(term));
            // Find synonymous concepts
            expandedTerms.addAll(findSynonymousConcepts(term));
        }
        
        return expandedTerms;
    }
    
    /**
     * Find topics related to the search term
     */
    public Set<String> findRelatedTopics(String searchTerm) {
        Set<String> relatedTopics = new HashSet<>();
        
        String sparqlQuery = """
            PREFIX qur: <http://quranontology.com/Resource/>
            PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
            
            SELECT DISTINCT ?topicLabel WHERE {
                ?topic a qur:Topic .
                ?topic rdfs:label ?topicLabel .
                FILTER(CONTAINS(LCASE(?topicLabel), LCASE("%s")))
            }
            """.formatted(searchTerm);
        
        try {
            Query query = QueryFactory.create(sparqlQuery);
            QueryExecution qexec = QueryExecutionFactory.create(query, ontologyModel);
            ResultSet results = qexec.execSelect();
            
            while (results.hasNext()) {
                QuerySolution solution = results.nextSolution();
                String topicLabel = solution.getLiteral("topicLabel").getString();
                relatedTopics.add(topicLabel.toLowerCase());
            }
            qexec.close();
        } catch (Exception e) {
            System.err.println("Error finding related topics: " + e.getMessage());
        }
        
        return relatedTopics;
    }
    
    /**
     * Find locations related to the search term
     */
    public Set<String> findRelatedLocations(String searchTerm) {
        Set<String> relatedLocations = new HashSet<>();
        
        String sparqlQuery = """
            PREFIX qur: <http://quranontology.com/Resource/>
            PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
            
            SELECT DISTINCT ?locationLabel WHERE {
                ?location a qur:Location .
                ?location rdfs:label ?locationLabel .
                FILTER(CONTAINS(LCASE(?locationLabel), LCASE("%s")))
            }
            """.formatted(searchTerm);
        
        try {
            Query query = QueryFactory.create(sparqlQuery);
            QueryExecution qexec = QueryExecutionFactory.create(query, ontologyModel);
            ResultSet results = qexec.execSelect();
            
            while (results.hasNext()) {
                QuerySolution solution = results.nextSolution();
                String locationLabel = solution.getLiteral("locationLabel").getString();
                relatedLocations.add(locationLabel.toLowerCase());
            }
            qexec.close();
        } catch (Exception e) {
            System.err.println("Error finding related locations: " + e.getMessage());
        }
        
        return relatedLocations;
    }
    
    /**
     * Find persons related to the search term
     */
    public Set<String> findRelatedPersons(String searchTerm) {
        Set<String> relatedPersons = new HashSet<>();
        
        String sparqlQuery = """
            PREFIX qur: <http://quranontology.com/Resource/>
            PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
            
            SELECT DISTINCT ?personLabel WHERE {
                ?person a qur:Person .
                ?person rdfs:label ?personLabel .
                FILTER(CONTAINS(LCASE(?personLabel), LCASE("%s")))
            }
            """.formatted(searchTerm);
        
        try {
            Query query = QueryFactory.create(sparqlQuery);
            QueryExecution qexec = QueryExecutionFactory.create(query, ontologyModel);
            ResultSet results = qexec.execSelect();
            
            while (results.hasNext()) {
                QuerySolution solution = results.nextSolution();
                String personLabel = solution.getLiteral("personLabel").getString();
                relatedPersons.add(personLabel.toLowerCase());
            }
            qexec.close();
        } catch (Exception e) {
            System.err.println("Error finding related persons: " + e.getMessage());
        }
        
        return relatedPersons;
    }
    
    /**
     * Find synonymous concepts using rdfs:label relationships
     */
    public Set<String> findSynonymousConcepts(String searchTerm) {
        Set<String> synonyms = new HashSet<>();
        
        String sparqlQuery = """
            PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
            
            SELECT DISTINCT ?label WHERE {
                ?resource rdfs:label ?searchLabel .
                ?resource rdfs:label ?label .
                FILTER(CONTAINS(LCASE(?searchLabel), LCASE("%s")))
                FILTER(?label != ?searchLabel)
            }
            """.formatted(searchTerm);
        
        try {
            Query query = QueryFactory.create(sparqlQuery);
            QueryExecution qexec = QueryExecutionFactory.create(query, ontologyModel);
            ResultSet results = qexec.execSelect();
            
            while (results.hasNext()) {
                QuerySolution solution = results.nextSolution();
                String label = solution.getLiteral("label").getString();
                synonyms.add(label.toLowerCase());
            }
            qexec.close();
        } catch (Exception e) {
            System.err.println("Error finding synonymous concepts: " + e.getMessage());
        }
        
        return synonyms;
    }
    
    /**
     * Get verses that discuss specific topics
     */
    public Set<String> getVersesDiscussingTopic(String topic) {
        Set<String> verseUris = new HashSet<>();
        
        String sparqlQuery = """
            PREFIX qur: <http://quranontology.com/Resource/>
            PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
            
            SELECT DISTINCT ?verse WHERE {
                ?topic a qur:Topic .
                ?topic rdfs:label ?topicLabel .
                ?verse qur:DiscussTopic ?topic .
                FILTER(CONTAINS(LCASE(?topicLabel), LCASE("%s")))
            }
            """.formatted(topic);
        
        try {
            Query query = QueryFactory.create(sparqlQuery);
            QueryExecution qexec = QueryExecutionFactory.create(query, ontologyModel);
            ResultSet results = qexec.execSelect();
            
            while (results.hasNext()) {
                QuerySolution solution = results.nextSolution();
                Resource verse = solution.getResource("verse");
                verseUris.add(verse.getURI());
            }
            qexec.close();
        } catch (Exception e) {
            System.err.println("Error getting verses discussing topic: " + e.getMessage());
        }
        
        return verseUris;
    }
    
    /**
     * Get semantic context for a verse
     */
    public Map<String, Set<String>> getVerseSemanticContext(String verseUri) {
        Map<String, Set<String>> context = new HashMap<>();
        context.put("topics", new HashSet<>());
        context.put("locations", new HashSet<>());
        context.put("persons", new HashSet<>());
        
        String sparqlQuery = """
            PREFIX qur: <http://quranontology.com/Resource/>
            PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>
            
            SELECT DISTINCT ?conceptType ?conceptLabel WHERE {
                <%s> ?property ?concept .
                ?concept rdfs:label ?conceptLabel .
                {
                    ?concept a qur:Topic .
                    BIND("topic" AS ?conceptType)
                } UNION {
                    ?concept a qur:Location .
                    BIND("location" AS ?conceptType)
                } UNION {
                    ?concept a qur:Person .
                    BIND("person" AS ?conceptType)
                }
            }
            """.formatted(verseUri);
        
        try {
            Query query = QueryFactory.create(sparqlQuery);
            QueryExecution qexec = QueryExecutionFactory.create(query, ontologyModel);
            ResultSet results = qexec.execSelect();
            
            while (results.hasNext()) {
                QuerySolution solution = results.nextSolution();
                String conceptType = solution.getLiteral("conceptType").getString();
                String conceptLabel = solution.getLiteral("conceptLabel").getString();
                
                context.get(conceptType + "s").add(conceptLabel);
            }
            qexec.close();
        } catch (Exception e) {
            System.err.println("Error getting verse semantic context: " + e.getMessage());
        }
        
        return context;
    }
}
