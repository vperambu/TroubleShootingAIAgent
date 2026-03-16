# Troubleshooting AI Agent Framework

An AI-powered troubleshooting agent framework for automated store incident diagnosis and resolution.

## Tech Stack

| Component | Technology |
|-----------|------------|
| Language | Java 17+ |
| Build Tool | Maven |
| Testing | JUnit 5 (5.10.0) |
| IDE | IntelliJ IDEA |

## Architecture

The framework follows a pipeline-based architecture with the following components:

```
┌─────────────────────────────────────────────────────────────┐
│                    Store Request Input                      │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│            1. Ingress & Guardrails Layer                     │
│            (sanitizeInput)                                   │
│  - Input validation & sanitization                          │
│  - PII redaction (phone numbers)                            │
│  - Prompt injection prevention                               │
│  - Store ID extraction & region inference                   │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│            2. RAG Node                                        │
│            (fetchRunbook)                                    │
│  - Context-aware troubleshooting runbooks                    │
│  - Region-based lookup                                       │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│            3. Tool Calls Layer                               │
│  - getServiceNowIncidents() - ServiceNow integration        │
│  - getGraphanaMetrics() - Monitoring data                    │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│            4. LLM Diagnosis Node                             │
│            (llmDiagnose)                                      │
│  - AI-powered diagnosis using runbook + metrics              │
│  - Returns diagnosis & recommended action                   │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│            5. Decision & Guardrail                           │
│            (guardrailDecision)                               │
│  - Confidence scoring based on metrics                       │
│  - Auto-resolution eligibility check                         │
│  - Threshold: confidence > 0.7 for auto-resolve              │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                    Diagnosis Result                          │
│  - diagnosis: String                                         │
│  - action: String                                            │
│  - confidence: double (0.0 - 1.0)                           │
│  - autoResolve: boolean                                      │
└─────────────────────────────────────────────────────────────┘
```

## Key Classes

### TroubleshootingAgent

Main agent class containing all workflow components.

**Inner Classes:**
- `StoreRequest` - Input request with text, storeId, and region
- `DiagnosisResult` - Output with diagnosis, action, confidence, and autoResolve flag

**Key Methods:**

| Method | Description |
|--------|-------------|
| `sanitizeInput(String text)` | Sanitizes input, extracts store ID, infers region |
| `fetchRunbook(String storeId, String region)` | Fetches relevant troubleshooting runbooks |
| `getServiceNowIncidents(String storeId, String region)` | Retrieves ServiceNow incidents |
| `getGraphanaMetrics(String storeId)` | Fetches Grafana monitoring metrics |
| `llmDiagnose(...)` | AI-powered diagnosis (mock implementation) |
| `computeConfidence(String diagnosis, Map metrics)` | Calculates confidence score |
| `guardrailDecision(...)` | Makes final decision with guardrails |
| `run(StoreRequest)` | Main workflow execution |

## Usage

### Basic Usage

```java
TroubleshootingAgent agent = new TroubleshootingAgent();

// Create and sanitize request
StoreRequest req = agent.sanitizeInput("Store #NY1502 is experiencing POS latency issues");

// Run the troubleshooting workflow
DiagnosisResult result = agent.run(req);

// Access results
System.out.println(result.diagnosis);      // e.g., "POS latency issue"
System.out.println(result.action);         // e.g., "Check network activity"
System.out.println(result.confidence);     // e.g., 0.85
System.out.println(result.autoResolve);    // e.g., true
```

### Using the Main Method

```java
// In TroubleshootingAgent.java
public static void main(String[] args) {
    TroubleshootingAgent agent = new TroubleshootingAgent();
    StoreRequest req = agent.sanitizeInput("Vara Store #1502 is not working, Please check");
    DiagnosisResult result = agent.run(req);
    System.out.println(result.diagnosis);
    System.out.println(result.action);
    System.out.println(result.confidence);
    System.out.println(result.autoResolve);
}
```

## Build & Run

### Compile
```bash
mvn compile
```

### Run Tests
```bash
mvn test
```

### Run Application
```bash
mvn exec:java -Dexec.mainClass="com.vara.org.TroubleshootingAgent"
```

## Region Inference

The framework automatically infers region based on store ID prefix:

| Prefix | Region |
|--------|--------|
| NY* | Northeast |
| CA* | West |
| TX* | South |
| Other | Unknown |

## Guardrail Configuration

- **Confidence Threshold**: 0.7 (70%)
- **Auto-resolve**: Enabled when confidence > 0.7
- **PII Redaction**: Phone numbers (xxx-xxx-xxxx) are automatically masked

## Extending the Framework

### Adding New Regions
Modify the `inferRegion()` method in `StoreRequest`:
```java
private String inferRegion(String storeId){
    return storeId.startsWith("NY") ? "Northeast" :
           storeId.startsWith("CA") ? "West" :
           storeId.startsWith("TX") ? "South" :
           storeId.startsWith("FL") ? "Southeast" : "Unknown";  // Add new region
}
```

### Adding New Tools
Add new methods in `StoreRequest` following the pattern:
```java
public Map<String, Object> getNewToolData(String storeId){
    Map<String, Object> data = new HashMap<>();
    // Implementation
    return data;
}
```

### Integrating Real LLM
Replace the mock `llmDiagnose()` with actual LLM API call:
```java
public Map<String, String> llmDiagnose(StoreRequest req,
                                        List<String> runbook,
                                        Map<String, Object> incidents,
                                        Map<String, Object> metric){
    // Call your LLM API here
    // Return diagnosis and action
}
```

## Project Structure

```
TroubleShootingAIAgent/
├── pom.xml                          # Maven configuration
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── vara/
│                   └── org/
│                       ├── Main.java               # Entry point
│                       └── TroubleshootingAgent.java # Core agent
└── target/                         # Build output
```
