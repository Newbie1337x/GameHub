package com.gamehub.ui;

import com.gamehub.core.ApplicationContext;
import com.gamehub.identity.domain.User;
import com.gamehub.ui.auth.LoginGUI;
import com.gamehub.ui.library.LibraryGUI;
import com.gamehub.ui.profile.ProfileGui;
import com.gamehub.core.utils.ImageFormatter;
import com.gamehub.core.utils.ResourceManager;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Main application interface (The Hub).
 * Professional responsive design using MigLayout.
 */
public class MainGUI extends JFrame {
    
    private final ProfileGui profileGUI;
    private final LibraryGUI libraryGUI;
    private final ApplicationContext context;
    private final User selectedUser;
    
    // UI State
    private String currentView = "Library";

    // UI Components
    private JPanel topBar;
    private JPanel contentArea;
    private JButton libraryNavBtn;
    private JButton profileNavBtn;
    private JLabel userLabel;
    private JLabel avatarLabel;
    private JPopupMenu userMenu;

    public MainGUI(ApplicationContext context, User selectedUser) {
        this.selectedUser = selectedUser;
        this.context = context;
        
        setupFrame();
        
        libraryGUI = new LibraryGUI(context, selectedUser);
        profileGUI = new ProfileGui(context, selectedUser, this);

        initComponents();
        
        showView("Library");
    }

    private void setupFrame() {
        setTitle("GameHub");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 700));
        setSize(1100, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(0x171a21)); // Darker background
        setIconImage(ResourceManager.loadIcon("/gamhub2.png").getImage());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                context.getAuthService().update(selectedUser);
                context.saveState();
            }
        });
    }

    private void initComponents() {
        setLayout(new MigLayout("fill, insets 0, gap 0", "[grow]", "[50:50:50][grow]"));

        // 1. TOP BAR
        topBar = new JPanel(new MigLayout("fill, insets 0 20 0 20", "[][][grow][right]", "fill"));
        topBar.setBackground(new Color(0x171a21));
        
        // Navigation Buttons
        libraryNavBtn = createNavButton("LIBRARY");
        profileNavBtn = createNavButton("PROFILE");
        
        libraryNavBtn.addActionListener(e -> showView("Library"));
        profileNavBtn.addActionListener(e -> showView("Profile"));

        // User Profile Section
        JPanel userPanel = new JPanel(new MigLayout("insets 0", "[][]", "fill"));
        userPanel.setOpaque(false);
        userPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        userLabel = new JLabel();
        userLabel.setFont(new Font("Inter", Font.BOLD, 13));
        userLabel.setForeground(new Color(0xc1dbf4));

        avatarLabel = new JLabel();
        
        initUserMenu();
        updateTopBar();

        userPanel.add(userLabel);
        userPanel.add(avatarLabel, "width 32!, height 32!");
        
        MouseAdapter menuTrigger = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                userMenu.show(userPanel, 0, userPanel.getHeight());
            }
        };
        userPanel.addMouseListener(menuTrigger);
        userLabel.addMouseListener(menuTrigger);
        avatarLabel.addMouseListener(menuTrigger);

        topBar.add(libraryNavBtn, "gapright 20");
        topBar.add(profileNavBtn, "gapright 20");
        topBar.add(new JLabel(), "growx"); // Spacer
        topBar.add(userPanel);

        // 2. CONTENT AREA
        contentArea = new JPanel(new CardLayout());
        contentArea.setOpaque(false);
        contentArea.add(libraryGUI, "Library");
        contentArea.add(profileGUI, "Profile");

        // Assembly
        add(topBar, "growx, wrap");
        add(contentArea, "grow");
    }

    private void initUserMenu() {
        userMenu = new JPopupMenu();
        JMenuItem changeAccount = new JMenuItem("Change Account...");
        changeAccount.addActionListener(e -> {
            context.getAuthService().update(selectedUser);
            context.saveState();
            this.dispose();
            new LoginGUI(context).setVisible(true);
        });
        
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> {
            context.getAuthService().update(selectedUser);
            context.saveState();
            System.exit(0);
        });

        userMenu.add(changeAccount);
        userMenu.addSeparator();
        userMenu.add(exit);
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Inter", Font.BOLD, 15));
        btn.setForeground(new Color(0xbbbbbb));
        btn.setContentAreaFilled(false);
        btn.setBorder(new EmptyBorder(0, 5, 0, 5));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!btn.getText().equalsIgnoreCase(currentView)) {
                    btn.setForeground(Color.WHITE);
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (!btn.getText().equalsIgnoreCase(currentView)) {
                    btn.setForeground(new Color(0xbbbbbb));
                }
            }
        });

        return btn;
    }

    private void showView(String viewName) {
        this.currentView = viewName;
        CardLayout cl = (CardLayout) contentArea.getLayout();
        cl.show(contentArea, viewName);
        
        // Update selection UI
        libraryNavBtn.setForeground(viewName.equals("Library") ? new Color(0x1a99eb) : new Color(0xbbbbbb));
        profileNavBtn.setForeground(viewName.equals("Profile") ? new Color(0x1a99eb) : new Color(0xbbbbbb));

        if (viewName.equals("Profile")) {
            profileGUI.updateProfile();
        }
    }

    public void updateTopBar() {
        String displayName = selectedUser.getNickname();
        if (displayName == null || displayName.isEmpty()) {
            displayName = selectedUser.getName();
        }
        userLabel.setText(displayName.toUpperCase());
        updateAvatar();
    }

    public void updateAvatar() {
        if (selectedUser.getProfileImage() != null) {
            avatarLabel.setIcon(ImageFormatter.makeCircularIcon(selectedUser.getProfileImage(), 32));
        } else {
            avatarLabel.setIcon(ImageFormatter.makeCircularIcon(ResourceManager.loadHeader("defaultProfilePicThumb.jpg"), 32));
        }
    }
}
