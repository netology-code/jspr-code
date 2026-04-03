package ru.netology;

import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.List;

public class RequestHandler implements Runnable {
    private final Socket socket;
    private final List<String> validPaths;

    public RequestHandler(Socket socket, List<String> validPaths) {
        this.socket = socket;
        this.validPaths = validPaths;
    }

    @Override
    public void run() {
        try (socket;
             var in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             var out = new BufferedOutputStream(socket.getOutputStream())) {

            handleRequest(in, out);
        } catch (IOException e) {
            System.err.println("Ошибка обработки запроса: " + e.getMessage());
        }
    }

    private void handleRequest(BufferedReader in, BufferedOutputStream out) throws IOException {
        String requestLine = in.readLine();
        if (requestLine == null || !requestLine.startsWith("GET ")) {
            sendErrorResponse(out, 400, "Bad Request");
            return;
        }

        HttpRequest httpRequest = parseHttpRequest(requestLine);

        if (!validPaths.contains(httpRequest.getPath())) {
            sendErrorResponse(out, 404, "Not Found");
            return;
        }

        // Теперь можно использовать параметры запроса
        String lastParam = httpRequest.getQueryParam("last");
        if (lastParam != null) {
            System.out.println("Параметр last: " + lastParam);
        }

        try {
            new StaticFileHandler().handleFileRequest(httpRequest.getPath(), out);
        } catch (IOException e) {
            System.err.println("Ошибка при обработке файла " + httpRequest.getPath() + ": " + e.getMessage());
            sendErrorResponse(out, 500, "Internal Server Error");
        }
    }

    private HttpRequest parseHttpRequest(String requestLine) {
        String[] parts = requestLine.split(" ");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid request line: " + requestLine);
        }

        String method = parts[0];
        String fullPath = parts[1];

        return new HttpRequest(method, fullPath);
    }

    private void sendErrorResponse(BufferedOutputStream out, int statusCode, String reason) throws IOException {
        String response = String.format(
                "HTTP/1.1 %d %s\r\n" +
                        "Content-Length: 0\r\n" +
                        "Connection: close\r\n" +
                        "\r\n",
                statusCode, reason);
        out.write(response.getBytes());
        out.flush();
    }
}
