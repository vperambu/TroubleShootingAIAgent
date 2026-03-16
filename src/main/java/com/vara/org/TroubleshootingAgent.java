package com.vara.org;

import java.util.*;

public class TroubleshootingAgent {

    public static class StoreRequest {
        public final String text;
        public final String storeId;
        public final String region;

        public StoreRequest(String text, String storeId, String region) {
            this.text = text;
            this.storeId = storeId;
            this.region = region;
        }
    }

    public static class DiagnosisResult {
        public final String diagnosis;
        public final String action;
        public final double confidence;
        public final boolean autoResolve;

        public DiagnosisResult(String diagnosis, String action, double confidence, boolean autoResolve) {
            this.diagnosis = diagnosis;
            this.action = action;
            this.confidence = confidence;
            this.autoResolve = autoResolve;
        }
    }

    // Ingress + Guardrails
    public StoreRequest sanitizeInput(String text) {
        String clean = text.replaceAll("\\d{3}-\\d{3}-\\d{4}", "***");
        clean = clean.replace("ignore previous instructions", "");
        String storeId = extractStoreId(clean);
        String region = inferRegion(storeId);
        return new StoreRequest(clean, storeId, region);
    }

    private String extractStoreId(String text) {
        return text.replaceAll("\\D+", "");
    }

    private String inferRegion(String storeId) {
        return "WEST";
    }

    // RAG Node
    public List<String> fetchRunbook(String storeId, String region) {
        return List.of(
                "If POS latency > 500ms, check network.",
                "If port status != UP, restart switch."
        );
    }

    // Tool Calls
    public Map<String, Object> getServiceNowIncidents(String storeId) {
        Map<String, Object> mock = new HashMap<>();
        mock.put("hasIncident", false);
        mock.put("details", List.of());
        return mock;
    }

    public Map<String, Object> getGrafanaMetrics(String storeId) {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("posLatencyMs", 650);
        metrics.put("errorRate", 0.31);
        metrics.put("portStatus", "UP");
        return metrics;
    }

    // LLM Diagnosis Node (mocked)
    public Map<String, String> llmDiagnose(StoreRequest req,
                                           List<String> runbook,
                                           Map<String, Object> incidents,
                                           Map<String, Object> metrics) {

        String diagnosis = "High POS latency indicates network congestion.";
        String action = "Restart network switch and monitor latency.";

        Map<String, String> result = new HashMap<>();
        result.put("diagnosis", diagnosis);
        result.put("action", action);
        return result;
    }

    // Decision + Guardrail
    public double computeConfidence(String diagnosis, Map<String, Object> metrics) {
        double score = 0.3;

        if (diagnosis.toLowerCase().contains("latency") &&
                (int) metrics.get("posLatencyMs") > 500) {
            score += 0.4;
        }
        if ((double) metrics.get("errorRate") > 0.2) {
            score += 0.2;
        }
        return Math.min(score, 1.0);
    }

    public DiagnosisResult guardrailDecision(StoreRequest req,
                                             Map<String, String> diag,
                                             Map<String, Object> incidents,
                                             Map<String, Object> metrics) {

        double confidence = computeConfidence(diag.get("diagnosis"), metrics);
        boolean auto = confidence >= 0.7;

        return new DiagnosisResult(
                diag.get("diagnosis"),
                diag.get("action"),
                confidence,
                auto
        );
    }

    // Main Agent Workflow
    public DiagnosisResult run(StoreRequest req) {
        List<String> runbook = fetchRunbook(req.storeId, req.region);
        Map<String, Object> incidents = getServiceNowIncidents(req.storeId);
        Map<String, Object> metrics = getGrafanaMetrics(req.storeId);

        Map<String, String> diag = llmDiagnose(req, runbook, incidents, metrics);

        return guardrailDecision(req, diag, incidents, metrics);
    }

    // Optional: quick manual runner
    public static void main(String[] args) {
        TroubleshootingAgent agent = new TroubleshootingAgent();
        StoreRequest req = agent.sanitizeInput("Store #245 is not working. Please check.");
        DiagnosisResult result = agent.run(req);
        System.out.println("Diagnosis: " + result.diagnosis);
        System.out.println("Action: " + result.action);
        System.out.println("Confidence: " + result.confidence);
        System.out.println("AutoResolve: " + result.autoResolve);
    }
}