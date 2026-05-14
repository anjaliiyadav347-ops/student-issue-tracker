package com.trainingproject.issuetracksys.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Base class to demonstrate Inheritance.
 * All UI panels in this project extend this class to inherit common styling logic.
 */
public abstract class BasePanel extends JPanel {

    public BasePanel() {
        initBaseStyle();
    }

    private void initBaseStyle() {
        setLayout(new GridBagLayout());
        setBackground(new Color(245, 245, 245));
    }

    // Helper method for child classes (demonstrates protected access)
    protected JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIUtils.LABEL_FONT);
        label.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        return label;
    }

    // Abstract method that child classes MUST implement (demonstrates Abstraction)
    public abstract void setupUI();
}
