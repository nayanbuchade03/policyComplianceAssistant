#  Policy Compliance Assistant

An AI-powered Spring Boot application that acts as an intelligent HR and IT Policy Compliance Agent. The system leverages **Spring AI** and **Groq (Llama 3)** to interpret natural language queries, autonomously trigger backend Java tools through **Function Calling**, query a **PostgreSQL** database, and return formatted, context-aware responses.

---

##  Features

###  Agentic AI Function Calling

The AI independently decides when to invoke backend functions to fetch real-time employee compliance data from the database.

###  Spring AI & Groq Integration

Fast and efficient natural language processing powered by Groq's **Llama 3.1 8B Instant** model.

###  PostgreSQL & Spring Data JPA

Persistent and structured storage of employee compliance records with seamless database access through Spring Data JPA.

---

##  Tech Stack

* Java 21
* Spring Boot 3
* Spring AI
* Groq API
* PostgreSQL
* Spring Data JPA
* Maven

---

## Prerequisites

Before running the application, ensure the following are installed:

* Java 21 or higher
* Maven (or use the included Maven Wrapper)
* PostgreSQL
* Groq API Key

You can generate a free API key from:

https://console.groq.com

---

##  Local Setup & Configuration

### 1. Database Setup

Start PostgreSQL and create the database:

`
CREATE DATABASE policy_compliance;
`

### 2. Build the Project

Download dependencies and compile the project:

`
./mvnw clean install
`

---

## Running the Application

### Using IntelliJ IDEA

Run the main class:


PolicyComplianceAssistantApplication

For Windows:

`
mvnw.cmd spring-boot:run
`

The application will start on:

`
http://localhost:8081
`

---

## Testing the AI Agent

### Insert Sample Employee Records

Run the following SQL statements:

`
INSERT INTO employees (name, department, compliance_status)
VALUES ('anyName', 'IT', 'NON_COMPLIANT');
`

`
INSERT INTO employees (name, department, compliance_status)
VALUES ('anotherName', 'HR', 'COMPLIANT');
`

---

### Query the AI Agent

Open the following URL in your browser:

`
http://localhost:8081/api/ai/audit?message=Are there any employees in the IT department who are non-compliant?
`

### Example Response

`
Yes. xyz from the IT department is currently marked as NON_COMPLIANT.
`

---

## How It Works

1. User submits a natural language query.
2. Spring AI sends the request to Groq's model.
3. The model determines whether backend data is required.
4. If needed, the AI triggers Java functions via Function Calling.
5. The application retrieves relevant employee records from PostgreSQL.
6. The AI generates a context-aware response using the retrieved data.

---