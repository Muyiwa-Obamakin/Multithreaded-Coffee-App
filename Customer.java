import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Customer {
    private static final int PORT = 8888;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    public Customer(String customerName) {
        try {
            socket = new Socket("localhost", PORT);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // Send the customer's name to the server
            out.println(customerName);

            String response = in.readLine();
            System.out.println(response);

            Scanner scanner = new Scanner(System.in);
            while (true) {
                // Prompt for a command
                System.out.println("Please enter a command (e.g., order 2 tea, status, collect):");
                String command = scanner.nextLine();
                out.println(command);

                if (command.equalsIgnoreCase("exit")) {
                    break;
                }

                // Read and print server response
                String serverResponse = in.readLine();
                System.out.println("Server: " + serverResponse);
            }

            scanner.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        System.out.println("Enter your name:");
        Scanner sc = new Scanner(System.in);
        String customerName = sc.nextLine();
        new Customer(customerName);
    }
}





