package com.trainingproject.issuetracksys.ui;

import com.trainingproject.issuetracksys.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;

@Component
@RequiredArgsConstructor
public class CreateTicketDialog extends JDialog {

    private final TicketService ticketService;
    private Runnable onSuccess;

    private JTextField titleField;
    private JTextArea descArea;
    private JComboBox<String> categoryBox;
    private JComboBox<String> priorityBox;

    public void init(Frame owner) {
        setTitle("Create New Ticket");
        setModal(true);
        setSize(500, 600);
        setLocationRelativeTo(owner);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        content.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.gridx = 0;

        titleField = new JTextField();
        UIUtils.applyStyle(titleField, "input");
        titleField.putClientProperty("FlatLaf.placeholderText", "Ticket Title");

        descArea = new JTextArea(5, 20);
        descArea.setFont(UIUtils.INPUT_FONT);
        descArea.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        
        categoryBox = new JComboBox<>(new String[]{"Infrastructure", "Hostel", "Library", "Canteen", "IT/Wi-Fi", "Scholarship", "Academics", "Other"});
        priorityBox = new JComboBox<>(new String[]{"LOW", "MEDIUM", "HIGH", "URGENT"});

        JButton saveBtn = new JButton("SAVE TICKET");
        UIUtils.applyStyle(saveBtn, "button-primary");
        saveBtn.addActionListener(e -> handleSave());

        // Layout
        gbc.gridy = 0; addLabel(content, "Ticket Title", gbc);
        gbc.gridy = 1; content.add(titleField, gbc);
        
        gbc.gridy = 2; addLabel(content, "Category", gbc);
        gbc.gridy = 3; content.add(categoryBox, gbc);

        gbc.gridy = 4; addLabel(content, "Priority", gbc);
        gbc.gridy = 5; content.add(priorityBox, gbc);

        gbc.gridy = 6; addLabel(content, "Description", gbc);
        gbc.gridy = 7; content.add(new JScrollPane(descArea), gbc);

        gbc.gridy = 8; gbc.insets = new Insets(30, 0, 0, 0); content.add(saveBtn, gbc);

        add(content);
    }

    private void addLabel(JPanel p, String text, GridBagConstraints gbc) {
        JLabel l = new JLabel(text);
        l.setFont(UIUtils.LABEL_FONT);
        p.add(l, gbc);
    }

    private void handleSave() {
        String title = titleField.getText();
        String desc = descArea.getText();
        String cat = (String) categoryBox.getSelectedItem();
        String priority = (String) priorityBox.getSelectedItem();

        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title is required");
            return;
        }

        try {
            ticketService.createTicket(title, desc, cat, priority, null); // passing null creator for now
            JOptionPane.showMessageDialog(this, "Ticket Created Successfully!");
            if (onSuccess != null) onSuccess.run();
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public void setOnSuccess(Runnable onSuccess) {
        this.onSuccess = onSuccess;
    }
}
