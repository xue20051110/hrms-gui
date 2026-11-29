package com.cjlu.hrms.ui;

import com.cjlu.hrms.AppContext;
import com.cjlu.hrms.config.AppConfig;
import com.cjlu.hrms.service.DepartmentService;
import com.cjlu.hrms.service.EmployeeService;
import com.cjlu.hrms.service.Session;
import com.cjlu.hrms.service.StatisticsService;
import com.cjlu.hrms.event.EventBus;
import com.cjlu.hrms.model.User;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** Main window: navy sidebar navigation, a card for each screen, and a status bar. */
public class MainFrame extends JFrame {

    private final AppContext context;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private final List<NavButton> navButtons = new ArrayList<>();

    public MainFrame(AppContext context) {
        super(AppConfig.title() + " " + AppConfig.get("app.version", "2.0"));
        this.context = context;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setMinimumSize(new Dimension(1080, 700));
        setSize(1240, 790);
        setLocationRelativeTo(null);

        add(topBar(), BorderLayout.NORTH);
        add(sidebar(), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        add(statusBar(), BorderLayout.SOUTH);

        registerScreens();
        showScreen("dashboard", navButtons.get(0));
        setVisible(true);
    }

    private JPanel topBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.NAVY);
        bar.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 20));

        JLabel brand = new JLabel("HRMS");
        brand.setFont(Theme.font(Font.BOLD, 22));
        brand.setForeground(Color.WHITE);
        JLabel tagline = new JLabel("   Enterprise HR Management System");
        tagline.setFont(Theme.font(Font.PLAIN, 13));
        tagline.setForeground(new Color(0xAEBACB));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
        left.add(brand);
        left.add(tagline);

        User user = Session.currentUser();
        JLabel signedIn = new JLabel("Signed in as " + (user == null ? "—" : user.getDisplayName()));
        signedIn.setFont(Theme.font(Font.PLAIN, 13));
        signedIn.setForeground(new Color(0xC7D2E0));

        JButton logout = new JButton("Log out");
        logout.setFont(Theme.font(Font.PLAIN, 13));
        logout.setForeground(Color.WHITE);
        logout.setBackground(Theme.NAVY_LIGHT);
        logout.setOpaque(true);
        logout.setFocusPainted(false);
        logout.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x34496B)),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));
        logout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logout.addActionListener(event -> logOut());

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.X_AXIS));
        right.add(signedIn);
        right.add(Box.createHorizontalStrut(16));
        right.add(logout);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JPanel sidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.NAVY);
        sidebar.setPreferredSize(new Dimension(214, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 0, 18, 0));

        addNav(sidebar, "Dashboard", "dashboard");
        addNav(sidebar, "Departments", "departments");
        addNav(sidebar, "Employees", "employees");
        addNav(sidebar, "Statistics", "statistics");
        addNav(sidebar, "Activity log", "activity");

        sidebar.add(Box.createVerticalGlue());
        JLabel footer = new JLabel("  Apache Derby · embedded");
        footer.setFont(Theme.font(Font.PLAIN, 11));
        footer.setForeground(new Color(0x7C8CA3));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        footer.setBorder(BorderFactory.createEmptyBorder(10, 22, 0, 0));
        sidebar.add(footer);
        return sidebar;
    }

    private void addNav(JPanel sidebar, String text, String card) {
        NavButton button = new NavButton(text);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        button.addActionListener(event -> showScreen(card, button));
        navButtons.add(button);
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(2));
    }

    private void registerScreens() {
        EmployeeService employeeService = context.employeeService();
        DepartmentService departmentService = context.departmentService();
        StatisticsService statisticsService = context.statisticsService();
        EventBus bus = EventBus.getInstance();

        content.add(new DashboardPanel(statisticsService, context.auditService(), bus), "dashboard");
        content.add(new DepartmentPanel(departmentService, employeeService, bus), "departments");
        content.add(new EmployeePanel(employeeService, departmentService, statisticsService, bus),
                "employees");
        content.add(new StatisticsPanel(statisticsService, bus), "statistics");
        content.add(new ActivityPanel(context.auditService(), bus), "activity");
    }

    private void showScreen(String card, NavButton selected) {
        cardLayout.show(content, card);
        for (NavButton button : navButtons) {
            button.setActive(button == selected);
        }
    }

    private JPanel statusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(0xE9EDF2));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(5, 18, 5, 18)));

        JLabel left = new JLabel("Database: Apache Derby (embedded)  ·  "
                + context.databaseManager().getDatabaseName() + "  ·  ready");
        left.setFont(Theme.font(Font.PLAIN, 11));
        left.setForeground(Theme.MUTED);

        JLabel right = new JLabel("COMP603 / ENSE600  ·  Assignment 2  ·  v2.0");
        right.setFont(Theme.font(Font.PLAIN, 11));
        right.setForeground(Theme.MUTED);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private void logOut() {
        Session.signOut();
        dispose();
        SwingUtilities.invokeLater(() -> new LoginFrame(context).setVisible(true));
    }

    /** A flat sidebar button that paints itself in the accent colour while its screen is shown. */
    private static final class NavButton extends JButton {

        private boolean active;

        NavButton(String text) {
            super(text);
            setHorizontalAlignment(LEFT);
            setFont(Theme.font(Font.PLAIN, 14));
            setForeground(new Color(0xC7D2E0));
            setBackground(Theme.NAVY);
            setOpaque(true);
            setBorderPainted(false);
            setFocusPainted(false);
            setContentAreaFilled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 18));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent event) {
                    if (!active) {
                        setBackground(Theme.NAVY_LIGHT);
                    }
                }

                @Override
                public void mouseExited(MouseEvent event) {
                    if (!active) {
                        setBackground(Theme.NAVY);
                    }
                }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            setBackground(active ? Theme.ACCENT : Theme.NAVY);
            setForeground(active ? Color.WHITE : new Color(0xC7D2E0));
            setFont(Theme.font(active ? Font.BOLD : Font.PLAIN, 14));
        }
    }
}