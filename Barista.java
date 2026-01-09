import Helpers.ClientHandler;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class Barista {
    private static final int PORT = 8888;
    private static final ExecutorService clientPool = Executors.newFixedThreadPool(10);

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Barista server is running...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(clientSocket);
                clientPool.submit(clientHandler);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
