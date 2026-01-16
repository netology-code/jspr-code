package ru.netology;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
  public static void main(String[] args) {

    ExecutorService executor = Executors.newFixedThreadPool(64);
    Server server = new Server(9999, executor);
    server.start();
  }

  public static class Server {

    private final int port;
    private final ExecutorService executor;

    public Server(int port, ExecutorService executor) {
      this.port = port;
      this.executor = executor;
    }
    public void start(){
      try(ServerSocket serverSocket = new ServerSocket(port)) {
        System.out.println("Сервер запущен на порту " + port);
        while (true){
          Socket socket = serverSocket.accept();
          executor.execute(new ConnectionHandler(socket));
        }
      } catch (IOException e) {
          throw new RuntimeException(e);
      }
    }
  }

  public static class ConnectionHandler implements Runnable{
    private final Socket socket;
    private static final List<String> VALID_PATHS = List.of(
            "/index.html", "/spring.svg", "/spring.png",
            "/resources.html", "/styles.css", "/app.js", "/links.html",
            "/forms.html", "/classic.html", "/events.html", "/events.js"
    );

    public ConnectionHandler(Socket socket) {
      this.socket = socket;
    }

    @Override
    public void run() {
      try(BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
          BufferedOutputStream out = new BufferedOutputStream(socket.getOutputStream()))
      {
        final var requestLine = in.readLine();
        if (requestLine == null){
          return;
        }

        final var parts = requestLine.split(" ");
        if (parts.length != 3) {
          return;
        }

        final var path = parts[1];

        if (!VALID_PATHS.contains(path)) {
          out.write((
                  "HTTP/1.1 404 Not Found\r\n" +
                          "Content-Length: 0\r\n" +
                          "Connection: close\r\n" +
                          "\r\n"
          ).getBytes());
          out.flush();
          return;
        }

        final var filePath = Path.of(".", "public", path);
        final var mimeType = Files.probeContentType(filePath);

        // special case for classic
        if (path.equals("/classic.html")) {
          final var template = Files.readString(filePath);
          final var content = template.replace(
                  "{time}",
                  LocalDateTime.now().toString()
          ).getBytes();
          out.write((
                  "HTTP/1.1 200 OK\r\n" +
                          "Content-Type: " + mimeType + "\r\n" +
                          "Content-Length: " + content.length + "\r\n" +
                          "Connection: close\r\n" +
                          "\r\n"
          ).getBytes());
          out.write(content);
          out.flush();
          return;
        }

        final var length = Files.size(filePath);
        out.write((
                "HTTP/1.1 200 OK\r\n" +
                        "Content-Type: " + mimeType + "\r\n" +
                        "Content-Length: " + length + "\r\n" +
                        "Connection: close\r\n" +
                        "\r\n"
        ).getBytes());
        Files.copy(filePath, out);
        out.flush();
      } catch (IOException e) {
        e.printStackTrace();
      } finally {
        try {
          socket.close();
        } catch (IOException e) {
          e.printStackTrace();
        }
      }
    }
  }
}


