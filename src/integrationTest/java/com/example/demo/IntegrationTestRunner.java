package com.example.demo;

import io.restassured.RestAssured;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

import java.io.PrintWriter;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectPackage;

public class IntegrationTestRunner {

    public static void main(String[] args) {
        String host = System.getProperty("integration.test.host", "localhost");
        int port = Integer.getInteger("integration.test.port", 8080);

        RestAssured.baseURI = "http://" + host;
        RestAssured.port = port;

        Launcher launcher = LauncherFactory.create();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        launcher.registerTestExecutionListeners(listener);

        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectPackage("com.example.demo"))
                .build();
        launcher.execute(request);

        TestExecutionSummary summary = listener.getSummary();
        summary.printTo(new PrintWriter(System.out, true));
        summary.printFailuresTo(new PrintWriter(System.err, true));


        long failedCount = summary.getTestsFailedCount();
        if (failedCount == 0) {
            System.exit(0);
        }

        boolean allFailuresAreWarnings = summary.getFailures().stream()
                .allMatch(failure -> failure.getTestIdentifier().getTags().stream()
                        .anyMatch(tag -> tag.getName().equalsIgnoreCase("WARN")));

        if (allFailuresAreWarnings) {
            System.exit(2);
        } else {
            System.exit(1);
        }
    }
}
