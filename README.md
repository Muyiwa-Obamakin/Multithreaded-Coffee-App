# ☕ Multithreaded Coffee Shop Simulation

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white) ![Concurrency](https://img.shields.io/badge/Concurrency-Thread_Safety-blue?style=for-the-badge) ![Sockets](https://img.shields.io/badge/Sockets-Client_Server-lightgrey?style=for-the-badge)

A scalable backend simulation of a coffee shop using **Java Sockets** and **Multithreading**. This project implements the **Producer-Consumer design pattern**, demonstrating how to manage concurrent resource access safely in a high-volume environment.

---

### 📂 Project Architecture

The application is split into a Client-Server architecture with a robust thread-safe queue system:

* **`Barista.java` (Server/Consumer):** The main server thread. It continuously monitors the queue and processes orders as they arrive.
* **`Customer.java` (Client/Producer):** The client application. Connects to the server via TCP sockets to place unique orders.
* **`Helpers/` Package:**
    * **`OrderManager.java`:** The shared monitor object. Uses **synchronized methods** to ensure the queue is thread-safe (preventing race conditions).
    * **`ClientHandler.java`:** A runnable thread that manages individual client connections, allowing multiple customers to connect simultaneously.
    * **`Order.java`:** The data model representing a customer's request.

---

### ⚙️ Key Technical Features

* **Thread Synchronization:** Implemented `synchronized` blocks in `OrderManager` to handle multiple threads accessing the `waitingQueue` simultaneously without data corruption.
* **Java Sockets:** Utilizes `ServerSocket` and `Socket` for reliable TCP communication between the Customer (Client) and Barista (Server).
* **Scalability:** The system uses a dedicated thread for each client connection (`ClientHandler`), allowing the server to handle multiple orders at once without blocking the main execution flow

---

### 🚀 How to Run

To run this simulation, you will need the Java Development Kit (JDK) installed.

**1. Clone the repository**
```bash
git clone https://github.com/Muyiwa-Obamakin/Multithreaded-Coffee-App.git
```
**2. Enter the project folder**
```bash
cd Multithreaded-Coffee-App
```

**3. Compile the files**
*Make sure to include the Helpers package in the compilation.*

```bash
javac Barista.java Customer.java Helpers/*.java
```

**4. Start the Server (Barista) Open a terminal window and run:**

```bash
java Barista
```
You will see a message indicating the Barista is waiting for orders.


**5. Start a Customer Open a new terminal window and run:**

```bash
java Customer
```
You can run this command in multiple different terminal windows to simulate multiple customers ordering at the same time.


### 🔄 Simulation Logic

The system follows a strict linear data flow to ensure thread safety:

* **Connection:** Customer connects on **Port 8888** (default).
* **Order Placement:** Customer sends an order string via the TCP socket.
* **Queueing:** `ClientHandler` receives the order and safely adds it to the `OrderManager`.
* **Processing:** `Barista` detects the new order, simulates brewing time, and logs the completion.
* 

---

### 🔮 Future Improvements / Roadmap

This project focuses on core concurrency principles, but I have identified several architectural enhancements for the next iteration:

* **Dynamic Resource Allocation:** Currently, large orders wait until full brewing capacity is available (Head-of-Line Blocking). A future update would allow **partial brewing**, where available machines start working on parts of a large order immediately to maximize throughput.
* **Asynchronous Item Completion:** Moving from "Batch Delivery" (updating the tray only when the full order is done) to "Stream Delivery," allowing customers to see individual items appear in the tray as they are brewed.
* **Order Append Functionality:** Implementing a session ID system to allow users to modify or append items to an active order before it reaches the brewing stage.



