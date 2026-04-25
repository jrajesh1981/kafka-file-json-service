# Kafka File JSON Service

A Spring Boot microservice that consumes file paths from Apache Kafka, reads `key:value` formatted text files, stores the raw message as a BLOB in an Oracle database (`premium_in_msgs_Act` table), and produces the parsed key-value JSON to an output Kafka topic.

## Architecture

```
Kafka (input topic)          Spring Boot Service           Kafka (output topic)
───────────────────┐    ┌──────────────────────────┐    ┌───────────────────
  file path msg    │───>│ 1. Consume file path     │    │
                   │    │ 2. Read txt file          │    │
                   │    │ 3. Parse key:value lines  │    │
                   │    │ 4. Store BLOB in Oracle   │───>│  parsed JSON
                   │    │ 5. Publish JSON           │    │
───────────────────┘    └──────────────────────────┘    └───────────────────
                                │
                                ▼
                          Oracle Database
                       (premium_in_msgs_Act)
```

## Tech Stack

- **Java 18**
- **Spring Boot 3.2.5**
- **Spring Kafka** — Kafka consumer & producer
- **Spring Data JPA** — Oracle database integration
- **Oracle JDBC (ojdbc11)** — Oracle DB driver
- **Lombok** — Boilerplate reduction
- **Jackson** — JSON serialization

## Input File Format

The service expects text files with `key:value` pairs, one per line:

```
name:John Doe
age:30
city:New York
email:john@example.com
```

## Output JSON

```json
{
  "name": "John Doe",
  "age": "30",
  "city": "New York",
  "email": "john@example.com"
}
```

## Database Table

The `premium_in_msgs_Act` table stores:

| Column          | Type         | Description                        |
|-----------------|--------------|------------------------------------|
| `id`            | NUMBER (PK)  | Auto-generated sequence ID         |
| `file_path`     | VARCHAR(500) | Path of the processed file         |
| `message_data`  | BLOB         | Raw file content stored as binary  |
| `processed_json`| CLOB         | Parsed key-value JSON string       |
| `status`        | VARCHAR(20)  | SUCCESS or ERROR                   |
| `error_message` | VARCHAR(1000)| Error details (if any)             |
| `created_at`    | TIMESTAMP    | Record creation timestamp          |
| `processed_at`  | TIMESTAMP    | File processing timestamp          |

## Configuration

Set the following environment variables or update `application.yml`:

| Variable                  | Default                          | Description              |
|---------------------------|----------------------------------|--------------------------|
| `DB_USERNAME`             | `system`                         | Oracle DB username       |
| `DB_PASSWORD`             | `oracle`                         | Oracle DB password       |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092`                 | Kafka broker address     |
| `KAFKA_GROUP_ID`          | `file-json-consumer-group`       | Consumer group ID        |
| `KAFKA_INPUT_TOPIC`       | `file-path-input`                | Input Kafka topic        |
| `KAFKA_OUTPUT_TOPIC`      | `parsed-json-output`             | Output Kafka topic       |

## Prerequisites

- Java 18+
- Apache Kafka running on `localhost:9092`
- Oracle Database running on `localhost:1521`
- Maven 3.8+

## Build & Run

```bash
# Build
mvn clean package

# Run
java -jar target/kafka-file-json-service-0.0.1-SNAPSHOT.jar

# Or run with Maven
mvn spring-boot:run
```

## REST API Endpoints

### Process a file manually
```bash
POST /api/v1/files/process
Content-Type: application/json

{
  "filePath": "/path/to/your/file.txt"
}
```

### Get parsed JSON by record ID
```bash
GET /api/v1/files/{id}/json
```

### Get full record by ID
```bash
GET /api/v1/files/{id}
```

### List all records (optionally filter by status)
```bash
GET /api/v1/files
GET /api/v1/files?status=SUCCESS
```

## Testing

```bash
# Run tests (uses H2 in-memory database)
mvn test
```

## Sample Kafka Message

Send a file path to the input topic:

```bash
kafka-console-producer.sh --broker-list localhost:9092 --topic file-path-input
> /path/to/sample-input.txt
```
