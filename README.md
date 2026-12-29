# MiniSearch — Beginner-Friendly Search Engine in Java & Spring Boot

A clean, self-contained search engine built with **Java 27**, **Spring Boot 4.2.0**, **Spring Data JPA**, and an **H2 SQL database**—designed to teach you how real backends and search engines work under the hood.

---

## 1. How the Backend Architecture Works

Every request flows cleanly through 4 layers:

```text
Browser / curl
   │
   ▼
[Controller Layer]   DocumentController & SearchController
   │                 (Handles HTTP routes, query params, JSON validation)
   ▼
[Service Layer]      SearchEngineService
   │                 (Coordinates DB persistence + search engine index)
   ├───────────────────────────────┐
   ▼                               ▼
[Repository Layer]           [Search Engine Core]
DocumentRepository           TextAnalyzer -> InvertedIndex -> Bm25Scorer
   │                               │
   ▼                               ▼
H2 SQL Database              In-Memory Postings Lists
(./data/searchengine)        ("spring" -> [doc1, doc4, ...])
```

### Key Search Engine Concepts You Can Inspect Live
1. **Text Analysis (`TextAnalyzer.java`)**: Lowercases text, strips punctuation, and removes common stop words (`the`, `is`, `and`, ...).
2. **Inverted Index (`InvertedIndex.java`)**: Maps every word to the list of documents containing it (plus term frequencies and word positions), instead of scanning every document row-by-row.
3. **BM25 Ranking (`Bm25Scorer.java`)**: Scores results using Inverse Document Frequency (rare words matter more), Term Frequency saturation, document length normalization, and a 2.5x title boost.
4. **Snippet Highlighting (`SnippetGenerator.java`)**: Extracts a preview window around the first matched term and safely highlights matches.

---

## 2. How to Run It

From `c:\Users\aadar\Downloads\SearchEngineProj` in PowerShell:

```powershell
# Run automated tests
mvn test

# Start the Spring Boot backend server
mvn spring-boot:run
```

Once started, open in your browser:
- **Search Engine UI**: http://localhost:8080
- **H2 SQL Database Console**: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:file:./data/searchengine`
  - User Name: `sa`
  - Password: *(leave blank)*

---

## 3. REST API Endpoints (Try with PowerShell or curl)

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `GET` | `/api/search?q=inverted+index&explain=true` | Search documents with BM25 score breakdown |
| `GET` | `/api/documents` | List all stored documents |
| `GET` | `/api/documents/{id}` | Fetch one document by ID |
| `POST` | `/api/documents` | Save to H2 SQL and index immediately |
| `DELETE` | `/api/documents/{id}` | Delete from H2 SQL and remove from index |
| `GET` | `/api/index/stats` | View document count, vocabulary size, top terms |
| `GET` | `/api/index/terms/{term}` | Inspect the postings list for a single word |

### Example: Add a Document from PowerShell
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/documents" -Method Post -ContentType "application/json" -Body '{"title":"Why Maven Matters","category":"java","content":"Maven downloads Java dependencies from Maven Central and builds Spring Boot apps."}'
```

---

## 4. Next Ideas to Keep Learning
Once you're comfortable with this codebase, great next backend milestones are:
- **Prefix / Autocomplete**: Add a Trie or prefix map for `GET /api/suggest?prefix=sp`.
- **Simple Stemming**: Normalize `"searching"` and `"searched"` to `"search"`.
- **Switch to PostgreSQL**: Swap H2 config in `application.properties` to PostgreSQL in Docker to learn external DB connections.
- **Simple Web Crawler**: Use Java's built-in `HttpClient` + `Jsoup` to fetch real HTML pages and index their text.
