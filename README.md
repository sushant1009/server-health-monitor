# Distributed Server Health Monitoring System

Production-ready full-stack project to monitor multiple servers, persist system metrics, trigger alerts, and stream real-time updates to a dashboard.

## 1) Architecture Overview

### Monitoring Agent
- Runs on each monitored server.
- Collects CPU, memory, disk, and top CPU processes every 5 seconds via OSHI.
- Pushes metrics to backend (`POST /api/agent/metrics`).
- Includes retry (3 attempts) if backend is temporarily unreachable.

### Backend Server (Spring Boot)
- Accepts metrics from multiple server agents (identified by `serverId`).
- Stores metric logs and alert logs in MongoDB.
- Evaluates threshold rules (CPU > 80%, memory > 75% by default).
- Publishes live updates using WebSocket STOMP topics.
- Secures dashboard APIs with basic auth.

### Frontend Dashboard (React + Chart.js)
- Reads historical metrics via REST APIs.
- Subscribes to live metrics and alerts using WebSocket.
- Displays charts (CPU, memory, disk), process table, and alert feed.

---

## 2) Project Structure

```
backend/
  src/main/java/com/monitoring/health/
    config/
    controller/
    dto/
    exception/
    model/
    repository/
    scheduler/
    service/
    utils/
    websocket/
agent/
  src/main/java/com/monitoring/agent/
    config/
    dto/
    scheduler/
    service/
frontend/
  src/
    api/
    components/
    hooks/
    pages/
    types/
```

---

## 3) Backend Phased Implementation

### Phase 1: Basic Monitoring + REST API
- OSHI metric collection service (`OshiMetricCollectorService`).
- Agent scheduler (`MonitoringAgentScheduler`) runs every 5 sec.
- Agent ingestion API (`AgentIngestController`).

### Phase 2: Database Integration
- MongoDB documents:
  - `server_metrics`
  - `alert_logs`
- Repositories for query + persistence.

### Phase 3: Multi-Server Support
- Each metric payload contains unique `serverId`.
- APIs support per-server latest/history/alerts retrieval.

### Phase 4: Alerts System
- `AlertService` checks thresholds.
- Creates alert logs and returns alert DTOs.

### Phase 5: Real-Time Dashboard
- STOMP endpoint: `/ws-monitor`.
- Topics:
  - `/topic/metrics/{serverId}`
  - `/topic/alerts/{serverId}`
- Published from metric ingestion flow.

### Phase 6: Advanced Features
- Retry logic in agent scheduler.
- Configurable thresholds in `application.yml`.
- Basic auth for dashboard APIs (`admin/admin123`).

---

## 4) API Documentation

### Authentication
- Dashboard APIs require Basic Auth.
- Default credentials:
  - Username: `admin`
  - Password: `admin123`

### Agent APIs

#### `POST /api/agent/metrics`
Ingest metric payload from agent.

Request:
```json
{
  "serverId": "server-a",
  "timestamp": "2026-04-27T10:00:00Z",
  "cpuUsagePercent": 83.2,
  "memoryUsagePercent": 71.4,
  "diskUsagePercent": 62.8,
  "topProcesses": [
    {
      "pid": 1234,
      "name": "java",
      "cpuPercent": 12.3,
      "memoryBytes": 350000000
    }
  ]
}
```

Response: `201 Created`
```json
{
  "id": "662de...",
  "serverId": "server-a",
  "timestamp": "2026-04-27T10:00:00Z",
  "cpuUsagePercent": 83.2,
  "memoryUsagePercent": 71.4,
  "diskUsagePercent": 62.8,
  "topProcesses": [
    {
      "pid": 1234,
      "name": "java",
      "cpuPercent": 12.3,
      "memoryBytes": 350000000
    }
  ]
}
```

### Dashboard APIs

#### `GET /api/dashboard/metrics/latest/{serverId}`
Get latest metric for one server.

#### `GET /api/dashboard/metrics/history/{serverId}?from={iso}&to={iso}`
Get historical metric series.

#### `GET /api/dashboard/metrics/latest`
Get latest records across all servers.

#### `GET /api/dashboard/alerts/{serverId}`
Get recent alert history for one server.

---

## 5) Database Schema Design (MongoDB)

### Collection: `server_metrics`
```json
{
  "_id": "ObjectId",
  "serverId": "string",
  "timestamp": "ISODate",
  "cpuUsagePercent": "double",
  "memoryUsagePercent": "double",
  "diskUsagePercent": "double",
  "topProcesses": [
    {
      "pid": "int",
      "name": "string",
      "cpuPercent": "double",
      "memoryBytes": "long"
    }
  ]
}
```

### Collection: `alert_logs`
```json
{
  "_id": "ObjectId",
  "serverId": "string",
  "severity": "string",
  "message": "string",
  "timestamp": "ISODate"
}
```

---

## 6) Setup Instructions

### Prerequisites
- Java 17+
- Maven 3.9+
- Node.js 20+
- MongoDB 6+

### Backend Setup
```bash
cd backend
mvn spring-boot:run
```

### Monitoring Agent Setup (for other servers)
Run this on every machine you want to monitor (each with a unique `agent.server-id`).

```bash
cd agent
mvn spring-boot:run
```

Override config per server (examples):

```bash
# Windows PowerShell
mvn spring-boot:run "-Dspring-boot.run.arguments=--agent.server-id=server-a --agent.backend-url=http://BACKEND_HOST:8080"
```

### Frontend Setup
```bash
cd frontend
npm install
npm run dev
```

Dashboard URL: `http://localhost:5173`
Backend URL: `http://localhost:8080`

---

## 7) Sample Test Data

Use curl to simulate another server agent:

```bash
curl -X POST http://localhost:8080/api/agent/metrics \
  -H "Content-Type: application/json" \
  -d '{
    "serverId":"server-b",
    "timestamp":"2026-04-27T10:10:00Z",
    "cpuUsagePercent":88.4,
    "memoryUsagePercent":79.1,
    "diskUsagePercent":64.0,
    "topProcesses":[
      {"pid":2311,"name":"python","cpuPercent":21.2,"memoryBytes":250000000},
      {"pid":922,"name":"node","cpuPercent":10.8,"memoryBytes":180000000}
    ]
  }'
```

---

## 8) Optional Enhancements (Next Step)
- Kafka topic per metric stream (`metrics.raw`) for high-volume ingestion.
- Docker Compose for backend + frontend + MongoDB.
- Predictive CPU trend endpoint using moving average / linear regression baseline.
- Docker container stats support by integrating Docker API sampling.

