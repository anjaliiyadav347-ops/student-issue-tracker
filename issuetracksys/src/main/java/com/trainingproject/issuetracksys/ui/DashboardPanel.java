package com.trainingproject.issuetracksys.ui;

import com.trainingproject.issuetracksys.service.TicketService;
import com.trainingproject.issuetracksys.model.Ticket;
import com.trainingproject.issuetracksys.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

/**
 * Main Application Dashboard with AI Assistant.
 */
@Component
@RequiredArgsConstructor
public class DashboardPanel extends BasePanel {

    private final TicketService ticketService;
    private final CreateTicketDialog createTicketDialog;
    private final com.trainingproject.issuetracksys.service.CommentService commentService;
    private final AiService aiService;
    
    private com.trainingproject.issuetracksys.model.User currentUser;
    private DefaultTableModel tableModel;
    private JTable ticketTable;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private Runnable onLogout;
    
    private JPanel sidebar;
    private int sidebarMaxWidth = 260;
    private boolean isSidebarVisible = true;
    private Timer animationTimer;

    @Override
    @PostConstruct
    public void setupUI() {
        removeAll();
        setLayout(new BorderLayout());
        setBackground(UIUtils.BACKGROUND_COLOR);

        // Header
        add(createHeader(), BorderLayout.NORTH);

        // Sidebar
        sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        // Content Area
        JPanel contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(UIUtils.BACKGROUND_COLOR);
        contentArea.setBorder(BorderFactory.createEmptyBorder(20, 30, 30, 30));

        // Table Panel
        contentArea.add(createTablePanel(), BorderLayout.CENTER);

        add(contentArea, BorderLayout.CENTER);

        refreshData();
        setupContextMenu();
        setupTableSelectionFix();
        
        revalidate();
        repaint();
    }

    private JPanel createTablePanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.putClientProperty("FlatLaf.style", "arc: 12; background: #ffffff");
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(229, 231, 235), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        String[] columns = {"ID", "ISSUE TITLE", "CATEGORY", "PRIORITY", "STATUS"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        
        rowSorter = new TableRowSorter<>(tableModel);
        ticketTable = new JTable(tableModel);
        ticketTable.setRowSorter(rowSorter);
        UIUtils.prepareTable(ticketTable);

        JScrollPane scroll = new JScrollPane(ticketTable);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private JPanel createHeader() {
        JPanel h = new JPanel(new GridBagLayout());
        h.setPreferredSize(new Dimension(0, 80));
        h.setBackground(Color.WHITE);
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 20, 0, 20);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        left.setBackground(Color.WHITE);
        
        JButton menuBtn = new JButton("☰");
        menuBtn.setFont(new Font("SansSerif", Font.PLAIN, 20));
        menuBtn.addActionListener(e -> toggleSidebar());
        
        JLabel title = new JLabel("CITMS STUDENT PORTAL");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(UIUtils.PRIMARY_COLOR);
        left.add(menuBtn); left.add(title);
        
        gbc.gridx = 0; gbc.weightx = 0.3; gbc.anchor = GridBagConstraints.WEST;
        h.add(left, gbc);

        // AI Assistant Bar (The Colorful Part)
        JPanel aiBar = new JPanel(new BorderLayout(10, 0));
        aiBar.setBackground(new Color(248, 250, 252));
        aiBar.putClientProperty("FlatLaf.style", "arc: 15; borderColor: #e2e8f0");
        aiBar.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 5));
        
        JTextField aiInput = new JTextField("💡 How can I help you today?");
        aiInput.setBorder(null); aiInput.setBackground(new Color(248, 250, 252));
        aiInput.setFont(UIUtils.INPUT_FONT);
        aiInput.setForeground(new Color(148, 163, 184)); // Gray guidance color

        aiInput.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (aiInput.getText().equals("💡 How can I help you today?")) {
                    aiInput.setText("");
                    aiInput.setForeground(new Color(15, 23, 42)); // Actual input color
                }
            }
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (aiInput.getText().isEmpty()) {
                    aiInput.setText("💡 How can I help you today?");
                    aiInput.setForeground(new Color(148, 163, 184));
                }
            }
        });
        
        JButton aiBtn = new JButton("🤖 ANALYZE ISSUE");
        aiBtn.putClientProperty("FlatLaf.style", "arc: 12; background: #6366f1; foreground: #ffffff");
        aiBtn.addActionListener(e -> handleAiAnalysis(aiInput.getText()));

        aiBar.add(aiInput, BorderLayout.CENTER);
        aiBar.add(aiBtn, BorderLayout.EAST);
        
        gbc.gridx = 1; gbc.weightx = 0.5; gbc.fill = GridBagConstraints.HORIZONTAL;
        h.add(aiBar, gbc);

        // Right side
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        right.setBackground(Color.WHITE);
        JButton refreshBtn = new JButton("🔄");
        refreshBtn.addActionListener(e -> refreshData());
        right.add(refreshBtn);
        
        gbc.gridx = 2; gbc.weightx = 0.2; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST;
        h.add(right, gbc);

        return h;
    }

    private void handleAiAnalysis(String text) {
        if (text == null || text.trim().length() < 5) return;
        
        Cursor original = getCursor();
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        
        SwingWorker<AiService.TicketSuggestion, Void> worker = new SwingWorker<>() {
            @Override protected AiService.TicketSuggestion doInBackground() {
                return aiService.analyzeIssue(text);
            }
            @Override protected void done() {
                setCursor(original);
                try {
                    AiService.TicketSuggestion sugg = get();
                    if (sugg != null) showAiConfirmation(sugg);
                    else JOptionPane.showMessageDialog(DashboardPanel.this, "AI could not understand. Please try again.");
                } catch (Exception e) { 
                    JOptionPane.showMessageDialog(DashboardPanel.this, "AI connection failed. Check API Key.");
                }
            }
        };
        worker.execute();
    }

    private void showAiConfirmation(AiService.TicketSuggestion s) {
        String msg = String.format("AI detected your issue:\n\nTitle: %s\nCategory: %s\nPriority: %s\n\nCreate this ticket?", 
                                    s.title(), s.category(), s.priority());
        int res = JOptionPane.showConfirmDialog(this, msg, "✨ AI Insight", JOptionPane.YES_NO_OPTION);
        if (res == JOptionPane.YES_OPTION) {
            ticketService.createTicket(s.title(), s.description(), s.category(), s.priority(), currentUser);
            refreshData();
            JOptionPane.showMessageDialog(this, "Ticket generated successfully!");
        }
    }

    private JPanel createSidebar() {
        JPanel s = new JPanel();
        s.setPreferredSize(new Dimension(sidebarMaxWidth, 0));
        s.setBackground(UIUtils.SIDEBAR_COLOR);
        s.setLayout(new BoxLayout(s, BoxLayout.Y_AXIS));
        s.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));

        JLabel logo = new JLabel("CITMS STUDENT");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        
        JButton dash = createSidebarBtn("🏠 DASHBOARD", true);
        JButton out = createSidebarBtn("🚪 LOGOUT", false);
        out.addActionListener(e -> { if(onLogout != null) onLogout.run(); });

        s.add(logo);
        s.add(Box.createVerticalStrut(50));
        s.add(dash);
        s.add(Box.createVerticalGlue());
        s.add(out);
        return s;
    }

    private JButton createSidebarBtn(String text, boolean active) {
        JButton b = new JButton(text);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        b.setFont(UIUtils.LABEL_FONT);
        b.setForeground(active ? Color.WHITE : new Color(148, 163, 184));
        b.setBackground(active ? UIUtils.PRIMARY_COLOR : UIUtils.SIDEBAR_COLOR);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        return b;
    }

    private void toggleSidebar() {
        if (animationTimer != null && animationTimer.isRunning()) return;
        animationTimer = new Timer(5, e -> {
            int cw = sidebar.getPreferredSize().width;
            int target = isSidebarVisible ? 0 : sidebarMaxWidth;
            if (cw == target) {
                isSidebarVisible = !isSidebarVisible;
                animationTimer.stop();
            } else {
                int next = isSidebarVisible ? Math.max(0, cw - 20) : Math.min(sidebarMaxWidth, cw + 20);
                sidebar.setPreferredSize(new Dimension(next, 0));
                sidebar.revalidate();
            }
        });
        animationTimer.start();
    }

    public void refreshData() {
        if (tableModel == null) return;
        tableModel.setRowCount(0);
        List<Ticket> tickets = ticketService.getAllTickets();
        for (Ticket t : tickets) {
            tableModel.addRow(new Object[]{t.getId(), t.getTitle(), t.getCategory(), t.getPriority(), t.getStatus()});
        }
    }

    private void setupContextMenu() {
        JPopupMenu m = new JPopupMenu();
        JMenuItem back = new JMenuItem("Take Back Complaint");
        JMenuItem view = new JMenuItem("View Progress Notes");
        JMenuItem rate = new JMenuItem("⭐ Rate Service");

        back.addActionListener(e -> {
            int r = ticketTable.getSelectedRow();
            if (r != -1) {
                Long id = (Long) ticketTable.getValueAt(r, 0);
                commentService.addComment(id, "Complain Had been taken back", currentUser);
                ticketService.updateStatus(id, "CLOSED");
                refreshData();
            }
        });
        
        view.addActionListener(e -> showComments());
        rate.addActionListener(e -> rateService());

        m.add(back); m.addSeparator(); m.add(view); m.add(rate);
        ticketTable.setComponentPopupMenu(m);
    }

    private void rateService() {
        int r = ticketTable.getSelectedRow();
        if (r == -1) return;
        Long id = (Long) ticketTable.getValueAt(r, 0);
        Ticket t = ticketService.getAllTickets().stream().filter(tk -> tk.getId().equals(id)).findFirst().orElse(null);
        
        if (t != null) {
            if (!"CLOSED".equals(t.getStatus())) {
                JOptionPane.showMessageDialog(this, "You can only rate closed issues.");
                return;
            }
            String[] stars = {"5 - Excellent", "4 - Good", "3 - Average", "2 - Poor", "1 - Terrible"};
            String res = (String) JOptionPane.showInputDialog(this, "Rate the service provided:", "Rate Service", 
                    JOptionPane.QUESTION_MESSAGE, null, stars, stars[0]);
            if (res != null) {
                int rating = Integer.parseInt(res.substring(0, 1));
                ticketService.setRating(id, rating);
                JOptionPane.showMessageDialog(this, "Thank you for your feedback!");
                refreshData();
            }
        }
    }

    private void showComments() {
        int r = ticketTable.getSelectedRow();
        if (r == -1) return;
        Long id = (Long) ticketTable.getValueAt(r, 0);
        ticketService.getAllTickets().stream().filter(t -> t.getId().equals(id)).findFirst().ifPresent(t -> {
            StringBuilder sb = new StringBuilder("Logs for #" + id + ":\n\n");
            if (t.getComments() == null || t.getComments().isEmpty()) sb.append("No notes found.");
            else t.getComments().forEach(c -> sb.append("[").append(c.getCreatedAt()).append("] ").append(c.getContent()).append("\n\n"));
            JTextArea a = new JTextArea(15, 40); a.setText(sb.toString()); a.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(a), "Management Logs", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private void setupTableSelectionFix() {
        ticketTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mousePressed(java.awt.event.MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    int r = ticketTable.rowAtPoint(e.getPoint());
                    if (r != -1) ticketTable.setRowSelectionInterval(r, r);
                }
            }
        });
    }

    public void setCurrentUser(com.trainingproject.issuetracksys.model.User user) { this.currentUser = user; }
    public void setOnLogout(Runnable r) { this.onLogout = r; }
}
