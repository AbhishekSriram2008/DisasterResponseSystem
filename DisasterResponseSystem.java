import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.GeneralPath;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;

public class DisasterResponseSystem extends JFrame {

    // ---------------- DESIGN SYSTEM ----------------

    private static final Color PRIMARY_DARK = new Color(15, 23, 42);      // #0F172A
    private static final Color PRIMARY_NAVY = new Color(30, 41, 59);      // #1E293B
    private static final Color ACCENT_BLUE = new Color(29, 78, 216);      // #1D4ED8
    private static final Color ACCENT_BLUE_HOVER = new Color(30, 64, 175);// #1E40AF
    private static final Color ACCENT_RED = new Color(220, 38, 38);       // #DC2626
    private static final Color ACCENT_RED_HOVER = new Color(185, 28, 28); // #B91C1C
    private static final Color ACCENT_GREEN = new Color(5, 150, 105);     // #059669
    private static final Color ACCENT_GREEN_HOVER = new Color(4, 120, 87);// #047857
    private static final Color ACCENT_AMBER = new Color(217, 119, 6);     // #D97706

    private static final Color BG_CANVAS = new Color(241, 245, 249);      // #F1F5F9
    private static final Color CARD_BG = Color.WHITE;                     // #FFFFFF
    private static final Color TABLE_ALT = new Color(248, 250, 252);      // #F8FAFC
    private static final Color SELECTION_BG = new Color(219, 234, 254);   // #DBEAFE
    private static final Color BORDER_SUBTLE = new Color(203, 213, 225);  // #CBD5E1
    private static final Color BORDER_FOCUS = ACCENT_BLUE;
    private static final Color DIVIDER = new Color(226, 232, 240);        // #E2E8F0

    private static final Color TEXT_PRIMARY = new Color(15, 23, 42);      // #0F172A
    private static final Color TEXT_SECONDARY = new Color(71, 85, 105);   // #475569
    private static final Color TEXT_MUTED = new Color(100, 116, 139);     // #64748B

    private static final Color GREEN_SOFT = new Color(236, 253, 245);     // #ECFDF5
    private static final Color GREEN_TEXT = new Color(6, 95, 70);         // #065F46
    private static final Color AMBER_SOFT = new Color(254, 243, 199);     // #FEF3C7
    private static final Color AMBER_TEXT = new Color(146, 64, 14);       // #92400E
    private static final Color BLUE_SOFT = new Color(239, 246, 255);      // #EFF6FF
    private static final Color BLUE_TEXT = new Color(30, 64, 175);        // #1E40AF
    private static final Color SLATE_SOFT = new Color(226, 232, 240);     // #E2E8F0
    private static final Color SLATE_TEXT = new Color(51, 65, 85);        // #334155
    private static final Color RED_SOFT = new Color(254, 226, 226);       // #FEE2E2
    private static final Color RED_TEXT = new Color(153, 27, 27);         // #991B1B

    private static final String FONT_FAMILY = "SansSerif";

    // ---------------- STATE ----------------

    private final HashMap<String, String> users = new HashMap<>();
    private final ArrayList<Incident> incidents = new ArrayList<>();
    private final ArrayList<Shelter> shelters = new ArrayList<>();

    private String currentUser = "";
    private int nextId = 1;

    public DisasterResponseSystem() {
        setTitle("Disaster Alert & Emergency Response System");
        setSize(1280, 800);
        setMinimumSize(new Dimension(1100, 680));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        users.put("user", "user123");
        loadDefaultShelters();

        showLoginPage();
        setVisible(true);
    }

    private void loadDefaultShelters() {
        shelters.add(new Shelter("City Community Hall", "Central",
                "12 Main Bazaar Rd, Central District", 0.9, 180, 300,
                "044-2001-1101", "Food, Water, Medical Aid, Power"));
        shelters.add(new Shelter("Government High School Relief Camp", "Central",
                "48 Station Road, Central District", 1.6, 140, 250,
                "044-2001-1102", "Food, Water, Blankets"));
        shelters.add(new Shelter("St. Mary's Auditorium", "South",
                "75 Gandhi Avenue, South Zone", 2.1, 210, 350,
                "044-2002-2201", "Food, Water, Medical Aid, Childcare"));
        shelters.add(new Shelter("North Zone Indoor Stadium", "North",
                "9 Ring Road, North Zone", 2.8, 320, 500,
                "044-2003-3301", "Food, Water, Power, Charging"));
        shelters.add(new Shelter("Municipal Sports Complex", "East",
                "104 Lakeview Road, East Zone", 3.4, 195, 400,
                "044-2004-4401", "Food, Water, Medical Aid, Toilets"));
        shelters.add(new Shelter("Westside Polytechnic College", "West",
                "22 Park Street, West Zone", 3.9, 260, 450,
                "044-2005-5501", "Food, Water, Blankets, Power"));
        shelters.add(new Shelter("Harbor Cyclone Shelter", "Coastal",
                "5 Lighthouse Road, Coastal Belt", 4.5, 290, 600,
                "044-2006-6601", "Reinforced Building, Water, Radio, Medical"));
        shelters.add(new Shelter("South Park Community Center", "South",
                "188 Temple Street, South Zone", 5.2, 95, 200,
                "044-2002-2202", "Food, Water, First Aid"));
        shelters.add(new Shelter("Coastal Primary School Camp", "Coastal",
                "61 Beach Road, Coastal Belt", 6.1, 130, 220,
                "044-2006-6602", "Food, Water, Elevated Floor"));
        shelters.add(new Shelter("Northside Public Library Hall", "North",
                "33 Market Lane, North Zone", 6.4, 80, 150,
                "044-2003-3302", "Water, Seating, First Aid, Charging"));
    }

    // ---------------- UI HELPERS ----------------

    private Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    private JLabel label(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    private JPanel createCard(int padding) {
        return createCard(CARD_BG, BORDER_SUBTLE, padding);
    }

    private JPanel createCard(Color bg, Color borderColor, int padding) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(bg);
        card.setBorder(new CompoundBorder(
                new LineBorder(borderColor, 1, false),
                new EmptyBorder(padding, padding, padding, padding)));
        return card;
    }

    private JPanel createTopBar(String subtitle, String roleBadge, JComponent rightAction) {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setBackground(PRIMARY_DARK);
        bar.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, ACCENT_BLUE),
                new EmptyBorder(14, 26, 14, 26)));

        // Left: vector shield logo + title
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brand.setOpaque(false);
        brand.add(new ShieldLogo(36, ACCENT_RED));

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);
        titles.add(label("DISASTER ALERT & EMERGENCY RESPONSE", 19, Font.BOLD, Color.WHITE));
        titles.add(Box.createVerticalStrut(2));
        titles.add(label(subtitle, 12, Font.PLAIN, new Color(148, 163, 184)));
        brand.add(titles);

        // Right: badge + optional button
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 2));
        right.setOpaque(false);

        if (roleBadge != null && !roleBadge.isEmpty()) {
            JLabel badge = new JLabel("  " + roleBadge + "  ");
            badge.setFont(font(Font.BOLD, 12));
            badge.setForeground(new Color(219, 234, 254));
            badge.setBackground(new Color(30, 58, 138));
            badge.setOpaque(true);
            badge.setBorder(new CompoundBorder(
                    new LineBorder(new Color(59, 130, 246), 1),
                    new EmptyBorder(5, 8, 5, 8)));
            right.add(badge);
        }

        if (rightAction != null) {
            right.add(rightAction);
        }

        bar.add(brand, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JTextField textField() {
        JTextField f = new JTextField();
        styleInput(f);
        return f;
    }

    private JPasswordField passwordField() {
        JPasswordField p = new JPasswordField();
        styleInput(p);
        return p;
    }

    private void styleInput(JTextField field) {
        field.setFont(font(Font.PLAIN, 15));
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setCaretColor(TEXT_PRIMARY);
        Border normal = new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(9, 12, 9, 12));
        Border focused = new CompoundBorder(
                new LineBorder(BORDER_FOCUS, 2),
                new EmptyBorder(8, 11, 8, 11));
        field.setBorder(normal);
        field.setPreferredSize(new Dimension(260, 42));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(focused);
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(normal);
            }
        });
    }

    private void styleCombo(JComboBox<?> box) {
        box.setFont(font(Font.PLAIN, 14));
        box.setForeground(TEXT_PRIMARY);
        box.setBackground(Color.WHITE);
        box.setPreferredSize(new Dimension(180, 40));
    }

    private JButton createButton(String text, Color bg, Color hoverBg, Color fg, Color borderColor) {
        JButton b = new JButton(text);
        b.setFont(font(Font.BOLD, 13));
        b.setForeground(fg);
        b.setBackground(bg);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(true);
        b.setFocusPainted(false);
        b.setBorder(new CompoundBorder(
                new LineBorder(borderColor, 1),
                new EmptyBorder(9, 16, 9, 16)));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (b.isEnabled()) {
                    b.setBackground(hoverBg);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (b.isEnabled()) {
                    b.setBackground(bg);
                }
            }
        });
        return b;
    }

    private JButton primaryButton(String text) {
        return createButton(text, ACCENT_BLUE, ACCENT_BLUE_HOVER, Color.WHITE, ACCENT_BLUE_HOVER);
    }

    private JButton dangerButton(String text) {
        return createButton(text, ACCENT_RED, ACCENT_RED_HOVER, Color.WHITE, ACCENT_RED_HOVER);
    }

    private JButton successButton(String text) {
        return createButton(text, ACCENT_GREEN, ACCENT_GREEN_HOVER, Color.WHITE, ACCENT_GREEN_HOVER);
    }

    private JButton secondaryButton(String text) {
        return createButton(text, Color.WHITE, new Color(241, 245, 249), TEXT_PRIMARY, BORDER_SUBTLE);
    }

    private JButton darkOutlineButton(String text) {
        return createButton(text, PRIMARY_NAVY, new Color(51, 65, 85), Color.WHITE, new Color(71, 85, 105));
    }

    private JPanel createKpiCard(String title, String value, String footnote, Color accent) {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(CARD_BG);
        outer.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1),
                BorderFactory.createMatteBorder(4, 0, 0, 0, accent)));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(CARD_BG);
        inner.setBorder(new EmptyBorder(14, 18, 14, 18));

        inner.add(label(title.toUpperCase(), 12, Font.BOLD, TEXT_MUTED));
        inner.add(Box.createVerticalStrut(6));
        inner.add(label(value, 28, Font.BOLD, TEXT_PRIMARY));
        inner.add(Box.createVerticalStrut(4));
        inner.add(label(footnote, 12, Font.PLAIN, TEXT_SECONDARY));

        outer.add(inner, BorderLayout.CENTER);
        return outer;
    }

    private JTable createTable(DefaultTableModel model, int statusColumnIndex) {
        JTable table = new JTable(model);
        table.setFont(font(Font.PLAIN, 14));
        table.setRowHeight(44);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(Color.WHITE);
        table.setGridColor(DIVIDER);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(SELECTION_BG);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setFillsViewportHeight(true);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setHorizontalAlignment(SwingConstants.LEFT);
        headerRenderer.setBackground(PRIMARY_NAVY);
        headerRenderer.setForeground(Color.WHITE);
        headerRenderer.setFont(font(Font.BOLD, 13));
        headerRenderer.setOpaque(true);
        headerRenderer.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, PRIMARY_DARK),
                new EmptyBorder(10, 12, 10, 12)));

        table.getTableHeader().setDefaultRenderer(headerRenderer);
        table.getTableHeader().setPreferredSize(new Dimension(0, 42));
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(
                        tbl, value, isSelected, hasFocus, row, column);
                c.setBorder(new EmptyBorder(6, 12, 6, 12));
                String text = value == null ? "" : value.toString();

                if (column == statusColumnIndex) {
                    c.setFont(font(Font.BOLD, 13));
                    if (isSelected) {
                        c.setBackground(SELECTION_BG);
                        c.setForeground(TEXT_PRIMARY);
                    } else if (text.equalsIgnoreCase("Rescue Team Assigned")) {
                        c.setBackground(GREEN_SOFT);
                        c.setForeground(GREEN_TEXT);
                    } else if (text.equalsIgnoreCase("In Progress")) {
                        c.setBackground(BLUE_SOFT);
                        c.setForeground(BLUE_TEXT);
                    } else if (text.equalsIgnoreCase("Resolved")) {
                        c.setBackground(SLATE_SOFT);
                        c.setForeground(SLATE_TEXT);
                    } else if (text.equalsIgnoreCase("Reported")) {
                        c.setBackground(AMBER_SOFT);
                        c.setForeground(AMBER_TEXT);
                    } else {
                        c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ALT);
                        c.setForeground(TEXT_PRIMARY);
                    }
                } else {
                    c.setFont(font(column == 0 ? Font.BOLD : Font.PLAIN, 14));
                    c.setBackground(isSelected ? SELECTION_BG : (row % 2 == 0 ? Color.WHITE : TABLE_ALT));
                    c.setForeground(TEXT_PRIMARY);
                }
                return c;
            }
        };

        table.setDefaultRenderer(Object.class, cellRenderer);
        return table;
    }

    private JScrollPane wrapTable(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(DIVIDER, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    // ---------------- LOGIN PAGE ----------------

    private void showLoginPage() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_CANVAS);

        JButton headerShelters = darkOutlineButton("NEARBY SHELTERS");
        headerShelters.addActionListener(e -> showNearbyShelters(""));
        root.add(createTopBar("Integrated Emergency Operations & Shelter Directory",
                "PUBLIC ACCESS", headerShelters), BorderLayout.NORTH);

        JPanel stage = new JPanel(new GridBagLayout());
        stage.setBackground(BG_CANVAS);
        stage.setBorder(new EmptyBorder(32, 40, 24, 40));

        JPanel split = new JPanel(new GridLayout(1, 2, 28, 0));
        split.setOpaque(false);
        split.setPreferredSize(new Dimension(1040, 560));

        // Left: Dark Hero Info Panel
        JPanel hero = new JPanel(new BorderLayout(0, 20));
        hero.setBackground(PRIMARY_DARK);
        hero.setBorder(new CompoundBorder(
                new LineBorder(PRIMARY_NAVY, 1),
                new EmptyBorder(38, 38, 34, 38)));

        JPanel heroTop = new JPanel();
        heroTop.setLayout(new BoxLayout(heroTop, BoxLayout.Y_AXIS));
        heroTop.setOpaque(false);

        ShieldLogo bigLogo = new ShieldLogo(56, ACCENT_RED);
        bigLogo.setAlignmentX(Component.LEFT_ALIGNMENT);
        heroTop.add(bigLogo);
        heroTop.add(Box.createVerticalStrut(20));

        JLabel heroTitle = label("<html>Rapid Disaster Reporting<br>&amp; Rescue Coordination</html>",
                28, Font.BOLD, Color.WHITE);
        heroTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        heroTop.add(heroTitle);
        heroTop.add(Box.createVerticalStrut(12));

        JLabel heroDesc = label(
                "<html>Report floods, fires, earthquakes, and other emergencies in seconds. "
                        + "Track rescue team dispatch in real time and locate nearby shelters.</html>",
                14, Font.PLAIN, new Color(203, 213, 225));
        heroDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        heroTop.add(heroDesc);

        JPanel heroStats = new JPanel(new GridLayout(1, 3, 12, 0));
        heroStats.setOpaque(false);
        heroStats.add(heroStatTile(String.valueOf(shelters.size()), "Shelters Ready"));
        heroStats.add(heroStatTile("24 / 7", "Response Line"));
        heroStats.add(heroStatTile("6", "Hazard Types"));

        JPanel heroBottom = new JPanel(new BorderLayout(0, 14));
        heroBottom.setOpaque(false);
        heroBottom.add(heroStats, BorderLayout.NORTH);

        JButton publicShelterBtn = dangerButton("FIND NEARBY SHELTERS");
        publicShelterBtn.addActionListener(e -> showNearbyShelters(""));
        heroBottom.add(publicShelterBtn, BorderLayout.SOUTH);

        hero.add(heroTop, BorderLayout.NORTH);
        hero.add(heroBottom, BorderLayout.SOUTH);

        // Right: Tabbed Sign-In Card
        JPanel authCard = new JPanel(new BorderLayout(0, 22));
        authCard.setBackground(CARD_BG);
        authCard.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(34, 40, 30, 40)));

        CardLayout tabLayout = new CardLayout();
        JPanel formCards = new JPanel(tabLayout);
        formCards.setOpaque(false);

        JPanel tabBar = new JPanel(new GridLayout(1, 2, 0, 0));
        tabBar.setBackground(BG_CANVAS);
        tabBar.setBorder(new LineBorder(BORDER_SUBTLE, 1));

        JButton userTabBtn = createTabButton("USER SIGN IN", true);
        JButton adminTabBtn = createTabButton("ADMINISTRATOR", false);

        userTabBtn.addActionListener(e -> {
            tabLayout.show(formCards, "USER");
            styleActiveTab(userTabBtn, true);
            styleActiveTab(adminTabBtn, false);
        });
        adminTabBtn.addActionListener(e -> {
            tabLayout.show(formCards, "ADMIN");
            styleActiveTab(userTabBtn, false);
            styleActiveTab(adminTabBtn, true);
        });

        tabBar.add(userTabBtn);
        tabBar.add(adminTabBtn);

        // User login form
        JPanel userForm = buildAuthForm(
                "Sign in to your account",
                "Report emergencies, track rescue dispatches, and view shelters.",
                "Username", "Password",
                "SIGN IN AS USER",
                "user",
                true);

        // Admin login form
        JPanel adminForm = buildAuthForm(
                "Administrator Console",
                "Manage incoming emergency reports and dispatch rescue teams.",
                "Admin Username", "Admin Password",
                "SIGN IN AS ADMIN",
                "admin",
                false);

        formCards.add(userForm, "USER");
        formCards.add(adminForm, "ADMIN");

        JPanel demoHint = new JPanel(new BorderLayout());
        demoHint.setBackground(TABLE_ALT);
        demoHint.setBorder(new CompoundBorder(
                new LineBorder(DIVIDER, 1),
                new EmptyBorder(10, 14, 10, 14)));
        demoHint.add(label("Demo logins — User: user / user123   |   Admin: admin / admin123",
                12, Font.BOLD, TEXT_SECONDARY), BorderLayout.CENTER);

        authCard.add(tabBar, BorderLayout.NORTH);
        authCard.add(formCards, BorderLayout.CENTER);
        authCard.add(demoHint, BorderLayout.SOUTH);

        split.add(hero);
        split.add(authCard);
        stage.add(split);

        // Footer hotline strip
        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setBackground(CARD_BG);
        footer.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_SUBTLE),
                new EmptyBorder(12, 26, 12, 26)));
        JLabel hotlines = label(
                "EMERGENCY HOTLINES  —  Police: 100   |   Fire Service: 101   |   Ambulance: 108",
                13, Font.BOLD, PRIMARY_NAVY);
        hotlines.setHorizontalAlignment(SwingConstants.CENTER);
        footer.add(hotlines, BorderLayout.CENTER);

        root.add(stage, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        revalidate();
        repaint();
    }

    private JButton createTabButton(String text, boolean active) {
        JButton tab = new JButton(text);
        tab.setFont(font(Font.BOLD, 13));
        tab.setOpaque(true);
        tab.setContentAreaFilled(true);
        tab.setBorderPainted(true);
        tab.setFocusPainted(false);
        tab.setCursor(new Cursor(Cursor.HAND_CURSOR));
        styleActiveTab(tab, active);
        tab.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                boolean isActive = Boolean.TRUE.equals(tab.getClientProperty("activeTab"));
                tab.setBackground(isActive ? ACCENT_BLUE_HOVER : SLATE_SOFT);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                boolean isActive = Boolean.TRUE.equals(tab.getClientProperty("activeTab"));
                tab.setBackground(isActive ? ACCENT_BLUE : BG_CANVAS);
            }
        });
        return tab;
    }

    private void styleActiveTab(JButton tab, boolean active) {
        tab.putClientProperty("activeTab", active);
        if (active) {
            tab.setBackground(ACCENT_BLUE);
            tab.setForeground(Color.WHITE);
            tab.setBorder(new CompoundBorder(
                    new LineBorder(ACCENT_BLUE, 1),
                    new EmptyBorder(10, 12, 10, 12)));
        } else {
            tab.setBackground(BG_CANVAS);
            tab.setForeground(TEXT_SECONDARY);
            tab.setBorder(new CompoundBorder(
                    new LineBorder(BG_CANVAS, 1),
                    new EmptyBorder(10, 12, 10, 12)));
        }
    }

    private JPanel heroStatTile(String big, String caption) {
        JPanel tile = new JPanel();
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
        tile.setBackground(PRIMARY_NAVY);
        tile.setBorder(new CompoundBorder(
                new LineBorder(new Color(51, 65, 85), 1),
                new EmptyBorder(12, 14, 12, 14)));
        tile.add(label(big, 20, Font.BOLD, Color.WHITE));
        tile.add(Box.createVerticalStrut(3));
        tile.add(label(caption, 11, Font.BOLD, new Color(148, 163, 184)));
        return tile;
    }

    private JPanel buildAuthForm(String heading, String sub, String userLbl, String passLbl,
                                 String submitText, String mode, boolean showRegister) {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        JLabel h = label(heading, 22, Font.BOLD, TEXT_PRIMARY);
        h.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel s = label(sub, 13, Font.PLAIN, TEXT_SECONDARY);
        s.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField userField = textField();
        userField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        userField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPasswordField passField = passwordField();
        passField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        passField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel uLabel = label(userLbl.toUpperCase(), 12, Font.BOLD, SLATE_TEXT);
        uLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel pLabel = label(passLbl.toUpperCase(), 12, Font.BOLD, SLATE_TEXT);
        pLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton submitBtn = primaryButton(submitText);
        submitBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        submitBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        Runnable doLogin = () -> {
            String u = userField.getText().trim();
            String p = new String(passField.getPassword());
            if (mode.equals("admin")) {
                if (u.equals("admin") && p.equals("admin123")) {
                    showAdminDashboard();
                } else {
                    showNotice("Invalid administrator credentials.", "Authentication Failed",
                            JOptionPane.ERROR_MESSAGE);
                }
            } else {
                if (users.containsKey(u) && users.get(u).equals(p)) {
                    currentUser = u;
                    showUserDashboard();
                } else {
                    showNotice("Invalid username or password.", "Authentication Failed",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        submitBtn.addActionListener(e -> doLogin.run());
        passField.addActionListener(e -> doLogin.run());
        userField.addActionListener(e -> passField.requestFocusInWindow());

        form.add(h);
        form.add(Box.createVerticalStrut(4));
        form.add(s);
        form.add(Box.createVerticalStrut(22));
        form.add(uLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(userField);
        form.add(Box.createVerticalStrut(14));
        form.add(pLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(passField);
        form.add(Box.createVerticalStrut(22));
        form.add(submitBtn);

        if (showRegister) {
            JButton regBtn = secondaryButton("CREATE NEW ACCOUNT");
            regBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            regBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
            regBtn.addActionListener(e -> registerUser());
            form.add(Box.createVerticalStrut(10));
            form.add(regBtn);
        }

        return form;
    }

    private void showNotice(String msg, String title, int type) {
        JOptionPane.showMessageDialog(this, msg, title, type);
    }

    private void registerUser() {
        JTextField username = textField();
        JPasswordField password = passwordField();

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(6, 4, 6, 4));

        JLabel sub = label("Create a citizen account to submit and track emergency reports.",
                13, Font.PLAIN, TEXT_SECONDARY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel ul = label("USERNAME", 12, Font.BOLD, SLATE_TEXT);
        ul.setAlignmentX(Component.LEFT_ALIGNMENT);
        username.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel pl = label("PASSWORD", 12, Font.BOLD, SLATE_TEXT);
        pl.setAlignmentX(Component.LEFT_ALIGNMENT);
        password.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(sub);
        panel.add(Box.createVerticalStrut(14));
        panel.add(ul);
        panel.add(Box.createVerticalStrut(5));
        panel.add(username);
        panel.add(Box.createVerticalStrut(12));
        panel.add(pl);
        panel.add(Box.createVerticalStrut(5));
        panel.add(password);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Create Account",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String u = username.getText().trim();
            String p = new String(password.getPassword());

            if (u.isEmpty() || p.isEmpty()) {
                showNotice("Please enter both a username and password.", "Missing Details",
                        JOptionPane.WARNING_MESSAGE);
            } else if (users.containsKey(u)) {
                showNotice("That username is already taken.", "Username Unavailable",
                        JOptionPane.WARNING_MESSAGE);
            } else {
                users.put(u, p);
                showNotice("Account created successfully! You can now sign in as \"" + u + "\".",
                        "Account Created", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    // ---------------- USER DASHBOARD ----------------

    private void showUserDashboard() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_CANVAS);

        JButton logoutBtn = darkOutlineButton("LOGOUT");
        logoutBtn.addActionListener(e -> {
            currentUser = "";
            showLoginPage();
        });
        root.add(createTopBar("Citizen Emergency Portal — Signed in as " + currentUser,
                "USER: " + currentUser.toUpperCase(), logoutBtn), BorderLayout.NORTH);

        // Compute KPIs & rescue notifications
        int totalMine = 0;
        int pendingCount = 0;
        int rescueCount = 0;
        int resolvedCount = 0;
        ArrayList<Incident> newlyDispatched = new ArrayList<>();
        Incident latestActiveRescue = null;
        int activeRescueCount = 0;

        String[] columns = {
                "ID", "Disaster Type", "Location",
                "Description", "Status", "Rescue Team", "ETA", "Rescue Message"
        };
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        for (Incident i : incidents) {
            if (!i.reportedBy.equals(currentUser)) {
                continue;
            }
            totalMine++;
            boolean hasRescue = !i.rescueTeam.equals("Not Assigned");
            if (i.status.equals("Resolved")) {
                resolvedCount++;
            } else if (hasRescue) {
                rescueCount++;
                activeRescueCount++;
                latestActiveRescue = i;
            } else {
                pendingCount++;
            }
            if (hasRescue && !i.rescueNotified) {
                newlyDispatched.add(i);
            }
            model.addRow(new Object[]{
                    i.id, i.type, i.location, i.description, i.status,
                    i.rescueTeam, i.rescueEta,
                    i.rescueMessage.isEmpty() ? "-" : i.rescueMessage
            });
        }

        JTable table = createTable(model, 4);
        table.getColumnModel().getColumn(0).setPreferredWidth(55);
        table.getColumnModel().getColumn(0).setMaxWidth(75);
        table.getColumnModel().getColumn(4).setPreferredWidth(165);
        table.getColumnModel().getColumn(6).setPreferredWidth(85);

        Runnable openSelectedRescue = () -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                showNotice("Select a report row first to view rescue dispatch details.",
                        "No Report Selected", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            Incident target = findIncidentById((int) model.getValueAt(row, 0));
            if (target != null) {
                showRescueDetails(target);
            }
        };
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openSelectedRescue.run();
                }
            }
        });

        // Body container
        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setBackground(BG_CANVAS);
        body.setBorder(new EmptyBorder(20, 26, 24, 26));

        // Top stack: KPI row + optional rescue banner
        JPanel topStack = new JPanel(new BorderLayout(0, 14));
        topStack.setOpaque(false);

        JPanel kpis = new JPanel(new GridLayout(1, 4, 16, 0));
        kpis.setOpaque(false);
        kpis.add(createKpiCard("My Reports", String.valueOf(totalMine),
                "Total emergencies submitted", ACCENT_BLUE));
        kpis.add(createKpiCard("Awaiting Dispatch", String.valueOf(pendingCount),
                "Pending admin review", ACCENT_AMBER));
        kpis.add(createKpiCard("Rescue Dispatched", String.valueOf(rescueCount),
                "Active rescue teams en route", ACCENT_GREEN));
        kpis.add(createKpiCard("Resolved", String.valueOf(resolvedCount),
                "Completed incidents", TEXT_MUTED));
        topStack.add(kpis, BorderLayout.NORTH);

        if (activeRescueCount > 0 && latestActiveRescue != null) {
            Incident featured = latestActiveRescue;
            JPanel banner = new JPanel(new BorderLayout(14, 0));
            banner.setBackground(GREEN_SOFT);
            banner.setBorder(new CompoundBorder(
                    new LineBorder(ACCENT_GREEN, 1),
                    new EmptyBorder(12, 18, 12, 18)));

            String msg = activeRescueCount == 1
                    ? "RESCUE ON THE WAY  —  Report #" + featured.id + " (" + featured.type
                            + " at " + featured.location + ")  |  Team: " + featured.rescueTeam
                            + "  |  ETA: " + featured.rescueEta
                    : activeRescueCount + " ACTIVE RESCUE DISPATCHES  —  Latest: Report #"
                            + featured.id + " (" + featured.rescueTeam + ", ETA: " + featured.rescueEta + ")";
            banner.add(label(msg, 14, Font.BOLD, GREEN_TEXT), BorderLayout.CENTER);

            JButton bannerBtn = successButton("VIEW DETAILS");
            bannerBtn.addActionListener(e -> showRescueDetails(featured));
            banner.add(bannerBtn, BorderLayout.EAST);
            topStack.add(banner, BorderLayout.SOUTH);
        }

        // Main table card
        JPanel tableCard = createCard(20);
        JPanel cardHeader = new JPanel(new BorderLayout(12, 10));
        cardHeader.setOpaque(false);
        cardHeader.setBorder(new EmptyBorder(0, 0, 14, 0));

        JPanel headingText = new JPanel();
        headingText.setLayout(new BoxLayout(headingText, BoxLayout.Y_AXIS));
        headingText.setOpaque(false);
        headingText.add(label("My Emergency Reports", 18, Font.BOLD, TEXT_PRIMARY));
        headingText.add(Box.createVerticalStrut(2));
        headingText.add(label(
                totalMine == 0
                        ? "No reports submitted yet. Click REPORT EMERGENCY if you need help."
                        : "Double-click any row or click VIEW RESCUE INFO for dispatch instructions.",
                13, Font.PLAIN, TEXT_SECONDARY));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        JButton reportBtn = dangerButton("REPORT EMERGENCY");
        JButton viewRescueBtn = successButton("VIEW RESCUE INFO");
        JButton shelterBtn = primaryButton("NEARBY SHELTERS");
        JButton refreshBtn = secondaryButton("REFRESH");
        JButton contactsBtn = secondaryButton("CONTACTS");

        reportBtn.addActionListener(e -> reportIncident());
        viewRescueBtn.addActionListener(e -> openSelectedRescue.run());
        shelterBtn.addActionListener(e -> {
            String latestLocation = "";
            for (int idx = incidents.size() - 1; idx >= 0; idx--) {
                Incident inc = incidents.get(idx);
                if (inc.reportedBy.equals(currentUser)) {
                    latestLocation = inc.location;
                    break;
                }
            }
            showNearbyShelters(latestLocation);
        });
        refreshBtn.addActionListener(e -> showUserDashboard());
        contactsBtn.addActionListener(e -> showContacts());

        actions.add(reportBtn);
        actions.add(viewRescueBtn);
        actions.add(shelterBtn);
        actions.add(refreshBtn);
        actions.add(contactsBtn);

        cardHeader.add(headingText, BorderLayout.WEST);
        cardHeader.add(actions, BorderLayout.EAST);

        tableCard.add(cardHeader, BorderLayout.NORTH);
        tableCard.add(wrapTable(table), BorderLayout.CENTER);

        body.add(topStack, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);

        root.add(body, BorderLayout.CENTER);

        setContentPane(root);
        revalidate();
        repaint();

        if (!newlyDispatched.isEmpty()) {
            StringBuilder alert = new StringBuilder();
            for (Incident inc : newlyDispatched) {
                alert.append("Report #").append(inc.id)
                        .append(" (").append(inc.type).append(" at ").append(inc.location).append(")\n")
                        .append("Rescue Team: ").append(inc.rescueTeam).append("\n")
                        .append("ETA: ").append(inc.rescueEta).append("\n")
                        .append("Instructions: ")
                        .append(inc.rescueMessage.isEmpty()
                                ? "Stay safe and keep your phone reachable."
                                : inc.rescueMessage)
                        .append("\n\n");
                inc.rescueNotified = true;
            }
            SwingUtilities.invokeLater(() -> showNotice(
                    alert.toString().trim(),
                    "RESCUE DISPATCHED TO YOU!",
                    JOptionPane.INFORMATION_MESSAGE));
        }
    }

    // ---------------- ADMIN DASHBOARD ----------------

    private void showAdminDashboard() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_CANVAS);

        JButton logoutBtn = darkOutlineButton("LOGOUT");
        logoutBtn.addActionListener(e -> {
            currentUser = "";
            showLoginPage();
        });
        root.add(createTopBar("Administrator Command Center — Incident Triage & Rescue Dispatch",
                "ADMINISTRATOR", logoutBtn), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setBackground(BG_CANVAS);
        body.setBorder(new EmptyBorder(20, 26, 24, 26));

        JPanel kpiContainer = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiContainer.setOpaque(false);

        String[] columns = {
                "ID", "Disaster Type", "Location",
                "Description", "Reported By", "Status", "Rescue Team", "ETA"
        };
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        JTable table = createTable(model, 5);
        table.getColumnModel().getColumn(0).setPreferredWidth(55);
        table.getColumnModel().getColumn(0).setMaxWidth(75);
        table.getColumnModel().getColumn(5).setPreferredWidth(165);
        table.getColumnModel().getColumn(7).setPreferredWidth(85);

        JTextField searchField = textField();
        searchField.setPreferredSize(new Dimension(220, 38));
        JComboBox<String> statusFilter = new JComboBox<>(new String[]{
                "All Statuses", "Reported", "Rescue Team Assigned", "In Progress", "Resolved"
        });
        styleCombo(statusFilter);
        statusFilter.setPreferredSize(new Dimension(180, 38));

        JLabel countLabel = label("", 13, Font.PLAIN, TEXT_SECONDARY);

        Runnable reload = () -> {
            int total = incidents.size();
            int awaiting = 0;
            int dispatched = 0;
            int resolved = 0;
            for (Incident i : incidents) {
                if (i.status.equals("Resolved")) {
                    resolved++;
                } else if (!i.rescueTeam.equals("Not Assigned")) {
                    dispatched++;
                } else {
                    awaiting++;
                }
            }

            kpiContainer.removeAll();
            kpiContainer.add(createKpiCard("Total Reports", String.valueOf(total),
                    "All submitted incidents", ACCENT_BLUE));
            kpiContainer.add(createKpiCard("Awaiting Action", String.valueOf(awaiting),
                    "Need rescue assignment", ACCENT_RED));
            kpiContainer.add(createKpiCard("Rescue Dispatched", String.valueOf(dispatched),
                    "Active teams in the field", ACCENT_GREEN));
            kpiContainer.add(createKpiCard("Resolved", String.valueOf(resolved),
                    "Closed emergency cases", TEXT_MUTED));
            kpiContainer.revalidate();
            kpiContainer.repaint();

            String q = searchField.getText().trim().toLowerCase();
            String sf = String.valueOf(statusFilter.getSelectedItem());
            model.setRowCount(0);
            int shown = 0;
            for (Incident i : incidents) {
                boolean statusOk = sf.equals("All Statuses") || i.status.equals(sf);
                boolean queryOk = q.isEmpty()
                        || String.valueOf(i.id).contains(q)
                        || i.type.toLowerCase().contains(q)
                        || i.location.toLowerCase().contains(q)
                        || i.description.toLowerCase().contains(q)
                        || i.reportedBy.toLowerCase().contains(q)
                        || i.rescueTeam.toLowerCase().contains(q);
                if (statusOk && queryOk) {
                    model.addRow(new Object[]{
                            i.id, i.type, i.location, i.description,
                            i.reportedBy, i.status, i.rescueTeam, i.rescueEta
                    });
                    shown++;
                }
            }
            countLabel.setText(total == 0
                    ? "No emergency reports yet."
                    : "Showing " + shown + " of " + total + " report(s) — double-click a row to dispatch rescue.");
        };

        Runnable dispatchSelected = () -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                showNotice("Select an emergency report from the table to dispatch rescue.",
                        "No Report Selected", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            Incident target = findIncidentById((int) model.getValueAt(row, 0));
            if (target != null && dispatchRescue(target)) {
                reload.run();
            }
        };

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    dispatchSelected.run();
                }
            }
        });

        JButton dispatchBtn = successButton("DISPATCH RESCUE");
        JButton updateBtn = primaryButton("UPDATE STATUS");
        JButton shelterBtn = secondaryButton("NEARBY SHELTERS");
        JButton refreshBtn = secondaryButton("REFRESH");
        JButton contactsBtn = secondaryButton("CONTACTS");

        dispatchBtn.addActionListener(e -> dispatchSelected.run());
        updateBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                showNotice("Select an emergency report from the table.",
                        "No Report Selected", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            Incident target = findIncidentById((int) model.getValueAt(row, 0));
            if (target == null) {
                return;
            }
            String[] statuses = {
                    "Reported", "Rescue Team Assigned", "In Progress", "Resolved"
            };
            String selected = (String) JOptionPane.showInputDialog(
                    this,
                    "Choose the new status for Report #" + target.id + ":",
                    "Update Report Status",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    statuses,
                    target.status);
            if (selected != null) {
                target.status = selected;
                reload.run();
                showNotice("Report #" + target.id + " status updated to \"" + selected + "\".",
                        "Status Updated", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        shelterBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            String loc = row >= 0 ? String.valueOf(model.getValueAt(row, 2)) : "";
            showNearbyShelters(loc);
        });
        refreshBtn.addActionListener(e -> reload.run());
        contactsBtn.addActionListener(e -> showContacts());
        searchField.addActionListener(e -> reload.run());
        statusFilter.addActionListener(e -> reload.run());

        JPanel tableCard = createCard(20);
        JPanel topControls = new JPanel(new BorderLayout(0, 12));
        topControls.setOpaque(false);
        topControls.setBorder(new EmptyBorder(0, 0, 14, 0));

        JPanel rowOne = new JPanel(new BorderLayout(12, 0));
        rowOne.setOpaque(false);
        JPanel headingText = new JPanel();
        headingText.setLayout(new BoxLayout(headingText, BoxLayout.Y_AXIS));
        headingText.setOpaque(false);
        headingText.add(label("Incoming Emergency Reports", 18, Font.BOLD, TEXT_PRIMARY));
        headingText.add(Box.createVerticalStrut(2));
        headingText.add(countLabel);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(dispatchBtn);
        actions.add(updateBtn);
        actions.add(shelterBtn);
        actions.add(refreshBtn);
        actions.add(contactsBtn);

        rowOne.add(headingText, BorderLayout.WEST);
        rowOne.add(actions, BorderLayout.EAST);

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterRow.setOpaque(false);
        JButton filterBtn = primaryButton("FILTER");
        filterBtn.addActionListener(e -> reload.run());
        JButton clearBtn = secondaryButton("CLEAR");
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            statusFilter.setSelectedIndex(0);
            reload.run();
        });
        filterRow.add(label("SEARCH:", 12, Font.BOLD, SLATE_TEXT));
        filterRow.add(searchField);
        filterRow.add(label("STATUS:", 12, Font.BOLD, SLATE_TEXT));
        filterRow.add(statusFilter);
        filterRow.add(filterBtn);
        filterRow.add(clearBtn);

        topControls.add(rowOne, BorderLayout.NORTH);
        topControls.add(filterRow, BorderLayout.SOUTH);

        tableCard.add(topControls, BorderLayout.NORTH);
        tableCard.add(wrapTable(table), BorderLayout.CENTER);

        reload.run();

        body.add(kpiContainer, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        setContentPane(root);
        revalidate();
        repaint();
    }

    private Incident findIncidentById(int id) {
        for (Incident i : incidents) {
            if (i.id == id) {
                return i;
            }
        }
        return null;
    }

    // ---------------- DIALOGS ----------------

    private void showRescueDetails(Incident i) {
        JDialog dialog = new JDialog(this, "Rescue Dispatch Details — Report #" + i.id, true);
        dialog.setSize(560, 420);
        dialog.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_CANVAS);
        root.add(createTopBar("Report #" + i.id + "  ·  " + i.type + " at " + i.location,
                i.status.toUpperCase(), null), BorderLayout.NORTH);

        JPanel card = createCard(22);
        boolean assigned = !i.rescueTeam.equals("Not Assigned");

        JPanel details = new JPanel(new GridLayout(assigned ? 4 : 2, 2, 12, 12));
        details.setOpaque(false);
        details.add(label("STATUS", 12, Font.BOLD, TEXT_MUTED));
        details.add(label(i.status, 15, Font.BOLD, assigned ? GREEN_TEXT : AMBER_TEXT));
        details.add(label("LOCATION", 12, Font.BOLD, TEXT_MUTED));
        details.add(label(i.location, 15, Font.PLAIN, TEXT_PRIMARY));
        if (assigned) {
            details.add(label("ASSIGNED TEAM", 12, Font.BOLD, TEXT_MUTED));
            details.add(label(i.rescueTeam, 15, Font.BOLD, TEXT_PRIMARY));
            details.add(label("ESTIMATED ARRIVAL", 12, Font.BOLD, TEXT_MUTED));
            details.add(label(i.rescueEta, 15, Font.BOLD, ACCENT_GREEN));
        }

        JTextArea noteArea = new JTextArea(
                assigned
                        ? (i.rescueMessage.isEmpty()
                                ? "Stay safe and keep your phone reachable."
                                : i.rescueMessage)
                        : "No rescue team has been dispatched yet. Please monitor this screen or call 100 / 101 / 108 in immediate danger.",
                4, 30);
        noteArea.setEditable(false);
        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);
        noteArea.setFont(font(Font.PLAIN, 14));
        noteArea.setForeground(TEXT_PRIMARY);
        noteArea.setBackground(assigned ? GREEN_SOFT : AMBER_SOFT);
        noteArea.setBorder(new CompoundBorder(
                new LineBorder(assigned ? ACCENT_GREEN : ACCENT_AMBER, 1),
                new EmptyBorder(10, 12, 10, 12)));

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(details, BorderLayout.NORTH);

        JPanel msgWrap = new JPanel(new BorderLayout(0, 6));
        msgWrap.setOpaque(false);
        msgWrap.add(label(assigned ? "INSTRUCTIONS FROM ADMINISTRATOR" : "NEXT STEPS",
                12, Font.BOLD, TEXT_MUTED), BorderLayout.NORTH);
        msgWrap.add(noteArea, BorderLayout.CENTER);
        center.add(msgWrap, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);
        JButton shelterBtn = secondaryButton("NEARBY SHELTERS");
        shelterBtn.addActionListener(e -> {
            dialog.dispose();
            showNearbyShelters(i.location);
        });
        JButton closeBtn = primaryButton("CLOSE");
        closeBtn.addActionListener(e -> dialog.dispose());
        footer.add(shelterBtn);
        footer.add(closeBtn);

        card.add(center, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        JPanel pad = new JPanel(new BorderLayout());
        pad.setBackground(BG_CANVAS);
        pad.setBorder(new EmptyBorder(18, 20, 18, 20));
        pad.add(card, BorderLayout.CENTER);
        root.add(pad, BorderLayout.CENTER);

        dialog.setContentPane(root);
        dialog.setVisible(true);
    }

    private boolean dispatchRescue(Incident incident) {
        String[] teams = {
                "Medical & Ambulance Unit",
                "Fire & Rescue Squad",
                "Flood / Boat Rescue Team",
                "Search & Rescue Team (NDRF)",
                "Police Emergency Response",
                "Disaster Relief Unit"
        };
        JComboBox<String> teamBox = new JComboBox<>(teams);
        styleCombo(teamBox);
        if (!incident.rescueTeam.equals("Not Assigned")) {
            teamBox.setSelectedItem(incident.rescueTeam);
        }

        String[] etas = {
                "10 mins", "15 mins", "20 mins", "30 mins", "45 mins", "1 hour"
        };
        JComboBox<String> etaBox = new JComboBox<>(etas);
        styleCombo(etaBox);
        etaBox.setSelectedItem(incident.rescueEta.equals("-") ? "20 mins" : incident.rescueEta);

        String defaultMsg = incident.rescueMessage.isEmpty()
                ? "Rescue team has been dispatched to " + incident.location
                        + ". Please stay safe and keep your phone reachable."
                : incident.rescueMessage;
        JTextArea msgArea = new JTextArea(defaultMsg, 4, 28);
        msgArea.setFont(font(Font.PLAIN, 14));
        msgArea.setForeground(TEXT_PRIMARY);
        msgArea.setBackground(Color.WHITE);
        msgArea.setCaretColor(TEXT_PRIMARY);
        msgArea.setLineWrap(true);
        msgArea.setWrapStyleWord(true);
        msgArea.setBorder(new EmptyBorder(8, 10, 8, 10));

        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(Color.WHITE);
        panel.setPreferredSize(new Dimension(520, 290));

        JPanel summary = new JPanel(new BorderLayout());
        summary.setBackground(BLUE_SOFT);
        summary.setBorder(new CompoundBorder(
                new LineBorder(ACCENT_BLUE, 1),
                new EmptyBorder(10, 12, 10, 12)));
        summary.add(label("Report #" + incident.id + "  ·  " + incident.type
                + " at " + incident.location + "  (User: " + incident.reportedBy + ")",
                13, Font.BOLD, BLUE_TEXT), BorderLayout.CENTER);

        JPanel fields = new JPanel(new GridLayout(2, 2, 12, 12));
        fields.setOpaque(false);
        fields.add(label("RESCUE TEAM", 12, Font.BOLD, SLATE_TEXT));
        fields.add(teamBox);
        fields.add(label("ESTIMATED ARRIVAL (ETA)", 12, Font.BOLD, SLATE_TEXT));
        fields.add(etaBox);

        JPanel msgWrap = new JPanel(new BorderLayout(0, 6));
        msgWrap.setOpaque(false);
        msgWrap.add(label("INSTRUCTIONS TO USER", 12, Font.BOLD, SLATE_TEXT), BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(msgArea);
        scroll.setBorder(new LineBorder(BORDER_SUBTLE, 1));
        msgWrap.add(scroll, BorderLayout.CENTER);

        JPanel mid = new JPanel(new BorderLayout(0, 12));
        mid.setOpaque(false);
        mid.add(fields, BorderLayout.NORTH);
        mid.add(msgWrap, BorderLayout.CENTER);

        panel.add(summary, BorderLayout.NORTH);
        panel.add(mid, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Dispatch Rescue Team",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            incident.rescueTeam = String.valueOf(teamBox.getSelectedItem());
            incident.rescueEta = String.valueOf(etaBox.getSelectedItem());
            incident.rescueMessage = msgArea.getText().trim();
            incident.status = "Rescue Team Assigned";
            incident.rescueNotified = false;

            showNotice("Rescue dispatched to \"" + incident.reportedBy + "\"!\n\n"
                    + "Report ID: #" + incident.id + "\n"
                    + "Team: " + incident.rescueTeam + "\n"
                    + "ETA: " + incident.rescueEta,
                    "Rescue Dispatched", JOptionPane.INFORMATION_MESSAGE);
            return true;
        }
        return false;
    }

    private void reportIncident() {
        JComboBox<String> type = new JComboBox<>(new String[]{
                "Flood", "Earthquake", "Cyclone", "Fire", "Landslide", "Other"
        });
        styleCombo(type);

        JTextField location = textField();

        JTextArea description = new JTextArea(4, 28);
        description.setFont(font(Font.PLAIN, 14));
        description.setForeground(TEXT_PRIMARY);
        description.setBackground(Color.WHITE);
        description.setCaretColor(TEXT_PRIMARY);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setBorder(new EmptyBorder(8, 10, 8, 10));

        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(Color.WHITE);
        panel.setPreferredSize(new Dimension(480, 280));

        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(RED_SOFT);
        banner.setBorder(new CompoundBorder(
                new LineBorder(ACCENT_RED, 1),
                new EmptyBorder(9, 12, 9, 12)));
        banner.add(label("For life-threatening emergencies, also call 100 / 101 / 108 immediately.",
                12, Font.BOLD, RED_TEXT), BorderLayout.CENTER);

        JPanel fields = new JPanel(new GridLayout(2, 2, 12, 12));
        fields.setOpaque(false);
        fields.add(label("DISASTER TYPE", 12, Font.BOLD, SLATE_TEXT));
        fields.add(type);
        fields.add(label("LOCATION / AREA", 12, Font.BOLD, SLATE_TEXT));
        fields.add(location);

        JPanel descWrap = new JPanel(new BorderLayout(0, 6));
        descWrap.setOpaque(false);
        descWrap.add(label("DESCRIPTION", 12, Font.BOLD, SLATE_TEXT), BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(description);
        scroll.setBorder(new LineBorder(BORDER_SUBTLE, 1));
        descWrap.add(scroll, BorderLayout.CENTER);

        JPanel mid = new JPanel(new BorderLayout(0, 12));
        mid.setOpaque(false);
        mid.add(fields, BorderLayout.NORTH);
        mid.add(descWrap, BorderLayout.CENTER);

        panel.add(banner, BorderLayout.NORTH);
        panel.add(mid, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Submit Emergency Report",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String loc = location.getText().trim();
            String desc = description.getText().trim();

            if (loc.isEmpty() || desc.isEmpty()) {
                showNotice("Please enter both location and description.",
                        "Missing Details", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Incident incident = new Incident(
                    nextId++,
                    String.valueOf(type.getSelectedItem()),
                    loc,
                    desc,
                    currentUser,
                    "Reported"
            );
            incidents.add(incident);

            int viewShelters = JOptionPane.showConfirmDialog(
                    this,
                    "Emergency report #" + incident.id + " submitted!\n\n"
                            + "Would you like to view nearby shelters for \"" + loc + "\"?",
                    "Report Submitted",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE);

            showUserDashboard();

            if (viewShelters == JOptionPane.YES_OPTION) {
                showNearbyShelters(loc);
            }
        }
    }

    // ---------------- NEARBY SHELTERS ----------------

    private void showNearbyShelters(String initialLocation) {
        JDialog dialog = new JDialog(this, "Nearby Emergency Shelters", true);
        dialog.setSize(1120, 660);
        dialog.setMinimumSize(new Dimension(920, 520));
        dialog.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_CANVAS);
        root.add(createTopBar("Offline Sample Emergency Shelter Directory — Sorted by Distance",
                shelters.size() + " SHELTERS", null), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(BG_CANVAS);
        body.setBorder(new EmptyBorder(18, 24, 20, 24));

        JTextField searchField = textField();
        searchField.setPreferredSize(new Dimension(260, 40));
        searchField.setText(initialLocation == null ? "" : initialLocation.trim());

        JComboBox<String> areaFilter = new JComboBox<>(new String[]{
                "All Areas", "Central", "North", "South", "East", "West", "Coastal"
        });
        styleCombo(areaFilter);
        areaFilter.setPreferredSize(new Dimension(160, 40));

        JButton searchBtn = primaryButton("SEARCH");
        JButton showAllBtn = secondaryButton("SHOW ALL");

        JPanel filterCard = createCard(14);
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterRow.setOpaque(false);
        filterRow.add(label("LOCATION:", 12, Font.BOLD, SLATE_TEXT));
        filterRow.add(searchField);
        filterRow.add(label("AREA:", 12, Font.BOLD, SLATE_TEXT));
        filterRow.add(areaFilter);
        filterRow.add(searchBtn);
        filterRow.add(showAllBtn);
        filterCard.add(filterRow, BorderLayout.CENTER);

        JLabel statusLabel = label("", 13, Font.BOLD, PRIMARY_NAVY);

        String[] columns = {
                "Shelter Name", "Area", "Address",
                "Est. Distance", "Available Beds", "Contact", "Amenities"
        };
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        JTable table = createTable(model, -1);
        table.getColumnModel().getColumn(0).setPreferredWidth(230);
        table.getColumnModel().getColumn(1).setPreferredWidth(85);
        table.getColumnModel().getColumn(2).setPreferredWidth(220);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(115);

        // Color-code available beds column
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(
                        tbl, value, isSelected, hasFocus, row, column);
                c.setFont(font(Font.BOLD, 13));
                c.setBorder(new EmptyBorder(6, 12, 6, 12));
                String text = value == null ? "" : value.toString();
                int avail = 0;
                try {
                    avail = Integer.parseInt(text.split("/")[0].trim());
                } catch (Exception ignored) {
                }
                if (isSelected) {
                    c.setBackground(SELECTION_BG);
                    c.setForeground(TEXT_PRIMARY);
                } else if (avail >= 150) {
                    c.setBackground(GREEN_SOFT);
                    c.setForeground(GREEN_TEXT);
                } else {
                    c.setBackground(AMBER_SOFT);
                    c.setForeground(AMBER_TEXT);
                }
                return c;
            }
        });

        JPanel closestBanner = new JPanel(new BorderLayout(12, 0));
        closestBanner.setBackground(BLUE_SOFT);
        closestBanner.setBorder(new CompoundBorder(
                new LineBorder(ACCENT_BLUE, 1),
                new EmptyBorder(10, 16, 10, 16)));
        JLabel closestLabel = label("", 13, Font.BOLD, BLUE_TEXT);
        closestBanner.add(closestLabel, BorderLayout.CENTER);

        Runnable populate = () -> {
            model.setRowCount(0);
            String query = searchField.getText().trim().toLowerCase();
            String selectedArea = String.valueOf(areaFilter.getSelectedItem());

            ArrayList<Shelter> matches = new ArrayList<>();
            for (Shelter s : shelters) {
                boolean areaOk = selectedArea.equals("All Areas")
                        || s.area.equalsIgnoreCase(selectedArea);
                boolean queryOk = query.isEmpty()
                        || s.name.toLowerCase().contains(query)
                        || s.area.toLowerCase().contains(query)
                        || s.address.toLowerCase().contains(query)
                        || s.amenities.toLowerCase().contains(query);
                if (areaOk && queryOk) {
                    matches.add(s);
                }
            }

            boolean fallbackUsed = false;
            if (matches.isEmpty()) {
                fallbackUsed = true;
                for (Shelter s : shelters) {
                    if (selectedArea.equals("All Areas")
                            || s.area.equalsIgnoreCase(selectedArea)) {
                        matches.add(s);
                    }
                }
                if (matches.isEmpty()) {
                    matches.addAll(shelters);
                }
            }

            matches.sort(Comparator.comparingDouble(s -> s.distanceKm));

            for (Shelter s : matches) {
                model.addRow(new Object[]{
                        s.name, s.area, s.address,
                        String.format("%.1f km", s.distanceKm),
                        s.availableBeds + " / " + s.totalBeds,
                        s.contact, s.amenities
                });
            }

            if (!matches.isEmpty()) {
                Shelter nearest = matches.get(0);
                closestLabel.setText("CLOSEST SHELTER:  " + nearest.name
                        + " (" + String.format("%.1f km", nearest.distanceKm) + ")  ·  "
                        + nearest.availableBeds + " beds available  ·  Call: " + nearest.contact);
            }

            if (fallbackUsed && !query.isEmpty()) {
                statusLabel.setText("No exact match for \"" + searchField.getText().trim()
                        + "\". Showing closest available shelters (" + matches.size() + "):");
            } else if (!query.isEmpty() || !selectedArea.equals("All Areas")) {
                statusLabel.setText("Showing " + matches.size() + " matching shelter(s), sorted closest first:");
            } else {
                statusLabel.setText("Showing all " + matches.size() + " shelters, sorted closest first:");
            }
        };

        searchBtn.addActionListener(e -> populate.run());
        searchField.addActionListener(e -> populate.run());
        areaFilter.addActionListener(e -> populate.run());
        showAllBtn.addActionListener(e -> {
            searchField.setText("");
            areaFilter.setSelectedIndex(0);
            populate.run();
        });
        populate.run();

        JPanel tableCard = createCard(16);
        JPanel tableTop = new JPanel(new BorderLayout(0, 8));
        tableTop.setOpaque(false);
        tableTop.setBorder(new EmptyBorder(0, 0, 10, 0));
        tableTop.add(closestBanner, BorderLayout.NORTH);
        tableTop.add(statusLabel, BorderLayout.SOUTH);

        JPanel bottomBar = new JPanel(new BorderLayout(12, 0));
        bottomBar.setOpaque(false);
        bottomBar.setBorder(new EmptyBorder(12, 0, 0, 0));
        bottomBar.add(label(
                "Note: Offline sample directory. Verify live capacity with local authorities (100 / 101 / 108).",
                12, Font.PLAIN, TEXT_MUTED), BorderLayout.CENTER);
        JButton closeBtn = primaryButton("CLOSE");
        closeBtn.addActionListener(e -> dialog.dispose());
        bottomBar.add(closeBtn, BorderLayout.EAST);

        tableCard.add(tableTop, BorderLayout.NORTH);
        tableCard.add(wrapTable(table), BorderLayout.CENTER);
        tableCard.add(bottomBar, BorderLayout.SOUTH);

        body.add(filterCard, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);

        dialog.setContentPane(root);
        dialog.setVisible(true);
    }

    // ---------------- EMERGENCY CONTACTS ----------------

    private void showContacts() {
        JDialog dialog = new JDialog(this, "Emergency Contact Directory", true);
        dialog.setSize(480, 360);
        dialog.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_CANVAS);
        root.add(createTopBar("24/7 Emergency Services", "HOTLINES", null), BorderLayout.NORTH);

        JPanel card = createCard(20);
        JPanel list = new JPanel(new GridLayout(3, 1, 0, 12));
        list.setOpaque(false);
        list.add(contactRow("Police", "Law enforcement & public safety", "100", ACCENT_BLUE));
        list.add(contactRow("Fire Service", "Fire, gas leaks & technical rescue", "101", ACCENT_RED));
        list.add(contactRow("Ambulance", "Medical emergencies & trauma care", "108", ACCENT_GREEN));

        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(14, 0, 0, 0));
        bottom.add(label("For immediate danger, contact emergency services directly.",
                12, Font.PLAIN, TEXT_SECONDARY), BorderLayout.WEST);
        JButton close = primaryButton("CLOSE");
        close.addActionListener(e -> dialog.dispose());
        bottom.add(close, BorderLayout.EAST);

        card.add(list, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);

        JPanel pad = new JPanel(new BorderLayout());
        pad.setBackground(BG_CANVAS);
        pad.setBorder(new EmptyBorder(16, 20, 16, 20));
        pad.add(card, BorderLayout.CENTER);
        root.add(pad, BorderLayout.CENTER);

        dialog.setContentPane(root);
        dialog.setVisible(true);
    }

    private JPanel contactRow(String name, String desc, String number, Color accent) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setBackground(TABLE_ALT);
        row.setBorder(new CompoundBorder(
                new LineBorder(DIVIDER, 1),
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent)));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        left.setBorder(new EmptyBorder(10, 14, 10, 8));
        left.add(label(name, 16, Font.BOLD, TEXT_PRIMARY));
        left.add(label(desc, 12, Font.PLAIN, TEXT_SECONDARY));

        JLabel num = label(number, 22, Font.BOLD, accent);
        num.setBorder(new EmptyBorder(0, 0, 0, 16));

        row.add(left, BorderLayout.CENTER);
        row.add(num, BorderLayout.EAST);
        return row;
    }

    // ---------------- VECTOR SHIELD LOGO ----------------

    static class ShieldLogo extends JComponent {
        private final int size;
        private final Color accent;

        ShieldLogo(int size, Color accent) {
            this.size = size;
            this.accent = accent;
            setPreferredSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            double w = size;
            double h = size;
            GeneralPath shield = new GeneralPath();
            shield.moveTo(w * 0.50, h * 0.06);
            shield.lineTo(w * 0.90, h * 0.22);
            shield.lineTo(w * 0.86, h * 0.58);
            shield.quadTo(w * 0.78, h * 0.84, w * 0.50, h * 0.95);
            shield.quadTo(w * 0.22, h * 0.84, w * 0.14, h * 0.58);
            shield.lineTo(w * 0.10, h * 0.22);
            shield.closePath();

            g2.setColor(accent);
            g2.fill(shield);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(Math.max(1.5f, size / 22f)));
            g2.draw(shield);

            // White emergency cross inside shield
            int cw = (int) Math.round(size * 0.15);
            int ch = (int) Math.round(size * 0.40);
            int cx = (int) Math.round((size - cw) / 2.0);
            int cy = (int) Math.round(size * 0.29);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(cx, cy, cw, ch, 3, 3);
            g2.fillRoundRect((int) Math.round((size - ch) / 2.0),
                    (int) Math.round(cy + (ch - cw) / 2.0), ch, cw, 3, 3);

            g2.dispose();
        }
    }

    // ---------------- DATA MODELS ----------------

    static class Shelter {
        String name;
        String area;
        String address;
        double distanceKm;
        int availableBeds;
        int totalBeds;
        String contact;
        String amenities;

        Shelter(String name, String area, String address, double distanceKm,
                int availableBeds, int totalBeds, String contact, String amenities) {
            this.name = name;
            this.area = area;
            this.address = address;
            this.distanceKm = distanceKm;
            this.availableBeds = availableBeds;
            this.totalBeds = totalBeds;
            this.contact = contact;
            this.amenities = amenities;
        }
    }

    static class Incident {
        int id;
        String type;
        String location;
        String description;
        String reportedBy;
        String status;
        String rescueTeam = "Not Assigned";
        String rescueEta = "-";
        String rescueMessage = "";
        boolean rescueNotified = true;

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

    // ---------------- MAIN ----------------

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(
                    UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("OptionPane.messageFont", new Font(FONT_FAMILY, Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", new Font(FONT_FAMILY, Font.BOLD, 13));
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);

        SwingUtilities.invokeLater(DisasterResponseSystem::new);
    }
}
