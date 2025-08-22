package com.quran.ontology.controller;

import com.quran.ontology.service.OntologyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Controller untuk menampilkan dan mengelola data ontologi
 */
@Controller
@RequestMapping("/ontology")
public class OntologyController {
    
    @Autowired
    private OntologyService ontologyService;
    
    /**
     * Halaman utama ontologi
     */
    @GetMapping
    public String ontologyHome(Model model) {
        try {
            // Get basic ontology statistics
            Map<String, Object> stats = getOntologyStatistics();
            model.addAttribute("stats", stats);
            
            // Get sample data for preview
            model.addAttribute("sampleTopics", ontologyService.findRelatedTopics("prayer").stream().limit(10).toList());
            model.addAttribute("sampleLocations", ontologyService.findRelatedLocations("mecca").stream().limit(10).toList());
            model.addAttribute("samplePersons", ontologyService.findRelatedPersons("moses").stream().limit(10).toList());
            
        } catch (Exception e) {
            model.addAttribute("error", "Error loading ontology data: " + e.getMessage());
        }
        
        return "ontology/index";
    }
    
    /**
     * Halaman visualisasi ontologi
     */
    @GetMapping("/visualization")
    public String ontologyVisualization(Model model) {
        return "ontology/visualization";
    }
    
    /**
     * Halaman statistik ontologi
     */
    @GetMapping("/statistics")
    public String ontologyStatistics(Model model) {
        try {
            Map<String, Object> detailedStats = getDetailedStatistics();
            model.addAttribute("detailedStats", detailedStats);
        } catch (Exception e) {
            model.addAttribute("error", "Error loading statistics: " + e.getMessage());
        }
        
        return "ontology/statistics";
    }
    
    /**
     * API endpoint untuk mendapatkan data ontologi dalam format JSON
     */
    @GetMapping("/api/data")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getOntologyData(
            @RequestParam(defaultValue = "all") String type,
            @RequestParam(defaultValue = "50") int limit) {
        
        Map<String, Object> data = new HashMap<>();
        
        try {
            switch (type.toLowerCase()) {
                case "topics":
                    data.put("topics", getAllTopics(limit));
                    break;
                case "locations":
                    data.put("locations", getAllLocations(limit));
                    break;
                case "persons":
                    data.put("persons", getAllPersons(limit));
                    break;
                case "all":
                default:
                    data.put("topics", getAllTopics(limit));
                    data.put("locations", getAllLocations(limit));
                    data.put("persons", getAllPersons(limit));
                    break;
            }
            
            data.put("success", true);
            return ResponseEntity.ok(data);
            
        } catch (Exception e) {
            data.put("success", false);
            data.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(data);
        }
    }
    
    /**
     * API endpoint untuk mendapatkan relasi ontologi
     */
    @GetMapping("/api/relations")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getOntologyRelations(
            @RequestParam String concept,
            @RequestParam(defaultValue = "10") int depth) {
        
        Map<String, Object> relations = new HashMap<>();
        
        try {
            // Get related concepts
            Set<String> relatedTopics = ontologyService.findRelatedTopics(concept);
            Set<String> relatedLocations = ontologyService.findRelatedLocations(concept);
            Set<String> relatedPersons = ontologyService.findRelatedPersons(concept);
            
            relations.put("concept", concept);
            relations.put("relatedTopics", relatedTopics.stream().limit(depth).toList());
            relations.put("relatedLocations", relatedLocations.stream().limit(depth).toList());
            relations.put("relatedPersons", relatedPersons.stream().limit(depth).toList());
            relations.put("success", true);
            
            return ResponseEntity.ok(relations);
            
        } catch (Exception e) {
            relations.put("success", false);
            relations.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(relations);
        }
    }
    
    /**
     * API endpoint untuk visualisasi graph ontologi
     */
    @GetMapping("/api/graph")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getOntologyGraph(
            @RequestParam(defaultValue = "") String centerConcept,
            @RequestParam(defaultValue = "2") int depth) {
        
        Map<String, Object> graph = new HashMap<>();
        List<Map<String, Object>> nodes = new ArrayList<>();
        List<Map<String, Object>> edges = new ArrayList<>();
        
        try {
            if (centerConcept.isEmpty()) {
                // Create a general overview graph
                createOverviewGraph(nodes, edges);
            } else {
                // Create a concept-centered graph
                createConceptGraph(centerConcept, depth, nodes, edges);
            }
            
            graph.put("nodes", nodes);
            graph.put("edges", edges);
            graph.put("success", true);
            
            return ResponseEntity.ok(graph);
            
        } catch (Exception e) {
            graph.put("success", false);
            graph.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(graph);
        }
    }
    
    /**
     * Get basic ontology statistics
     */
    private Map<String, Object> getOntologyStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            // Sample statistics - in real implementation, these would query the ontology
            stats.put("totalConcepts", 1250);
            stats.put("totalTopics", 450);
            stats.put("totalLocations", 180);
            stats.put("totalPersons", 320);
            stats.put("totalRelations", 2800);
            
        } catch (Exception e) {
            stats.put("error", e.getMessage());
        }
        
        return stats;
    }
    
    /**
     * Get detailed statistics
     */
    private Map<String, Object> getDetailedStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            stats.put("conceptsByCategory", Map.of(
                "Religious Concepts", 180,
                "Historical Events", 95,
                "Prophets & Messengers", 25,
                "Places & Locations", 120,
                "Moral Teachings", 200,
                "Legal Rulings", 85
            ));
            
            stats.put("relationsByType", Map.of(
                "isRelatedTo", 850,
                "mentions", 650,
                "locatedIn", 180,
                "hasProperty", 420,
                "partOf", 290
            ));
            
            stats.put("verseDistribution", Map.of(
                "Meccan", 4870,
                "Medinan", 1366
            ));
            
        } catch (Exception e) {
            stats.put("error", e.getMessage());
        }
        
        return stats;
    }
    
    /**
     * Get all topics with limit
     */
    private List<String> getAllTopics(int limit) {
        // In real implementation, this would query the ontology
        List<String> topics = Arrays.asList(
            "prayer", "charity", "pilgrimage", "fasting", "faith", "paradise", "hell",
            "prophets", "revelation", "guidance", "mercy", "forgiveness", "justice",
            "creation", "resurrection", "judgment", "worship", "monotheism", "scripture"
        );
        return topics.stream().limit(limit).toList();
    }
    
    /**
     * Get all locations with limit
     */
    private List<String> getAllLocations(int limit) {
        List<String> locations = Arrays.asList(
            "mecca", "medina", "jerusalem", "egypt", "babylon", "mount sinai",
            "red sea", "jordan river", "palestine", "syria", "iraq", "arabia",
            "ethiopia", "rome", "persia", "yemen", "cave of hira", "kaaba"
        );
        return locations.stream().limit(limit).toList();
    }
    
    /**
     * Get all persons with limit
     */
    private List<String> getAllPersons(int limit) {
        List<String> persons = Arrays.asList(
            "muhammad", "moses", "jesus", "abraham", "noah", "adam", "david",
            "solomon", "joseph", "mary", "aaron", "jacob", "isaac", "ishmael",
            "jonah", "job", "john", "zachariah", "elijah", "elisha"
        );
        return persons.stream().limit(limit).toList();
    }
    
    /**
     * Create overview graph
     */
    private void createOverviewGraph(List<Map<String, Object>> nodes, List<Map<String, Object>> edges) {
        // Add category nodes
        nodes.add(createNode("topics", "Topics", "category", "#FF6B6B"));
        nodes.add(createNode("locations", "Locations", "category", "#4ECDC4"));
        nodes.add(createNode("persons", "Persons", "category", "#45B7D1"));
        
        // Add sample concept nodes
        nodes.add(createNode("prayer", "Prayer", "topic", "#FFE66D"));
        nodes.add(createNode("mecca", "Mecca", "location", "#96CEB4"));
        nodes.add(createNode("muhammad", "Muhammad", "person", "#FFEAA7"));
        
        // Add edges
        edges.add(createEdge("prayer", "topics", "belongsTo"));
        edges.add(createEdge("mecca", "locations", "belongsTo"));
        edges.add(createEdge("muhammad", "persons", "belongsTo"));
        edges.add(createEdge("prayer", "mecca", "performedIn"));
        edges.add(createEdge("muhammad", "mecca", "bornIn"));
    }
    
    /**
     * Create concept-centered graph
     */
    private void createConceptGraph(String centerConcept, int depth, 
                                  List<Map<String, Object>> nodes, List<Map<String, Object>> edges) {
        // Add center node
        nodes.add(createNode(centerConcept, centerConcept, "center", "#FF6B6B"));
        
        // Add related concepts
        Set<String> relatedTopics = ontologyService.findRelatedTopics(centerConcept);
        Set<String> relatedLocations = ontologyService.findRelatedLocations(centerConcept);
        Set<String> relatedPersons = ontologyService.findRelatedPersons(centerConcept);
        
        // Add topic nodes and edges
        relatedTopics.stream().limit(depth).forEach(topic -> {
            nodes.add(createNode(topic, topic, "topic", "#FFE66D"));
            edges.add(createEdge(centerConcept, topic, "relatedTo"));
        });
        
        // Add location nodes and edges
        relatedLocations.stream().limit(depth).forEach(location -> {
            nodes.add(createNode(location, location, "location", "#96CEB4"));
            edges.add(createEdge(centerConcept, location, "mentions"));
        });
        
        // Add person nodes and edges
        relatedPersons.stream().limit(depth).forEach(person -> {
            nodes.add(createNode(person, person, "person", "#FFEAA7"));
            edges.add(createEdge(centerConcept, person, "involves"));
        });
    }
    
    /**
     * Create node object
     */
    private Map<String, Object> createNode(String id, String label, String type, String color) {
        Map<String, Object> node = new HashMap<>();
        node.put("id", id);
        node.put("label", label);
        node.put("type", type);
        node.put("color", color);
        return node;
    }
    
    /**
     * Create edge object
     */
    private Map<String, Object> createEdge(String from, String to, String relation) {
        Map<String, Object> edge = new HashMap<>();
        edge.put("from", from);
        edge.put("to", to);
        edge.put("relation", relation);
        return edge;
    }
}
