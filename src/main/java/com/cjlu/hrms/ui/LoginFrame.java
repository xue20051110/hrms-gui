package com.cjlu.hrms.ui;

import com.cjlu.hrms.AppContext;
import com.cjlu.hrms.model.User;
import com.cjlu.hrms.service.Session;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Optional;

/** Sign-in window. The account is stored in APP_USER and checked against a salted hash. */
public class LoginFrame extends JFrame {

    private final AppContext context;
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JLabel errorLabel = new JLabel(" ");

    public LoginFrame(AppContext context) {
        super("Sign in · HRMS");
        this.context = context;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setResizable(false);

        add(brandPanel(), BorderLayout.WEST);
        add(formPanel(), BorderLayout.CENTER);

        setSize(new Dimension(820, 470));
        setLocationRelativeTo(null);
        SwingUtilities.invokeLater(usernameField::requestFocusInWindow);
    }

    private JPanel brandPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Theme.NAVY);
        panel.setPreferredSize(new Dimension(340, 0));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(56, 38, 40, 34));

        JLabel logo = new JLabel("HRMS");
        logo.setFont(Theme.font(Font.BOLD, 40));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(LEFT_ALIGNMENT);

        JLabel name = new JLabel("Enterprise HR Management System");
        name.setFont(Theme.font(Font.PLAIN, 15));
        name.setForeground(new Color(0xC7D2E0));
        name.setAlignmentX(LEFT_ALIGNMENT);

        JLabel detail = new JLabel("<html>Departments, employees and payroll<br>in one desktop application.</html>");
        detail.setFont(Theme.font(Font.PLAIN, 13));
        detail.setForeground(new Color(0x93A4BA));
        detail.setAlignmentX(LEFT_ALIGNMENT);

        JLabel stack = new JLabel("Java 17  ·  Swing  ·  Apache Derby");
        stack.setFont(Theme.font(Font.PLAIN, 11));
        stack.setForeground(new Color(0x7C8CA3));
        stack.setAlignmentX(LEFT_ALIGNMENT);

        panel.add(logo);
        panel.add(Box.createVerticalStrut(6));
        panel.add(name);
        panel.add(Box.createVerticalStrut(26));
        panel.add(detail);
        panel.add(Box.createVerticalGlue());
        panel.add(stack);
        return panel;
    }

    private JPanel formPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Color.WHITE);
        wrapper.setBorder(BorderFactory.createEmptyBorder(30, 44, 30, 44));

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Welcome back");
        heading.setFont(Theme.font(Font.BOLD, 24));
        heading.setForeground(Theme.TEXT);
        heading.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Sign in to continue to the dashboard.");
        subtitle.setFont(Theme.body());
        subtitle.setForeground(Theme.MUTED);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel userLabel = Theme.fieldLabel("USERNAME");
        userLabel.setAlignmentX(LEFT_ALIGNMENT);
        Theme.styleField(usernameField);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        usernameField.setAlignmentX(LEFT_ALIGNMENT);

        JLabel passwordLabel = Theme.fieldLabel("PASSWORD");
        passwordLabel.setAlignmentX(LEFT_ALIGNMENT);
        Theme.styleField(passwordField);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        passwordField.setAlignmentX(LEFT_ALIGNMENT);

        errorLabel.setFont(Theme.small());
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setAlignmentX(LEFT_ALIGNMENT);

        JButton signIn = Theme.primaryButton("Sign in");
        signIn.setAlignmentX(LEFT_ALIGNMENT);
        signIn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        signIn.addActionListener(event -> attemptLogin());

        JLabel hint = new JLabel("Demo account:  admin  /  admin123");
        hint.setFont(Theme.font(Font.PLAIN, 11));
        hint.setForeground(Theme.MUTED);
        hint.setAlignmentX(LEFT_ALIGNMENT);

        form.add(heading);
        form.add(Box.createVerticalStrut(4));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(26));
        form.add(userLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(usernameField);
        form.add(Box.createVerticalStrut(16));
        form.add(passwordLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(passwordField);
        form.add(Box.createVerticalStrut(12));
        form.add(errorLabel);
        form.add(Box.createVerticalStrut(10));
        form.add(signIn);
        form.add(Box.createVerticalStrut(14));
        form.add(hint);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(0, 0, 0, 0);
        wrapper.add(form, constraints);

        getRootPane().setDefaultButton(signIn);
        return wrapper;
    }

    private void attemptLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        Optional<User> user = context.authService().authenticate(username, password);
        if (user.isEmpty()) {
            errorLabel.setText("Invalid username or password. Try the demo account below.");
            passwordField.setText("");
            passwordField.requestFocusInWindow();
            return;
        }
        Session.signIn(user.get());
        dispose();
        new MainFrame(context).setVisible(true);
    }
}