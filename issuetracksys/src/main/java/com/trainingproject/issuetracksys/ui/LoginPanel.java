package com.trainingproject.issuetracksys.ui;

import com.trainingproject.issuetracksys.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

/**
 * Modern Login Panel with interactive placeholders.
 */
@Component
@RequiredArgsConstructor
public class LoginPanel extends BasePanel {

    private final UserService userService;
    private Consumer<String> onNavigation;
    private Consumer<com.trainingproject.issuetracksys.model.User> onLoginSuccess;

    private JTextField usernameField;
    private JPasswordField passwordField;

    @Override
    @PostConstruct
    public void setupUI() {
        removeAll();
        setLayout(new GridBagLayout()); // Center the card
        setBackground(UIUtils.BACKGROUND_COLOR);

        JPanel card = UIUtils.createCardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.weightx = 1.0;

        JLabel logoLabel = new JLabel("🚀 CITMS", SwingConstants.CENTER);
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));
        logoLabel.setForeground(UIUtils.PRIMARY_COLOR);

        JLabel title = new JLabel("Welcome Back", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(15, 23, 42));

        JLabel subtitle = new JLabel("Sign in to your dashboard", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 116, 139));

        usernameField = new JTextField(25);
        UIUtils.applyStyle(usernameField, "input");
        setupPlaceholder(usernameField, "Enter your username");

        passwordField = new JPasswordField(25);
        UIUtils.applyStyle(passwordField, "input");
        setupPasswordPlaceholder(passwordField, "Enter your password");

        JButton loginBtn = new JButton("CONTINUE TO DASHBOARD");
        loginBtn.setPreferredSize(new Dimension(0, 50));
        UIUtils.applyStyle(loginBtn, "button-primary");
        loginBtn.addActionListener(e -> handleLogin());

        JButton signupLink = new JButton("New here? Create an account");
        UIUtils.applyStyle(signupLink, "button-link");
        signupLink.setForeground(UIUtils.SECONDARY_COLOR); // Vibrant Rose for CTA
        signupLink.addActionListener(e -> {
            if (onNavigation != null) onNavigation.accept("SIGNUP");
        });

        // Add components
        gbc.insets = new Insets(0, 0, 10, 0); gbc.gridy = 0; card.add(logoLabel, gbc);
        gbc.insets = new Insets(0, 0, 5, 0);  gbc.gridy = 1; card.add(title, gbc);
        gbc.insets = new Insets(0, 0, 30, 0); gbc.gridy = 2; card.add(subtitle, gbc);
        
        gbc.insets = new Insets(0, 0, 5, 0);  gbc.gridy = 3; card.add(createStyledLabel("USERNAME"), gbc);
        gbc.insets = new Insets(0, 0, 20, 0); gbc.gridy = 4; card.add(usernameField, gbc);

        gbc.insets = new Insets(0, 0, 5, 0);  gbc.gridy = 5; card.add(createStyledLabel("PASSWORD"), gbc);
        gbc.insets = new Insets(0, 0, 30, 0); gbc.gridy = 6; card.add(passwordField, gbc);

        gbc.insets = new Insets(0, 0, 15, 0); gbc.gridy = 7; card.add(loginBtn, gbc);
        gbc.insets = new Insets(0, 0, 0, 0);  gbc.gridy = 8; card.add(signupLink, gbc);

        add(card);
        revalidate(); repaint();
    }

    private void setupPlaceholder(JTextField f, String prompt) {
        f.setText(prompt);
        f.setForeground(new Color(148, 163, 184));
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) {
                if (f.getText().equals(prompt)) { f.setText(""); f.setForeground(new Color(15, 23, 42)); }
            }
            @Override public void focusLost(java.awt.event.FocusEvent e) {
                if (f.getText().isEmpty()) { f.setText(prompt); f.setForeground(new Color(148, 163, 184)); }
            }
        });
    }

    private void setupPasswordPlaceholder(JPasswordField f, String prompt) {
        f.setEchoChar((char)0);
        f.setText(prompt);
        f.setForeground(new Color(148, 163, 184));
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) {
                if (new String(f.getPassword()).equals(prompt)) {
                    f.setText(""); f.setForeground(new Color(15, 23, 42)); f.setEchoChar('•');
                }
            }
            @Override public void focusLost(java.awt.event.FocusEvent e) {
                if (f.getPassword().length == 0) {
                    f.setEchoChar((char)0); f.setText(prompt); f.setForeground(new Color(148, 163, 184));
                }
            }
        });
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        boolean userEmpty = username.isEmpty() || username.equals("Enter your username");
        boolean passEmpty = password.isEmpty() || password.equals("Enter your password");

        if (userEmpty || passEmpty) {
            JOptionPane.showMessageDialog(this, "Please fill all fields", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        userService.authenticate(username, password).ifPresentOrElse(
            user -> {
                JOptionPane.showMessageDialog(this, "Login Successful! Welcome " + user.getFullName());
                if (onLoginSuccess != null) onLoginSuccess.accept(user);
            },
            () -> JOptionPane.showMessageDialog(this, "Invalid credentials", "Error", JOptionPane.ERROR_MESSAGE)
        );
    }

    public void setOnNavigation(Consumer<String> onNavigation) {
        this.onNavigation = onNavigation;
    }

    public void setOnLoginSuccess(Consumer<com.trainingproject.issuetracksys.model.User> onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;
    }
}
