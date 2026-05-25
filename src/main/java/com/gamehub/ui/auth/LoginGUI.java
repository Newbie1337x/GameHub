package com.gamehub.ui.auth;

import com.gamehub.core.ApplicationContext;
import com.gamehub.core.exception.DuplicateElementException;
import com.gamehub.core.exception.StringTooShort;
import com.gamehub.identity.domain.User;
import com.gamehub.ui.MainGUI;
import com.gamehub.core.utils.ResourceManager;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Modernized Login interface.
 * Strictly using standard Color and MigLayout syntax.
 */
public class LoginGUI extends JFrame {

    private final ApplicationContext context;
    private boolean isRegisterMode = false;

    private JLabel titleLabel;
    private JLabel subTitleLabel;
    private JTextField userField;
    private JPasswordField passwordField;
    private JButton actionButton;
    private JButton modeToggleButton;
    private JLabel errorLabel;
    private JLabel iconLabel;
    private JButton backButton;

    public LoginGUI(ApplicationContext context) {
        this.context = context;
        setupFrame();
        initComponents();
    }

    private void setupFrame() {
        setTitle("GameHub - Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 580);
        setResizable(false);
        getContentPane().setBackground(new Color(27, 40, 56)); // Steam Dark Blue
        ImageIcon icon = ResourceManager.loadIcon("/gamhub2.png");
        if (icon != null) setIconImage(icon.getImage());
    }

    private void initComponents() {
        setLayout(new MigLayout("fill, insets 40 40 20 40", "[grow, center]", "[]20[]5[]15[]5[]20[][grow][]"));

        iconLabel = new JLabel(ResourceManager.loadHeader("hubIco.png"));
        add(iconLabel, "wrap");

        titleLabel = new JLabel("SIGN IN");
        titleLabel.setFont(new Font("Inter", Font.BOLD, 26));
        titleLabel.setForeground(Color.WHITE);
        add(titleLabel, "wrap, gapbottom 2");

        subTitleLabel = new JLabel("with your GameHub account name");
        subTitleLabel.setFont(new Font("Inter", Font.PLAIN, 11));
        subTitleLabel.setForeground(new Color(143, 152, 160)); 
        add(subTitleLabel, "wrap, gapbottom 15");

        JPanel inputPanel = new JPanel(new MigLayout("fillx, insets 0", "[grow]", "[]5[]20[]5[]"));
        inputPanel.setOpaque(false);

        JLabel userTag = createFieldTag("ACCOUNT NAME");
        userField = new JTextField();
        styleTextField(userField);

        JLabel passTag = createFieldTag("PASSWORD");
        passwordField = new JPasswordField();
        styleTextField(passwordField);

        inputPanel.add(userTag, "wrap");
        inputPanel.add(userField, "growx, h 40!, wrap");
        inputPanel.add(passTag, "wrap");
        inputPanel.add(passwordField, "growx, h 40!, wrap");

        // Add Enter key support
        KeyAdapter enterKeyAdapter = new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    handleAction();
                }
            }
        };
        userField.addKeyListener(enterKeyAdapter);
        passwordField.addKeyListener(enterKeyAdapter);

        add(inputPanel, "growx, wrap");

        errorLabel = new JLabel(" ");
        errorLabel.setForeground(new Color(195, 62, 62));
        errorLabel.setFont(new Font("Inter", Font.ITALIC, 11));
        add(errorLabel, "center, wrap");

        actionButton = new JButton("Sign In");
        stylePrimaryButton(actionButton);
        actionButton.addActionListener(e -> handleAction());
        add(actionButton, "growx, h 45!, wrap");

        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setOpaque(false);
        
        JLabel footerText = new JLabel("Don't have an account?");
        footerText.setForeground(new Color(143, 152, 160));
        
        modeToggleButton = new JButton("Create a free account");
        styleLinkButton(modeToggleButton);
        modeToggleButton.addActionListener(e -> toggleMode());
        
        footerPanel.add(footerText);
        footerPanel.add(modeToggleButton);
        add(footerPanel, "south");

        backButton = new JButton("← Back to login");
        styleLinkButton(backButton);
        backButton.setVisible(false);
        backButton.addActionListener(e -> toggleMode());
        add(backButton, "pos 20 20");

        setLocationRelativeTo(null);
    }

    private JLabel createFieldTag(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Inter", Font.BOLD, 10));
        label.setForeground(new Color(25, 153, 235)); 
        return label;
    }

    private void styleTextField(JTextField field) {
        field.setBackground(new Color(50, 53, 60));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(0, 0, 0, 50), 1),
            new EmptyBorder(5, 10, 5, 10)
        ));
        field.setFont(new Font("Inter", Font.PLAIN, 14));
    }

    private void stylePrimaryButton(JButton btn) {
        btn.setBackground(new Color(33, 75, 107));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Inter", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(new LineBorder(new Color(103, 193, 245), 1));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(103, 193, 245)); }
            @Override
            public void mouseExited(MouseEvent e) { btn.setBackground(new Color(33, 75, 107)); }
        });
    }

    private void styleLinkButton(JButton btn) {
        btn.setContentAreaFilled(false);
        btn.setBorder(null);
        btn.setForeground(Color.WHITE);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("Inter", Font.BOLD, 12));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { btn.setForeground(new Color(103, 193, 245)); }
            @Override
            public void mouseExited(MouseEvent e) { btn.setForeground(Color.WHITE); }
        });
    }

    private void toggleMode() {
        isRegisterMode = !isRegisterMode;
        titleLabel.setText(isRegisterMode ? "CREATE ACCOUNT" : "SIGN IN");
        subTitleLabel.setText(isRegisterMode ? "Join the GameHub community today" : "with your GameHub account name");
        actionButton.setText(isRegisterMode ? "Create Account" : "Sign In");
        backButton.setVisible(isRegisterMode);
        modeToggleButton.getParent().setVisible(!isRegisterMode);
        errorLabel.setText(" ");
        userField.setText("");
        passwordField.setText("");
    }

    private void handleAction() {
        String username = userField.getText();
        String password = new String(passwordField.getPassword());

        try {
            if (isRegisterMode) {
                User newUser = new User(username, password);
                context.getAuthService().register(newUser);
                navigateToMain(newUser);
            } else {
                context.getAuthService().login(username, password).ifPresentOrElse(
                    this::navigateToMain,
                    () -> errorLabel.setText("Invalid username or password.")
                );
            }
        } catch (DuplicateElementException | StringTooShort x) {
            errorLabel.setText(x.getMessage());
        }
    }

    private void navigateToMain(User user) {
        MainGUI mainGUI = new MainGUI(context, user);
        mainGUI.setVisible(true);
        this.dispose();
    }
}
