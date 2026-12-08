package com.student;

import com.student.model.Student;
import com.student.service.StudentOperations;
import com.student.service.StudentService;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class Main {

    private static final StudentOperations service = new StudentService();

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 8090), 0);

        server.createContext("/students", Main::handleStudents);
        server.createContext("/", Main::handleFrontend);

        server.start();

        System.out.println("Server started successfully!");
        System.out.println("Open http://localhost:8090");
    }

    private static void handleStudents(HttpExchange exchange)
            throws IOException {

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {
            if (path.equals("/students")) {

                if (method.equals("GET")) {
                    String json = service.viewStudents()
                            .stream()
                            .map(Main::toJson)
                            .collect(Collectors.joining(",", "[", "]"));

                    send(exchange, 200, json);

                } else if (method.equals("POST")) {
                    Map<String, String> data = readForm(exchange);

                    Student student = new Student(
                            Integer.parseInt(data.get("id")),
                            data.getOrDefault("name", ""),
                            data.getOrDefault("course", ""),
                            Double.parseDouble(data.getOrDefault("marks", "NaN"))
                    );

                    service.addStudent(student);
                    send(exchange, 201, "{\"message\":\"Student added\"}");

                } else {
                    send(exchange, 405, "{\"message\":\"Method not allowed\"}");
                }

            } else if (path.matches("/students/[0-9]+")) {

                int id = Integer.parseInt(path.substring(10));

                switch (method) {

                    case "GET":
                        Student student = service.searchStudent(id);

                        if (student != null) {
                            send(exchange, 200, toJson(student));
                        } else {
                            send(exchange, 404, "{\"message\":\"Student not found\"}");
                        }
                        break;

                    case "PUT":
                        Map<String, String> data = readForm(exchange);

                        Student updatedStudent = new Student(
                                id,
                                data.getOrDefault("name", ""),
                                data.getOrDefault("course", ""),
                                Double.parseDouble(data.getOrDefault("marks", "NaN"))
                        );

                        if (service.updateStudent(updatedStudent)) {
                            send(exchange, 200, "{\"message\":\"Student updated\"}");
                        } else {
                            send(exchange, 404, "{\"message\":\"Student not found\"}");
                        }
                        break;

                    case "DELETE":
                        if (service.deleteStudent(id)) {
                            send(exchange, 200, "{\"message\":\"Student deleted\"}");
                        } else {
                            send(exchange, 404, "{\"message\":\"Student not found\"}");
                        }
                        break;

                    default:
                        send(exchange, 405, "{\"message\":\"Method not allowed\"}");
                }

            } else {
                send(exchange, 404, "{\"message\":\"Invalid endpoint\"}");
            }

        } catch (IllegalArgumentException e) {
            send(exchange, 400,
                    "{\"message\":" + quote(e.getMessage()) + "}");
        }
    }

    private static Map<String, String> readForm(HttpExchange exchange)
            throws IOException {

        String body = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8);

        Map<String, String> data = new HashMap<>();

        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);

            if (parts.length == 2) {
                data.put(
                        URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                );
            }
        }

        return data;
    }

    private static String toJson(Student student) {
        return "{"
                + "\"id\":" + student.getId()
                + ",\"name\":" + quote(student.getName())
                + ",\"course\":" + quote(student.getCourse())
                + ",\"marks\":" + student.getMarks()
                + ",\"grade\":" + quote(student.getGrade())
                + "}";
    }

    private static String quote(String value) {
        if (value == null) value = "";

        StringBuilder result = new StringBuilder("\"");

        for (char c : value.toCharArray()) {
            if (c == '"' || c == '\\') {
                result.append('\\').append(c);
            } else if (c < 32) {
                result.append(String.format("\\u%04x", (int) c));
            } else {
                result.append(c);
            }
        }

        return result.append('"').toString();
    }

    private static void send(HttpExchange exchange,
                             int status, String response)
            throws IOException {

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8");

        exchange.sendResponseHeaders(status, bytes.length);

        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    private static void handleFrontend(HttpExchange exchange)
            throws IOException {

        String path = exchange.getRequestURI().getPath();

        if (!exchange.getRequestMethod().equals("GET")) {
            send(exchange, 405, "{\"message\":\"Method not allowed\"}");
            return;
        }

        String file;
        String contentType;

        switch (path) {
            case "/":
            case "/index.html":
                file = "index.html";
                contentType = "text/html";
                break;

            case "/style.css":
                file = "style.css";
                contentType = "text/css";
                break;

            case "/script.js":
                file = "script.js";
                contentType = "application/javascript";
                break;

            default:
                send(exchange, 404, "{\"message\":\"File not found\"}");
                return;
        }

        Path filePath = Path.of("frontend", file);

        if (!Files.exists(filePath)) {
            send(exchange, 404, "{\"message\":\"File not found\"}");
            return;
        }

        byte[] bytes = Files.readAllBytes(filePath);

        exchange.getResponseHeaders().set(
                "Content-Type", contentType + "; charset=UTF-8");

        exchange.sendResponseHeaders(200, bytes.length);

        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }
}