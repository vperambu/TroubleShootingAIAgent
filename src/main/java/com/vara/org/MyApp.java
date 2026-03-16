package com.vara.org;

import java.util.Scanner;

public class MyApp {

    public static void main(String[] args) {

        TroubleshootingAgent agent = new TroubleshootingAgent();
        Scanner scanner = new Scanner(System.in);

        System.out.println("==============================================");
        System.out.println("   PROD STORE TROUBLESHOOTING AGENT (Vara-DEMO)    ");
        System.out.println("==============================================");
        System.out.println("Type a message like: 'Store #245 is not working'");
        System.out.println("Type 'exit' to quit.");
        System.out.println();

        while (true) {
            System.out.print("Please enter your message : ");
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("exit")) {
                System.out.println("Exiting agent...");
                break;
            }

            // Step 1: Sanitize input (guardrail)
            TroubleshootingAgent.StoreRequest req = agent.sanitizeInput(input);

            // Step 2: Run full agent workflow
            TroubleshootingAgent.DiagnosisResult result = agent.run(req);

            // Step 3: Print output
            System.out.println("\n--- Agent Response ---");
            System.out.println("Store ID: " + req.storeId);
            System.out.println("Region: " + req.region);
            System.out.println("Diagnosis: " + result.diagnosis);
            System.out.println("Action: " + result.action);
            System.out.println("Confidence: " + result.confidence);
            System.out.println("Auto Resolve: " + result.autoResolve);
            System.out.println("-----------------------\n");
        }

        scanner.close();
    }
}
