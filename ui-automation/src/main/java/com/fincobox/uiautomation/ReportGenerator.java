package com.fincobox.uiautomation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Generates JSON and HTML from AssertionResult.RunReport.
 */
public final class ReportGenerator {

    private ReportGenerator() {}

    public static String toJson(AssertionResult.RunReport report) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"baseUrl\": \"").append(escapeJson(report.baseUrl)).append("\",\n");
        sb.append("  \"branch\": \"").append(escapeJson(report.branch)).append("\",\n");
        sb.append("  \"timestamp\": \"").append(escapeJson(report.timestamp)).append("\",\n");
        sb.append("  \"total\": ").append(report.total).append(",\n");
        sb.append("  \"passed\": ").append(report.passed).append(",\n");
        sb.append("  \"failed\": ").append(report.failed).append(",\n");
        sb.append("  \"durationMs\": ").append(report.durationMs).append(",\n");
        sb.append("  \"durationFormatted\": \"").append(escapeJson(formatDuration(report.durationMs))).append("\",\n");
        sb.append("  \"results\": [\n");
        for (int i = 0; i < report.results.size(); i++) {
            AssertionResult r = report.results.get(i);
            String cat = r.category != null ? r.category : r.pageId;
            sb.append("    { \"category\": \"").append(escapeJson(cat)).append("\", \"pageId\": \"").append(escapeJson(r.pageId))
              .append("\", \"route\": \"").append(escapeJson(r.route)).append("\", \"elementKey\": \"").append(escapeJson(r.elementKey))
              .append("\", \"passed\": ").append(r.passed).append(", \"message\": \"").append(escapeJson(r.message)).append("\"");
            if (r.screenshotPath != null && !r.screenshotPath.isEmpty())
                sb.append(", \"screenshotPath\": \"").append(escapeJson(r.screenshotPath)).append("\"");
            sb.append(" }");
            if (i < report.results.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("  ],\n");
        sb.append("  \"mandatoryFieldFailures\": [\n");
        for (int i = 0; i < report.mandatoryFieldFailures.size(); i++) {
            AssertionResult r = report.mandatoryFieldFailures.get(i);
            sb.append("    { \"pageId\": \"").append(escapeJson(r.pageId)).append("\", \"route\": \"").append(escapeJson(r.route))
              .append("\", \"elementKey\": \"").append(escapeJson(r.elementKey)).append("\", \"message\": \"").append(escapeJson(r.message)).append("\"");
            if (r.screenshotPath != null && !r.screenshotPath.isEmpty())
                sb.append(", \"screenshotPath\": \"").append(escapeJson(r.screenshotPath)).append("\"");
            sb.append(" }");
            if (i < report.mandatoryFieldFailures.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("  ]\n}\n");
        return sb.toString();
    }

    public static String toHtml(AssertionResult.RunReport report) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"UTF-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><title>UI Automation Report</title>");
        sb.append("<style>");
        sb.append("*{box-sizing:border-box;} body{margin:0;font-family:'Segoe UI',system-ui,-apple-system,sans-serif;background:#f0f2f5;color:#1a1a2e;line-height:1.5;}");
        sb.append(".container{max-width:1200px;margin:0 auto;padding:1.5rem;}");
        sb.append("header{background:linear-gradient(135deg,#1a1a2e 0%,#16213e 100%);color:#fff;padding:1.5rem 0;margin-bottom:1.5rem;box-shadow:0 2px 8px rgba(0,0,0,.15);}");
        sb.append("header h1{margin:0 0 .5rem;font-size:1.75rem;font-weight:600;}");
        sb.append("header .meta{font-size:.9rem;opacity:.9;}");
        sb.append(".cards{display:grid;grid-template-columns:repeat(auto-fit,minmax(140px,1fr));gap:1rem;margin-bottom:1.5rem;}");
        sb.append(".card{background:#fff;border-radius:8px;padding:1rem;text-align:center;box-shadow:0 1px 3px rgba(0,0,0,.08);}");
        sb.append(".card .num{font-size:1.75rem;font-weight:700;} .card .label{font-size:.8rem;color:#666;text-transform:uppercase;letter-spacing:.05em;}");
        sb.append(".card.passed .num{color:#0d8050;} .card.failed .num{color:#c2302b;} .card.total .num{color:#1a1a2e;} .card.duration .num{color:#16213e;font-size:1.25rem;} .card.mandatory .num{color:#b86d07;}");
        sb.append("h2{font-size:1.15rem;margin:1.5rem 0 .75rem;color:#1a1a2e;}");
        sb.append("h3.category-heading{font-size:1rem;margin:1.25rem 0 .5rem;color:#16213e;padding-bottom:.25rem;border-bottom:1px solid #e0e0e0;}");
        sb.append(".table-wrap{background:#fff;border-radius:8px;box-shadow:0 1px 3px rgba(0,0,0,.08);overflow:auto;}");
        sb.append("table{width:100%;border-collapse:collapse;} th,td{padding:10px 12px;text-align:left;border-bottom:1px solid #e8e8e8;}");
        sb.append("th{background:#f7f8fa;font-weight:600;font-size:.85rem;color:#444;}");
        sb.append("tr:hover{background:#fafafa;}");
        sb.append(".badge{padding:4px 10px;border-radius:20px;font-size:.75rem;font-weight:600;}");
        sb.append(".badge.pass{background:#d4edda;color:#0d8050;} .badge.fail{background:#f8d7da;color:#c2302b;}");
        sb.append(".screenshot-cell img{max-width:180px;max-height:100px;border-radius:4px;border:1px solid #e0e0e0;display:block;margin-top:4px;}");
        sb.append(".screenshot-cell a{font-size:.85rem;color:#2563eb;}");
        sb.append(".failures-section{margin-bottom:2rem;}");
        sb.append(".failures-section h2{display:flex;align-items:center;gap:.5rem;} .failures-section h2 .icon{font-size:1.25rem;}");
        sb.append(".failure-card{background:#fff;border-left:4px solid #c2302b;border-radius:8px;padding:1rem 1.25rem;margin-bottom:.75rem;box-shadow:0 1px 3px rgba(0,0,0,.08);}");
        sb.append(".failure-card .page-route{font-weight:600;color:#1a1a2e;margin-bottom:.25rem;}");
        sb.append(".category-badge{display:inline-block;background:#16213e;color:#fff;padding:2px 8px;border-radius:4px;font-size:.75rem;margin-right:.5rem;}");
        sb.append(".failure-card .element{font-size:.9rem;color:#555;}");
        sb.append(".failure-card .message{font-size:.85rem;color:#c2302b;margin:.5rem 0;padding:.5rem;background:#fef2f2;border-radius:4px;}");
        sb.append(".failure-card .screenshot-cell{margin-top:.5rem;}");
        sb.append("</style></head><body><div class=\"container\">");
        sb.append("<header><h1>UI Automation Report</h1>");
        sb.append("<div class=\"meta\">Branch: ").append(escape(report.branch)).append(" &nbsp;|&nbsp; Base URL: ").append(escape(report.baseUrl)).append(" &nbsp;|&nbsp; ").append(escape(report.timestamp)).append(" &nbsp;|&nbsp; Total time: ").append(escape(formatDuration(report.durationMs))).append("</div></header>");
        sb.append("<div class=\"cards\">");
        sb.append("<div class=\"card passed\"><div class=\"num\">").append(report.passed).append("</div><div class=\"label\">Passed</div></div>");
        sb.append("<div class=\"card failed\"><div class=\"num\">").append(report.failed).append("</div><div class=\"label\">Failed</div></div>");
        sb.append("<div class=\"card total\"><div class=\"num\">").append(report.total).append("</div><div class=\"label\">Total</div></div>");
        sb.append("<div class=\"card duration\"><div class=\"num\">").append(escape(formatDuration(report.durationMs))).append("</div><div class=\"label\">Total time</div></div>");
        sb.append("<div class=\"card mandatory\"><div class=\"num\">").append(report.mandatoryFieldFailures.size()).append("</div><div class=\"label\">Mandatory failures</div></div>");
        sb.append("</div>");

        Map<String, List<AssertionResult>> byCategory = groupResultsByCategory(report.results);
        List<String> categoryOrder = List.of("Sign In", "Sign Up", "Sign Up Flow", "OTP Verification", "Forgot Password");

        boolean hasFailures = report.failed > 0 || !report.mandatoryFieldFailures.isEmpty();
        if (hasFailures) {
            sb.append("<div class=\"failures-section\"><h2><span class=\"icon\">&#9888;</span> Failed tests</h2>");
            for (String cat : categoryOrder) {
                List<AssertionResult> list = byCategory.get(cat);
                if (list == null) continue;
                for (AssertionResult r : list) {
                    if (!r.passed) {
                        sb.append("<div class=\"failure-card\">");
                        sb.append("<div class=\"page-route\"><span class=\"category-badge\">").append(escape(cat)).append("</span> ").append(escape(r.pageId)).append(" &nbsp;&rarr;&nbsp; ").append(escape(r.route)).append("</div>");
                        sb.append("<div class=\"element\">Element: ").append(escape(r.elementKey)).append("</div>");
                        sb.append("<div class=\"message\">").append(escape(r.message)).append("</div>");
                        if (r.screenshotPath != null && !r.screenshotPath.isEmpty()) {
                            sb.append("<div class=\"screenshot-cell\"><a href=\"").append(escape(r.screenshotPath)).append("\" target=\"_blank\">View screenshot</a><img src=\"").append(escape(r.screenshotPath)).append("\" alt=\"screenshot\"/></div>");
                        }
                        sb.append("</div>");
                    }
                }
            }
            for (Map.Entry<String, List<AssertionResult>> e : byCategory.entrySet()) {
                if (categoryOrder.contains(e.getKey())) continue;
                for (AssertionResult r : e.getValue()) {
                    if (!r.passed) {
                        sb.append("<div class=\"failure-card\">");
                        sb.append("<div class=\"page-route\"><span class=\"category-badge\">").append(escape(e.getKey())).append("</span> ").append(escape(r.pageId)).append(" &nbsp;&rarr;&nbsp; ").append(escape(r.route)).append("</div>");
                        sb.append("<div class=\"element\">Element: ").append(escape(r.elementKey)).append("</div>");
                        sb.append("<div class=\"message\">").append(escape(r.message)).append("</div>");
                        if (r.screenshotPath != null && !r.screenshotPath.isEmpty()) {
                            sb.append("<div class=\"screenshot-cell\"><a href=\"").append(escape(r.screenshotPath)).append("\" target=\"_blank\">View screenshot</a><img src=\"").append(escape(r.screenshotPath)).append("\" alt=\"screenshot\"/></div>");
                        }
                        sb.append("</div>");
                    }
                }
            }
            for (AssertionResult r : report.mandatoryFieldFailures) {
                sb.append("<div class=\"failure-card\">");
                sb.append("<div class=\"page-route\">").append(escape(r.pageId)).append(" &nbsp;&rarr;&nbsp; ").append(escape(r.route)).append(" <span class=\"badge fail\">Mandatory</span></div>");
                sb.append("<div class=\"element\">Field: ").append(escape(r.elementKey)).append("</div>");
                sb.append("<div class=\"message\">").append(escape(r.message)).append("</div>");
                if (r.screenshotPath != null && !r.screenshotPath.isEmpty()) {
                    sb.append("<div class=\"screenshot-cell\"><a href=\"").append(escape(r.screenshotPath)).append("\" target=\"_blank\">View screenshot</a><img src=\"").append(escape(r.screenshotPath)).append("\" alt=\"screenshot\"/></div>");
                }
                sb.append("</div>");
            }
            sb.append("</div>");
        }

        sb.append("<h2>Assertion results by functionality</h2>");
        for (String cat : categoryOrder) {
            List<AssertionResult> list = byCategory.get(cat);
            if (list == null || list.isEmpty()) continue;
            sb.append("<h3 class=\"category-heading\">").append(escape(cat)).append("</h3>");
            sb.append("<div class=\"table-wrap\"><table><thead><tr><th>Page</th><th>Route</th><th>Element</th><th>Status</th><th>Message</th><th>Screenshot</th></tr></thead><tbody>");
            for (AssertionResult r : list) {
                String badgeClass = r.passed ? "pass" : "fail";
                String screenshotCell = "";
                if (!r.passed && r.screenshotPath != null && !r.screenshotPath.isEmpty()) {
                    screenshotCell = "<div class=\"screenshot-cell\"><a href=\"" + escape(r.screenshotPath) + "\" target=\"_blank\">View</a><img src=\"" + escape(r.screenshotPath) + "\" alt=\"screenshot\"/></div>";
                }
                sb.append("<tr><td>").append(escape(r.pageId)).append("</td><td>").append(escape(r.route)).append("</td><td>").append(escape(r.elementKey))
                  .append("</td><td><span class=\"badge ").append(badgeClass).append("\">").append(r.passed ? "PASS" : "FAIL").append("</span></td><td>").append(escape(r.message)).append("</td><td>").append(screenshotCell).append("</td></tr>");
            }
            sb.append("</tbody></table></div>");
        }
        for (Map.Entry<String, List<AssertionResult>> e : byCategory.entrySet()) {
            if (categoryOrder.contains(e.getKey())) continue;
            List<AssertionResult> list = e.getValue();
            if (list.isEmpty()) continue;
            sb.append("<h3 class=\"category-heading\">").append(escape(e.getKey())).append("</h3>");
            sb.append("<div class=\"table-wrap\"><table><thead><tr><th>Page</th><th>Route</th><th>Element</th><th>Status</th><th>Message</th><th>Screenshot</th></tr></thead><tbody>");
            for (AssertionResult r : list) {
                String badgeClass = r.passed ? "pass" : "fail";
                String screenshotCell = "";
                if (!r.passed && r.screenshotPath != null && !r.screenshotPath.isEmpty()) {
                    screenshotCell = "<div class=\"screenshot-cell\"><a href=\"" + escape(r.screenshotPath) + "\" target=\"_blank\">View</a><img src=\"" + escape(r.screenshotPath) + "\" alt=\"screenshot\"/></div>";
                }
                sb.append("<tr><td>").append(escape(r.pageId)).append("</td><td>").append(escape(r.route)).append("</td><td>").append(escape(r.elementKey))
                  .append("</td><td><span class=\"badge ").append(badgeClass).append("\">").append(r.passed ? "PASS" : "FAIL").append("</span></td><td>").append(escape(r.message)).append("</td><td>").append(screenshotCell).append("</td></tr>");
            }
            sb.append("</tbody></table></div>");
        }

        if (!report.mandatoryFieldFailures.isEmpty()) {
            sb.append("<h2>Mandatory field regressions</h2>");
            sb.append("<div class=\"table-wrap\"><table><thead><tr><th>Page</th><th>Route</th><th>Field</th><th>Message</th><th>Screenshot</th></tr></thead><tbody>");
            for (AssertionResult r : report.mandatoryFieldFailures) {
                String screenshotCell = "";
                if (r.screenshotPath != null && !r.screenshotPath.isEmpty()) {
                    screenshotCell = "<div class=\"screenshot-cell\"><a href=\"" + escape(r.screenshotPath) + "\" target=\"_blank\">View</a><img src=\"" + escape(r.screenshotPath) + "\" alt=\"screenshot\"/></div>";
                }
                sb.append("<tr><td>").append(escape(r.pageId)).append("</td><td>").append(escape(r.route)).append("</td><td>").append(escape(r.elementKey))
                  .append("</td><td><span class=\"badge fail\">").append(escape(r.message)).append("</span></td><td>").append(screenshotCell).append("</td></tr>");
            }
            sb.append("</tbody></table></div>");
        }
        sb.append("</div></body></html>");
        return sb.toString();
    }

    private static String formatDuration(long ms) {
        if (ms < 0) return "—";
        if (ms < 1000) return ms + " ms";
        long sec = ms / 1000;
        long min = sec / 60;
        sec = sec % 60;
        if (min > 0) return min + " m " + sec + " s";
        return sec + " s";
    }

    private static Map<String, List<AssertionResult>> groupResultsByCategory(List<AssertionResult> results) {
        Map<String, List<AssertionResult>> map = new LinkedHashMap<>();
        for (AssertionResult r : results) {
            String cat = r.category != null && !r.category.isEmpty() ? r.category : r.pageId;
            map.computeIfAbsent(cat, k -> new ArrayList<>()).add(r);
        }
        return map;
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }
}
