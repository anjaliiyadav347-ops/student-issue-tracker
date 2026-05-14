package com.trainingproject.issuetracksys.ui;

import com.trainingproject.issuetracksys.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

/**
 * Modern Signup Panel with interactive placeholders.
 */
@Component
@RequiredArgsConstructor
public class SignupPanel extends BasePanel {

    private final UserService userService;
    private Consumer<String> onNavigation;

    private JTextField fullNameField;
    private JTextField emailField;
    private JTextField usernameField;
    private JPasswordField passwordField;

    @Override
    @PostConstruct
    public void setupUI() {
        removeAll();
        setLayout(new GridBagLayout());
        setBackground(UIUtils.BACKGROUND_COLOR);

        JPanel card = UIUtils.createCardPanel();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.weightx = 1.0;

        JLabel title = new JLabel("Join CITMS", SwingConstants.CENTER);
        UIUtils.applyStyle(title, "title");
        title.setForeground(UIUtils.PRIMARY_COLOR);

        JLabel subtitle = new JLabel("Join the student community", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 116, 139));

        fullNameField = new JTextField(25); UIUtils.applyStyle(fullNameField, "input");
        setupPlaceholder(fullNameField, "Enter your full name");

        emailField = new JTextField(25); UIUtils.applyStyle(emailField, "input");
        setupPlaceholder(emailField, "Enter your email");

        usernameField = new JTextField(25); UIUtils.applyStyle(usernameField, "input");
        setupPlaceholder(usernameField, "Enter your username");

        passwordField = new JPasswordField(25); UIUtils.applyStyle(passwordField, "input");
        setupPasswordPlaceholder(passwordField, "Enter your password");

        JButton signupBtn = new JButton("CREATE ACCOUNT");
        signupBtn.setPreferredSize(new Dimension(0, 50));
        UIUtils.applyStyle(signupBtn, "button-primary");
        signupBtn.addActionListener(e -> handleSignup());

        JButton loginLink = new JButton("Already have an account? Sign in");
        UIUtils.applyStyle(loginLink, "button-link");
        loginLink.setForeground(UIUtils.ACCENT_COLOR);
        loginLink.addActionListener(e -> {
            if (onNavigation != null) onNavigation.accept("LOGIN");
        });

        // Add components
        gbc.insets = new Insets(0, 0, 5, 0);  gbc.gridy = 0; card.add(title, gbc);
        gbc.insets = new Insets(0, 0, 30, 0); gbc.gridy = 1; card.add(subtitle, gbc);
        
        gbc.insets = new Insets(0, 0, 5, 0);  gbc.gridy = 2; card.add(createStyledLabel("FULL NAME"), gbc);
        gbc.insets = new Insets(0, 0, 15, 0); gbc.gridy = 3; card.add(fullNameField, gbc);

        gbc.insets = new Insets(0, 0, 5, 0);  gbc.gridy = 4; card.add(createStyledLabel("EMAIL"), gbc);
        gbc.insets = new Insets(0, 0, 15, 0); gbc.gridy = 5; card.add(emailField, gbc);

        gbc.insets = new Insets(0, 0, 5, 0);  gbc.gridy = 6; card.add(createStyledLabel("USERNAME"), gbc);
        gbc.insets = new Insets(0, 0, 15, 0); gbc.gridy = 7; card.add(usernameField, gbc);

        gbc.insets = new Insets(0, 0, 5, 0);  gbc.gridy = 8; card.add(createStyledLabel("PASSWORD"), gbc);
        gbc.insets = new Insets(0, 0, 30, 0); gbc.gridy = 9; card.add(passwordField, gbc);

        gbc.insets = new Insets(0, 0, 15, 0); gbc.gridy = 10; card.add(signupBtn, gbc);
        gbc.insets = new Insets(0, 0, 0, 0);  gbc.gridy = 11; card.add(loginLink, gbc);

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

    private void handleSignup() {
        String fullName = fullNameField.getText();
        String email = emailField.getText();
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        boolean fEmpty = fullName.isEmpty() || fullName.equals("Enter your full name");
        boolean eEmpty = email.isEmpty() || email.equals("Enter your email");
        boolean uEmpty = username.isEmpty() || username.equals("Enter your username");
        boolean pEmpty = password.isEmpty() || password.equals("Enter your password");

        if (fEmpty || eEmpty || uEmpty || pEmpty) {
            JOptionPane.showMessageDialog(this, "Please fill all fields", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            userService.registerUser(username, email, password, fullName);
            JOptionPane.showMessageDialog(this, "Registration Successful! You can now login.");
            if (onNavigation != null) onNavigation.accept("LOGIN");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void setOnNavigation(Consumer<String> onNavigation) {
        this.onNavigation = onNavigation;
    }
}
