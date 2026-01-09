package Helpers;

import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String clientName;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // Read the client name (customer)
            clientName = in.readLine();

            // Add the client to the café
            OrderManager.addClient(clientName);

            out.println("Hello, " + clientName + "! Welcome to the Virtual Café.");

            String command;
            while ((command = in.readLine()) != null) {
                // Check for "exit" command
                if ("exit".equalsIgnoreCase(command.trim())) {
                    System.out.println(clientName + " has left the cafe.");
                    break; // Exit the loop to close the connection
                }
                handleCommand(command);
            }
        } catch (SocketException e) {
            System.err.println("Connection with client " + clientName + " closed unexpectedly: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("I/O error with client " + clientName + ": " + e.getMessage());
        } finally {
            try {
                // Ensure client is removed when they disconnect
                if (clientName != null) {
                    OrderManager.removeClient(clientName, out, socket); // Match the expected signature
                }
                if (socket != null && !socket.isClosed()) {
                    socket.close(); // Close the socket explicitly
                }
            } catch (IOException e) {
                System.err.println("Error closing socket for client " + clientName + ": " + e.getMessage());
            }
        }
    }


    private void handleCommand(String command) {
        String[] tokens = command.split(" ");
        switch (tokens[0].toUpperCase()) {
            case "ORDER":
                processOrder(tokens);
                break;
            case "STATUS":
                checkOrderStatus();
                break;
            case "COLLECT":
                collectOrder();
                break;
            case "EXIT":
                handleExitCommand();
                break;
            default:
                out.println("Invalid command, please try again.");
                break;
        }
    }

    private void processOrder(String[] tokens) {
        int teas = 0;
        int coffees = 0;

        try {
            for (int i = 1; i < tokens.length; i++) {
                if (tokens[i].equalsIgnoreCase("tea")) {
                    teas += Integer.parseInt(tokens[i - 1]); // Get the number before "tea"
                } else if (tokens[i].equalsIgnoreCase("coffee")) {
                    coffees += Integer.parseInt(tokens[i - 1]); // Get the number before "coffee"
                }
            }
        } catch (NumberFormatException e) {
            out.println("Invalid order format. Please specify quantities like 'order 2 tea and 1 coffee'.");
            return;
        }

        if (teas == 0 && coffees == 0) {
            out.println("Invalid order. Please specify a valid quantity of teas or coffees.");
        } else {
            String response = OrderManager.addOrder(clientName, teas, coffees);
            out.println(response);
        }
    }

    private void checkOrderStatus() {
        String response = OrderManager.checkOrderStatus(clientName);
        out.println(response);
    }

    private void collectOrder() {
        String response = OrderManager.collectOrder(clientName);
        out.println(response);
    }

    private void handleExitCommand() {
        // Call OrderManager to remove the client and handle goodbye message
        OrderManager.removeClient(clientName, out, socket);
    }
}






