package com.vara.org;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class TroubleshootingAgentTest {

    @Test
    public void testTroubleshootingFlow() {
        TroubleshootingAgent agent = new TroubleshootingAgent();

        String teamsMessage = "Store #245 is not working. Please check.";

        TroubleshootingAgent.StoreRequest req = agent.sanitizeInput(teamsMessage);

        assertEquals("245", req.storeId);
        assertEquals("WEST", req.region);

        TroubleshootingAgent.DiagnosisResult result = agent.run(req);

        assertTrue(result.diagnosis.toLowerCase().contains("latency"));
        assertTrue(result.action.toLowerCase().contains("restart"));
        assertTrue(result.confidence >= 0.7);
        assertTrue(result.autoResolve);

        System.out.println("Diagnosis: " + result.diagnosis);
        System.out.println("Action: " + result.action);
        System.out.println("Confidence: " + result.confidence);
        System.out.println("AutoResolve: " + result.autoResolve);
    }

    @Test
    public void testLowConfidenceFlow() {

        TroubleshootingAgent agent = new TroubleshootingAgent();

        // Step 1: Simulate Teams message
        String teamsMessage = "Store #999 is not working.";

        // Step 2: Guardrail sanitization
        TroubleshootingAgent.StoreRequest req = agent.sanitizeInput(teamsMessage);

        assertEquals("999", req.storeId);
        assertEquals("WEST", req.region);

        // --- Override metrics to force LOW confidence ---
        Map<String, Object> lowMetrics = new HashMap<>();
        lowMetrics.put("posLatencyMs", 120);   // normal latency
        lowMetrics.put("errorRate", 0.01);     // almost no errors
        lowMetrics.put("portStatus", "UP");    // everything healthy

        // Override ServiceNow (no incidents)
        Map<String, Object> noIncidents = new HashMap<>();
        noIncidents.put("hasIncident", false);
        noIncidents.put("details", List.of());

        // Override LLM diagnosis to something unrelated
        Map<String, String> fakeDiag = new HashMap<>();
        fakeDiag.put("diagnosis", "Possible network congestion.");
        fakeDiag.put("action", "Restart router.");

        // Step 3: Run guardrail decision manually
        TroubleshootingAgent.DiagnosisResult result =
                agent.guardrailDecision(req, fakeDiag, noIncidents, lowMetrics);

        // Step 4: Validate LOW confidence
        assertTrue(result.confidence < 0.7);

        // Step 5: Validate escalation path
        assertFalse(result.autoResolve);

        System.out.println("=== LOW CONFIDENCE TEST ===");
        System.out.println("Diagnosis: " + result.diagnosis);
        System.out.println("Action: " + result.action);
        System.out.println("Confidence: " + result.confidence);
        System.out.println("Auto Resolve: " + result.autoResolve);
    }
}
