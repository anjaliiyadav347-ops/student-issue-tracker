package com.trainingproject.issuetracksys.ui;

import com.formdev.flatlaf.FlatLightLaf;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import javax.swing.*;
import java.awt.*;

/**
 * Main Window Frame.
 * Uses CardLayout to demonstrate Polymorphic UI switching.
 */
@Component
@RequiredArgsConstructor
public class MainFrame extends JFrame {

    private final LoginPanel loginPanel;
    private final SignupPanel signupPanel;
    private final DashboardPanel dashboardPanel;
    private final AdminDashboardPanel adminDashboardPanel;
    private final WorkerDashboardPanel workerDashboardPanel;
    
    private CardLayout cardLayout;
    private JPanel mainContent;

    @PostConstruct
    public void init() {
        setupLaf();
        
        setTitle("Issue Tracking System Pro");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700); 
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainContent = new JPanel(cardLayout);

        // Configure Navigation
        loginPanel.setOnNavigation(view -> cardLayout.show(mainContent, view));
        signupPanel.setOnNavigation(view -> cardLayout.show(mainContent, view));
        
        loginPanel.setOnLoginSuccess(user -> {
            if ("ADMIN".equals(user.getRole())) {
                adminDashboardPanel.refreshData();
                cardLayout.show(mainContent, "ADMIN_DASHBOARD");
            } else if ("WORKER".equals(user.getRole())) {
                workerDashboardPanel.setCurrentWorker(user);
                workerDashboardPanel.refreshData();
                cardLayout.show(mainContent, "WORKER_DASHBOARD");
            } else {
                dashboardPanel.setCurrentUser(user);
                dashboardPanel.refreshData();
                cardLayout.show(mainContent, "DASHBOARD");
            }
            setResizable(true); 
        });

        Runnable logoutAction = () -> {
            cardLayout.show(mainContent, "LOGIN");
            setResizable(false);
        };

        dashboardPanel.setOnLogout(logoutAction);
        adminDashboardPanel.setOnLogout(logoutAction);
        workerDashboardPanel.setOnLogout(logoutAction);

        mainContent.add(loginPanel, "LOGIN");
        mainContent.add(signupPanel, "SIGNUP");
        mainContent.add(dashboardPanel, "DASHBOARD");
        mainContent.add(adminDashboardPanel, "ADMIN_DASHBOARD");
        mainContent.add(workerDashboardPanel, "WORKER_DASHBOARD");

        add(mainContent);
        setResizable(false);
    }

    private void setupLaf() {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("FlatLaf failed");
        }
    }

    public void showFrame() {
        SwingUtilities.invokeLater(() -> {
            setVisible(true);
            loginPanel.setupUI();
            signupPanel.setupUI();
            dashboardPanel.setupUI();
            adminDashboardPanel.setupUI();
            workerDashboardPanel.setupUI();
        });
    }
}
