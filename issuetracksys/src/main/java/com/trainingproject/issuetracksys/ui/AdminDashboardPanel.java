package com.trainingproject.issuetracksys.ui;

import com.trainingproject.issuetracksys.model.Ticket;
import com.trainingproject.issuetracksys.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AdminDashboardPanel extends BasePanel {

    private final TicketService ticketService;
    private final com.trainingproject.issuetracksys.service.UserService userService;
    private final com.trainingproject.issuetracksys.service.CommentService commentService;
    
    private DefaultTableModel ticketModel;
    private JTable ticketTable;
    private TableRowSorter<DefaultTableModel> ticketSorter;
    private JLabel totalVal, pendingVal, resolvedVal;

    private DefaultTableModel workerModel;
    private JTable workerTable;
    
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

        add(createHeader(), BorderLayout.NORTH);
        sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UIUtils.LABEL_FONT);
        tabs.addTab("📋 ISSUES", createIssueTab());
        tabs.addTab("👷 WORKERS", createWorkerTab());

        add(tabs, BorderLayout.CENTER);
        
        refreshData();
        refreshWorkerData();
        revalidate();
        repaint();
    }

    private JPanel createIssueTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UIUtils.BACKGROUND_COLOR);
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        p.add(createStatsBar(), BorderLayout.NORTH);

        String[] cols = {"ID", "ISSUE", "CATEGORY", "PRIORITY", "STATUS", "WORKER"};
        ticketModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        ticketSorter = new TableRowSorter<>(ticketModel);
        ticketTable = new JTable(ticketModel);
        ticketTable.setRowSorter(ticketSorter);
        UIUtils.prepareTable(ticketTable);
        
        setupIssueContextMenu();
        setupTableSelectionFix(ticketTable);
        ticketTable.getColumnModel().getColumn(4).setCellRenderer(new StatusCellRenderer());

        p.add(new JScrollPane(ticketTable), BorderLayout.CENTER);
        return p;
    }

    private class StatusCellRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override
        public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            l.setHorizontalAlignment(SwingConstants.CENTER);
            l.setOpaque(true);
            l.setFont(UIUtils.LABEL_FONT.deriveFont(11f));
            
            String status = (String) table.getValueAt(row, 4);
            Ticket ticket = ticketService.getAllTickets().stream()
                .filter(t -> t.getId().equals(table.getValueAt(row, 0)))
                .findFirst().orElse(null);
            
            if (isSelected) {
                l.setBackground(table.getSelectionBackground());
                l.setForeground(table.getSelectionForeground());
            } else {
                l.setForeground(Color.WHITE);
                if ("OPEN".equals(status)) {
                    l.setBackground(new Color(6, 182, 212)); // Neon Cyan
                } else if ("IN_PROGRESS".equals(status)) {
                    if (ticket != null && "COMPLETED".equals(ticket.getWorkerStatus())) {
                        l.setBackground(new Color(168, 85, 247)); // Electric Purple
                        l.setText("✨ READY FOR CLOSE");
                    } else {
                        l.setBackground(new Color(245, 158, 11)); // Golden Amber
                    }
                } else if ("CLOSED".equals(status)) {
                    l.setBackground(new Color(16, 185, 129)); // Emerald Green
                }
            }
            return l;
        }
    }

    private JPanel createWorkerTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UIUtils.BACKGROUND_COLOR);
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tools.setBackground(UIUtils.BACKGROUND_COLOR);
        JButton addBtn = new JButton("+ ADD WORKER");
        addBtn.addActionListener(e -> showWorkerDialog(null));
        tools.add(addBtn);
        p.add(tools, BorderLayout.NORTH);

        String[] cols = {"ID", "USERNAME", "FULL NAME", "EMAIL"};
        workerModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        workerTable = new JTable(workerModel);
        UIUtils.prepareTable(workerTable);
        
        setupWorkerContextMenu();
        setupTableSelectionFix(workerTable);

        p.add(new JScrollPane(workerTable), BorderLayout.CENTER);
        return p;
    }

    private void showWorkerDialog(com.trainingproject.issuetracksys.model.User worker) {
        JTextField userF = new JTextField(worker != null ? worker.getUsername() : "");
        JTextField nameF = new JTextField(worker != null ? worker.getFullName() : "");
        JTextField mailF = new JTextField(worker != null ? worker.getEmail() : "");
        JPasswordField passF = new JPasswordField();

        Object[] msg = {"Username:", userF, "Full Name:", nameF, "Email:", mailF, "Password:", passF};
        int result = JOptionPane.showConfirmDialog(this, msg, worker == null ? "Add Worker" : "Edit Worker", JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            com.trainingproject.issuetracksys.model.User u = worker != null ? worker : new com.trainingproject.issuetracksys.model.User();
            u.setUsername(userF.getText());
            u.setFullName(nameF.getText());
            u.setEmail(mailF.getText());
            if (passF.getPassword().length > 0) u.setPassword(new String(passF.getPassword()));
            
            userService.saveWorker(u);
            refreshWorkerData();
        }
    }

    private void setupWorkerContextMenu() {
        JPopupMenu m = new JPopupMenu();
        JMenuItem delete = new JMenuItem("Remove Worker");
        delete.addActionListener(e -> {
            int r = workerTable.getSelectedRow();
            if (r != -1) {
                Long id = (Long) workerTable.getValueAt(r, 0);
                userService.deleteUser(id);
                refreshWorkerData();
            }
        });
        m.add(delete);
        workerTable.setComponentPopupMenu(m);
    }

    private void setupIssueContextMenu() {
        JPopupMenu m = new JPopupMenu();
        JMenuItem open = new JMenuItem("Set to OPEN");
        JMenuItem prog = new JMenuItem("Assign to Worker");
        JMenuItem done = new JMenuItem("Close Issue");
        
        open.addActionListener(e -> updateStatus("OPEN"));
        prog.addActionListener(e -> assignToWorker());
        done.addActionListener(e -> updateStatus("CLOSED"));
        
        m.add(open); m.add(prog); m.add(done);
        ticketTable.setComponentPopupMenu(m);
    }

    private void assignToWorker() {
        int r = ticketTable.getSelectedRow();
        if (r == -1) return;
        Long tid = (Long) ticketTable.getValueAt(r, 0);
        
        List<com.trainingproject.issuetracksys.model.User> workers = userService.getWorkers();
        if (workers.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No workers found. Please create a worker first.");
            return;
        }

        String[] names = workers.stream().map(u -> u.getFullName() + " (@" + u.getUsername() + ")").toArray(String[]::new);
        String selected = (String) JOptionPane.showInputDialog(this, "Select Worker:", "Assign Task", 
                JOptionPane.QUESTION_MESSAGE, null, names, names[0]);
        
        if (selected != null) {
            int idx = java.util.Arrays.asList(names).indexOf(selected);
            ticketService.assignWorker(tid, workers.get(idx));
            commentService.addComment(tid, "Issue assigned to " + workers.get(idx).getFullName(), null);
            refreshData();
        }
    }

    public void refreshData() {
        if (ticketModel == null) return;
        ticketModel.setRowCount(0);
        List<Ticket> tickets = ticketService.getAllTickets();
        int pending = 0, resolved = 0;
        for (Ticket t : tickets) {
            ticketModel.addRow(new Object[]{t.getId(), t.getTitle(), t.getCategory(), t.getPriority(), t.getStatus(), 
                t.getAssignedTo() != null ? t.getAssignedTo().getFullName() : "UNASSIGNED"});
            if ("CLOSED".equals(t.getStatus())) resolved++; else pending++;
        }
        totalVal.setText(String.valueOf(tickets.size()));
        pendingVal.setText(String.valueOf(pending));
        resolvedVal.setText(String.valueOf(resolved));
    }

    public void refreshWorkerData() {
        if (workerModel == null) return;
        workerModel.setRowCount(0);
        userService.getWorkers().forEach(w -> workerModel.addRow(new Object[]{w.getId(), w.getUsername(), w.getFullName(), w.getEmail()}));
    }

    private void updateStatus(String s) {
        int r = ticketTable.getSelectedRow();
        if (r != -1) {
            Long id = (Long) ticketModel.getValueAt(r, 0);
            if ("CLOSED".equals(s)) {
                String c = JOptionPane.showInputDialog(this, "Closing reason:");
                if (c != null && !c.trim().isEmpty()) commentService.addComment(id, "[Admin]: " + c, null);
            }
            ticketService.updateStatus(id, s);
            refreshData();
        }
    }

    private JPanel createHeader() {
        JPanel h = new JPanel(new GridBagLayout());
        h.setPreferredSize(new Dimension(0, 80));
        h.setBackground(Color.WHITE);
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)));
        GridBagConstraints gbc = new GridBagConstraints(); gbc.insets = new Insets(0, 20, 0, 20);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        left.setBackground(Color.WHITE);
        JButton menuBtn = new JButton("☰"); menuBtn.setFont(new Font("SansSerif", Font.PLAIN, 20)); menuBtn.addActionListener(e -> toggleSidebar());
        JLabel title = new JLabel("CITMS CONTROL CENTER");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22)); title.setForeground(UIUtils.PRIMARY_COLOR);
        left.add(menuBtn); left.add(title);
        gbc.gridx = 0; gbc.weightx = 1.0; gbc.anchor = GridBagConstraints.WEST; h.add(left, gbc);

        JButton refreshBtn = new JButton("🔄 REFRESH SYSTEM");
        refreshBtn.addActionListener(e -> { refreshData(); refreshWorkerData(); });
        gbc.gridx = 1; gbc.weightx = 0; gbc.anchor = GridBagConstraints.EAST; h.add(refreshBtn, gbc);
        return h;
    }
    
    private JPanel createSidebar() {
        JPanel s = new JPanel();
        s.setPreferredSize(new Dimension(sidebarMaxWidth, 0));
        s.setBackground(UIUtils.SIDEBAR_COLOR);
        s.setLayout(new BoxLayout(s, BoxLayout.Y_AXIS));
        s.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));

        JLabel logo = new JLabel("CITMS ADMIN");
        logo.setForeground(Color.WHITE); logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        JButton logout = createSidebarBtn("🚪 LOGOUT", false);
        logout.addActionListener(e -> { if(onLogout != null) onLogout.run(); });

        s.add(logo); s.add(Box.createVerticalStrut(50));
        s.add(createSidebarBtn("💼 SYSTEM MONITOR", true));
        s.add(Box.createVerticalGlue()); s.add(logout);
        return s;
    }

    private JButton createSidebarBtn(String text, boolean active) {
        JButton b = new JButton(text); b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        b.setFont(UIUtils.LABEL_FONT); b.setForeground(active ? Color.WHITE : new Color(148, 163, 184));
        b.setBackground(active ? UIUtils.PRIMARY_COLOR : UIUtils.SIDEBAR_COLOR);
        b.setBorderPainted(false); b.setFocusPainted(false); b.setHorizontalAlignment(SwingConstants.LEFT);
        return b;
    }

    private JPanel createStatsBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 25, 0));
        bar.setBackground(UIUtils.BACKGROUND_COLOR); bar.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        totalVal = new JLabel("0"); pendingVal = new JLabel("0"); resolvedVal = new JLabel("0");
        bar.add(createStatCard("TOTAL", totalVal, UIUtils.PRIMARY_COLOR));
        bar.add(createStatCard("PENDING", pendingVal, new Color(245, 158, 11)));
        bar.add(createStatCard("RESOLVED", resolvedVal, new Color(16, 185, 129)));
        return bar;
    }

    private JPanel createStatCard(String title, JLabel val, Color accent) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setPreferredSize(new Dimension(200, 100)); card.setBackground(Color.WHITE);
        card.putClientProperty("FlatLaf.style", "arc: 20; background: #ffffff");
        card.setBorder(BorderFactory.createMatteBorder(0, 6, 0, 0, accent));
        GridBagConstraints gbc = new GridBagConstraints(); gbc.gridx = 0; gbc.anchor = GridBagConstraints.WEST; gbc.insets = new Insets(0, 20, 0, 20);
        JLabel t = new JLabel(title); t.setFont(new Font("Segoe UI", Font.BOLD, 12)); t.setForeground(new Color(100, 116, 139));
        val.setFont(new Font("Segoe UI", Font.BOLD, 32)); val.setForeground(new Color(15, 23, 42));
        gbc.gridy = 0; card.add(t, gbc); gbc.gridy = 1; card.add(val, gbc);
        return card;
    }

    private void toggleSidebar() {
        if (animationTimer != null && animationTimer.isRunning()) return;
        animationTimer = new Timer(5, e -> {
            int cw = sidebar.getPreferredSize().width;
            int target = isSidebarVisible ? 0 : sidebarMaxWidth;
            if (cw == target) { isSidebarVisible = !isSidebarVisible; animationTimer.stop(); }
            else {
                int next = isSidebarVisible ? Math.max(0, cw - 20) : Math.min(sidebarMaxWidth, cw + 20);
                sidebar.setPreferredSize(new Dimension(next, 0)); sidebar.revalidate();
            }
        });
        animationTimer.start();
    }

    private void setupTableSelectionFix(JTable table) {
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mousePressed(java.awt.event.MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    int r = table.rowAtPoint(e.getPoint());
                    if (r != -1) table.setRowSelectionInterval(r, r);
                }
            }
        });
    }

    public void setOnLogout(Runnable onLogout) { this.onLogout = onLogout; }
}
