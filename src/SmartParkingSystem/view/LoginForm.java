package SmartParkingSystem.view;

import SmartParkingSystem.controller.LoginController;
import SmartParkingSystem.model.User;
import SmartParkingSystem.socket.ParkingClient;

import javax.swing.*;
import java.awt.*;

public class LoginForm extends JFrame {
    private JTextField emailField;
    private JPasswordField passwordField;
    private LoginController loginController;

    public LoginForm() {
        setTitle("Smart Parking System - Login");
        setSize(350, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Initialize connection and controller
        try {
            ParkingClient client = new ParkingClient("localhost", 5000);
            loginController = new LoginController(client);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Cannot connect to server. Ensure server is running.");
            System.exit(1);
        }

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Email:"));
        emailField = new JTextField();
        panel.add(emailField);

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");

        panel.add(loginButton);
        panel.add(registerButton);

        add(panel, BorderLayout.CENTER);

        loginButton.addActionListener(e -> attemptLogin());
        registerButton.addActionListener(e -> {
            new RegisterForm(loginController).setVisible(true);
            this.dispose();
        });
    }

    private void attemptLogin() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());
        
        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter all fields");
            return;
        }

        User user = loginController.login(email, password);
        if (user != null) {
            JOptionPane.showMessageDialog(this, "Login successful! Welcome " + user.getName());
            this.dispose();
            
            // Re-instantiate client for the dashboard to have its own connection
            try {
                ParkingClient dashboardClient = new ParkingClient("localhost", 5000);
                if (user.getRole().equalsIgnoreCase("Admin")) {
                    new AdminDashboard(dashboardClient, user).setVisible(true);
                } else {
                    new UserDashboard(dashboardClient, user).setVisible(true);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials or Server Error");
        }
    }
}
