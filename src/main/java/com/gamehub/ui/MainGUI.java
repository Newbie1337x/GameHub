package com.gamehub.ui;
import com.gamehub.ui.auth.LoginGUI;
import com.gamehub.ui.library.LibraryGUI;
import com.gamehub.ui.profile.ProfileGui;

import javax.swing.border.*;
import com.gamehub.core.Manager;
import com.gamehub.identity.domain.User;
import com.gamehub.core.utils.ImageFormatter;
import com.gamehub.core.storage.JsonUtil;

import java.awt.*;
import java.awt.event.*;
import java.util.Objects;
import javax.swing.*;

/**
 * Main application interface.
 * Refactored to pure Java (decoupled from JFormDesigner).
 */
public class MainGUI extends JFrame {
    
    private ProfileGui profileGUI;
    private LibraryGUI libraryGUI;
    private Manager manager;
    private User selectedUser;
    private boolean active = false; // False = Library / True = Profile

    // UI Components
    private JButton libraryButton;
    private JButton profileButton;
    private JPanel container;
    private JLayeredPane layeredPane1;
    private JLabel userNameText;
    private JLabel profileImage;
    private JButton userNameButton;
    private JPopupMenu userNameOptions;
    private JButton changeAccountButton;

    public MainGUI(Manager manager, User selectedUser) {
        this.selectedUser = selectedUser;
        this.manager = manager;
        
        initComponents();
        
        libraryGUI = new LibraryGUI(selectedUser);
        profileGUI = new ProfileGui(manager, selectedUser);

        container.add(libraryGUI, "Library");
        container.add(profileGUI, "Profile");
        userNameText.setText(selectedUser.getName());

        ImageIcon imageIcon = new ImageIcon("gamhub2.png");
        this.setIconImage(imageIcon.getImage());

        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(1024, 768);
        this.setLocationRelativeTo(null);
        
        if (selectedUser.getProfileImage() != null) {
            this.profileImage.setIcon(ImageFormatter.upscaleIco(
                selectedUser.getProfileImage(), profileImage.getWidth(), profileImage.getHeight()));
        }
    }

    private void libraryButtonMouseClicked(MouseEvent e) {
        ((CardLayout)container.getLayout()).show(container, "Library");
        libraryButton.setForeground(new Color(0x1a99eb));
        profileButton.setForeground(Color.white);
        active = false;
    }

    private void profileButtonMouseClicked(MouseEvent e) {
        profileGUI.updateProfile(manager);
        ((CardLayout)container.getLayout()).show(container, "Profile");
        profileButton.setForeground(new Color(0x1a99eb));
        libraryButton.setForeground(Color.white);
        active = true;
    }

    private void profileButtonMouseEntered(MouseEvent e) {
        if (!active) {
            profileButton.setForeground(Color.white);
        }
    }

    private void profileButtonMouseExited(MouseEvent e) {
        if (!active) {
            profileButton.setForeground(new Color(0xbbbbbb));
        }
    }

    private void libraryButtonMouseEntered(MouseEvent e) {
        if (active) {
            libraryButton.setForeground(Color.white);
        }
    }

    private void libraryButtonMouseExited(MouseEvent e) {
        if (active) {
            libraryButton.setForeground(new Color(0xbbbbbb));
        }
    }

    private void userNameButtonMouseClicked(MouseEvent e) {
        userNameOptions.show(e.getComponent(), e.getX(), e.getY());
    }

    private void changeAccountButtonMouseClicked(MouseEvent e) {
        manager.saveModifiedUser(selectedUser);
        this.dispose();
        LoginGUI login = new LoginGUI(manager);
        login.setVisible(true);
    }

    private void thisWindowClosing(WindowEvent e) {
        manager.saveModifiedUser(selectedUser);
        JsonUtil.guardar("manager.json", manager.toJson());
        manager.saveAllImages();
    }

    private void initComponents() {
        libraryButton = new JButton(" LIBRARY ");
        profileButton = new JButton(" PROFILE ");
        container = new JPanel(new CardLayout());
        layeredPane1 = new JLayeredPane();
        userNameText = new JLabel("userName");
        profileImage = new JLabel();
        userNameButton = new JButton();
        userNameOptions = new JPopupMenu();
        changeAccountButton = new JButton(" Change Account... ");

        // Window Setup
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                thisWindowClosing(e);
            }
        });
        var contentPane = getContentPane();

        // Components Configuration
        libraryButton.setFont(new Font("Inter", Font.BOLD, 18));
        libraryButton.setBorder(null);
        libraryButton.setContentAreaFilled(false);
        libraryButton.setForeground(new Color(0x1a99eb));
        libraryButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        libraryButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { libraryButtonMouseClicked(e); }
            @Override
            public void mouseEntered(MouseEvent e) { libraryButtonMouseEntered(e); }
            @Override
            public void mouseExited(MouseEvent e) { libraryButtonMouseExited(e); }
        });

        profileButton.setFont(new Font("Inter", Font.BOLD, 18));
        profileButton.setBorder(null);
        profileButton.setContentAreaFilled(false);
        profileButton.setForeground(Color.white);
        profileButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        profileButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { profileButtonMouseClicked(e); }
            @Override
            public void mouseEntered(MouseEvent e) { profileButtonMouseEntered(e); }
            @Override
            public void mouseExited(MouseEvent e) { profileButtonMouseExited(e); }
        });

        // User Panel
        userNameText.setForeground(new Color(0x1a99eb));
        userNameText.setFont(new Font("Inter", Font.BOLD, 12));
        userNameText.setBounds(95, 0, 86, 24);
        layeredPane1.add(userNameText, JLayeredPane.DEFAULT_LAYER);

        profileImage.setIcon(new ImageIcon(getClass().getResource("/com/gamehub/images/headers/defaultProfilePicThumb.jpg")));
        profileImage.setBounds(70, 2, 20, 20);
        layeredPane1.add(profileImage, JLayeredPane.DEFAULT_LAYER);

        userNameButton.setBorder(null);
        userNameButton.setContentAreaFilled(false);
        userNameButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        userNameButton.setBounds(65, 0, 100, 30);
        userNameButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { userNameButtonMouseClicked(e); }
        });
        layeredPane1.add(userNameButton, JLayeredPane.PALETTE_LAYER);

        changeAccountButton.setBorder(new MatteBorder(0, 1, 0, 1, new Color(0x1a99eb)));
        changeAccountButton.addActionListener(e -> changeAccountButtonMouseClicked(null));
        userNameOptions.add(changeAccountButton);

        // Main Layout
        contentPane.setLayout(new BorderLayout());
        
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        headerPanel.add(libraryButton);
        headerPanel.add(profileButton);
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(headerPanel, BorderLayout.WEST);
        topPanel.add(layeredPane1, BorderLayout.EAST);
        layeredPane1.setPreferredSize(new Dimension(200, 40));

        contentPane.add(topPanel, BorderLayout.NORTH);
        contentPane.add(container, BorderLayout.CENTER);
        
        pack();
    }
}
