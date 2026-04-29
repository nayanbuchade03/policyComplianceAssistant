# Policy Compliance Assistant

Features:
1. Rule-based compliance engine using pattern matching and regex
2. AI-based semantic analysis (simulated)
3. Hybrid decision system combining deterministic rules and AI insights
4. Severity-based risk scoring: LOW, MEDIUM, HIGH
5. Normalized and deduplicated violation handling
6. REST API for real-time compliance checking

Tech Stack:
1. Java 21
2. Spring Boot
3. Spring Data JPA
4. PostgreSQL
5. Lombok
6. Jackson

Architecture:
Controller → Service → Repository → Database

POST http://localhost:8081/api/policy/check

Request Body
{
  "text": "My password is 123456"
}