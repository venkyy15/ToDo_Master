import javax.swing.*;
import java.awt.datatransfer.StringSelection;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.Desktop;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.io.*;

    public class Main extends JFrame {
    //THEME COLORS (Deep Wine Pink) 
        private final Color PRIMARY = Color.decode("#A43458");
        private final Color PRIMARY_LIGHT = Color.decode("#C65A7B");
        private final Color BG_SOFT = Color.decode("#F7E9F0");
        private final Color SIDEBAR_BG = Color.decode("#E8C7D9");
        private final Color SIDEBAR_BTN = Color.decode("#F4DCE7");
        private final Color CARD_BG = Color.decode("#FFFFFF");
        private final Color FIELD_BG = Color.decode("#FFF6F9");
        private final Color BORDER = Color.decode("#D8A9BC");
        private final Color BUTTON = PRIMARY;
        private final Color COMPLETE_BG = Color.decode("#EFF7EF");
        private final Color PENDING_BG = Color.decode("#FFF9EC");
        private final Color SELECTED_BORDER = PRIMARY;

    // persistence file
        private final File saveFile = new File(System.getProperty("user.home"), ".todoapp_tasks.ser");

    // APP STATE
        private JPanel taskListPanel;
        private ArrayList<Task> tasks = new ArrayList<>();
        private JPanel bgPanel;

        private JPanel selectedCard = null;
        private Task selectedTask = null;

        private Task.Status currentFilter = null;

        private JComboBox<String> sortBox;
        private JTextField searchField;

    // login details
        private String savedUsername = "Venky";
        private String savedPassword = "VENKY100806";

        private JPanel mainContent;
        private CardLayout mainCards;

        private JLabel totalTasksLabel, completedTasksLabel, pendingTasksLabel, highLabel, medLabel, lowLabel;
        private ChartPanel chartPanel;

        private JTextField usernameField;
        private JPasswordField passwordField;
        private JLabel eyeIcon;
        private boolean passwordVisible = false;

    // Constructor 
        public Main() {
        setTitle("To-Do App");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setLayout(null);

    // Load persisted tasks (if any)
        loadTasksFromFile();
        bgPanel = createBackgroundPanel();
        bgPanel.setBounds(0, 0, getWidth(), getHeight());
        add(bgPanel);
        createLoginUI();
        addComponentListener(new ComponentAdapter() {
        public void componentResized(ComponentEvent e) {
        bgPanel.setSize(getWidth(), getHeight());
        bgPanel.repaint();
        }
        });
        // save tasks on window close
        addWindowListener(new WindowAdapter() {
        public void windowClosing(WindowEvent e) {
        saveTasksToFile();
        dispose();
        System.exit(0);
        }
        });
        setVisible(true);
        }

    // Background with shapes 
        private JPanel createBackgroundPanel() {
        return new JPanel(null) {
        protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        g2.setColor(BG_SOFT);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setColor(new Color(196, 90, 123, 42));
        g2.fillOval(-80, -40, 260, 220);
        g2.setColor(new Color(PRIMARY_LIGHT.getRed(), PRIMARY_LIGHT.getGreen(), PRIMARY_LIGHT.getBlue(), 70));
        g2.fillOval(getWidth() - 300, -30, 260, 180);
        g2.setColor(new Color(PRIMARY.getRed(), PRIMARY.getGreen(), PRIMARY.getBlue(), 45));
        g2.fillOval(getWidth() - 340, getHeight() - 220, 320, 200);
        g2.setColor(new Color(168, 60, 88, 30));
        g2.fillOval(-60, getHeight() - 180, 220, 160);
        }
        };
        }

        // Login Screen 
        private void createLoginUI() {
        bgPanel.removeAll();

        JPanel card = new JPanel(null);
        card.setSize(420, 340);
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createLineBorder(BORDER, 2, true));
        bgPanel.add(card);

        card.setLocation((getWidth() - 420) / 2, (getHeight() - 340) / 2);

        JLabel title = new JLabel("WELCOME", SwingConstants.CENTER);
        title.setFont(new Font("Segoe Script", Font.BOLD, 30));
        title.setBounds(60, 12, 300, 42);
        title.setForeground(PRIMARY);
        card.add(title);

        JLabel note = new JLabel("Sign in to continue", SwingConstants.CENTER);
        note.setFont(new Font("Arial", Font.PLAIN, 12));
        note.setBounds(60, 52, 300, 18);
        note.setForeground(new Color(110, 60, 70));
        card.add(note);

        card.add(label("Username:", 32, 88));
        usernameField = field(32, 112, 356);
        usernameField.setText("");
        card.add(usernameField);

        card.add(label("Password:", 32, 156));

        JPanel passPanel = new JPanel(null);
        passPanel.setBounds(32, 180, 356, 40);
        passPanel.setBackground(FIELD_BG);
        passPanel.setBorder(BorderFactory.createLineBorder(BORDER, 2, true));
        card.add(passPanel);

        passwordField = new JPasswordField();
        passwordField.setBounds(10, 8, 290, 24);
        passwordField.setEchoChar('•');
        passwordField.setBackground(FIELD_BG);
        passwordField.setBorder(null);
        passwordField.setText("");
        passPanel.add(passwordField);

        eyeIcon = new JLabel("\uD83D\uDC41");
        eyeIcon.setBounds(308, 8, 36, 24);
        eyeIcon.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        passPanel.add(eyeIcon);

        eyeIcon.addMouseListener(new MouseAdapter() {
        public void mouseClicked(MouseEvent e) {
        passwordVisible = !passwordVisible;
        passwordField.setEchoChar(passwordVisible ? (char) 0 : '•');
        eyeIcon.setText(passwordVisible ? "\uD83D\uDE48" : "\uD83D\uDC41");
        }
        });

        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(150, 236, 120, 40);
        styleButton(loginBtn);
        card.add(loginBtn);

        loginBtn.addActionListener(e -> {
        if (usernameField.getText().equals(savedUsername) &&
        new String(passwordField.getPassword()).equals(savedPassword)) {
        openHome(usernameField.getText());
        } else {
        JOptionPane.showMessageDialog(this, "Invalid credentials!", "Login failed", JOptionPane.WARNING_MESSAGE);
        }
        });

        bgPanel.repaint();
        revalidate();
        repaint();
        }

        private JLabel label(String t, int x, int y) {
        JLabel l = new JLabel(t);
        l.setBounds(x, y, 380, 22);
        l.setFont(new Font("Arial", Font.PLAIN, 14));
        l.setForeground(new Color(95, 55, 65));
        return l;
        }

        private JTextField field(int x, int y, int w) {
        JTextField f = new JTextField();
        f.setBounds(x, y, w, 28);
        f.setFont(new Font("Arial", Font.PLAIN, 14));
        f.setBackground(FIELD_BG);
        f.setBorder(BorderFactory.createLineBorder(BORDER, 2, true));
        return f;
        }

        private void styleButton(JButton b) {
        b.setBackground(BUTTON);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial", Font.BOLD, 14));
        b.setBorder(new LineBorder(PRIMARY.darker(), 0, true));
        b.setFocusPainted(false);
        }

    //FIXED: sidebar buttons
        private JButton sidebarButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(SIDEBAR_BTN);
        b.setForeground(new Color(90, 40, 60));
        b.setFont(new Font("Arial", Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(BORDER, 2, true));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
        }

        private void styleSmallNeutral(JButton b) {
        b.setBackground(SIDEBAR_BTN);
        b.setForeground(new Color(100, 50, 70));
        b.setFont(new Font("Arial", Font.PLAIN, 12));
        b.setBorder(BorderFactory.createLineBorder(BORDER, 2, true));
        b.setFocusPainted(false);
        }

    // HOME SCREEN 
        private void openHome(String username) {

        getContentPane().removeAll();
        bgPanel = createBackgroundPanel();
        bgPanel.setBounds(0, 0, getWidth(), getHeight());
        add(bgPanel);

        JPanel sidebar = new JPanel(null);
        sidebar.setBounds(0, 0, 200, getHeight());
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setBorder(BorderFactory.createLineBorder(BORDER, 2));
        bgPanel.add(sidebar);

        int y = 42;
        int h = 45;

        JButton homeBtn = sidebarButton("Home");
        homeBtn.setBounds(12, y, 176, h);
        sidebar.add(homeBtn);
        y += h + 12;

        JButton addTaskBtn = sidebarButton("Add Task");
        addTaskBtn.setBounds(12, y, 176, h);
        sidebar.add(addTaskBtn);
        y += h + 12;

        JButton reportsBtn = sidebarButton("Reports");
        reportsBtn.setBounds(12, y, 176, h);
        sidebar.add(reportsBtn);
        y += h + 12;

        JButton settingsBtn = sidebarButton("Settings");
        settingsBtn.setBounds(12, y, 176, h);
        sidebar.add(settingsBtn);
        y += h + 12;

        JButton helpBtn = sidebarButton("Help");
        helpBtn.setBounds(12, y, 176, h);
        sidebar.add(helpBtn);

        JButton sideLogout = sidebarButton("Logout");
        sideLogout.setBounds(12, getHeight() - 70, 176, h);
        sidebar.add(sideLogout);

        JPanel header = new JPanel(null);
        header.setBounds(200, 0, getWidth() - 200, 110);
        header.setOpaque(false);
        bgPanel.add(header);

        JLabel wl = new JLabel("Welcome " + username, SwingConstants.LEFT);
        wl.setFont(new Font("Segoe Script", Font.BOLD, 28));
        wl.setForeground(PRIMARY);
        wl.setBounds(10, 5, 400, 40);
        header.add(wl);

        JPanel controlBar = new JPanel(null);
        controlBar.setBounds(200, 110, getWidth() - 240, 46);
        controlBar.setOpaque(false);
        bgPanel.add(controlBar);

        JLabel sortLabel = new JLabel("Sort:");
        sortLabel.setBounds(0, 10, 50, 28);
        sortLabel.setForeground(PRIMARY);
        controlBar.add(sortLabel);

        String[] sortOptions = {
        "None", "Title (A→Z)", "Title (Z→A)",
        "Priority (High→Low)", "Priority (Low→High)",
        "Assignee (A→Z)", "Assignee (Z→A)",
        "Due Date (Oldest→Newest)", "Due Date (Newest→Oldest)"
        };

        sortBox = new JComboBox<>(sortOptions);
        sortBox.setBounds(54, 10, 220, 28);
        sortBox.setBackground(FIELD_BG);
        sortBox.setBorder(BorderFactory.createLineBorder(BORDER, 2, true));
        controlBar.add(sortBox);

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setBounds(300, 10, 70, 28);
        searchLabel.setForeground(PRIMARY);
        controlBar.add(searchLabel);

        searchField = new JTextField();
        searchField.setBounds(360, 10, 300, 28);
        searchField.setBackground(FIELD_BG);
        searchField.setBorder(BorderFactory.createLineBorder(BORDER, 2, true));
        controlBar.add(searchField);

        JButton clearBtn = new JButton("Clear");
        clearBtn.setBounds(670, 10, 80, 28);
        styleSmallNeutral(clearBtn);
        controlBar.add(clearBtn);

        mainCards = new CardLayout();
        mainContent = new JPanel(mainCards);
        mainContent.setBounds(200, 160, getWidth() - 200, getHeight() - 200);
        mainContent.setOpaque(false);
        bgPanel.add(mainContent);

    // Task list card
        JPanel taskListCard = new JPanel(new BorderLayout());
        taskListCard.setOpaque(false);

        taskListPanel = new JPanel();
        taskListPanel.setLayout(new BoxLayout(taskListPanel, BoxLayout.Y_AXIS));
        taskListPanel.setOpaque(false);

        JScrollPane scroll = new JScrollPane(taskListPanel,
        JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
        JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        taskListCard.add(scroll, BorderLayout.CENTER);
        mainContent.add(taskListCard, "TASK_LIST");

    // Reports card (built with helper to initialize labels & chart)
        JPanel reportsCard = buildReportsCard();
        mainContent.add(reportsCard, "REPORTS");

    // Settings card
        JPanel settingsCard = buildSettingsCard();
        mainContent.add(settingsCard, "SETTINGS");

    // Help card
        JPanel helpCard = buildHelpCard();
        mainContent.add(helpCard, "HELP");

        homeBtn.addActionListener(e -> {
        currentFilter = null;
        showCard("TASK_LIST");
        refreshTaskList();
        });

        addTaskBtn.addActionListener(e -> openAddTaskDialog());

        reportsBtn.addActionListener(e -> {
        showCard("REPORTS");
        updateReports();
        });

        settingsBtn.addActionListener(e -> showCard("SETTINGS"));
        helpBtn.addActionListener(e -> showCard("HELP"));
        sideLogout.addActionListener(e -> {
    // Save before logging out as a good practice
        saveTasksToFile();
        createLoginUI();
        });

        sortBox.addActionListener(e -> refreshTaskList());
        searchField.addKeyListener(new KeyAdapter() {
        public void keyReleased(KeyEvent e) { refreshTaskList(); }
        });

        clearBtn.addActionListener(e -> {
        searchField.setText("");
        sortBox.setSelectedIndex(0);
        refreshTaskList();
        });

        currentFilter = null;
        showCard("TASK_LIST");
        refreshTaskList();

        revalidate();
        repaint();
    }

        private JPanel buildReportsCard() {
        JPanel reportsCard = new JPanel(null);
        reportsCard.setOpaque(false);

        totalTasksLabel = new JLabel("Total Tasks: 0");
        totalTasksLabel.setBounds(20, 20, 200, 24);
        totalTasksLabel.setFont(new Font("Arial", Font.BOLD, 14));
        reportsCard.add(totalTasksLabel);

        completedTasksLabel = new JLabel("Completed: 0");
        completedTasksLabel.setBounds(240, 20, 160, 24);
        reportsCard.add(completedTasksLabel);

        pendingTasksLabel = new JLabel("Pending: 0");
        pendingTasksLabel.setBounds(420, 20, 160, 24);
        reportsCard.add(pendingTasksLabel);

        highLabel = new JLabel("High Priority: 0");
        highLabel.setBounds(20, 60, 160, 20);
        reportsCard.add(highLabel);

        medLabel = new JLabel("Medium Priority: 0");
        medLabel.setBounds(200, 60, 160, 20);
        reportsCard.add(medLabel);

        lowLabel = new JLabel("Low Priority: 0");
        lowLabel.setBounds(380, 60, 160, 20);
        reportsCard.add(lowLabel);

        chartPanel = new ChartPanel();
        chartPanel.setBounds(20, 100, 600, 300);
        chartPanel.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        reportsCard.add(chartPanel);

        JTextArea notes = new JTextArea();
        notes.setOpaque(false);
        notes.setBounds(650, 20, 420, 200);
        notes.setFont(new Font("Arial", Font.PLAIN, 13));
        reportsCard.add(notes);
        return reportsCard;
    }

        private JPanel buildSettingsCard() {
        JPanel settingsCard = new JPanel(null);
        settingsCard.setOpaque(false);

        JLabel secTitle = new JLabel("Settings");
        secTitle.setFont(new Font("Segoe Script", Font.BOLD, 20));
        secTitle.setForeground(PRIMARY);
        secTitle.setBounds(20, 20, 300, 32);
        settingsCard.add(secTitle);

        settingsCard.add(label("Demo Username:", 20, 72));
        JTextField userField = field(20, 98, 300);
        userField.setText(savedUsername);
        settingsCard.add(userField);

        settingsCard.add(label("Demo Password:", 20, 138));
        JTextField passField = field(20, 164, 300);
        passField.setText(savedPassword);
        settingsCard.add(passField);

        JButton saveCred = new JButton("Save Credentials");
        saveCred.setBounds(340, 98, 160, 28);
        styleSmallNeutral(saveCred);
        settingsCard.add(saveCred);

        saveCred.addActionListener(e -> {
        savedUsername = userField.getText().trim();
        savedPassword = passField.getText().trim();
        JOptionPane.showMessageDialog(this, "Credentials updated (demo only).", "Saved", JOptionPane.INFORMATION_MESSAGE);
        });

        JButton clearAll = new JButton("Clear All Tasks");
        clearAll.setBounds(20, 210, 160, 32);
        styleSmallNeutral(clearAll);
        settingsCard.add(clearAll);

        clearAll.addActionListener(e -> {
        if (JOptionPane.showConfirmDialog(this, "Delete ALL tasks?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
        tasks.clear();
        refreshTaskList();
        saveTasksToFile();
        }
        });

        JButton exportBtn = new JButton("Export (Clipboard)");
        exportBtn.setBounds(200, 210, 160, 32);
        styleSmallNeutral(exportBtn);
        settingsCard.add(exportBtn);

        exportBtn.addActionListener(e -> {
        StringBuilder sb = new StringBuilder();
        for (Task t : tasks) {
        sb.append(t.title).append(" | ").append(t.priority).append(" | ").append(t.dueDate == null ? "No date" : t.dueDate.toString()).append("\n");
        }
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(sb.toString()), null);
        JOptionPane.showMessageDialog(this, "Tasks copied to clipboard.", "Export", JOptionPane.INFORMATION_MESSAGE);
        });

        JButton importBtn = new JButton("Import (Serialized File...)");
        importBtn.setBounds(380, 210, 200, 32);
        styleSmallNeutral(importBtn);
        settingsCard.add(importBtn);

        importBtn.addActionListener(e -> {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
        File f = fc.getSelectedFile();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
        Object obj = ois.readObject();
        if (obj instanceof ArrayList) {
                        // unchecked cast but OK for simple usage
        tasks = (ArrayList<Task>) obj;
        refreshTaskList();
        saveTasksToFile();
        JOptionPane.showMessageDialog(this, "Imported tasks from file.", "Import", JOptionPane.INFORMATION_MESSAGE);
        }
        } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Import failed: " + ex.getMessage());
        }
        }
        });

        return settingsCard;
       }

        private JPanel buildHelpCard() {
        JPanel help = new JPanel(null);
        help.setOpaque(false);

        JLabel t = new JLabel("Help & Tips");
        t.setFont(new Font("Segoe Script", Font.BOLD, 20));
        t.setForeground(PRIMARY);
        t.setBounds(20, 20, 300, 32);
        help.add(t);

        JTextArea ta = new JTextArea();
        ta.setEditable(false);
        ta.setOpaque(false);
        ta.setFont(new Font("Arial", Font.PLAIN, 14));
        ta.setText("- Add Task: Create tasks with title, assignee, priority and due date.\n\n" +
        "- Edit/Delete: Use buttons on each task card.\n\n" +
        "- Done / Pending: Mark status quickly.\n\n" +
        "- Reports: View counts and a simple bar chart.\n\n" +
        "- Settings: Change demo credentials or clear tasks.\n\n" +
        "If you need any specific feature (CSV import/export, reminders, or desktop notifications), tell me and I can add it.");
        ta.setBounds(20, 72, 760, 360);
        help.add(ta);

        return help;
        }

        private void showCard(String name) {
        if (mainCards != null) mainCards.show(mainContent, name);
        }

        private List<Task> getFilteredSearchedSortedTasks() {
        String q = searchField != null ? searchField.getText().trim().toLowerCase() : "";

        List<Task> filtered = tasks.stream()
        .filter(t -> currentFilter == null || t.status == currentFilter)
        .collect(Collectors.toList());

        if (!q.isEmpty()) {
        filtered = filtered.stream().filter(t ->
        (t.title != null && t.title.toLowerCase().contains(q)) ||
        (t.description != null && t.description.toLowerCase().contains(q)) ||
        (t.assigneeName != null && t.assigneeName.toLowerCase().contains(q)) ||
        (t.assigneeEmail != null && t.assigneeEmail.toLowerCase().contains(q)) ||
        (t.priority != null && t.priority.toLowerCase().contains(q)) ||
        ((t.dueDate != null ? t.dueDate.toString() : "").toLowerCase().contains(q))
        ).collect(Collectors.toList());
        }

        String sel = (String) sortBox.getSelectedItem();
        if (sel == null || sel.equals("None")) return filtered;

        Comparator<Task> cmp = null;

        switch (sel) {
        case "Title (A→Z)": cmp = Comparator.comparing(t -> safeLower(t.title)); break;
        case "Title (Z→A)": cmp = Comparator.comparing((Task t) -> safeLower(t.title)).reversed(); break;
        case "Priority (High→Low)": cmp = Comparator.comparingInt((Task t) -> priorityRank(t.priority)).reversed(); break;
        case "Priority (Low→High)": cmp = Comparator.comparingInt((Task t) -> priorityRank(t.priority)); break;
        case "Assignee (A→Z)": cmp = Comparator.comparing(t -> safeLower(t.assigneeName)); break;
        case "Assignee (Z→A)": cmp = Comparator.comparing((Task t) -> safeLower(t.assigneeName)).reversed(); break;
        case "Due Date (Oldest→Newest)": cmp = Comparator.comparing(t -> t.dueDate == null ? LocalDate.MIN : t.dueDate); break;
        case "Due Date (Newest→Oldest)": cmp = Comparator.comparing((Task t) -> t.dueDate == null ? LocalDate.MIN : t.dueDate).reversed(); break;
        }

        if (cmp != null) filtered.sort(cmp);

        return filtered;
        }   

        private static String safeLower(String s) { return s == null ? "" : s.toLowerCase(); }
        private static int priorityRank(String p) {
        if (p == null) return 0;
        switch (p.toLowerCase()) {
        case "high": return 3;
        case "medium": return 2;
        case "low": return 1;
        }
        return 0;
        }

        private void refreshTaskList() {
        if (taskListPanel == null) return;

        taskListPanel.removeAll();

        for (Task t : getFilteredSearchedSortedTasks()) {
            taskListPanel.add(Box.createVerticalStrut(10));
            taskListPanel.add(buildTaskCard(t));
        }

        taskListPanel.revalidate();
        taskListPanel.repaint();
        updateReports();
    }

    //Add Task Dialog 
        private void openAddTaskDialog() {
        JDialog d = new JDialog(this, "Add Task", true);
        d.setSize(460, 560);
        d.setLayout(null);
        d.setLocationRelativeTo(this);

        JPanel card = new JPanel(null);
        card.setBounds(10, 10, 420, 500);
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createLineBorder(BORDER, 2, true));
        d.add(card);

        card.add(label("Title:", 20, 18));
        JTextField titleField = field(20, 44, 360);
        card.add(titleField);

        card.add(label("Description:", 20, 84));
        JTextArea descArea = new JTextArea();
        descArea.setLineWrap(true);
        descArea.setBackground(FIELD_BG);
        descArea.setBorder(BorderFactory.createLineBorder(BORDER, 2));
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBounds(20, 110, 360, 120);
        card.add(descScroll);

        card.add(label("Assignee Name:", 20, 240));
        JTextField assigneeNameField = field(20, 266, 360);
        card.add(assigneeNameField);

        card.add(label("Assignee Email:", 20, 306));
        JTextField assigneeEmailField = field(20, 332, 360);
        card.add(assigneeEmailField);

        card.add(label("Task Level:", 20, 372));
        JComboBox<String> priorityBox =
                new JComboBox<>(new String[]{"High", "Medium", "Low"});
        priorityBox.setBounds(20, 398, 160, 30);
        priorityBox.setBackground(FIELD_BG);
        priorityBox.setBorder(BorderFactory.createLineBorder(BORDER, 2));
        card.add(priorityBox);

        card.add(label("Due Date (YYYY-MM-DD):", 210, 372));
        JTextField dueField = field(210, 398, 170);
        dueField.setToolTipText("Leave blank for no due date");
        card.add(dueField);

        JButton saveBtn = new JButton("Save");
        saveBtn.setBounds(160, 446, 100, 36);
        styleButton(saveBtn);
        card.add(saveBtn);

        saveBtn.addActionListener(e -> {
        try {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
        JOptionPane.showMessageDialog(d, "Title cannot be empty!");
        return;
        }

        LocalDate due = null;
        String dueText = dueField.getText().trim();
        if (!dueText.isEmpty()) {
        due = LocalDate.parse(dueText);
        }

        Task t = new Task(
        title,
        descArea.getText().trim(),
        assigneeNameField.getText().trim(),
        assigneeEmailField.getText().trim(),
        (String) priorityBox.getSelectedItem(),
        due
        );

        tasks.add(t);
        refreshTaskList();
        saveTasksToFile();
        d.dispose();

        } catch (DateTimeParseException ex) {
        JOptionPane.showMessageDialog(d, "Invalid date format! Use YYYY-MM-DD.");
        } catch (Exception ex) {
        JOptionPane.showMessageDialog(d, "Error: " + ex.getMessage());
        }
        });

        d.setVisible(true);
        }

    //Edit Task Dialog
        private void openEditDialog(Task task, JPanel cardPanel) {
        JDialog d = new JDialog(this, "Edit Task", true);
        d.setSize(460, 560);
        d.setLayout(null);
        d.setLocationRelativeTo(this);

        JPanel card = new JPanel(null);
        card.setBounds(10, 10, 420, 500);
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createLineBorder(BORDER, 2, true));
        d.add(card);

        card.add(label("Title:", 20, 18));
        JTextField titleField = field(20, 44, 360);
        titleField.setText(task.title);
        card.add(titleField);

        card.add(label("Description:", 20, 84));
        JTextArea descArea = new JTextArea(task.description);
        descArea.setLineWrap(true);
        descArea.setBackground(FIELD_BG);
        descArea.setBorder(BorderFactory.createLineBorder(BORDER, 2));
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBounds(20, 110, 360, 120);
        card.add(descScroll);

        card.add(label("Assignee Name:", 20, 240));
        JTextField assigneeNameField = field(20, 266, 360);
        assigneeNameField.setText(task.assigneeName);
        card.add(assigneeNameField);

        card.add(label("Assignee Email:", 20, 306));
        JTextField assigneeEmailField = field(20, 332, 360);
        assigneeEmailField.setText(task.assigneeEmail);
        card.add(assigneeEmailField);

        card.add(label("Task Level:", 20, 372));
        JComboBox<String> priorityBox =
                new JComboBox<>(new String[]{"High", "Medium", "Low"});
        priorityBox.setBounds(20, 398, 160, 30);
        priorityBox.setBackground(FIELD_BG);
        priorityBox.setBorder(BorderFactory.createLineBorder(BORDER, 2));
        card.add(priorityBox);
        priorityBox.setSelectedItem(task.priority);

        card.add(label("Due Date (YYYY-MM-DD):", 210, 372));
        JTextField dueField = field(210, 398, 170);
        dueField.setText(task.dueDate == null ? "" : task.dueDate.toString());
        dueField.setToolTipText("Leave blank for no due date");
        card.add(dueField);

        JButton saveBtn = new JButton("Save");
        saveBtn.setBounds(160, 446, 100, 36);
        styleButton(saveBtn);
        card.add(saveBtn);

        saveBtn.addActionListener(e -> {
        try {
        task.title = titleField.getText().trim();
        if (task.title.isEmpty()) {
        JOptionPane.showMessageDialog(d, "Title cannot be empty!");
        return;
        }
        task.description = descArea.getText().trim();
        task.assigneeName = assigneeNameField.getText().trim();
        task.assigneeEmail = assigneeEmailField.getText().trim();
        task.priority = (String) priorityBox.getSelectedItem();

        String dueText = dueField.getText().trim();
        task.dueDate = dueText.isEmpty() ? null : LocalDate.parse(dueText);

        refreshTaskList();
        saveTasksToFile();
        d.dispose();

        } catch (DateTimeParseException ex) {
        JOptionPane.showMessageDialog(d, "Invalid date format! Use YYYY-MM-DD.");
        } catch (Exception ex) {
        JOptionPane.showMessageDialog(d, "Error updating task: " + ex.getMessage());
        }
        });

        d.setVisible(true);
        }

        private void deleteTask(Task task) {
        tasks.remove(task);
        refreshTaskList();
        saveTasksToFile();
        }

        private void markComplete(Task task) {
        task.status = Task.Status.COMPLETE;
        refreshTaskList();
        saveTasksToFile();
        }

        private void markPending(Task task) {
        task.status = Task.Status.PENDING;
        refreshTaskList();
        saveTasksToFile();
        }

        private JPanel buildTaskCard(Task task) {
        JPanel card = new JPanel(new BorderLayout(12, 8));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createLineBorder(BORDER, 2, true));
        card.setPreferredSize(new Dimension(0, 130));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        JPanel left = new JPanel(new BorderLayout(6, 6));
        left.setOpaque(false);
        left.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel titleLabel = new JLabel(toTitleHtml(task));
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(PRIMARY);
        left.add(titleLabel, BorderLayout.NORTH);

        JLabel descLabel = new JLabel(
        "<html><div style='width:520px;color:#444;'>" +
        escapeHtml(task.description) +
        "</div></html>");
        descLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        left.add(descLabel, BorderLayout.CENTER);

        JPanel assigneePanel = new JPanel(new GridLayout(2, 1, 2, 2));
        assigneePanel.setOpaque(false);
        assigneePanel.add(new JLabel(" " + safe(task.assigneeName)));
        assigneePanel.add(new JLabel(" " + safe(task.assigneeEmail)));
        left.add(assigneePanel, BorderLayout.SOUTH);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel meta = new JPanel();
        meta.setOpaque(false);
        meta.setLayout(new BoxLayout(meta, BoxLayout.Y_AXIS));

        JLabel priorityLabel = new JLabel(safe(task.priority));
        priorityLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

        if ("High".equalsIgnoreCase(task.priority)) priorityLabel.setForeground(Color.RED);
        else if ("Medium".equalsIgnoreCase(task.priority)) priorityLabel.setForeground(new Color(255, 140, 0));
        else priorityLabel.setForeground(new Color(0, 140, 0));

        JLabel dueLabel = new JLabel(task.dueDate == null ? "No due date" : task.dueDate.toString());
        dueLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

        meta.add(priorityLabel);
        meta.add(Box.createVerticalStrut(6));
        meta.add(dueLabel);

        right.add(meta);
        right.add(Box.createVerticalGlue());

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonsPanel.setOpaque(false);

        JButton editBtn = actionButton("Edit");
        JButton doneBtn = actionButton("Done");
        JButton pendBtn = actionButton("Pending");
        JButton delBtn = actionButton("Delete");
        JButton emailBtn = actionButton("Email");
        JButton waBtn = actionButton("WhatsApp");

        buttonsPanel.add(editBtn);
        buttonsPanel.add(doneBtn);
        buttonsPanel.add(pendBtn);
        buttonsPanel.add(delBtn);
        buttonsPanel.add(emailBtn);
        buttonsPanel.add(waBtn);

        right.add(buttonsPanel);

        editBtn.addActionListener(e -> openEditDialog(task, card));
        doneBtn.addActionListener(e -> markComplete(task));
        pendBtn.addActionListener(e -> markPending(task));
        delBtn.addActionListener(e -> {
        if (JOptionPane.showConfirmDialog(this, "Delete this task?", "Confirm",
        JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) deleteTask(task);
        });

        emailBtn.addActionListener(e -> openEmailClient(task));
        waBtn.addActionListener(e -> openWhatsAppWeb(task));

        card.add(left, BorderLayout.CENTER);
        card.add(right, BorderLayout.EAST);

        card.addMouseListener(new MouseAdapter() {
        public void mouseClicked(MouseEvent e) {
        if (selectedCard != null)
        selectedCard.setBorder(BorderFactory.createLineBorder(BORDER, 2, true));
        selectedCard = card;
        selectedTask = task;
        card.setBorder(new LineBorder(SELECTED_BORDER, 3, true));
        }
        });

        if (task.status == Task.Status.COMPLETE) card.setBackground(COMPLETE_BG);
        if (task.status == Task.Status.PENDING) card.setBackground(PENDING_BG);

        return card;
        }

        private String safe(String s) { return s == null ? "" : s; }

        private JButton actionButton(String text) {
        JButton b = new JButton(text);
        b.setPreferredSize(new Dimension(100, 34));
        b.setBackground(Color.WHITE);
        b.setBorder(BorderFactory.createLineBorder(BORDER));
        b.setFocusPainted(false);
        return b;
        }

        private String escapeHtml(String s) {
        return s == null ? "" : s.replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;");
        }

        private String toTitleHtml(Task task) {
        String t = escapeHtml(task.title);
        if (task.status == Task.Status.COMPLETE)
        return "<html><span style='text-decoration:line-through;color:#3b7a4b;'>" + t + "</span></html>";
        return "<html><span>" + t + "</span></html>";
        }

        private void openEmailClient(Task task) {
        if (task == null) return;
        if (task.assigneeEmail == null || task.assigneeEmail.isEmpty()) {
        JOptionPane.showMessageDialog(this, "No assignee email.");
        return;
        }

        try {
        String subject = safeEncode(task.title);
        String body = safeEncode(buildTaskBody(task));
        String mailto = "mailto:" + urlEncode(task.assigneeEmail)
                    + "?subject=" + subject
                    + "&body=" + body;

        Desktop.getDesktop().mail(new URI(mailto));
        } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
        }

        private void openWhatsAppWeb(Task task) {
        if (task == null) return;

        try {
            String msg = safeEncode(buildWhatsAppMessage(task));
            String url = "https://wa.me/?text=" + msg;
            Desktop.getDesktop().browse(new URI(url));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
        }

        private String buildTaskBody(Task t) {
        return "Task: " + safe(t.title) +
        "\n\nDescription: " + safe(t.description) +
        "\n\nAssignee: " + safe(t.assigneeName) +
        (t.assigneeEmail != null && !t.assigneeEmail.isEmpty() ? " (" + t.assigneeEmail + ")" : "") +
        "\n\nPriority: " + safe(t.priority) +
        "\nDue Date: " + (t.dueDate == null ? "No due date" : t.dueDate) +
        "\nStatus: " + t.status;
        }

        private String buildWhatsAppMessage(Task t) {
        return "Task: " + safe(t.title) +
        "\nDescription: " + safe(t.description) +
        "\nAssignee: " + safe(t.assigneeName) +
        (t.assigneeEmail != null && !t.assigneeEmail.isEmpty() ? " (" + t.assigneeEmail + ")" : "") +
        "\nPriority: " + safe(t.priority) +
        "\nDue Date: " + (t.dueDate == null ? "No due date" : t.dueDate) +
        "\nStatus: " + t.status;
        }

        private String safeEncode(String s) {
        if (s == null) return "";
        return URLEncoder.encode(s, StandardCharsets.UTF_8).replace("+", "%20");
        }

        private String urlEncode(String s) {
        if (s == null) return "";
        return URLEncoder.encode(s, StandardCharsets.UTF_8)
        .replace("+", "%20");
        }

        private void updateReports() {
        if (totalTasksLabel == null) return;
        int total = tasks.size();
        long completed = tasks.stream().filter(t -> t.status == Task.Status.COMPLETE).count();
        long pending = tasks.stream().filter(t -> t.status == Task.Status.PENDING).count();
        long high = tasks.stream().filter(t -> "High".equalsIgnoreCase(t.priority)).count();
        long med = tasks.stream().filter(t -> "Medium".equalsIgnoreCase(t.priority)).count();
        long low = tasks.stream().filter(t -> "Low".equalsIgnoreCase(t.priority)).count();

        totalTasksLabel.setText("Total Tasks: " + total);
        completedTasksLabel.setText("Completed: " + completed);
        pendingTasksLabel.setText("Pending: " + pending);
        highLabel.setText("High Priority: " + high);
        medLabel.setText("Medium Priority: " + med);
        lowLabel.setText("Low Priority: " + low);

        if (chartPanel != null) {
        chartPanel.setValues((int) high, (int) med, (int) low);
        chartPanel.repaint();
        }
        }

         static class ChartPanel extends JPanel {
        private int high = 0, med = 0, low = 0;

        ChartPanel() {
        setOpaque(false);
        }

        void setValues(int h, int m, int l) {
         high = h; med = m; low = l;
        }

        protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        int w = getWidth();
        int h = getHeight();

        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, w, h);

        int max = Math.max(1, Math.max(high, Math.max(med, low)));
        int margin = 40;
        int barWidth = (w - margin * 2) / 6;
        int startX = margin + barWidth;
        int chartHeight = h - 80;

        int barH = (int) ((double) high / max * chartHeight);
        g2.setColor(new Color(255, 140, 140));
        g2.fillRoundRect(startX, h - 40 - barH, barWidth, barH, 10, 10);
        g2.setColor(Color.BLACK);
        g2.drawString("High (" + high + ")", startX, h - 20);

        int x2 = startX + barWidth + 40;
        int barH2 = (int) ((double) med / max * chartHeight);
        g2.setColor(new Color(255, 200, 140));
        g2.fillRoundRect(x2, h - 40 - barH2, barWidth, barH2, 10, 10);
        g2.setColor(Color.BLACK);
        g2.drawString("Medium (" + med + ")", x2, h - 20);

        int x3 = x2 + barWidth + 40;
        int barH3 = (int) ((double) low / max * chartHeight);
        g2.setColor(new Color(150, 230, 170));
        g2.fillRoundRect(x3, h - 40 - barH3, barWidth, barH3, 10, 10);
        g2.setColor(Color.BLACK);
        g2.drawString("Low (" + low + ")", x3, h - 20);
        }
        }

    //MODEL
        static class Task implements Serializable {
        private static final long serialVersionUID = 1L;
        String title, description, assigneeName, assigneeEmail, priority;
        LocalDate dueDate;
        Status status = Status.NONE;

        enum Status { NONE, COMPLETE, PENDING }

        Task(String t, String d, String n, String e, String p, LocalDate dt) {
        title = t;
        description = d;
        assigneeName = n;
        assigneeEmail = e;
        priority = p;
        dueDate = dt;
        }
        }

    //Persistence
        private synchronized void saveTasksToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(saveFile))) {
        oos.writeObject(tasks);
        } catch (Exception ex) {
    // if saving fails, show message but don't crash
        System.err.println("Failed to save Tasks: " + ex.getMessage());
        }
        }

        private synchronized void loadTasksFromFile() {
        if (!saveFile.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(saveFile))) {
        Object obj = ois.readObject();
        if (obj instanceof ArrayList) {
    // unchecked cast but OK for simple usage
        tasks = (ArrayList<Task>) obj;
        }
        } catch (Exception ex) {
        System.err.println("Failed to load tasks: " + ex.getMessage());
    // if file corrupted, do not crash — start empty
        tasks = new ArrayList<>();
        }
        }

    // MAIN 
        public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
        }
    }
