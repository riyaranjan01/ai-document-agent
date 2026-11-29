# AI Document Investigation Agent

A Java/Spring Boot based AI investigation agent that answers user questions using authorized documents, retrieves relevant evidence, detects conflicting information, and produces an evidence-based conclusion.

The application is designed to demonstrate **RAG, document authorization, evidence retrieval, conflict detection, fallback reasoning, auditability, and reliable API behavior**.

---

## 1. Key Capabilities

- Upload PDF/CSV documents
- Extract and chunk document content
- Generate local embeddings using `all-MiniLM-L6-v2`
- Store embeddings in PostgreSQL with PGVector
- Retrieve relevant evidence using semantic similarity
- Apply document-level authorization before retrieval
- Detect insufficient or irrelevant evidence
- Detect conflicting cancellation-policy information
- Generate conclusions using an LLM when available
- Fall back to deterministic reasoning when AI processing fails
- Persist investigation results
- Maintain an audit trail for investigation activities
- Expose investigation and audit information through REST APIs

---

## 2. High-Level Architecture

```text
User Question
      |
      v
Question Validation
      |
      v
Document Authorization
      |
      v
Authorized Documents
      |
      v
Vector Search / Evidence Retrieval
      |
      v
Relevance Filtering
      |
      v
Evidence Sufficiency Check
      |
      +--------------------+
      |                    |
   Insufficient          Sufficient
      |                    |
      v                    v
 Return clear        Conflict Detection
 response                  |
                            v
                     AI Reasoning
                            |
                   +--------+--------+
                   |                 |
                LLM works        LLM fails
                   |                 |
                   +--------+--------+
                            |
                     Fallback Reasoning
                            |
                            v
                    Final Investigation
                       + Audit Log
```

---

## 3. Technology Stack

- Java 17
- Spring Boot
- Spring AI
- Spring Data JPA
- PostgreSQL
- PGVector
- Local ONNX embedding model
- PDFBox
- Maven
- Docker / Docker Compose
- REST APIs

---

## 4. Project Structure

```text
src
└── main
    ├── java
    │   └── com
    │       └── riya
    │           └── aidocumentagent
    │               ├── document
    │               ├── investigation
    │               ├── authorization
    │               ├── audit
    │               ├── embedding
    │               ├── chunking
    │               └── scenariotest
    │
    └── resources
        ├── application.properties
        └── models
            └── all-MiniLM-L6-v2
```

---

## 5. Prerequisites

Install:

- Java 17+
- Maven 3.8+
- Docker Desktop

Verify:

```powershell
java -version
mvn -version
docker --version
```

---

## 6. Start PostgreSQL + PGVector

The project uses PostgreSQL with the PGVector extension.

Start the database using:

```powershell
docker compose up -d
```

The configured database is:

```text
Database: ragdb
Username: raguser
Password: ragpassword
Port: 5432
```

Check the container:

```powershell
docker ps
```

---

## 7. OpenAI Configuration

OpenAI is used for AI-based reasoning when a valid API key is available.

The application is also designed to run without a real OpenAI key.

`application.properties` contains:

```properties
spring.ai.openai.api-key=${OPENAI_API_KEY:dummy-key}
```

If `OPENAI_API_KEY` is not provided, `dummy-key` is used.

The application then falls back to deterministic reasoning if the AI call fails.

This allows the project to be cloned and executed locally without requiring a real API key.

### Using a real OpenAI key

PowerShell:

```powershell
$env:OPENAI_API_KEY="your-real-api-key"
mvn spring-boot:run
```

A real API key should never be committed to source control.

---

## 8. Run the Application

From the project root:

```powershell
mvn spring-boot:run
```

The application starts on:

```text
http://localhost:8080
```

---

## 9. Run Automated Tests

Run:

```powershell
mvn clean test
```

The test suite covers document search, chunking and investigation-related functionality.

Expected result:

```text
Tests run: 13
Failures: 0
Errors: 0
Skipped: 0
BUILD SUCCESS
```

---

# 10. REST APIs

## Upload Document

```http
POST /api/documents
```

Example:

```powershell
curl.exe -X POST "http://localhost:8080/api/documents" `
  -F "file=@./conflict2.pdf" `
  -F "allowedRoles=ADMIN"
```

The document is:

1. parsed
2. stored
3. split into chunks
4. embedded
5. stored in the vector database

---

## List Documents

```http
GET /api/documents
```

---

## Start Investigation

```http
POST /api/investigations
```

Example:

```powershell
curl.exe -X POST "http://localhost:8080/api/investigations" `
  -H "Content-Type: application/json" `
  --data-binary "@src/main/java/com/riya/aidocumentagent/scenariotest/valid.json"
```

Example request:

```json
{
  "userId": "admin1",
  "question": "Explain LLM",
  "documentIds": [1]
}
```

The response contains:

```json
{
  "investigationId": 1,
  "status": "COMPLETED",
  "conclusion": "...",
  "evidence": [],
  "conflictDetected": false,
  "missingInformation": null,
  "nextAction": "...",
  "confidence": 0.9
}
```

---

## Get Investigation

```http
GET /api/investigations/{id}
```

Example:

```text
GET http://localhost:8080/api/investigations/1
```

---

## Get Investigation Audit

```http
GET /api/investigations/{id}/audit
```

Example:

```text
GET http://localhost:8080/api/investigations/1/audit
```

The audit trail records important investigation stages such as:

- investigation started
- evidence retrieved
- conflict checked
- evidence saved
- reasoning completed
- investigation completed

---

# 11. Authorization

Documents contain allowed roles.

Currently supported example users:

| User | Role |
|---|---|
| `admin1` | `ADMIN` |
| `support1` | `SUPPORT` |

Authorization is applied **before vector retrieval**.

This prevents a user from retrieving evidence from documents they are not authorized to access.

### Example

A support user requesting an ADMIN document:

```json
{
  "userId": "support1",
  "question": "Explain LLM",
  "documentIds": [1]
}
```

The unauthorized document is excluded from retrieval.

---

# 12. Investigation Scenarios

The project contains scenario request files under:

```text
src/main/java/com/riya/aidocumentagent/scenariotest/
```

These can be used with the investigation API.

### Scenario: Valid Investigation

```powershell
curl.exe -X POST "http://localhost:8080/api/investigations" `
  -H "Content-Type: application/json" `
  --data-binary "@src/main/java/com/riya/aidocumentagent/scenariotest/valid.json"
```

The scenario files can be modified to test different questions, users and document combinations.

---

# 13. Insufficient Evidence

The agent should not invent an answer when the authorized documents do not contain relevant information.

Example question:

```text
What is the recipe for making chocolate cake?
```

If the authorized documents contain no relevant evidence, the response is similar to:

```json
{
  "status": "COMPLETED",
  "conclusion": "Insufficient evidence was found to answer the question.",
  "evidence": [],
  "confidence": 0.0
}
```

The response also identifies that additional or more specific documents are required.

---

# 14. Conflict Detection

The application detects conflicting cancellation-policy information across authorized documents.

Example:

### Document A

```text
Customers can cancel a booking up to 24 hours before check-in.
Cancellations made less than 24 hours before check-in are non-refundable.
```

### Document B

```text
Customers can cancel a booking up to 48 hours before check-in.
Cancellations made less than 48 hours before check-in are non-refundable.
```

The investigation identifies:

```json
{
  "conflictDetected": true,
  "confidence": 0.5,
  "nextAction": "Review the conflicting evidence before taking action."
}
```

This prevents conflicting source information from being treated as unconditionally reliable.

---

# 15. AI Failure Handling

The application does not depend entirely on the availability of an LLM.

If the LLM call fails because of:

- missing API key
- invalid API key
- API failure
- timeout
- other AI processing exceptions

the investigation service uses the deterministic fallback reasoning service.

This allows the application to complete the investigation flow instead of failing completely.

---

# 16. Evidence-Based Reasoning

The reasoning service is instructed to:

- use only the supplied evidence
- ignore irrelevant evidence
- avoid inventing facts
- synthesize relevant information
- identify conflicts
- report insufficient evidence when appropriate

The LLM is therefore used as a reasoning layer over retrieved application evidence rather than as an unrestricted knowledge source.

---

# 17. Reliability and Traceability

The investigation workflow records audit events for reviewability.

Example flow:

```text
INVESTIGATION_STARTED
        |
EVIDENCE_RETRIEVED
        |
CONFLICT_CHECKED
        |
EVIDENCE_SAVED
        |
REASONING_COMPLETED
        |
INVESTIGATION_COMPLETED
```

This makes it possible to inspect what happened during an investigation.

---

# 18. Persistence

PostgreSQL stores application data including:

- documents
- document chunks
- investigations
- evidence
- audit logs

PGVector stores the embeddings used for semantic retrieval.

---

# 19. Design Decisions

### Local Embeddings

A local `all-MiniLM-L6-v2` model is used for embeddings.

Benefits:

- no embedding API dependency
- predictable local execution
- reduced external API usage
- suitable for the assignment

### Authorization Before Retrieval

Authorization is applied before vector search rather than filtering the final answer.

This reduces the risk of unauthorized document information entering the reasoning pipeline.

### Relevance Threshold

Semantic search results are filtered using a similarity-distance threshold.

This prevents unrelated documents from being treated as evidence simply because they are the closest available vector matches.

### Fallback Reasoning

The application has a deterministic reasoning fallback so an AI provider failure does not completely break the investigation workflow.

### Audit Logging

Investigation activities are persisted to provide traceability and reviewability.

---

# 20. Assumptions

- User roles are currently represented by a simple in-memory role mapping for demonstration.
- Authentication is outside the scope of this assignment.
- Documents are assumed to be trusted inputs.
- The current conflict detection implementation focuses on cancellation-hour conflicts.
- The deterministic fallback reasoning is intentionally lightweight and is not intended to replace a production LLM.
- Confidence values are application-level indicators rather than statistically calibrated probabilities.

---

# 21. Limitations

- The application currently supports a limited set of document formats.
- User authentication is not implemented.
- Role information is currently configured in application code.
- Conflict detection is domain-specific rather than a generic contradiction engine.
- LLM reasoning quality depends on the configured AI provider/model.
- The fallback reasoning service provides basic deterministic reasoning.
- Production deployment concerns such as distributed authentication, secret management, rate limiting and horizontal scaling are outside the assignment scope.

---

# 22. Fresh Clone Setup

After cloning the repository:

### 1. Start PostgreSQL

```powershell
docker compose up -d
```

### 2. Run tests

```powershell
mvn clean test
```

### 3. Start the application

```powershell
mvn spring-boot:run
```

No OpenAI environment variable is required for the application to start.

If a real OpenAI key is available:

```powershell
$env:OPENAI_API_KEY="your-real-api-key"
```

Then start the application normally.

---

# 23. AI Tools Used

AI-assisted development tools were used during implementation for:

- code generation and refinement
- debugging
- test scenario creation
- reasoning about RAG architecture
- Spring AI integration
- API design
- documentation assistance

The final implementation was tested locally using the project's automated tests and manual REST API scenarios.

---

# 24. Validation Summary

The application was manually validated for:

- valid investigation
- empty question validation
- relevant evidence retrieval
- irrelevant question / insufficient evidence
- document-level authorization
- explicit unauthorized document access
- conflict detection
- AI reasoning
- AI failure and deterministic fallback
- audit trail generation

The automated test suite completes successfully with:

```text
13 tests
0 failures
0 errors
0 skipped
BUILD SUCCESS
```

---

# 25. Summary

The AI Document Investigation Agent demonstrates an end-to-end evidence-based investigation workflow:

```text
Documents
   ↓
Chunking
   ↓
Local Embeddings
   ↓
PGVector
   ↓
Authorized Retrieval
   ↓
Relevant Evidence
   ↓
Sufficiency + Conflict Checks
   ↓
AI / Fallback Reasoning
   ↓
Auditable Investigation Result
```

The design prioritizes **authorization, evidence grounding, failure handling and traceability** rather than treating the LLM as the source of truth.