package com.campuscare.web;

import com.campuscare.model.Complaint;
import com.campuscare.model.ComplaintCategory;
import com.campuscare.model.ComplaintStatus;
import com.campuscare.model.Role;
import com.campuscare.model.TimelineEvent;
import com.campuscare.model.User;
import com.campuscare.service.AuthService;
import com.campuscare.service.ComplaintService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

/**
 * Production-ready Embedded Java HTTP & REST API Web Server for CampusCare.
 * Runs on Render, Railway, Heroku, or on-premise university server.
 * Connects directly to Java backend services (ComplaintService, AuthService, SQLite).
 */
public class WebServer {

    private static final ComplaintService complaintService = ComplaintService.getInstance();
    private static final AuthService authService = AuthService.getInstance();

    public static void main(String[] args) throws IOException {
        int port = 8080;
        String portEnv = System.getenv("PORT");
        if (portEnv != null && !portEnv.trim().isEmpty()) {
            try {
                port = Integer.parseInt(portEnv.trim());
            } catch (NumberFormatException ignored) {}
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // REST API routes
        server.createContext("/api/complaints", new ComplaintsApiHandler());
        server.createContext("/api/upvote", new UpvoteApiHandler());
        server.createContext("/api/stats", new StatsApiHandler());
        server.createContext("/api/login", new LoginApiHandler());
        server.createContext("/api/change-password", new ChangePasswordApiHandler());

        // Static files (index.html, etc.)
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null);

        System.out.println("==================================================");
        System.out.println("  CampusCare (BBS-UTECH) Java Web Server Active");
        System.out.println("  Backend Engine: 100% Pure Java (JDK 17)");
        System.out.println("  Listening Port: " + port);
        System.out.println("  Live URL:       http://localhost:" + port);
        System.out.println("==================================================");

        server.start();
    }

    // ==========================================
    // REST API: /api/complaints
    // ==========================================
    static class ComplaintsApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);

            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                List<Complaint> list = complaintService.getAllComplaints();
                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) json.append(",");
                    json.append(complaintToJson(list.get(i)));
                }
                json.append("]");
                sendJsonResponse(exchange, 200, json.toString());
                return;
            }

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                Map<String, String> params = parseJsonOrForm(body);

                String title = sanitizeInput(params.getOrDefault("title", "Untitled Campus Issue"));
                String description = sanitizeInput(params.getOrDefault("description", ""));
                String categoryStr = sanitizeInput(params.getOrDefault("category", "Maintenance"));
                String location = sanitizeInput(params.getOrDefault("location", "Academic Block"));
                boolean isAnon = "true".equalsIgnoreCase(params.getOrDefault("isAnonymous", "false"));
                String email = sanitizeInput(params.getOrDefault("email", "student@bbs-utech.edu.pk"));

                ComplaintCategory cat = ComplaintCategory.fromString(categoryStr);

                User submitter = authService.loginAsDemo(Role.STUDENT);
                if (email != null && !email.isEmpty()) {
                    User u = com.campuscare.db.DatabaseManager.getInstance().getUserByEmail(email);
                    if (u != null) submitter = u;
                }

                Complaint created = complaintService.submitComplaint(title, description, cat, location, isAnon, null, submitter);
                sendJsonResponse(exchange, 201, complaintToJson(created));
                return;
            }

            exchange.sendResponseHeaders(405, -1);
        }
    }

    // ==========================================
    // REST API: /api/change-password
    // ==========================================
    static class ChangePasswordApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);

            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                Map<String, String> params = parseJsonOrForm(body);
                String email = params.getOrDefault("email", "");
                String oldPass = params.getOrDefault("oldPassword", "");
                String newPass = params.getOrDefault("newPassword", "");

                boolean success = authService.changePassword(email, oldPass, newPass);
                if (success) {
                    sendJsonResponse(exchange, 200, "{\"success\":true,\"message\":\"Password updated successfully!\"}");
                } else {
                    sendJsonResponse(exchange, 400, "{\"success\":false,\"message\":\"Current password incorrect or new password invalid.\"}");
                }
                return;
            }

            exchange.sendResponseHeaders(405, -1);
        }
    }

    // ==========================================
    // REST API: /api/upvote
    // ==========================================
    static class UpvoteApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);

            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                Map<String, String> params = parseJsonOrForm(body);
                String id = params.get("id");
                String email = params.getOrDefault("email", "voter@bbs-utech.edu.pk");

                if (id != null && !id.trim().isEmpty()) {
                    complaintService.toggleUpvote(id.trim(), email);
                    Complaint updated = complaintService.getComplaintById(id.trim());
                    int count = updated != null ? updated.getUpvotes() : 0;
                    sendJsonResponse(exchange, 200, "{\"success\":true,\"id\":\"" + id + "\",\"upvotes\":" + count + "}");
                    return;
                }
                sendJsonResponse(exchange, 400, "{\"success\":false,\"error\":\"Missing complaint id\"}");
                return;
            }

            exchange.sendResponseHeaders(405, -1);
        }
    }

    // ==========================================
    // REST API: /api/stats
    // ==========================================
    static class StatsApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);

            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            ComplaintService.DashboardStats stats = complaintService.getStats();
            String json = "{"
                    + "\"totalComplaints\":" + stats.totalComplaints + ","
                    + "\"openNow\":" + stats.openNow + ","
                    + "\"avgResolution\":\"" + escapeJson(stats.avgResolution) + "\","
                    + "\"satisfaction\":\"" + escapeJson(stats.satisfaction) + "\""
                    + "}";
            sendJsonResponse(exchange, 200, json);
        }
    }

    // ==========================================
    // REST API: /api/login
    // ==========================================
    static class LoginApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);

            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                Map<String, String> params = parseJsonOrForm(body);
                String email = params.getOrDefault("email", "");
                String pass = params.getOrDefault("password", "");

                AuthService.LoginResult res = authService.login(email, pass, null);
                if (res.isSuccess() && res.getUser() != null) {
                    User u = res.getUser();
                    String userJson = "{\"id\":\"" + escapeJson(u.getId()) + "\",\"name\":\"" + escapeJson(u.getName())
                            + "\",\"email\":\"" + escapeJson(u.getEmail()) + "\",\"role\":\"" + u.getRole().name() + "\"}";
                    sendJsonResponse(exchange, 200, "{\"success\":true,\"user\":" + userJson + "}");
                } else {
                    sendJsonResponse(exchange, 401, "{\"success\":false,\"message\":\"" + escapeJson(res.getMessage()) + "\"}");
                }
                return;
            }

            exchange.sendResponseHeaders(405, -1);
        }
    }

    // ==========================================
    // STATIC FILE HANDLER
    // ==========================================
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String rawPath = exchange.getRequestURI().getPath();
            if (rawPath == null || rawPath.equals("/") || rawPath.isEmpty()) {
                rawPath = "/index.html";
            }

            if (rawPath.contains("..")) {
                String bad = "403 Forbidden";
                exchange.sendResponseHeaders(403, bad.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bad.getBytes());
                }
                return;
            }

            File target = new File("." + rawPath);
            if (!target.exists() || target.isDirectory()) {
                target = new File("index.html");
            }

            if (target.exists() && target.isFile()) {
                byte[] data = Files.readAllBytes(target.toPath());
                String name = target.getName().toLowerCase();
                String contentType = "text/html; charset=utf-8";
                if (name.endsWith(".css")) contentType = "text/css; charset=utf-8";
                else if (name.endsWith(".js")) contentType = "application/javascript; charset=utf-8";
                else if (name.endsWith(".json")) contentType = "application/json; charset=utf-8";
                else if (name.endsWith(".png")) contentType = "image/png";
                else if (name.endsWith(".jpg") || name.endsWith(".jpeg")) contentType = "image/jpeg";
                else if (name.endsWith(".pdf")) contentType = "application/pdf";

                exchange.getResponseHeaders().set("Content-Type", contentType);
                addCorsHeaders(exchange);
                exchange.sendResponseHeaders(200, data.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(data);
                }
            } else {
                String notFound = "404 Not Found";
                exchange.sendResponseHeaders(404, notFound.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(notFound.getBytes());
                }
            }
        }
    }

    // ==========================================
    // UTILITY HELPERS
    // ==========================================
    private static void addCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }

    private static void sendJsonResponse(HttpExchange exchange, int code, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[1024];
            int n;
            while ((n = is.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            return baos.toString(StandardCharsets.UTF_8);
        }
    }

    private static Map<String, String> parseJsonOrForm(String body) {
        Map<String, String> map = new HashMap<>();
        if (body == null || body.trim().isEmpty()) return map;

        String trimmed = body.trim();
        if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
            // Simple key-value JSON extractor
            String inner = trimmed.substring(1, trimmed.length() - 1);
            String[] parts = inner.split(",");
            for (String p : parts) {
                int colon = p.indexOf(":");
                if (colon > 0) {
                    String k = p.substring(0, colon).trim().replace("\"", "");
                    String v = p.substring(colon + 1).trim().replace("\"", "");
                    map.put(k, v);
                }
            }
        } else {
            // Form URL Encoded
            String[] pairs = trimmed.split("&");
            for (String pair : pairs) {
                int eq = pair.indexOf("=");
                if (eq > 0) {
                    String k = URLDecoder.decode(pair.substring(0, eq), StandardCharsets.UTF_8);
                    String v = URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8);
                    map.put(k, v);
                }
            }
        }
        return map;
    }

    private static String complaintToJson(Complaint c) {
        if (c == null) return "{}";
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"id\":\"").append(escapeJson(c.getId())).append("\",");
        sb.append("\"title\":\"").append(escapeJson(c.getTitle())).append("\",");
        sb.append("\"description\":\"").append(escapeJson(c.getDescription())).append("\",");
        sb.append("\"category\":\"").append(c.getCategory() != null ? c.getCategory().getLabel() : "Maintenance").append("\",");
        sb.append("\"location\":\"").append(escapeJson(c.getLocation())).append("\",");
        sb.append("\"status\":\"").append(c.getStatus() != null ? c.getStatus().getLabel() : "Submitted").append("\",");
        sb.append("\"isAnonymous\":").append(c.isAnonymous()).append(",");
        sb.append("\"submitter\":\"").append(escapeJson(c.getDisplaySubmitter(null))).append("\",");
        sb.append("\"createdAt\":\"").append(escapeJson(c.getCreatedAt())).append("\",");
        sb.append("\"upvotes\":").append(c.getUpvotes()).append(",");
        sb.append("\"adminRemarks\":\"").append(escapeJson(c.getAdminRemarks() != null ? c.getAdminRemarks() : "")).append("\",");

        sb.append("\"timeline\":[");
        List<TimelineEvent> tl = c.getTimeline();
        if (tl != null) {
            for (int j = 0; j < tl.size(); j++) {
                TimelineEvent te = tl.get(j);
                if (j > 0) sb.append(",");
                sb.append("{")
                        .append("\"step\":").append(te.getStepNumber()).append(",")
                        .append("\"title\":\"").append(escapeJson(te.getTitle())).append("\",")
                        .append("\"description\":\"").append(escapeJson(te.getSubtitle())).append("\",")
                        .append("\"time\":\"").append(escapeJson(te.getTimestamp())).append("\",")
                        .append("\"actor\":\"").append(escapeJson(te.getActor())).append("\",")
                        .append("\"completed\":").append(te.isCompleted()).append(",")
                        .append("\"current\":").append(te.isCurrent())
                        .append("}");
            }
        }
        sb.append("]");
        sb.append("}");
        return sb.toString();
    }

    private static String sanitizeInput(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;")
                .trim();
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
