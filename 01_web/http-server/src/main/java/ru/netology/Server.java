package ru.netology;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;

public class Server {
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
