package com.gamehub.ui.profile;
import com.gamehub.social.domain.Feed;

import com.gamehub.core.exception.NonExistObjectException;
import com.gamehub.core.exception.UyMeLlameAmiMismoException;
import com.gamehub.ui.AchievementCellRender;
import com.gamehub.ui.FriendsCellRender;
import com.gamehub.core.Manager;
import com.gamehub.social.domain.Achievement;
import com.gamehub.catalog.domain.Game;
import com.gamehub.social.domain.Post;
import com.gamehub.identity.domain.User;
import com.gamehub.core.utils.ImageFormatter;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.border.EtchedBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;

import static com.gamehub.core.utils.ImageFormatter.getIconFromFile;
import static com.gamehub.core.utils.ImageFormatter.upscaleIco;

/**
 * User profile interface.
 * Refactored to pure Java using MigLayout.
 */
public class ProfileGui extends JPanel {

    protected DefaultListModel<Post> feedListModel;
    protected DefaultListModel<Achievement> achievementDefaultListModel;
    protected DefaultListModel<User> friendDefaultListModel;

    private final User currentUser;
    private final Manager manager;
    protected User currentFriend;
    protected Post selectedPost;

    // UI Components
    private JLabel usernameNameLabel;
    private JLabel descriptionLabel;
    private JLabel profileImageL;
    private JList<Achievement> achievmentList;
    private JList<User> friendList;
    private JList<Post> feedList;
    private JLabel lastAchievementImage;
    private JLabel lastAchievementName;
    private JPanel lastPlayedPanel;
    private JLabel lastGameImage;
    private JTextPane lastGameInfo;
    private JLabel lastGameL;

    // Dialogs
    private JDialog modifyDialog;
    private JTextField modifyNameField;
    private JTextField modifyDescriptionField;
    private JLabel imageChosen;
    
    private JDialog addFriendDialog;
    private JTextField addFriendField;
    
    private JDialog postDialog;
    private JTextPane postField;

    private JPopupMenu deletePostPopup;
    private JPopupMenu deleteFriendPopup;

    public ProfileGui(Manager manager, User user) {
        this.manager = manager;
        this.currentUser = user;
        
        achievementDefaultListModel = new DefaultListModel<>();
        feedListModel = new DefaultListModel<>();
        friendDefaultListModel = new DefaultListModel<>();
        
        initComponents();
        initDialogs();
        
        updateProfile(manager);
    }

    public void updateProfile(Manager manager) {
        usernameNameLabel.setText(currentUser.getNickname().isEmpty() ? currentUser.getName() : currentUser.getNickname());
        descriptionLabel.setText(currentUser.getDescription());

        Icon profileIcon = currentUser.getProfileImage();
        if (profileIcon != null) {
            profileImageL.setIcon(upscaleIco(profileIcon, 180, 160));
        }

        achievementDefaultListModel.clear();
        manager.verifyAchievements();
        for (Achievement achievement : currentUser.getMyAchievements()) {
            achievementDefaultListModel.addElement(achievement);
        }

        feedListModel.clear();
        for (Post activity : currentUser.getFeed().getPosts()) {
            feedListModel.addElement(activity);
        }

        friendDefaultListModel.clear();
        for (User user : manager.getUsers()) {
            if (currentUser.searchFriend(user.getName())) {
                friendDefaultListModel.addElement(user);
            }
        }

        if (!achievementDefaultListModel.isEmpty()) {
            Achievement last = achievementDefaultListModel.lastElement();
            lastAchievementImage.setIcon(last.getIcon());
            lastAchievementName.setText(last.getName());
        }

        try {
            Game game = currentUser.getLastPlayed();
            if (game != null) {
                lastGameInfo.setText(game.getDescription());
                lastGameL.setText(game.getTitle());
                lastGameImage.setIcon(upscaleIco(game.getHeader(), 200, 120));
            }
        } catch (Exception e) {
            // No last played game
        }
    }

    private void initComponents() {
        setLayout(new MigLayout("fill, insets 20", "[grow]", "[grow]"));

        JPanel mainPanel = new JPanel(new MigLayout("fillx, wrap 2", "[grow][300:300:300]", "[]20[]20[]"));
        mainPanel.setBorder(new LineBorder(new Color(0,0,0,32), 1));

        // HEADER SECTION
        JPanel headerPanel = new JPanel(new MigLayout("insets 0", "[180:180:180][grow]", "[160:160:160]"));
        profileImageL = new JLabel(new ImageIcon(getClass().getResource("/com/gamehub/images/headers/defaultProfilePic.jpg")));
        profileImageL.setBorder(new LineBorder(new Color(0x1a99eb), 3));
        
        JPanel namePanel = new JPanel(new MigLayout("insets 10", "[grow]", "[]5[]"));
        usernameNameLabel = new JLabel("Username");
        usernameNameLabel.setFont(new Font("Inter", Font.BOLD, 24));
        
        descriptionLabel = new JLabel("No profile description provided.");
        descriptionLabel.setFont(new Font("JetBrains Mono", Font.PLAIN, 13));
        descriptionLabel.setForeground(Color.GRAY);
        
        JButton modifyBtn = new JButton("Modify Profile");
        modifyBtn.addActionListener(e -> showModifyDialog());
        
        namePanel.add(usernameNameLabel, "split 2");
        namePanel.add(modifyBtn, "right, wrap");
        namePanel.add(descriptionLabel, "growx");
        
        headerPanel.add(profileImageL, "growy");
        headerPanel.add(namePanel, "grow");

        // BADGE SECTION (Top Right)
        JPanel badgePanel = new JPanel(new MigLayout("insets 10", "[72:72:72][grow]", "[]"));
        badgePanel.setBorder(new TitledBorder("Latest Achievement"));
        lastAchievementImage = new JLabel();
        lastAchievementName = new JLabel("None");
        lastAchievementName.setFont(new Font("Inter", Font.BOLD, 14));
        badgePanel.add(lastAchievementImage, "width 72!, height 56!");
        badgePanel.add(lastAchievementName, "growx");

        // MIDDLE SECTION: Last Played & Achievements List
        lastPlayedPanel = new JPanel(new MigLayout("fillx", "[200:200:200][grow]", "[]"));
        lastPlayedPanel.setBorder(new TitledBorder("Last Played"));
        lastGameImage = new JLabel();
        lastGameImage.setBorder(new EtchedBorder());
        lastGameL = new JLabel("No games played yet");
        lastGameL.setFont(new Font("Inter", Font.BOLD, 16));
        lastGameInfo = new JTextPane();
        lastGameInfo.setEditable(false);
        lastGameInfo.setOpaque(false);
        
        lastPlayedPanel.add(lastGameImage, "width 200!, height 120!, spany 2");
        lastPlayedPanel.add(lastGameL, "growx, wrap");
        lastPlayedPanel.add(lastGameInfo, "growx, growy");

        JPanel achievementsListPanel = new JPanel(new MigLayout("fill", "[grow]", "[][grow]"));
        achievementsListPanel.add(new JLabel("All Badges"), "wrap");
        achievmentList = new JList<>(achievementDefaultListModel);
        achievmentList.setCellRenderer(new AchievementCellRender());
        achievementsListPanel.add(new JScrollPane(achievmentList), "grow");

        // BOTTOM SECTION: Feed & Friends
        JPanel feedPanel = new JPanel(new MigLayout("fill", "[grow]", "[][grow]"));
        JButton postBtn = new JButton("Create Post");
        postBtn.addActionListener(e -> postDialog.setVisible(true));
        feedPanel.add(new JLabel("Activity Feed"), "split 2");
        feedPanel.add(postBtn, "right, wrap");
        
        feedList = new JList<>(feedListModel);
        feedList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON3) {
                    selectedPost = feedList.getSelectedValue();
                    if (selectedPost != null) deletePostPopup.show(feedList, e.getX(), e.getY());
                }
            }
        });
        feedPanel.add(new JScrollPane(feedList), "grow");

        JPanel friendsPanel = new JPanel(new MigLayout("fill", "[grow]", "[][grow]"));
        JButton addFriendBtn = new JButton("Add Friend");
        addFriendBtn.addActionListener(e -> addFriendDialog.setVisible(true));
        friendsPanel.add(new JLabel("Friends"), "split 2");
        friendsPanel.add(addFriendBtn, "right, wrap");
        
        friendList = new JList<>(friendDefaultListModel);
        friendList.setCellRenderer(new FriendsCellRender());
        friendList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON3) {
                    currentFriend = friendList.getSelectedValue();
                    if (currentFriend != null) deleteFriendPopup.show(friendList, e.getX(), e.getY());
                }
            }
        });
        friendsPanel.add(new JScrollPane(friendList), "grow");

        // Assembly
        mainPanel.add(headerPanel, "growx");
        mainPanel.add(badgePanel, "grow, wrap");
        mainPanel.add(lastPlayedPanel, "growx");
        mainPanel.add(achievementsListPanel, "grow, wrap");
        mainPanel.add(feedPanel, "grow");
        mainPanel.add(friendsPanel, "grow");

        add(new JScrollPane(mainPanel), "grow");
    }

    private void initDialogs() {
        // Modify Dialog
        modifyDialog = new JDialog((Frame)null, "Modify Profile", true);
        modifyDialog.setLayout(new MigLayout("wrap 2, insets 20", "[][grow]"));
        modifyNameField = new JTextField(20);
        modifyDescriptionField = new JTextField(20);
        imageChosen = new JLabel();
        JButton searchImg = new JButton("Change Image...");
        searchImg.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(modifyDialog) == JFileChooser.APPROVE_OPTION) {
                imageChosen.setIcon(getIconFromFile(fc.getSelectedFile()));
            }
        });
        
        modifyDialog.add(new JLabel("Display Name:"));
        modifyDialog.add(modifyNameField, "growx");
        modifyDialog.add(new JLabel("Description:"));
        modifyDialog.add(modifyDescriptionField, "growx");
        modifyDialog.add(searchImg, "span 2, growx");
        
        JButton apply = new JButton("Apply Changes");
        apply.addActionListener(e -> {
            currentUser.setNickname(modifyNameField.getText());
            currentUser.setDescription(modifyDescriptionField.getText());
            if (imageChosen.getIcon() != null) currentUser.setProfileImage(imageChosen.getIcon());
            modifyDialog.setVisible(false);
            updateProfile(manager);
        });
        modifyDialog.add(apply, "span 2, right");
        modifyDialog.pack();

        // Add Friend Dialog
        addFriendDialog = new JDialog((Frame)null, "Add Friend", true);
        addFriendDialog.setLayout(new MigLayout("insets 20", "[grow][]"));
        addFriendField = new JTextField(20);
        JButton addBtn = new JButton("Add");
        addBtn.addActionListener(e -> {
            try {
                currentUser.addFriend(addFriendField.getText());
                updateProfile(manager);
                addFriendDialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(addFriendDialog, ex.getMessage());
            }
        });
        addFriendDialog.add(new JLabel("Enter Username:"), "wrap");
        addFriendDialog.add(addFriendField, "growx");
        addFriendDialog.add(addBtn);
        addFriendDialog.pack();

        // Post Dialog
        postDialog = new JDialog((Frame)null, "New Post", true);
        postDialog.setLayout(new MigLayout("insets 20", "[grow]"));
        postField = new JTextPane();
        JButton sendBtn = new JButton("Post");
        sendBtn.addActionListener(e -> {
            currentUser.createPost(postField.getText());
            updateProfile(manager);
            postDialog.dispose();
        });
        postDialog.add(new JScrollPane(postField), "width 400:400:400, height 150:150:150, wrap");
        postDialog.add(sendBtn, "right");
        postDialog.pack();

        // Popups
        deletePostPopup = new JPopupMenu();
        JMenuItem delPost = new JMenuItem("Delete Post");
        delPost.addActionListener(e -> {
            currentUser.getFeed().deletePost(selectedPost);
            updateProfile(manager);
        });
        deletePostPopup.add(delPost);

        deleteFriendPopup = new JPopupMenu();
        JMenuItem delFriend = new JMenuItem("Remove Friend");
        delFriend.addActionListener(e -> {
            currentUser.deleteFriend(currentFriend.getName());
            updateProfile(manager);
        });
        deleteFriendPopup.add(delFriend);
    }

    private void showModifyDialog() {
        modifyNameField.setText(currentUser.getNickname());
        modifyDescriptionField.setText(currentUser.getDescription());
        modifyDialog.setLocationRelativeTo(this);
        modifyDialog.setVisible(true);
    }
}
