package ru.netology;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

public class StaticFileHandler {
    public void handleFileRequest(String path, BufferedOutputStream out) throws IOException {
        Path filePath = Path.of(".", "public", path);
        String mimeType = Files.probeContentType(filePath);

        if (path.equals("/classic.html")) {
            handleClassicHtml(filePath, mimeType, out);
        } else {
            handleStaticFile(filePath, mimeType, out);
        }
    }

    private void handleClassicHtml(Path filePath, String mimeType, BufferedOutputStream out) throws IOException {
        String template = Files.readString(filePath);
        byte[] content = template.replace("{time}", LocalDateTime.now().toString()).getBytes();

        String headers = String.format(
                "HTTP/1.1 200 OK\r\n" +
                        "Content-Type: %s\r\n" +
                        "Content-Length: %d\r\n" +
                        "Connection: close\r\n" +
                        "\r\n",
                mimeType, content.length);
        out.write(headers.getBytes());
        out.write(content);
        out.flush();
    }

    private void handleStaticFile(Path filePath, String mimeType, BufferedOutputStream out) throws IOException {
        long length = Files.size(filePath);
        String headers = String.format(
                "HTTP/1.1 200 OK\r\n" +
                        "Content-Type: %s\r\n" +
                        "Content-Length: %d\r\n" +
                        "Connection: close\r\n" +
                        "\r\n",
                mimeType, length);
        out.write(headers.getBytes());
        Files.copy(filePath, out);
        out.flush();
    }
}
