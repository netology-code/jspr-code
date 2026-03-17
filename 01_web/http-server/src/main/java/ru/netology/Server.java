package ru.netology;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
    private final int port;
    private final List<String> validPaths;
    private final ExecutorService threadPool;
    private volatile boolean running = false;

    public Server(int port, List<String> validPaths) {
        this.port = port;
        this.validPaths = validPaths;
        // Пул из 64 потоков
        this.threadPool = Executors.newFixedThreadPool(64);
    }

    /**
     * Запуск сервера
     */
    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            running = true;
            System.out.println("Сервер запущен на порту " + port + ". Ожидание подключений...");

            while (running) {
                try {
                    var socket = serverSocket.accept();
                    // Обрабатываем каждое подключение в отдельном потоке из пула
                    threadPool.submit(new RequestHandler(socket, validPaths));
                } catch (IOException e) {
                    if (running) {
                        System.err.println("Ошибка при принятии подключения: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
                System.err.println("Не удалось запустить сервер: " + e.getMessage());
            } finally {
                stop();
            }
        }

        /**
         * Остановка сервера
         */
        public void stop() {
            running = false;
            threadPool.shutdown();
            try {
                if (!threadPool.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS)) {
                    threadPool.shutdownNow();
                }
            } catch (InterruptedException e) {
                threadPool.shutdownNow();
                Thread.currentThread().interrupt();
            }
            System.out.println("Сервер остановлен");
        }
}
