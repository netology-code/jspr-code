package ru.netology;

import org.apache.http.NameValuePair;
import org.apache.http.client.utils.URLEncodedUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class Server {
    private final int port;
    private final ExecutorService threadPool = Executors.newFixedThreadPool(64);
    private final Map<String, Handler> handlers = new ConcurrentHashMap<>();

    public Server(int port) {
        this.port = port;
    }

    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Socket socket = serverSocket.accept();
                    threadPool.execute(() -> handleClient(socket));
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            threadPool.shutdownNow();
        }
    }

    public void addHandler(String method, String path, Handler handler) {
        handlers.put(method + " " + path, handler);
    }

    private Handler findHandler(String method, String path) {
        return handlers.get(method + " " + path);
    }

    private void handleClient(Socket socket) {
        try (socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             OutputStream out = socket.getOutputStream()) {

            String requestLine = in.readLine();
            if (requestLine == null || requestLine.isEmpty()) {
                sendResponse(out, 400, "Bad Request", "Empty request");
                return;
            }

            String[] parts = requestLine.split(" ");
            if (parts.length != 3) {
                sendResponse(out, 400, "Bad Request", "Malformed request line");
                return;
            }

            String method = parts[0];
            String rawTarget = parts[1];
            String version = parts[2];

            URI uri = URI.create(rawTarget);

            String cleanPath = uri.getPath();
            List<NameValuePair> queryParams = URLEncodedUtils.parse(uri, StandardCharsets.UTF_8);

            Request request = new Request(method, cleanPath, queryParams);


            if (!"GET".equals(method)) {
                sendResponse(out, 405, "Method Not Allowed", "Only GET supported");
                return;
            }

            // Чтение заголовков
            String header;
            while ((header = in.readLine()) != null && !header.isEmpty()) {
                // Можно обработать заголовки если нужно
            }

            Handler handler = findHandler(request.getMethod(), request.getPath());
            if (handler != null) {
                handler.handle(request, out);
            } else {
                sendResponse(out, 404, "Not Found", "<h1>404 Not Found</h1>");
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void sendResponse(OutputStream out, int statusCode, String statusText, String body) throws IOException {
        byte[] bodyBytes = body.getBytes(StandardCharsets.UTF_8);
        String response =
                "HTTP/1.1 " + statusCode + " " + statusText + "\r\n" +
                        "Content-Type: text/html; charset=utf-8\r\n" +
                        "Content-Length: " + bodyBytes.length + "\r\n" +
                        "\r\n";
        out.write(response.getBytes(StandardCharsets.UTF_8));
        out.write(bodyBytes);
        out.flush();
    }
    public static void main(String[] args) {
        Server server = new Server(9999);

        server.addHandler("GET", "/", (request, out) -> {
            String body = "<h1>Server is working!</h1>";
            server.sendResponse(out, 200, "OK", body);
        });

        server.addHandler("GET", "/info", (request, out) -> {
            String lang = request.getQueryParam("lang");
            String body;
            if ("ru".equals(lang)) {
                body = "<h1>Это тестовый сервер</h1>";
            } else {
                body = "<h1>It is test server</h1>";
            }
            server.sendResponse(out, 200, "OK", body);
        });

        server.start();
    }
}