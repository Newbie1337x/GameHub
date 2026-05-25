package com.gamehub.ui;

import com.gamehub.core.ApplicationContext;
import com.gamehub.identity.domain.User;
import com.gamehub.ui.auth.LoginGUI;
import com.gamehub.ui.library.LibraryGUI;
import com.gamehub.ui.profile.ProfileGui;
import com.gamehub.core.utils.ImageFormatter;
import com.gamehub.core.utils.ResourceManager;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Main application interface.
 * Decoupled from JFormDesigner and integrated with ApplicationContext.
 */
public class MainGUI extends JFrame {
    
    private final ProfileGui profileGUI;
    private final LibraryGUI libraryGUI;
    private final ApplicationContext context;
    private final User selectedUser;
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

    public MainGUI(ApplicationContext context, User selectedUser) {
        this.selectedUser = selectedUser;
        this.context = context;
        
        initComponents();
        
        libraryGUI = new LibraryGUI(context, selectedUser);
        profileGUI = new ProfileGui(context, selectedUser);

        container.add(libraryGUI, "Library");
        container.add(profileGUI, "Profile");
        userNameText.setText(selectedUser.getName());

        ImageIcon imageIcon = ResourceManager.loadIcon("/gamhub2.png");
        if (imageIcon != null) {
            this.setIconImage(imageIcon.getImage());
        }

        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(1024, 768);
        this.setLocationRelativeTo(null);
        
        if (selectedUser.getProfileImage() != null) {
            this.profileImage.setIcon(ImageFormatter.upscaleIco(
                selectedUser.getProfileImage(), 20, 20));
        }
    }

    private void libraryButtonMouseClicked(MouseEvent e) {
        ((CardLayout)container.getLayout()).show(container, "Library");
        libraryButton.setForeground(new Color(0x1a99eb));
        profileButton.setForeground(Color.white);
        active = false;
    }

    private void profileButtonMouseClicked(MouseEvent e) {
        profileGUI.updateProfile();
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

    private void changeAccountButtonMouseClicked() {
        context.getAuthService().update(selectedUser);
        context.saveState();
        this.dispose();
        new LoginGUI(context).setVisible(true);
    }

    private void thisWindowClosing() {
        context.getAuthService().update(selectedUser);
        context.saveState();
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

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                thisWindowClosing();
            }
        });
        var contentPane = getContentPane();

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

        userNameText.setForeground(new Color(0x1a99eb));
        userNameText.setFont(new Font("Inter", Font.BOLD, 12));
        userNameText.setBounds(95, 0, 86, 24);
        layeredPane1.add(userNameText, JLayeredPane.DEFAULT_LAYER);

        ImageIcon defaultThumb = ResourceManager.loadHeader("defaultProfilePicThumb.jpg");
        if (defaultThumb != null) profileImage.setIcon(defaultThumb);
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
        changeAccountButton.addActionListener(e -> changeAccountButtonMouseClicked());
        userNameOptions.add(changeAccountButton);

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
