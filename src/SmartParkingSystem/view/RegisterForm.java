package SmartParkingSystem.view;

import SmartParkingSystem.controller.LoginController;
import javax.swing.*;
import java.awt.*;

public class RegisterForm extends JFrame {
    private JTextField nameField, emailField;
    private JPasswordField passField, confirmPassField;
    private LoginController loginController;

    public RegisterForm(LoginController controller) {
        this.loginController = controller;
        setTitle("Register New Account");
        setSize(350, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Name:"));
        nameField = new JTextField();
        panel.add(nameField);

        panel.add(new JLabel("Email:"));
        emailField = new JTextField();
        panel.add(emailField);

        panel.add(new JLabel("Password:"));
        passField = new JPasswordField();
        panel.add(passField);

        panel.add(new JLabel("Confirm Password:"));
        confirmPassField = new JPasswordField();
        panel.add(confirmPassField);

        JButton registerBtn = new JButton("Register");
        JButton backBtn = new JButton("Back to Login");

        panel.add(registerBtn);
        panel.add(backBtn);
        add(panel, BorderLayout.CENTER);

        registerBtn.addActionListener(e -> performRegistration());
        backBtn.addActionListener(e -> {
            new LoginForm().setVisible(true);
            this.dispose();
        });
    }

    private void performRegistration() {
        String name = nameField.getText();
        String email = emailField.getText();
        String pass = new String(passField.getPassword());
        String confirm = new String(confirmPassField.getPassword());

        if (name.isEmpty() || email.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required");
            return;
        }

        if (!pass.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match");
            return;
        }

        boolean success = loginController.register(name, email, pass);
        if (success) {
            JOptionPane.showMessageDialog(this, "Registration successful. You can now login as Driver.");
            new LoginForm().setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Registration failed. Email might exist");
        }
    }
}
