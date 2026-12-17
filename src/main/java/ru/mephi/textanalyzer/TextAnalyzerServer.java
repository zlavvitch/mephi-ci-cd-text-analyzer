package ru.mephi.textanalyzer;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public final class TextAnalyzerServer {
    private TextAnalyzerServer() {}

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(
                new InetSocketAddress("0.0.0.0", port), 0);

        server.createContext("/health", exchange -> {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            sendJson(exchange, 200, "{\"status\":\"ok\"}");
        });

        server.createContext("/analyze", exchange -> {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }

            String text;
            try {
                text = queryParam(
                        exchange.getRequestURI().getRawQuery(), "text");
            } catch (IllegalArgumentException ex) {
                sendJson(exchange, 400, "{\"error\":\"Invalid query\"}");
                return;
            }

            if (text == null) {
                sendJson(exchange, 400, "{\"error\":\"Missing text parameter\"}");
                return;
            }

            TextAnalyzer.Statistics stats = TextAnalyzer.analyze(text);
            String json = "{\"characters\":" + stats.characters()
                    + ",\"words\":" + stats.words()
                    + ",\"lines\":" + stats.lines() + "}";

            sendJson(exchange, 200, json);
        });

        server.start();
        System.out.println("Text Analyzer API listening on port " + port);
    }

    private static String queryParam(String rawQuery, String expectedName) {
        if (rawQuery == null) return null;

        for (String part : rawQuery.split("&")) {
            String[] pair = part.split("=", 2);
            String name = URLDecoder.decode(
                    pair[0], StandardCharsets.UTF_8);

            if (expectedName.equals(name)) {
                return URLDecoder.decode(
                        pair.length == 2 ? pair[1] : "",
                        StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    private static void sendJson(
            HttpExchange exchange, int code, String json) throws IOException {
        byte[] response = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(code, response.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(response);
        }
    }
}
