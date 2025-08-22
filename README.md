# Quran Ontology Search Engine

A sophisticated semantic search engine for Quran verses that leverages ontological relationships for intelligent query expansion. Built with Java Spring Boot and Apache Jena.

## Features

- **Semantic Search**: Uses ontology-based query expansion to find related concepts
- **Multiple Search Types**: Exact text matching, topic-based, location-based, and person-based searches
- **Ontology Integration**: Leverages the comprehensive Quran ontology for semantic relationships
- **Modern Web Interface**: Clean, responsive UI with real-time search results
- **RESTful API**: Complete REST API for integration with other applications
- **Multi-language Support**: Arabic text with English translations

## Architecture

### Core Components

1. **OntologyService**: Parses the OWL ontology file and provides query expansion capabilities
2. **QuranSearchService**: Implements semantic search algorithms with relevance scoring
3. **QuranVerseRepository**: JPA repository for verse data management
4. **REST Controllers**: API endpoints for search functionality
5. **Web Interface**: Thymeleaf-based frontend for interactive searching

### Search Types

- **EXACT**: Direct text matches in Arabic or English
- **SEMANTIC**: Ontology-expanded term matches
- **TOPIC**: Topic-based semantic matches
- **LOCATION**: Location-based semantic matches
- **PERSON**: Person-based semantic matches

## Quick Start

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- The Quran ontology file (`quran_data_full.owl`)

### Running the Application

1. **Clone and build the project:**
   ```bash
   mvn clean install
   ```

2. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

3. **Access the application:**
   - Web Interface: http://localhost:8080
   - API Documentation: http://localhost:8080/api/search/health
   - H2 Database Console: http://localhost:8080/h2-console

## API Endpoints

### Search Endpoints

- `GET /api/search/semantic?query={query}&maxResults={limit}`
  - Performs semantic search with ontology expansion
  - Returns: SearchResponse with expanded terms and relevance scores

- `GET /api/search/simple?query={query}&maxResults={limit}`
  - Performs simple text-based search
  - Returns: SearchResponse with direct matches only

- `GET /api/search/chapter/{chapterIndex}`
  - Retrieves all verses from a specific chapter
  - Returns: List of QuranVerse objects

- `GET /api/search/verse/{chapterIndex}/{verseIndex}`
  - Retrieves a specific verse
  - Returns: QuranVerse object

- `GET /api/search/suggestions?query={partialQuery}`
  - Gets search suggestions based on ontology
  - Returns: Set of suggested terms

### Example API Usage

```bash
# Semantic search for "mercy"
curl "http://localhost:8080/api/search/semantic?query=mercy&maxResults=10"

# Simple search for "Allah"
curl "http://localhost:8080/api/search/simple?query=Allah&maxResults=5"

# Get all verses from Chapter 1 (Al-Fatihah)
curl "http://localhost:8080/api/search/chapter/1"

# Get specific verse (Chapter 2, Verse 255 - Ayat al-Kursi)
curl "http://localhost:8080/api/search/verse/2/255"
```

## Ontology Structure

The system uses a comprehensive Quran ontology with the following key classes:

- **Chapter**: Quran chapters (Surahs)
- **Verse**: Individual verses (Ayahs)
- **Topic**: Thematic concepts discussed in verses
- **Location**: Geographical locations mentioned
- **Person**: People mentioned in the Quran
- **Word**: Individual words with linguistic analysis

### Key Relationships

- `DiscussTopic`: Links verses to topics they discuss
- `ContainsMentionOf`: Links verses to locations/topics mentioned
- `HasPart/IsPartOf`: Hierarchical relationships between chapters, verses, and words

## Search Algorithm

The semantic search algorithm works in multiple phases:

1. **Direct Text Search** (Score: 1.0)
   - Searches Arabic text and English translations
   - Highest priority for exact matches

2. **Ontology Expansion** (Score: 0.8)
   - Expands query terms using ontological relationships
   - Finds synonyms, related concepts, and semantic equivalents

3. **Topic-based Search** (Score: 0.7)
   - Searches verses discussing related topics
   - Uses `DiscussTopic` relationships

4. **Location-based Search** (Score: 0.6)
   - Finds verses mentioning related locations
   - Uses `ContainsMentionOf` relationships

5. **Person-based Search** (Score: 0.6)
   - Finds verses mentioning related persons
   - Uses semantic person relationships

## Configuration

### Database Configuration

The application uses H2 in-memory database for development. For production, configure a persistent database in `application.properties`:

```properties
# PostgreSQL example
spring.datasource.url=jdbc:postgresql://localhost:5432/qurandb
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

### Ontology Configuration

The ontology file should be placed in `src/main/resources/quran_data_full.owl`. The system automatically loads and parses the ontology on startup.

## Development

### Project Structure

```
src/main/java/com/quran/ontology/
├── QuranOntologySearchApplication.java  # Main application class
├── controller/
│   ├── QuranSearchController.java       # REST API endpoints
│   └── WebController.java               # Web page controllers
├── model/
│   ├── QuranVerse.java                  # Verse entity
│   ├── SearchResult.java                # Search result models
│   └── SearchResponse.java              # API response model
├── repository/
│   └── QuranVerseRepository.java        # JPA repository
└── service/
    ├── OntologyService.java             # Ontology processing
    ├── QuranSearchService.java          # Search algorithms
    └── DataInitializationService.java   # Data loading
```

### Adding New Search Features

1. **Extend OntologyService**: Add new SPARQL queries for additional relationships
2. **Update QuranSearchService**: Implement new search algorithms
3. **Modify SearchResult**: Add new match types and metadata
4. **Update API**: Add new endpoints in QuranSearchController

## Sample Searches

Try these example searches to see the semantic capabilities:

- **"mercy"** - Finds verses about divine mercy, compassion, and forgiveness
- **"Moses"** - Finds verses mentioning Prophet Moses and related stories
- **"cave"** - Finds verses about caves, including the People of the Cave story
- **"prayer"** - Finds verses about prayer, worship, and devotion
- **"guidance"** - Finds verses about divine guidance and the right path

## Contributing

1. Fork the repository
2. Create a feature branch
3. Implement your changes
4. Add tests for new functionality
5. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Acknowledgments

- Quran ontology data from the Quran Ontology project
- Apache Jena for RDF/OWL processing
- Spring Boot framework
- Bootstrap for UI components


# Development mode (H2 database)
docker-compose -f docker-compose.dev.yml up --build

# Production mode (PostgreSQL + Redis)
docker-compose up --build -d

# Akses aplikasi di http://localhost:8080