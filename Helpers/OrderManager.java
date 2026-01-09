package Helpers;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.io.*;
import java.net.*;

public class OrderManager {
    private static final Queue<Order> waitingArea = new ConcurrentLinkedQueue<>();
    private static final List<Order> brewingArea = Collections.synchronizedList(new ArrayList<>());
    private static final List<Order> trayArea = Collections.synchronizedList(new ArrayList<>());


    public static synchronized String addOrder(String clientName, int teas, int coffees) {
        Order order = new Order(clientName, teas, coffees);
        waitingArea.add(order);
        System.out.println("Order placed: " + teas + " tea(s) and " + coffees + " coffee(s) for " + clientName);

        // Start processing the order in a separate thread
        new Thread(() -> processOrder(order)).start();

        // Log the state after adding the order
        logState();

        return "Your order has been placed: " + clientName + " " + teas + " tea(s) and " + coffees + " coffee(s)";
    }




    public static synchronized String checkOrderStatus(String clientName) {
        // Check if the order is in the tray area first
        for (Order order : trayArea) {
            if (order.getClientName().equals(clientName)) {
                return "Your order is ready for collection.";
            }
        }

        // Check if the order is being brewed
        for (Order order : brewingArea) {
            if (order.getClientName().equals(clientName)) {
                return "Your order is being brewed.";
            }
        }

        // Check if the order is in the waiting area
        for (Order order : waitingArea) {
            if (order.getClientName().equals(clientName)) {
                return "Your order is waiting to be processed.";
            }
        }

        // If no active order is found
        return "No active order found for " + clientName + ".";
    }



    public static synchronized String collectOrder(String clientName) {
        Iterator<Order> iterator = trayArea.iterator();

        // Iterate through the tray area to find the client's order
        while (iterator.hasNext()) {
            Order order = iterator.next();

            // Check if the order belongs to the client
            if (order.getClientName().equals(clientName)) {
                // Remove the order from the tray once collected
                iterator.remove();

                // Print a message to the server that the client has collected their order
                System.out.println(clientName + " has collected their order: "
                        + order.getTeas() + " tea(s) and " + order.getCoffees() + " coffee(s).");

                // Log the state after the order is collected
                logState();

                // Return a confirmation message with the client's name and order details
                return "Thank you for collecting, " + clientName + ". Here’s your order: "
                        + order.getTeas() + " tea(s) and " + order.getCoffees() + " coffee(s).";
            }
        }

        // If no order is found for the client
        return "No order ready for collection.";
    }


    private static void processOrder(Order order) {
        synchronized (brewingArea) {
            // Calculate brewing capacity
            int brewingTeas = 0, brewingCoffees = 0;
            for (Order brewingOrder : brewingArea) {
                brewingTeas += brewingOrder.getTeas();
                brewingCoffees += brewingOrder.getCoffees();
            }

            // Wait for space in brewing area
            while (brewingTeas + order.getTeas() > 2 || brewingCoffees + order.getCoffees() > 2) {
                try {
                    brewingArea.wait(); // Wait for space
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                brewingTeas = 0; brewingCoffees = 0; // Recalculate after being notified
                for (Order brewingOrder : brewingArea) {
                    brewingTeas += brewingOrder.getTeas();
                    brewingCoffees += brewingOrder.getCoffees();
                }
            }

            // Move order from waiting to brewing area
            synchronized (waitingArea) {
                if (waitingArea.contains(order)) {
                    waitingArea.remove(order);
                    System.out.println("Order for " + order.getClientName() + " is now being brewed.");
                }
            }
            brewingArea.add(order); // Add to brewing area
            logState(); // Log current state
        }

        // Brewing threads for tea and coffee
        AtomicInteger brewedTeas = new AtomicInteger(0);
        AtomicInteger brewedCoffees = new AtomicInteger(0);

        Thread teaBrewer = new Thread(() -> {
            try {
                for (int i = 0; i < order.getTeas(); i++) {
                    if (order.isDiscarded()) {  // Check if the order was discarded before starting to brew
                        System.out.println("Order for " + order.getClientName() + " has been discarded, stopping brewing.");
                        return;  // Exit the thread if the order is discarded
                    }

                    Thread.sleep(30000); // Brew tea (30s)
                    if (order.isDiscarded()) {
                        return;  // Exit early if discarded during brewing
                    }

                    brewedTeas.incrementAndGet();
                    System.out.println(brewedTeas.get() + " tea(s) brewed for " + order.getClientName() + ".");
                    logState();
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });

        Thread coffeeBrewer = new Thread(() -> {
            try {
                for (int i = 0; i < order.getCoffees(); i++) {
                    if (order.isDiscarded()) {  // Check if the order was discarded before starting to brew
                        return;  // Exit the thread if the order is discarded
                    }

                    Thread.sleep(45000); // Brew coffee (45s)
                    if (order.isDiscarded()) {
                        return;  // Exit early if discarded during brewing
                    }

                    brewedCoffees.incrementAndGet();
                    System.out.println(brewedCoffees.get() + " coffee(s) brewed for " + order.getClientName() + ".");
                    logState();
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });

        // Start brewing threads
        teaBrewer.start();
        coffeeBrewer.start();

        try {
            teaBrewer.join();
            coffeeBrewer.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Remove order from brewing area and move it to the tray
        synchronized (brewingArea) {
            if (!order.isDiscarded()) {  // Only proceed if the order hasn't been discarded
                brewingArea.remove(order); // Remove the entire order
                brewingArea.notifyAll();  // Notify waiting threads that brewing area has space
            }
        }

        synchronized (trayArea) {
            if (!order.isDiscarded()) {  // Only proceed if the order hasn't been discarded
                trayArea.add(order); // Add the completed order to the tray
                System.out.println(order.getTeas() + " tea(s) and " + order.getCoffees() + " coffee(s) for " + order.getClientName() + " are now ready for collection.");
                logState();
            }
        }
    }



    private static void logState() {
        synchronized (brewingArea) {
            System.out.println("\n::: Barista Log :::");
            System.out.println("Number of clients in the café: " + clientSet.size());
            System.out.println("Number of clients waiting for orders: " + waitingArea.size());
            System.out.println("Items in Waiting Area: " + countItems(waitingArea));
            System.out.println("Items in Brewing Area: " + countItems(brewingArea));
            System.out.println("Items in Tray Area: " + countItems(trayArea));
            System.out.println("::::::::::::::::::::::::::::::");
        }
    }

    //Way to keep track of number of clients connected to server
    private static Set<String> clientSet = new HashSet<>();

    public static void addClient(String clientName) {
        synchronized (clientSet) {
            clientSet.add(clientName); // Add the client to the set
        }

        // Log the café state after adding a client
        logState();
    }

    public static synchronized void removeClient(String clientName, PrintWriter out, Socket socket) {
        synchronized (clientSet) {
            clientSet.remove(clientName); // Remove the client from the set
        }

        // Check and discard the orders of the client in the waiting area
        synchronized (waitingArea) {
            Iterator<Order> waitingIterator = waitingArea.iterator();
            while (waitingIterator.hasNext()) {
                Order order = waitingIterator.next();
                if (order.getClientName().equals(clientName)) {
                    order.setDiscarded(true);  // Mark the order as discarded
                    waitingIterator.remove();  // Remove the order from the waiting area
                    System.out.println("Order for " + clientName + " discarded as client exited before brewing.");
                }
            }
        }

        // Check and discard orders of the client in the brewing area
        synchronized (brewingArea) {
            Iterator<Order> brewingIterator = brewingArea.iterator();
            while (brewingIterator.hasNext()) {
                Order order = brewingIterator.next();
                if (order.getClientName().equals(clientName)) {
                    order.setDiscarded(true);  // Mark the order as discarded
                    brewingIterator.remove();  // Remove the order from brewing
                    System.out.println("Order for " + clientName + " discarded as client exited during brewing.");
                }
            }
        }

        // Close the socket and output stream to fully disconnect the client
        try {
            out.close();
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Log the café state after removing the client
        logState();
    }



    private static String countItems(Collection<Order> area) {
        int teas = 0, coffees = 0;
        for (Order order : area) {
            teas += order.getTeas();
            coffees += order.getCoffees();
        }
        return teas + " tea(s), " + coffees + " coffee(s)";
    }



}
