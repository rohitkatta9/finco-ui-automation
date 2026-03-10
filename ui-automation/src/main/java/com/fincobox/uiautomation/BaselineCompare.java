package com.fincobox.uiautomation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Compares current results JSON to baseline (e.g. from main) and reports regressions.
 * Usage: run with REPORT_DIR and ensure baseline-results.json exists (from a green run on main).
 * Current results: results-latest.json. Output: regression list to console and regression-report.json.
 */
public final class BaselineCompare {

    public static void main(String[] args) throws Exception {
        Path reportDir = Path.of(System.getenv("REPORT_DIR") != null ? System.getenv("REPORT_DIR") : "ui-automation-reports");
        Path baselineFile = reportDir.resolve("baseline-results.json");
        Path currentFile = reportDir.resolve("results-latest.json");

        if (args.length >= 2) {
            baselineFile = Path.of(args[0]);
            currentFile = Path.of(args[1]);
        } else if (args.length == 1) {
            baselineFile = Path.of(args[0]);
        }

        if (!Files.exists(baselineFile)) {
            System.err.println("Baseline file not found: " + baselineFile.toAbsolutePath());
            System.err.println("Create it by running UI automation on main and copying results-<timestamp>.json to baseline-results.json");
            System.exit(1);
        }
        if (!Files.exists(currentFile)) {
            System.err.println("Current results not found: " + currentFile.toAbsolutePath());
            System.exit(1);
        }

        ObjectMapper mapper = new ObjectMapper();
        JsonNode baseline = mapper.readTree(Files.readString(baselineFile));
        JsonNode current = mapper.readTree(Files.readString(currentFile));

        Set<String> baselinePassed = new HashSet<>();
        for (JsonNode r : baseline.path("results")) {
            if (r.path("passed").asBoolean()) {
                String key = r.path("pageId").asText() + "::" + r.path("elementKey").asText();
                baselinePassed.add(key);
            }
        }

        List<String> regressions = new ArrayList<>();
        for (JsonNode r : current.path("results")) {
            if (!r.path("passed").asBoolean()) {
                String k = r.path("pageId").asText() + "::" + r.path("elementKey").asText();
                if (baselinePassed.contains(k)) {
                    regressions.add("Regression: " + k + " - " + r.path("message").asText());
                }
            }
        }
        for (JsonNode r : current.path("mandatoryFieldFailures")) {
            regressions.add("Mandatory field: " + r.path("pageId").asText() + "::" + r.path("elementKey").asText() + " - " + r.path("message").asText());
        }

        Path outFile = reportDir.resolve("regression-report.json");
        Files.createDirectories(reportDir);
        String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(regressions);
        Files.writeString(outFile, json);

        System.out.println("Baseline: " + baselineFile + " vs Current: " + currentFile);
        System.out.println("Regressions: " + regressions.size());
        for (String s : regressions) {
            System.out.println("  " + s);
        }
        System.out.println("Written: " + outFile.toAbsolutePath());

        if (!regressions.isEmpty()) {
            System.exit(1);
        }
    }
}
