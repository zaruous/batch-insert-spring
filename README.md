# IoT Data Collection Service

This is a Spring Boot application designed to collect high-volume IoT data and store it in an MSSQL database.

## Tech Stack
- **Java**: 11
- **Framework**: Spring Boot 2.7.18
- **Persistence**: Spring Data JPA
- **Database**: MSSQL Server
- **Async Processing**: `@Async` with `CompletableFuture`

## Configuration
Update `src/main/resources/application.yml` with your MSSQL credentials.

```yaml
spring:
  datasource:
    url: jdbc:sqlserver://localhost:1433;databaseName=IoTDB;encrypt=true;trustServerCertificate=true
    username: sa
    password: YourStrongPassword123
```

## API Endpoints

### 1. Receive Single Data
- **URL**: `/api/iot/data`
- **Method**: `POST`
- **Content-Type**: `application/json`

**Sample JSON:**
```json
{
  "deviceId": "SENSOR-001",
  "sensorValue": 25.4,
  "status": "ACTIVE",
  "collectedAt": "2023-10-27T10:00:00"
}
```

### 2. Receive Batch Data (Bulk Insert)
- **URL**: `/api/iot/data/batch`
- **Method**: `POST`
- **Content-Type**: `application/json`

**Sample JSON:**
```json
[
  {
    "deviceId": "SENSOR-001",
    "sensorValue": 25.4,
    "status": "ACTIVE",
    "collectedAt": "2023-10-27T10:00:00"
  },
  {
    "deviceId": "SENSOR-002",
    "sensorValue": 40.1,
    "status": "WARNING",
    "collectedAt": "2023-10-27T10:00:01"
  }
]
```

### 3. Receive Batch Data Asynchronously
- **URL**: `/api/iot/data/async`
- **Method**: `POST`
- **Content-Type**: `application/json`
- **Description**: Returns immediately with a Future, processing happens in background threads.

**Sample JSON:** (Same as Batch Data)

## Running the Application
```bash
./gradlew bootRun
```
