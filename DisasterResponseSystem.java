
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;

public class DisasterResponseSystem extends JFrame {

    private final Color NAVY = new Color(20, 40, 75);
    private final Color BLUE = new Color(35, 100, 180);
    private final Color LIGHT = new Color(245, 248, 252);
    private final Color DARK = new Color(30, 35, 45);

    private HashMap<String, String> users = new HashMap<>();
    private ArrayList<Incident> incidents = new ArrayList<>();

    private String currentUser = "";
    private int nextId = 1;

    public DisasterResponseSystem() {
        setTitle("Disaster Alert & Emergency Response System");
        setSize(1150, 750);
        setMinimumSize(new Dimension(950, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        users.put("user", "user123");

        showLoginPage();
        setVisible(true);
    }

    // ---------------- COMMON UI COMPONENTS ----------------

    private JLabel label(String text, int size, boolean bold) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial",
                bold ? Font.BOLD : Font.PLAIN, size));
        l.setForeground(DARK);
        return l;
    }

    private JTextField textField() {
        JTextField f = new JTextField();
        f.setFont(new Font("Arial", Font.PLAIN, 17));
        f.setPreferredSize(new Dimension(250, 40));
        return f;
    }

    private JButton button(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.BOLD, 15));
        b.setForeground(Color.WHITE);
        b.setBackground(BLUE);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(190, 42));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JPanel createPage(String title) {
        JPanel page = new JPanel(new BorderLayout(15, 15));
        page.setBackground(LIGHT);
        page.setBorder(BorderFactory.createEmptyBorder(20, 25, 25, 25));

        JLabel heading = label(title, 25, true);
        heading.setForeground(Color.WHITE);

        JPanel header = new JPanel();
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        header.add(heading);

        page.add(header, BorderLayout.NORTH);
        return page;
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 15));
        table.setRowHeight(35);
        table.setForeground(DARK);
        table.setBackground(Color.WHITE);
        table.setGridColor(new Color(220, 225, 235));
        table.setSelectionBackground(new Color(190, 215, 245));
        table.setSelectionForeground(DARK);

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 15));
        table.getTableHeader().setBackground(NAVY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        return table;
    }

    // ---------------- LOGIN PAGE ----------------

    private void showLoginPage() {
        JPanel main = new JPanel(new BorderLayout(20, 20));
        main.setBackground(LIGHT);
        main.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel title = label(
                "DISASTER ALERT & EMERGENCY RESPONSE SYSTEM", 24, true);
        title.setForeground(Color.WHITE);

        JPanel header = new JPanel();
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        header.add(title);

        main.add(header, BorderLayout.NORTH);

        JPanel container = new JPanel(new GridLayout(1, 2, 25, 0));
        container.setBackground(LIGHT);

        // USER LOGIN
        JPanel userPanel = loginPanel("USER LOGIN");

        JTextField username = textField();
        JPasswordField password = new JPasswordField();
        password.setFont(new Font("Arial", Font.PLAIN, 17));
        password.setPreferredSize(new Dimension(250, 40));

        userPanel.add(label("Username", 17, false));
        userPanel.add(username);
        userPanel.add(Box.createVerticalStrut(12));
        userPanel.add(label("Password", 17, false));
        userPanel.add(password);
        userPanel.add(Box.createVerticalStrut(25));

        JButton userLogin = button("USER LOGIN");
        userPanel.add(userLogin);

        JButton register = button("CREATE ACCOUNT");
        userPanel.add(Box.createVerticalStrut(12));
        userPanel.add(register);

        userLogin.addActionListener(e -> {
            String u = username.getText().trim();
            String p = new String(password.getPassword());

            if (users.containsKey(u) && users.get(u).equals(p)) {
                currentUser = u;
                showUserDashboard();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Invalid username or password.");
            }
        });

        register.addActionListener(e -> registerUser());

        // ADMIN LOGIN
        JPanel adminPanel = loginPanel("ADMINISTRATOR LOGIN");

        JTextField adminUsername = textField();
        JPasswordField adminPassword = new JPasswordField();
        adminPassword.setFont(new Font("Arial", Font.PLAIN, 17));
        adminPassword.setPreferredSize(new Dimension(250, 40));

        adminPanel.add(label("Admin Username", 17, false));
        adminPanel.add(adminUsername);
        adminPanel.add(Box.createVerticalStrut(12));
        adminPanel.add(label("Admin Password", 17, false));
        adminPanel.add(adminPassword);
        adminPanel.add(Box.createVerticalStrut(25));

        JButton adminLogin = button("ADMIN LOGIN");
        adminPanel.add(adminLogin);

        adminLogin.addActionListener(e -> {
            String u = adminUsername.getText().trim();
            String p = new String(adminPassword.getPassword());

            if (u.equals("admin") && p.equals("admin123")) {
                showAdminDashboard();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Invalid administrator credentials.");
            }
        });

        container.add(userPanel);
        container.add(adminPanel);

        main.add(container, BorderLayout.CENTER);

        JLabel footer = label(
                "Police: 100   |   Fire: 101   |   Ambulance: 108",
                16, true);
        footer.setHorizontalAlignment(SwingConstants.CENTER);
        main.add(footer, BorderLayout.SOUTH);

        setContentPane(main);
        revalidate();
        repaint();
    }

    private JPanel loginPanel(String title) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 210, 225), 2),
                BorderFactory.createEmptyBorder(35, 35, 35, 35)));

        JLabel heading = label(title, 25, true);
        heading.setForeground(NAVY);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(heading);
        panel.add(Box.createVerticalStrut(35));

        return panel;
    }

    private void registerUser() {
        JTextField username = textField();
        JPasswordField password = new JPasswordField();
        password.setPreferredSize(new Dimension(250, 40));

        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 15));
        panel.add(label("Username", 16, false));
        panel.add(username);
        panel.add(label("Password", 16, false));
        panel.add(password);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Create Account",
                JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            String u = username.getText().trim();
            String p = new String(password.getPassword());

            if (u.isEmpty() || p.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please enter username and password.");
            } else if (users.containsKey(u)) {
                JOptionPane.showMessageDialog(this,
                        "Username already exists.");
            } else {
                users.put(u, p);
                JOptionPane.showMessageDialog(this,
                        "Account created successfully!");
            }
        }
    }

    // ---------------- USER DASHBOARD ----------------

    private void showUserDashboard() {
        JPanel page = createPage("USER DASHBOARD - Welcome " + currentUser);

        JButton report = button("REPORT EMERGENCY");
        JButton refresh = button("REFRESH REPORTS");
        JButton contacts = button("EMERGENCY CONTACTS");
        JButton logout = button("LOGOUT");

        report.addActionListener(e -> reportIncident());
        refresh.addActionListener(e -> showUserDashboard());
        contacts.addActionListener(e -> showContacts());
        logout.addActionListener(e -> {
            currentUser = "";
            showLoginPage();
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actions.setBackground(LIGHT);
        actions.add(report);
        actions.add(refresh);
        actions.add(contacts);
        actions.add(logout);

        String[] columns = {
                "Report ID", "Disaster Type", "Location",
                "Description", "Status"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        for (Incident i : incidents) {
            if (i.reportedBy.equals(currentUser)) {
                model.addRow(new Object[]{
                        i.id, i.type, i.location,
                        i.description, i.status
                });
            }
        }

        JTable table = createTable(model);

        JLabel info = label(
                "Your submitted emergency reports", 18, true);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBackground(LIGHT);
        center.add(info, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);

        page.add(actions, BorderLayout.CENTER);
        page.add(center, BorderLayout.SOUTH);

        // Use a proper vertical arrangement for actions and report table.
        JPanel content = new JPanel(new BorderLayout(10, 15));
        content.setBackground(LIGHT);
        content.add(actions, BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);

        page.add(content, BorderLayout.CENTER);

        setContentPane(page);
        revalidate();
        repaint();
    }

    // ---------------- ADMIN DASHBOARD ----------------

    private void showAdminDashboard() {
        JPanel page = createPage("ADMINISTRATOR DASHBOARD");

        JButton refresh = button("REFRESH");
        JButton update = button("UPDATE STATUS");
        JButton contacts = button("EMERGENCY CONTACTS");
        JButton logout = button("LOGOUT");

        String[] columns = {
                "Report ID", "Disaster Type", "Location",
                "Description", "Reported By", "Status"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        JTable table = createTable(model);

        // Reload all reports into the table.
        Runnable loadReports = () -> {
            model.setRowCount(0);

            for (Incident i : incidents) {
                model.addRow(new Object[]{
                        i.id, i.type, i.location,
                        i.description, i.reportedBy, i.status
                });
            }
        };

        loadReports.run();

        refresh.addActionListener(e -> loadReports.run());

        update.addActionListener(e -> {
            int row = table.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(this,
                        "Select an emergency report from the table.");
                return;
            }

            int id = (int) model.getValueAt(row, 0);

            String[] statuses = {
                    "Reported",
                    "Rescue Team Assigned",
                    "In Progress",
                    "Resolved"
            };

            String selected = (String) JOptionPane.showInputDialog(
                    this,
                    "Choose the new report status:",
                    "Update Report",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    statuses,
                    statuses[0]);

            if (selected != null) {
                for (Incident i : incidents) {
                    if (i.id == id) {
                        i.status = selected;
                        break;
                    }
                }

                loadReports.run();

                JOptionPane.showMessageDialog(this,
                        "Report status updated successfully!");
            }
        });

        contacts.addActionListener(e -> showContacts());

        logout.addActionListener(e -> {
            currentUser = "";
            showLoginPage();
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actions.setBackground(LIGHT);
        actions.add(refresh);
        actions.add(update);
        actions.add(contacts);
        actions.add(logout);

        JPanel content = new JPanel(new BorderLayout(10, 15));
        content.setBackground(LIGHT);
        content.add(actions, BorderLayout.NORTH);
        content.add(new JScrollPane(table), BorderLayout.CENTER);

        page.add(content, BorderLayout.CENTER);

        setContentPane(page);
        revalidate();
        repaint();
    }

    // ---------------- REPORT AN EMERGENCY ----------------

    private void reportIncident() {
        JComboBox<String> type = new JComboBox<>(new String[]{
                "Flood", "Earthquake", "Cyclone",
                "Fire", "Landslide", "Other"
        });

        JTextField location = textField();

        JTextArea description = new JTextArea(5, 25);
        description.setFont(new Font("Arial", Font.PLAIN, 16));
        description.setLineWrap(true);
        description.setWrapStyleWord(true);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 15));

        panel.add(label("Disaster Type", 16, false));
        panel.add(type);

        panel.add(label("Location", 16, false));
        panel.add(location);

        panel.add(label("Description", 16, false));
        panel.add(new JScrollPane(description));

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Submit Emergency Report",
                JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            String loc = location.getText().trim();
            String desc = description.getText().trim();

            if (loc.isEmpty() || desc.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Please fill in location and description.");
                return;
            }

            Incident incident = new Incident(
                    nextId++,
                    type.getSelectedItem().toString(),
                    loc,
                    desc,
                    currentUser,
                    "Reported"
            );

            incidents.add(incident);

            JOptionPane.showMessageDialog(this,
                    "Emergency report submitted successfully!\nReport ID: "
                            + incident.id);

            showUserDashboard();
        }
    }

    // ---------------- EMERGENCY CONTACTS ----------------

    private void showContacts() {
        JOptionPane.showMessageDialog(
                this,
                "EMERGENCY CONTACT NUMBERS\n\n" +
                "Police: 100\n" +
                "Fire Service: 101\n" +
                "Ambulance: 108\n\n" +
                "For immediate danger, contact local emergency services.",
                "Emergency Contacts",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ---------------- INCIDENT CLASS ----------------

    static class Incident {
        int id;
        String type;
        String location;
        String description;
        String reportedBy;
        String status;

        Incident(int id, String type, String location,
                 String description, String reportedBy, String status) {
            this.id = id;
            this.type = type;
            this.location = location;
            this.description = description;
            this.reportedBy = reportedBy;
            this.status = status;
        }
    }

    // ---------------- MAIN METHOD ----------------

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new DisasterResponseSystem();
        });
    }
}
