# Smart Parking System

## Overview
This is a standard Java source directory project for the **Smart Parking System** following the **MVC Architecture**. It uses Sockets for client-server communication and JDBC for database connectivity.

## Project Structure
- `database/schema.sql` - Dump this into phpMyAdmin (XAMPP).
- `src/SmartParkingSystem/model/` - Data objects.
- `src/SmartParkingSystem/view/` - Java Swing GUI interfaces.
- `src/SmartParkingSystem/controller/` - MVC Controllers connecting Views to Server.
- `src/SmartParkingSystem/database/` - JDBC `DBConnection`.
- `src/SmartParkingSystem/socket/` - Client/Server Networking layer.
- `src/SmartParkingSystem/main/` - Contains the two entry points (`ServerMain` and `Main`).

## Setup Instructions for NetBeans
1. Open NetBeans IDE.
2. Select **File > New Project...**
3. Choose **Java with Ant > Java Application** (or simply Java Application depending on your NetBeans version).
4. Name the project `SmartParkingSystem`.
5. Once created, **copy** the contents of the `src` folder provided here into the `src` folder of your new NetBeans project.
6. Open XAMPP and Start **Apache** and **MySQL**.
7. Open `http://localhost/phpmyadmin` and create a database named `smart_parking`.
8. Import the `database/schema.sql` to create the tables and default Admin user.
9. **IMPORTANT: Add MySQL DB Driver**
   - In NetBeans, right-click on the "Libraries" node inside your Project folder structure.
   - Select **Add Library...**
   - Scroll down to find **MySQL JDBC Driver** and add it.

## Running the Application
Since this application works on a **Client-Server Architecture**, follow these steps:
1. In NetBeans, navigate to `SmartParkingSystem.main.ServerMain`
    - Right-click `ServerMain.java` and click **Run File**.
    - Check the NetBeans console to ensure the server starts (`Parking Server is running on port 5000...`).
2. Navigate to `SmartParkingSystem.main.Main`
    - Right-click `Main.java` and click **Run File**.
    - This opens the Swing UI as a Client.
    - Log in using an Admin (`admin@smartparking.com` / `admin`) or Register a new user.
    - You can run multiple instances of `Main.java` (Client) simultaneously to test multiple simultaneous users! Have fun!
