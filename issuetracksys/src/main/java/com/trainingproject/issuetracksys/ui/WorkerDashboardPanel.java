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
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class WorkerDashboardPanel extends BasePanel {

    private final TicketService ticketService;
    private final com.trainingproject.issuetracksys.service.CommentService commentService;
    
    private com.trainingproject.issuetracksys.model.User currentWorker;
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

        add(createHeader(), BorderLayout.NORTH);
        sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        JPanel contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(UIUtils.BACKGROUND_COLOR);
        contentArea.setBorder(BorderFactory.createEmptyBorder(20, 30, 30, 30));
        contentArea.add(createTablePanel(), BorderLayout.CENTER);

        add(contentArea, BorderLayout.CENTER);

        refreshData();
        setupContextMenu();
        setupTableSelectionFix();
    }

    private JPanel createTablePanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.putClientProperty("FlatLaf.style", "arc: 12; background: #ffffff");
        p.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235), 1));

        String[] cols = {"ID", "ISSUE", "PRIORITY", "WORKER STATUS", "GLOBAL STATUS", "RATING"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        rowSorter = new TableRowSorter<>(tableModel);
        ticketTable = new JTable(tableModel);
        ticketTable.setRowSorter(rowSorter);
        UIUtils.prepareTable(ticketTable);
        
        p.add(new JScrollPane(ticketTable), BorderLayout.CENTER);
        return p;
    }

    private JPanel createHeader() {
        JPanel h = new JPanel(new GridBagLayout());
        h.setPreferredSize(new Dimension(0, 80));
        h.setBackground(Color.WHITE);
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)));
        GridBagConstraints gbc = new GridBagConstraints(); gbc.insets = new Insets(0, 20, 0, 20);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        left.setBackground(Color.WHITE);
        JButton menuBtn = new JButton("☰");
        menuBtn.setFont(new Font("SansSerif", Font.PLAIN, 20));
        menuBtn.addActionListener(e -> toggleSidebar());
        JLabel title = new JLabel("CITMS WORKER PORTAL");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22)); title.setForeground(UIUtils.PRIMARY_COLOR);
        left.add(menuBtn); left.add(title);
        gbc.gridx = 0; gbc.weightx = 1.0; gbc.anchor = GridBagConstraints.WEST; h.add(left, gbc);

        JButton refreshBtn = new JButton("🔄 REFRESH");
        refreshBtn.addActionListener(e -> refreshData());
        gbc.gridx = 1; gbc.weightx = 0; gbc.anchor = GridBagConstraints.EAST; h.add(refreshBtn, gbc);
        return h;
    }

    private JPanel createSidebar() {
        JPanel s = new JPanel();
        s.setPreferredSize(new Dimension(sidebarMaxWidth, 0));
        s.setBackground(UIUtils.SIDEBAR_COLOR);
        s.setLayout(new BoxLayout(s, BoxLayout.Y_AXIS));
        s.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));

        JLabel logo = new JLabel("CITMS STAFF");
        logo.setForeground(Color.WHITE); logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        JButton logout = createSidebarBtn("🚪 LOGOUT", false);
        logout.addActionListener(e -> { if(onLogout != null) onLogout.run(); });

        s.add(logo); s.add(Box.createVerticalStrut(50));
        s.add(createSidebarBtn("📋 MY TASKS", true));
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

    public void refreshData() {
        if (tableModel == null || currentWorker == null) return;
        tableModel.setRowCount(0);
        List<Ticket> tickets = ticketService.getAllTickets().stream()
                .filter(t -> t.getAssignedTo() != null && t.getAssignedTo().getId().equals(currentWorker.getId()))
                .collect(Collectors.toList());
        for (Ticket t : tickets) {
            String rText = t.getRating() != null ? "⭐".repeat(t.getRating()) : "Unrated";
            tableModel.addRow(new Object[]{t.getId(), t.getTitle(), t.getPriority(), t.getWorkerStatus(), t.getStatus(), rText});
        }
    }

    private void setupContextMenu() {
        JPopupMenu m = new JPopupMenu();
        JMenuItem done = new JMenuItem("Mark as FINISHED");
        done.addActionListener(e -> {
            int r = ticketTable.getSelectedRow();
            if (r != -1) {
                Long id = (Long) ticketTable.getValueAt(r, 0);
                ticketService.updateWorkerStatus(id, "COMPLETED");
                commentService.addComment(id, "[Worker]: Task has been completed.", currentWorker);
                refreshData();
                JOptionPane.showMessageDialog(this, "Task flagged as finished!");
            }
        });
        
        m.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            @Override public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
                int r = ticketTable.getSelectedRow();
                if (r != -1) {
                    String status = (String) ticketTable.getValueAt(r, 4);
                    done.setEnabled(!"CLOSED".equals(status));
                }
            }
            @Override public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {}
            @Override public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {}
        });

        m.add(done);
        ticketTable.setComponentPopupMenu(m);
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

    public void setCurrentWorker(com.trainingproject.issuetracksys.model.User user) { this.currentWorker = user; }
    public void setOnLogout(Runnable r) { this.onLogout = r; }
}
