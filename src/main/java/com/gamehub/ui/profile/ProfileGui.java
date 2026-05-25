package com.gamehub.ui.profile;

import com.gamehub.core.ApplicationContext;
import com.gamehub.core.utils.ImageFormatter;
import com.gamehub.core.utils.ResourceManager;
import com.gamehub.catalog.domain.Game;
import com.gamehub.social.domain.Achievement;
import com.gamehub.social.domain.Post;
import com.gamehub.identity.domain.User;
import com.gamehub.ui.MainGUI;
import com.gamehub.ui.AchievementCellRender;
import com.gamehub.ui.FriendsCellRender;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;

import static com.gamehub.core.utils.ImageFormatter.getIconFromFile;
import static com.gamehub.core.utils.ImageFormatter.upscaleIco;

/**
 * Modernized Social Profile interface.
 * High-quality social interaction dialogs and explicit feedback.
 */
public class ProfileGui extends JPanel {

    protected DefaultListModel<Post> feedListModel;
    protected DefaultListModel<Achievement> achievementDefaultListModel;
    protected DefaultListModel<User> friendDefaultListModel;

    private final User currentUser;
    private final ApplicationContext context;
    private final MainGUI mainGUI;
    protected User currentFriend;
    protected Post selectedPost;

    // UI Components
    private JLabel usernameLabel;
    private JLabel descriptionLabel;
    private JLabel avatarLabel;
    private JList<Achievement> achievementList;
    private JList<User> friendList;
    private JList<Post> feedList;
    
    private JLabel lastAchievementIcon;
    private JLabel lastAchievementTitle;
    
    private JLabel lastGameHeader;
    private JLabel lastGameTitle;
    private JTextArea lastGameDesc;

    // Dialogs
    private JDialog modifyDialog;
    private JDialog addFriendDialog;
    private JDialog postDialog;
    private JPopupMenu deletePostPopup;
    private JPopupMenu deleteFriendPopup;

    public ProfileGui(ApplicationContext context, User user, MainGUI mainGUI) {
        this.context = context;
        this.currentUser = user;
        this.mainGUI = mainGUI;

        feedListModel = new DefaultListModel<>();
        achievementDefaultListModel = new DefaultListModel<>();
        friendDefaultListModel = new DefaultListModel<>();

        setupPanel();
        initComponents();
        initDialogs();
        updateProfile();
    }

    private void setupPanel() {
        setOpaque(true);
        setBackground(new Color(30, 35, 43));
        setLayout(new MigLayout("fill, insets 30, gap 20", "[grow 70][300:300:300]", "[grow]"));
    }

    public void updateProfile() {
        if (currentUser == null) return;

        usernameLabel.setText(currentUser.getNickname() == null || currentUser.getNickname().isEmpty() ? 
                             currentUser.getName().toUpperCase() : currentUser.getNickname().toUpperCase());
        descriptionLabel.setText(currentUser.getDescription() != null && !currentUser.getDescription().isEmpty() ? 
                               currentUser.getDescription() : "No description provided.");

        if (currentUser.getProfileImage() != null) {
            avatarLabel.setIcon(ImageFormatter.makeCircularIcon(currentUser.getProfileImage(), 164));
        } else {
            avatarLabel.setIcon(ImageFormatter.makeCircularIcon(ResourceManager.loadHeader("defaultProfilePic.jpg"), 164));
        }

        achievementDefaultListModel.clear();
        context.getAchievementService().verifyUserAchievements(currentUser);
        currentUser.getMyAchievements().forEach(achievementDefaultListModel::addElement);

        feedListModel.clear();
        currentUser.getFeed().getPosts().forEach(feedListModel::addElement);

        friendDefaultListModel.clear();
        context.getAuthService().getAllUsers().stream()
                .filter(u -> currentUser.searchFriend(u.getName()))
                .forEach(friendDefaultListModel::addElement);

        if (!achievementDefaultListModel.isEmpty()) {
            Achievement last = achievementDefaultListModel.get(achievementDefaultListModel.size() - 1);
            lastAchievementIcon.setIcon(last.getIcon());
            lastAchievementTitle.setText(last.getName());
        }

        Game lastGame = currentUser.getLastPlayed();
        if (lastGame != null) {
            lastGameTitle.setText(lastGame.getTitle().toUpperCase());
            lastGameDesc.setText(lastGame.getDescription());
            if (lastGame.getHeader() != null) {
                lastGameHeader.setIcon(upscaleIco(lastGame.getHeader(), 240, 135));
            }
        }
    }

    private void initComponents() {
        JPanel leftCol = new JPanel(new MigLayout("fillx, insets 0, gapy 25", "[grow]", "[] [] []"));
        leftCol.setOpaque(false);

        // 1. Hero Header
        JPanel heroHeader = new JPanel(new MigLayout("fill, insets 0", "[180:180:180]20[grow]", "fill"));
        heroHeader.setOpaque(false);
        
        avatarLabel = new JLabel(ResourceManager.loadHeader("defaultProfilePic.jpg"));
        avatarLabel.setBorder(new LineBorder(new Color(58, 74, 93), 4));
        
        JPanel infoPanel = new JPanel(new MigLayout("insets 0, gapy 5", "[grow]", "[] [] [grow] []"));
        infoPanel.setOpaque(false);
        
        usernameLabel = new JLabel("USERNAME");
        usernameLabel.setFont(new Font("Inter", Font.BOLD, 32));
        usernameLabel.setForeground(Color.WHITE);
        
        descriptionLabel = new JLabel("User description goes here...");
        descriptionLabel.setFont(new Font("Inter", Font.PLAIN, 14));
        descriptionLabel.setForeground(new Color(143, 152, 160));

        JButton editBtn = createActionButton("Edit Profile");
        editBtn.addActionListener(e -> showModifyDialog());

        infoPanel.add(usernameLabel, "wrap");
        infoPanel.add(descriptionLabel, "wrap");
        infoPanel.add(new JLabel(), "growy, push, wrap");
        infoPanel.add(editBtn, "w 120:120:120");

        heroHeader.add(avatarLabel, "h 164:164:164");
        heroHeader.add(infoPanel, "grow");

        // 2. Recent Activity Card
        JPanel recentPanel = createCardPanel("RECENT ACTIVITY");
        lastGameHeader = new JLabel();
        lastGameHeader.setBackground(new Color(0, 0, 0, 50));
        lastGameHeader.setOpaque(true);
        
        lastGameTitle = new JLabel("NO RECENT GAMES");
        lastGameTitle.setFont(new Font("Inter", Font.BOLD, 16));
        lastGameTitle.setForeground(Color.WHITE);
        
        lastGameDesc = new JTextArea("Launch a game from your library to see it here.");
        lastGameDesc.setFont(new Font("Inter", Font.PLAIN, 12));
        lastGameDesc.setForeground(new Color(172, 178, 184));
        lastGameDesc.setOpaque(false);
        lastGameDesc.setEditable(false);
        lastGameDesc.setLineWrap(true);
        lastGameDesc.setWrapStyleWord(true);

        recentPanel.add(lastGameHeader, "w 240:240:240, h 135:135:135, spany 2");
        recentPanel.add(lastGameTitle, "growx, wrap");
        recentPanel.add(lastGameDesc, "grow, pushy");

        // 3. Activity Feed
        JPanel feedPanel = createCardPanel("ACTIVITY FEED");
        JButton postBtn = createActionButton("Create Post");
        postBtn.addActionListener(e -> postDialog.setVisible(true));
        
        feedList = new JList<>(feedListModel);
        feedList.setBackground(new Color(22, 32, 45));
        feedList.setForeground(Color.WHITE);
        
        feedPanel.add(new JLabel("What's on your mind?"), "split 2, growx");
        feedPanel.add(postBtn, "right, wrap 10");
        feedPanel.add(new JScrollPane(feedList), "grow, span, h 150:200:300");

        leftCol.add(heroHeader, "growx, wrap");
        leftCol.add(recentPanel, "growx, wrap");
        leftCol.add(feedPanel, "growx, wrap");

        // --- RIGHT COLUMN ---
        JPanel rightCol = new JPanel(new MigLayout("fillx, insets 0, gapy 20", "[grow]", "[] [] []"));
        rightCol.setOpaque(false);

        // 1. Badge Spotlight
        JPanel badgeCard = createCardPanel("LATEST BADGE");
        lastAchievementIcon = new JLabel();
        lastAchievementTitle = new JLabel("Beginner");
        lastAchievementTitle.setFont(new Font("Inter", Font.BOLD, 14));
        lastAchievementTitle.setForeground(new Color(103, 193, 245));
        
        badgeCard.add(lastAchievementIcon, "w 64:64:64, h 64:64:64");
        badgeCard.add(lastAchievementTitle, "center, growx");

        // 2. Unlocked Achievements List
        JPanel achievementsCard = createCardPanel("UNLOCKED ACHIEVEMENTS");
        achievementList = new JList<>(achievementDefaultListModel);
        achievementList.setCellRenderer(new AchievementCellRender());
        achievementList.setBackground(new Color(22, 32, 45));
        JScrollPane scrollAchievements = new JScrollPane(achievementList);
        scrollAchievements.setBorder(null);
        achievementsCard.add(scrollAchievements, "grow, h 150:150:300");

        // 3. Friends List
        JPanel friendsCard = createCardPanel("FRIENDS");
        JButton addFriendBtn = createActionButton("Add Friend");
        addFriendBtn.addActionListener(e -> addFriendDialog.setVisible(true));
        
        friendList = new JList<>(friendDefaultListModel);
        friendList.setCellRenderer(new FriendsCellRender());
        friendList.setBackground(new Color(22, 32, 45));
        
        friendsCard.add(addFriendBtn, "growx, wrap 10");
        friendsCard.add(new JScrollPane(friendList), "grow, h 250:300:1000");

        rightCol.add(badgeCard, "growx, wrap");
        rightCol.add(achievementsCard, "growx, wrap");
        rightCol.add(friendsCard, "grow, pushy");

        add(leftCol, "grow");
        add(rightCol, "grow");
    }

    private JPanel createCardPanel(String title) {
        JPanel panel = new JPanel(new MigLayout("fillx, insets 15", "[][]", "[]10[]"));
        panel.setBackground(new Color(27, 40, 56));
        panel.setBorder(new LineBorder(new Color(42, 71, 94), 1));
        
        JLabel titleL = new JLabel(title);
        titleL.setFont(new Font("Inter", Font.BOLD, 11));
        titleL.setForeground(new Color(103, 193, 245));
        panel.add(titleL, "span, wrap");
        
        return panel;
    }

    private JButton createActionButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(61, 68, 80));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Inter", Font.BOLD, 12));
        btn.setBorder(new EmptyBorder(5, 10, 5, 10));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void initDialogs() {
        deletePostPopup = new JPopupMenu();
        JMenuItem delPost = new JMenuItem("Delete Post");
        delPost.addActionListener(e -> {
            if (selectedPost != null) {
                currentUser.getFeed().getPosts().remove(selectedPost);
                updateProfile();
            }
        });
        deletePostPopup.add(delPost);

        deleteFriendPopup = new JPopupMenu();
        JMenuItem delFriend = new JMenuItem("Unfriend");
        delFriend.addActionListener(e -> {
            if (currentFriend != null) {
                currentUser.deleteFriend(currentFriend.getName());
                updateProfile();
            }
        });
        deleteFriendPopup.add(delFriend);

        setupPostDialog();
        setupAddFriendDialog();
        setupModifyDialog();
    }

    private void setupPostDialog() {
        postDialog = new JDialog((Frame)null, "Post Activity", true);
        postDialog.getContentPane().setBackground(new Color(27, 40, 56));
        postDialog.setLayout(new MigLayout("fill, insets 20", "[grow]", "[]15[]15[]"));

        JLabel title = new JLabel("CREATE NEW POST");
        title.setFont(new Font("Inter", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JTextArea field = new JTextArea(5, 30);
        field.setFont(new Font("Inter", Font.PLAIN, 14));
        field.setBackground(new Color(30, 35, 43));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setLineWrap(true);
        field.setWrapStyleWord(true);
        field.setBorder(new LineBorder(new Color(42, 71, 94), 1));

        JButton send = createActionButton("Share with Friends");
        send.setBackground(new Color(103, 193, 245));
        send.setForeground(new Color(23, 26, 33));
        send.addActionListener(e -> {
            String content = field.getText().trim();
            if (!content.isEmpty()) {
                currentUser.createPost(content);
                updateProfile();
                postDialog.dispose();
            }
        });

        postDialog.add(title, "wrap");
        postDialog.add(new JScrollPane(field), "grow, h 120!, wrap");
        postDialog.add(send, "right");
        postDialog.pack();
        postDialog.setLocationRelativeTo(this);
    }

    private void setupAddFriendDialog() {
        addFriendDialog = new JDialog((Frame)null, "Find Friends", true);
        addFriendDialog.getContentPane().setBackground(new Color(27, 40, 56));
        addFriendDialog.setLayout(new MigLayout("fillx, insets 25", "[grow][]", "[]15[]10[]"));

        JLabel title = new JLabel("ADD A FRIEND");
        title.setFont(new Font("Inter", Font.BOLD, 16));
        title.setForeground(Color.WHITE);

        JTextField friendField = new JTextField();
        styleDialogField(friendField);
        
        JLabel feedbackLabel = new JLabel(" ");
        feedbackLabel.setFont(new Font("Inter", Font.ITALIC, 11));

        JButton addBtn = createActionButton("Send Request");
        addBtn.setBackground(new Color(103, 193, 245));
        addBtn.setForeground(new Color(23, 26, 33));
        
        addBtn.addActionListener(e -> {
            String targetName = friendField.getText().trim();
            if (targetName.isEmpty()) return;

            context.getAuthService().findByName(targetName).ifPresentOrElse(
                targetUser -> {
                    try {
                        currentUser.addFriend(targetUser.getName());
                        feedbackLabel.setForeground(new Color(103, 193, 245));
                        feedbackLabel.setText("Friend added successfully!");
                        updateProfile();
                        Timer timer = new Timer(1500, evt -> addFriendDialog.dispose());
                        timer.setRepeats(false);
                        timer.start();
                    } catch (Exception ex) {
                        feedbackLabel.setForeground(new Color(195, 62, 62));
                        feedbackLabel.setText(ex.getMessage());
                    }
                },
                () -> {
                    feedbackLabel.setForeground(new Color(195, 62, 62));
                    feedbackLabel.setText("User '" + targetName + "' not found.");
                }
            );
        });

        addFriendDialog.add(title, "span 2, wrap");
        addFriendDialog.add(new JLabel("Enter account name:"), "span 2, wrap 5");
        addFriendDialog.add(friendField, "growx");
        addFriendDialog.add(addBtn, "wrap");
        addFriendDialog.add(feedbackLabel, "span 2, center");
        
        addFriendDialog.pack();
        addFriendDialog.setLocationRelativeTo(this);
    }

    private void setupModifyDialog() {
        modifyDialog = new JDialog((Frame)null, "Profile Settings", true);
        modifyDialog.getContentPane().setBackground(new Color(27, 40, 56));
        modifyDialog.setLayout(new MigLayout("fillx, insets 25, gapy 15", "[right][grow]", "[] [] [] [] []"));

        JLabel title = new JLabel("EDIT PROFILE");
        title.setFont(new Font("Inter", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        JTextField nickField = new JTextField(20);
        styleDialogField(nickField);
        
        JTextField descField = new JTextField(20);
        styleDialogField(descField);

        JLabel previewLabel = new JLabel();
        previewLabel.setBorder(new LineBorder(new Color(58, 74, 93), 2));
        previewLabel.setPreferredSize(new Dimension(80, 80));

        JButton uploadBtn = createActionButton("Upload New Image...");
        uploadBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(modifyDialog) == JFileChooser.APPROVE_OPTION) {
                Icon icon = getIconFromFile(fc.getSelectedFile());
                if (icon != null) {
                    previewLabel.setIcon(ImageFormatter.makeCircularIcon(icon, 80));
                }
            }
        });

        JButton saveBtn = createActionButton("Save Changes");
        saveBtn.setBackground(new Color(103, 193, 245));
        saveBtn.setForeground(new Color(23, 26, 33));
        saveBtn.addActionListener(e -> {
            currentUser.setNickname(nickField.getText());
            currentUser.setDescription(descField.getText());
            if (previewLabel.getIcon() != null) {
                currentUser.setProfileImage(previewLabel.getIcon());
            }
            updateProfile();
            if (mainGUI != null) {
                mainGUI.updateTopBar();
            }
            modifyDialog.dispose();
        });

        modifyDialog.add(title, "span 2, center, wrap 10");
        modifyDialog.add(new JLabel("Nickname:"), "gapright 10");
        modifyDialog.add(nickField, "growx, wrap");
        modifyDialog.add(new JLabel("Summary:"), "gapright 10");
        modifyDialog.add(descField, "growx, wrap");
        modifyDialog.add(new JLabel("Avatar:"), "gapright 10, top");
        modifyDialog.add(previewLabel, "split 2");
        modifyDialog.add(uploadBtn, "bottom, gapleft 10, wrap 20");
        modifyDialog.add(saveBtn, "span 2, center, w 150!");

        modifyDialog.pack();
    }

    private void styleDialogField(JTextField field) {
        field.setBackground(new Color(30, 35, 43));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(42, 71, 94), 1),
            new EmptyBorder(5, 5, 5, 5)
        ));
    }

    private void showModifyDialog() {
        modifyDialog.setLocationRelativeTo(this);
        modifyDialog.setVisible(true);
    }
}
