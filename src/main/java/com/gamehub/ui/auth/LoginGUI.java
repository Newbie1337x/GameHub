package com.gamehub.ui.auth;

import com.gamehub.core.ApplicationContext;
import com.gamehub.core.exception.DuplicateElementException;
import com.gamehub.core.exception.StringTooShort;
import com.gamehub.identity.domain.User;
import com.gamehub.ui.MainGUI;

import javax.swing.*;
import javax.swing.border.EtchedBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Interface for user login and registration.
 * Decoupled from JFormDesigner and integrated with ApplicationContext.
 */
public class LoginGUI extends JFrame {

    private final ApplicationContext context;
    private boolean register = false;

    // UI Components
    private JLabel signInL;
    private JLabel passwordL;
    private JCheckBox rememberMeCheck;
    private JButton okButton;
    private JTextField userField;
    private JLabel passwordWarning;
    private JLabel gamehubIcon;
    private JLabel gamehubL;
    private JButton createAccountButton;
    private JLabel textAccount;
    private JPasswordField passwordField1;
    private JButton backButton;

    public LoginGUI(ApplicationContext context) {
        this.context = context;
        initComponents();
    }

    private static String passwordToString(char[] password) {
        return new String(password);
    }

    public ApplicationContext getContext() {
        return context;
    }

    private void okButtonMouseClicked(MouseEvent e) {
        String username = userField.getText();
        String password = passwordToString(passwordField1.getPassword());
        
        if (register) {
            try {
                User newUser = new User(username, password);
                context.getAuthService().register(newUser);
                navigateToMain(newUser);
            } catch (DuplicateElementException | StringTooShort x) {
                showError(x.getMessage());
            }
        } else {
            context.getAuthService().login(username, password).ifPresentOrElse(
                this::navigateToMain,
                () -> showError("Invalid username or password.")
            );
        }
    }

    private void navigateToMain(User user) {
        MainGUI mainGUI = new MainGUI(context, user);
        mainGUI.setVisible(true);
        this.dispose();
    }

    private void showError(String message) {
        passwordWarning.setText(message);
        passwordWarning.setVisible(true);
    }

    private void createAccountButtonMouseClicked(MouseEvent e) {
        gamehubL.setText("Create Account");
        signInL.setText("Name");
        createAccountButton.setVisible(false);
        textAccount.setVisible(false);
        register = true;
        passwordWarning.setVisible(false);
        backButton.setVisible(true);
    }

    private void backButtonMouseClicked(MouseEvent e) {
        gamehubL.setText("GAMEHUB®");
        signInL.setText("SIGN IN WITH ACCOUNT NAME");
        createAccountButton.setVisible(true);
        textAccount.setVisible(true);
        register = false;
        passwordWarning.setVisible(false);
        backButton.setVisible(false);
    }

    private void initComponents() {
        signInL = new JLabel("SIGN IN WITH ACCOUNT NAME");
        passwordL = new JLabel("PASSWORD");
        rememberMeCheck = new JCheckBox("Remember me");
        okButton = new JButton();
        userField = new JTextField();
        passwordWarning = new JLabel("Please check your password and account name");
        gamehubIcon = new JLabel();
        gamehubL = new JLabel("GAMEHUB®");
        createAccountButton = new JButton("Create a free account");
        textAccount = new JLabel("Don't have a GameHub account? ");
        passwordField1 = new JPasswordField();
        backButton = new JButton("<");

        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        var contentPane = getContentPane();

        signInL.setForeground(new Color(0x1a99eb));
        signInL.setFont(new Font("Inter", Font.BOLD, 13));

        rememberMeCheck.setVisible(false);

        okButton.setIcon(new ImageIcon(getClass().getResource("/com/gamehub/images/headers/signButton.png")));
        okButton.setBorder(new EtchedBorder());
        okButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        okButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { okButtonMouseClicked(e); }
        });

        passwordWarning.setForeground(new Color(0xd23d41));
        passwordWarning.setVisible(false);

        gamehubIcon.setIcon(new ImageIcon(getClass().getResource("/com/gamehub/images/headers/hubIco.png")));
        gamehubL.setFont(new Font("Yu Gothic", Font.PLAIN, 25));

        createAccountButton.setBorder(null);
        createAccountButton.setFont(new Font("Inter", Font.BOLD, 13));
        createAccountButton.setForeground(new Color(0x1a99eb));
        createAccountButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        createAccountButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { createAccountButtonMouseClicked(e); }
        });

        backButton.setFont(backButton.getFont().deriveFont(backButton.getFont().getSize() + 3f));
        backButton.setBorder(new MatteBorder(1, 1, 0, 0, new Color(0x1a99eb)));
        backButton.setForeground(Color.white);
        backButton.setBackground(new Color(0x1a99eb));
        backButton.setVisible(false);
        backButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { backButtonMouseClicked(e); }
        });

        GroupLayout layout = new GroupLayout(contentPane);
        contentPane.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup()
                .addGroup(GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                    .addContainerGap(GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createParallelGroup()
                        .addGroup(GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                            .addComponent(gamehubIcon, GroupLayout.PREFERRED_SIZE, 56, GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(gamehubL, GroupLayout.PREFERRED_SIZE, 363, GroupLayout.PREFERRED_SIZE)
                            .addGap(217, 217, 217))
                        .addGroup(GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.TRAILING)
                                .addComponent(passwordWarning, GroupLayout.PREFERRED_SIZE, 396, GroupLayout.PREFERRED_SIZE)
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(textAccount)
                                    .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(createAccountButton, GroupLayout.PREFERRED_SIZE, 143, GroupLayout.PREFERRED_SIZE)))
                            .addGap(14, 14, 14))))
                .addGroup(layout.createSequentialGroup()
                    .addGroup(layout.createParallelGroup()
                        .addGroup(layout.createSequentialGroup()
                            .addGap(127, 127, 127)
                            .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING, false)
                                .addComponent(passwordL, GroupLayout.PREFERRED_SIZE, 80, GroupLayout.PREFERRED_SIZE)
                                .addComponent(signInL, GroupLayout.PREFERRED_SIZE, 206, GroupLayout.PREFERRED_SIZE)
                                .addComponent(userField, GroupLayout.DEFAULT_SIZE, 396, Short.MAX_VALUE)
                                .addComponent(passwordField1, GroupLayout.DEFAULT_SIZE, 396, Short.MAX_VALUE)
                                .addComponent(rememberMeCheck)))
                        .addGroup(layout.createSequentialGroup()
                            .addGap(149, 149, 149)
                            .addComponent(backButton, GroupLayout.PREFERRED_SIZE, 33, GroupLayout.PREFERRED_SIZE)))
                    .addContainerGap(GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGroup(layout.createSequentialGroup()
                    .addGap(180, 180, 180)
                    .addComponent(okButton, GroupLayout.PREFERRED_SIZE, 249, GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup()
                .addGroup(layout.createSequentialGroup()
                    .addGap(19, 19, 19)
                    .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                        .addComponent(gamehubIcon, GroupLayout.PREFERRED_SIZE, 68, GroupLayout.PREFERRED_SIZE)
                        .addComponent(gamehubL, GroupLayout.PREFERRED_SIZE, 50, GroupLayout.PREFERRED_SIZE))
                    .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED)
                    .addComponent(signInL)
                    .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(userField, GroupLayout.PREFERRED_SIZE, 43, GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(passwordL, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(passwordField1, GroupLayout.PREFERRED_SIZE, 43, GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(rememberMeCheck)
                    .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED, 18, Short.MAX_VALUE)
                    .addComponent(passwordWarning, GroupLayout.PREFERRED_SIZE, 30, GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(backButton, GroupLayout.PREFERRED_SIZE, 50, GroupLayout.PREFERRED_SIZE)
                    .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(okButton, GroupLayout.PREFERRED_SIZE, 50, GroupLayout.PREFERRED_SIZE)
                    .addGap(28, 28, 28)
                    .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                        .addComponent(textAccount)
                        .addComponent(createAccountButton))
                    .addGap(21, 21, 21))
        );
        pack();
        setLocationRelativeTo(null);
    }
}
