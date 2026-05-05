package com.touristplanner.ui;

import com.touristplanner.model.User;
import com.touristplanner.service.AuthService;
import com.touristplanner.ui.admin.AdminDashboard;
import com.touristplanner.ui.user.UserDashboard;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginFrame extends JFrame {

    private final AuthService authService = new AuthService();

    // Login tab
    private JTextField loginUserField;
    private JPasswordField loginPassField;
    private JComboBox<String> roleCombo;

    // Register tab
    private JTextField regUsernameField, regEmailField, regFullNameField;
    private JPasswordField regPassField, regConfirmPassField;

    public LoginFrame() {
        setTitle("Online Tourist Planner — Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(480, 420);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(new Color(18, 32, 55));
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(18, 32, 55));

        // Header
        JLabel title = new JLabel("✈  Online Tourist Planner", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(255, 204, 0));
        title.setBorder(new EmptyBorder(20, 0, 10, 0));
        root.add(title, BorderLayout.NORTH);

        // Tabbed pane
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBackground(new Color(28, 48, 80));
        tabs.setForeground(Color.WHITE);
        tabs.addTab("Login", buildLoginPanel());
        tabs.addTab("Register", buildRegisterPanel());
        root.add(tabs, BorderLayout.CENTER);

        // Footer
        JLabel footer = new JLabel("© 2025 Tourist Planner App", SwingConstants.CENTER);
        footer.setForeground(new Color(120, 140, 180));
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.setBorder(new EmptyBorder(8, 0, 8, 0));
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel buildLoginPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(new Color(28, 48, 80));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 12, 8, 12);
        g.fill = GridBagConstraints.HORIZONTAL;

        loginUserField = new JTextField(18);
        loginPassField = new JPasswordField(18);
        roleCombo = new JComboBox<>(new String[] { "End User", "Admin" });
        styleField(loginUserField);
        styleField(loginPassField);
        styleCombo(roleCombo);

        g.gridx = 0;
        g.gridy = 0;
        p.add(label("Username:"), g);
        g.gridx = 1;
        p.add(loginUserField, g);
        g.gridx = 0;
        g.gridy = 1;
        p.add(label("Password:"), g);
        g.gridx = 1;
        p.add(loginPassField, g);
        g.gridx = 0;
        g.gridy = 2;
        p.add(label("Login As:"), g);
        g.gridx = 1;
        p.add(roleCombo, g);

        JButton loginBtn = createButton("Login →");
        loginBtn.addActionListener(this::handleLogin);
        g.gridx = 0;
        g.gridy = 3;
        g.gridwidth = 2;
        g.anchor = GridBagConstraints.CENTER;
        g.fill = GridBagConstraints.NONE;
        p.add(loginBtn, g);

        return p;
    }

    private JPanel buildRegisterPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(new Color(28, 48, 80));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 12, 6, 12);
        g.fill = GridBagConstraints.HORIZONTAL;

        regFullNameField = new JTextField(18);
        regUsernameField = new JTextField(18);
        regEmailField = new JTextField(18);
        regPassField = new JPasswordField(18);
        regConfirmPassField = new JPasswordField(18);
        styleField(regFullNameField);
        styleField(regUsernameField);
        styleField(regEmailField);
        styleField(regPassField);
        styleField(regConfirmPassField);

        String[] labels = { "Full Name:", "Username:", "Email:", "Password:", "Confirm Pass:" };
        JComponent[] fields = { regFullNameField, regUsernameField, regEmailField, regPassField, regConfirmPassField };
        for (int i = 0; i < labels.length; i++) {
            g.gridx = 0;
            g.gridy = i;
            p.add(label(labels[i]), g);
            g.gridx = 1;
            p.add(fields[i], g);
        }

        JButton regBtn = createButton("Register");
        regBtn.addActionListener(this::handleRegister);
        g.gridx = 0;
        g.gridy = fields.length;
        g.gridwidth = 2;
        g.anchor = GridBagConstraints.CENTER;
        g.fill = GridBagConstraints.NONE;
        p.add(regBtn, g);
        return p;
    }

    private void handleLogin(ActionEvent e) {
        String user = loginUserField.getText().trim();
        String pass = new String(loginPassField.getPassword()).trim();
        if (user.isEmpty() || pass.isEmpty()) {
            error("Enter username and password.");
            return;
        }

        User u = authService.login(user, pass);
        if (u == null) {
            error("Invalid credentials. Please try again.");
            return;
        }

        String selectedRole = (String) roleCombo.getSelectedItem();
        if ("Admin".equals(selectedRole) && !"ADMIN".equals(u.getRole())) {
            error("You do not have Admin privileges.");
            return;
        }
        if ("End User".equals(selectedRole) && !"USER".equals(u.getRole())) {
            error("Please select the correct role.");
            return;
        }

        dispose();
        if ("ADMIN".equals(u.getRole())) {
            new AdminDashboard(u);
        } else {
            new UserDashboard(u);
        }
    }

    private void handleRegister(ActionEvent e) {
        String fullName = regFullNameField.getText().trim();
        String username = regUsernameField.getText().trim();
        String email = regEmailField.getText().trim();
        String pass = new String(regPassField.getPassword()).trim();
        String confirm = new String(regConfirmPassField.getPassword()).trim();

        if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            error("All fields are required.");
            return;
        }
        if (!pass.equals(confirm)) {
            error("Passwords do not match.");
            return;
        }
        if (pass.length() < 6) {
            error("Password must be at least 6 characters.");
            return;
        }
        if (authService.usernameExists(username)) {
            error("Username already taken.");
            return;
        }

        boolean ok = authService.register(username, pass, email, fullName);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Registration successful! You can now login.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            regFullNameField.setText("");
            regUsernameField.setText("");
            regEmailField.setText("");
            regPassField.setText("");
            regConfirmPassField.setText("");
        } else {
            error("Registration failed. Try a different username.");
        }
    }

    // ---- Helpers ----
    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(200, 220, 255));
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return l;
    }

    private void styleField(JTextField f) {
        f.setBackground(new Color(40, 65, 110));
        f.setForeground(Color.WHITE);
        f.setCaretColor(Color.WHITE);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 120, 200)),
                new EmptyBorder(4, 6, 4, 6)));
    }

    private void styleCombo(JComboBox<String> c) {
        c.setBackground(new Color(40, 65, 110));
        c.setForeground(Color.WHITE);
        c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }

    private JButton createButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(new Color(255, 160, 0));
        b.setForeground(new Color(18, 32, 55));
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(160, 36));
        return b;
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
