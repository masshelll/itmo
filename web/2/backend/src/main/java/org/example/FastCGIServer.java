package org.example;
import com.fastcgi.FCGIInterface;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FastCGIServer {

    private static final List<String> history = new ArrayList<>();

    public static void main(String[] args) {
        FCGIInterface fcgi = new FCGIInterface();

        while (fcgi.FCGIaccept() >= 0) {
            long start = System.nanoTime();

            try {
                handleRequest(start);
            } catch (Exception e) {
                sendResponse(400,
                        "{\"error\":\"Некорректный запрос\"}");
            }
        }
    }

    private static void handleRequest(long start) throws Exception {
        String method = System.getProperty("REQUEST_METHOD");
        String path = System.getProperty("REQUEST_URI", "").split("\\?", 2)[0];

        if ("/api/check".equals(path) && "GET".equals(method)) {
            sendResponse(200,
                    "{\"history\":[" + String.join(",", history) + "]}");
            return;
        }

        if (!"/api/results".equals(path) && !"/api/check".equals(path)) {
            sendResponse(404,
                    "{\"error\":\"Маршрут не найден\"}");
            return;
        }

        if (!"/api/results".equals(path) || !"POST".equals(method)) {
            sendResponse(405,
                    "{\"error\":\"Метод не поддерживается\"}");
            return;
        }

        String contentType = System.getProperty("CONTENT_TYPE", "");

        if (!contentType.toLowerCase().startsWith(
                "application/x-www-form-urlencoded")) {
            sendResponse(415,
                    "{\"error\":\"Неподдерживаемый формат данных\"}");
            return;
        }

        int length = Integer.parseInt(
                System.getProperty("CONTENT_LENGTH", "0"));

        if (length <= 0 || length > 4096) {
            throw new IllegalArgumentException();
        }

        byte[] bytes = System.in.readNBytes(length);

        if (bytes.length != length) {
            throw new IllegalArgumentException();
        }

        String body = new String(bytes, StandardCharsets.UTF_8);

        Map<String, String> params = parseForm(body);

        double x = Double.parseDouble(params.get("x"));
        double y = Double.parseDouble(params.get("y"));
        double r = Double.parseDouble(params.get("r"));

        if (!Validator.isValid(x, y, r)) {
            sendResponse(400,
                    "{\"error\":\"Недопустимые координаты или R\"}");
            return;
        }

        boolean hit = AreaChecker.isHit(x, y, r);

        String time = LocalDateTime.now().toString();
        long duration = System.nanoTime() - start;

        String result = String.format(
                java.util.Locale.US,
                "{\"x\":%s,\"y\":%s,\"r\":%s," +
                        "\"hit\":%s,\"time\":\"%s\"," +
                        "\"executionTimeNs\":%d}",
                x, y, r, hit, time, duration
        );

        history.add(result);

        sendResponse(200,
                "{\"result\":" + result +
                        ",\"history\":[" +
                        String.join(",", history) + "]}");
    }

    private static Map<String, String> parseForm(String body) {
        Map<String, String> params = new HashMap<>();

        for (String pair : body.split("&")) {

            String[] parts = pair.split("=", 2);

            if (parts.length != 2) {
                throw new IllegalArgumentException();
            }

            String key = URLDecoder.decode(
                    parts[0], StandardCharsets.UTF_8);
            String value = URLDecoder.decode(
                    parts[1], StandardCharsets.UTF_8);

            if (params.putIfAbsent(key, value) != null) {
                throw new IllegalArgumentException();
            }
        }

        return params;
    }

    private static void sendResponse(int status, String json) {

        System.out.print("Status: " + status + "\r\n");
        System.out.print(
                "Content-Type: application/json; charset=UTF-8\r\n");
        System.out.print("\r\n");
        System.out.print(json);
        System.out.flush();
    }
}
