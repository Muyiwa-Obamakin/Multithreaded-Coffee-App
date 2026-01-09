# Virtual Café System  

## Description  
The **Virtual Café System** simulates a café environment using a client-server architecture. Clients (Customer class) can place orders for tea and coffee, check order statuses, and collect their items, while the server (Barista class) processes these orders and manages them through various stages: waiting, brewing, and ready-for-collection.  

---

## Notable Features  
- Concurrent handling of multiple clients using threading.  
- Order management system with distinct areas: **Waiting Area**, **Brewing Area**, and **Tray Area**.  
- Commands to place orders, check status, and collect completed items.  
- Log tracking of all café activities for debugging and monitoring.  

---

## Instructions to Compile and Run  

### Compilation  
Ensure you have Java installed and navigate to the directory containing the project files. Compile all the helper classes, the `Barista` (server), and `Customer` (client) classes using:  
```bash  
javac -d . Barista.java Customer.java Helpers/ClientHandler.java Helpers/Order.java Helpers/OrderManager.java
```

### Running   
To run the Server 
```bash  
 java -cp . Barista
```
To run the CLient
```bash  
 java -cp . Customer
```

---

## Client commands and their functions
In the Customer.java class once you enter your name you can type the following commands:
- To place an order for tea or coffee. Use the syntax: 
```bash  
order 2 tea and 3 coffee (Don't include the "s" even if you are ordering multiple teas/coffees)
```
Check the status of your current order. Use the syntax:
```bash  
status
```
Collect completed orders. Use the syntax:
```bash  
collect
```

Leave the café and disconnect from the server. Use the syntax:
```bash  
exit
```

---

## Known Issues
Inability to Modify Existing Orders:
- Once an order is placed, additional items cannot be added to it. A new order will be created instead.

Delay in Tray Area Updates for Partially Completed Orders:
- Items from multi-item orders (e.g.1 tea and 1 coffee) are only moved to the tray area after the entire order is complete.

Inability to Partially Brew Large Orders:
- Orders exceeding brewing capacity (e.g. 3 teas) remain stuck in the waiting area instead of the order being partially brewed 


