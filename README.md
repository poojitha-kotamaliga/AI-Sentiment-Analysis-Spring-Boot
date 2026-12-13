# AI Sentiment Analysis REST API

A Spring Boot REST API that sends user text to a locally running Ollama model, classifies it as POSITIVE, NEGATIVE, or NEUTRAL, and stores the result in MySQL.

## Requirements

- JDK 21
- IntelliJ IDEA
- MySQL Server
- Ollama
- Postman (for testing)

## 1. Create the database

Open MySQL Workbench and run:

```sql
CREATE DATABASE sentiment_db;
```

## 2. Configure MySQL

Open `src/main/resources/application.properties` and replace `CHANGE_ME` with your MySQL password.

If your MySQL username is not `root`, change that too.

## 3. Install and start Ollama

Install Ollama from https://ollama.com

In a terminal, run:

```bash
ollama pull llama3.2
```

Make sure Ollama is running. On many desktop installations it starts automatically. If it is not running, execute:

```bash
ollama serve
```

Keep Ollama running while testing the Spring Boot application.

## 4. Run Spring Boot

Open this folder in IntelliJ IDEA and wait for Maven to download dependencies.

Run `SentimentApplication.java`, or use a terminal in the project folder:

```bash
mvn spring-boot:run
```

The API starts at `http://localhost:8080`.

## 5. Test with Postman

### Analyze text

- Method: POST
- URL: `http://localhost:8080/api/sentiment/analyze`
- Body -> raw -> JSON

```json
{
  "text": "I really love this product. It works wonderfully."
}
```

The response contains the database ID, original text, sentiment, explanation, and creation time.

### Get all history

```http
GET http://localhost:8080/api/sentiment/history
```

### Get one record

```http
GET http://localhost:8080/api/sentiment/1
```

### Delete one record

```http
DELETE http://localhost:8080/api/sentiment/1
```

### Get sentiment summary

```http
GET http://localhost:8080/api/sentiment/summary
```

## Notes

- This project uses a pretrained generative language model through Ollama; it does not train a model.
- AI outputs can be wrong. Validate results before using them for important decisions.
- The API deliberately does not report a confidence percentage because the selected Ollama chat response does not provide a calibrated probability.
- Do not expose the Ollama endpoint publicly without adding authentication, authorization, rate limits, and other security controls.
