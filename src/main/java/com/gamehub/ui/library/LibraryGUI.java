package com.gamehub.ui.library;

import com.gamehub.catalog.domain.Game;
import com.gamehub.core.ApplicationContext;
import com.gamehub.core.exception.DuplicateElementException;
import com.gamehub.core.utils.ResourceManager;
import com.gamehub.core.utils.ImageFormatter;
import com.gamehub.ui.GameCellRender;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.ListSelectionEvent;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Cinematic Game Library interface.
 * Implements a high-quality responsive design with Steam-inspired aesthetics.
 * Refactored for maximum stability and predictable rendering.
 */
public class LibraryGUI extends JPanel {

    protected final DefaultListModel<Game> gamesListModel = new DefaultListModel<>();
    protected final ApplicationContext context;
    protected final com.gamehub.identity.domain.User user;
    protected Game selectedGame;

    // UI Components
    private JList<Game> gamesList;
    private JButton playButton;
    private JLabel lastPlayedLabel;
    private JLabel genreLabel;
    private JLabel platformLabel;
    private JLabel releaseLabel;
    private JTextArea descriptionArea;
    
    private JPanel rightPanel;
    private JPanel headerContainer;
    private JLabel gameTitleOverlay;
    
    private JButton addGameButton;
    private JButton sortButton;
    private JPopupMenu listPopup;
    private JPopupMenu sortMenu;

    public LibraryGUI(ApplicationContext context, com.gamehub.identity.domain.User user) {
        this.context = context;
        this.user = user;
        
        setupPanel();
        initComponents();
        
        gamesList.setModel(gamesListModel);
        gamesList.setCellRenderer(new GameCellRender());

        refreshList();
    }

    private void setupPanel() {
        setOpaque(true);
        setBackground(new Color(23, 26, 33));
        // Strict sidebar vs content split
        setLayout(new MigLayout("fill, insets 0, gap 0", "[280:280:280]0[grow, fill]", "[grow]"));
    }

    public void addGame(Game game) {
        try {
            context.getLibraryService().addGame(user, game);
            refreshList();
        } catch (DuplicateElementException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateInfo() {
        if (selectedGame != null) {
            gameTitleOverlay.setText(selectedGame.getTitle().toUpperCase());
            lastPlayedLabel.setText(selectedGame.getLastTime() != null ? selectedGame.getLastTimeFormatted() : "NEVER PLAYED");
            genreLabel.setText(selectedGame.getGenre() != null ? selectedGame.getGenre().toString().toUpperCase() : "UNKNOWN");
            platformLabel.setText(selectedGame.getPlatform().toUpperCase());
            releaseLabel.setText(selectedGame.getReleaseDate() != null ? selectedGame.getReleaseDate() : "UNKNOWN");
            descriptionArea.setText(selectedGame.getDescription());
            
            headerContainer.repaint();
            rightPanel.revalidate();
            rightPanel.repaint();
        }
    }

    private void playButtonMouseClicked() {
        if (selectedGame != null) {
            context.getLibraryService().launchGame(user, selectedGame);
            updateInfo();
        }
    }

    private void selectedGameChanged(ListSelectionEvent e) {
        if (!e.getValueIsAdjusting()) {
            selectedGame = gamesList.getSelectedValue();
            updateInfo();
        }
    }

    private void gamesListRightClick(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON3) {
            int index = gamesList.locationToIndex(e.getPoint());
            if (index != -1) {
                gamesList.setSelectedIndex(index);
                selectedGame = gamesList.getSelectedValue();
                listPopup.show(e.getComponent(), e.getX(), e.getY());
            }
        }
    }

    private void initComponents() {
        // --- LEFT SIDEBAR ---
        JPanel sidebar = new JPanel(new BorderLayout(0, 10));
        sidebar.setBorder(new EmptyBorder(10, 15, 10, 15));
        sidebar.setBackground(new Color(30, 35, 43));
        
        sortButton = new JButton("ALL GAMES ▾");
        styleSidebarButton(sortButton);
        sortButton.addActionListener(e -> sortMenu.show(sortButton, 0, sortButton.getHeight()));
        sortButton.setPreferredSize(new Dimension(0, 30));
        
        gamesList = new JList<>();
        gamesList.setOpaque(false);
        gamesList.addListSelectionListener(this::selectedGameChanged);
        gamesList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { gamesListRightClick(e); }
        });
        
        JScrollPane scrollList = new JScrollPane(gamesList);
        scrollList.setBorder(null);
        scrollList.setOpaque(false);
        scrollList.getViewport().setOpaque(false);
        scrollList.setMinimumSize(new Dimension(0, 0));
        
        addGameButton = new JButton("+ ADD A GAME");
        styleSidebarButton(addGameButton);
        addGameButton.addActionListener(e -> new GameGUI(context, this).setVisible(true));
        addGameButton.setPreferredSize(new Dimension(0, 35));

        sidebar.add(sortButton, BorderLayout.NORTH);
        sidebar.add(scrollList, BorderLayout.CENTER);
        sidebar.add(addGameButton, BorderLayout.SOUTH);

        // --- RIGHT CONTENT AREA ---
        rightPanel = new JPanel(new MigLayout("fill, insets 0", "[grow, fill]", "[350:350:350][120:120:120][grow]"));
        rightPanel.setOpaque(false);

        // 1. Cinematic Header
        gameTitleOverlay = new JLabel("SELECT A GAME");
        gameTitleOverlay.setFont(new Font("Inter", Font.BOLD, 48));
        gameTitleOverlay.setForeground(Color.WHITE);

        headerContainer = new JPanel(new MigLayout("fill, insets 0 30 30 30", "[grow]", "[grow][]")) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (selectedGame != null && selectedGame.getHeader() != null) {
                    Image img = ((ImageIcon) selectedGame.getHeader()).getImage();
                    g2d.drawImage(img, 0, 0, getWidth(), getHeight(), this);
                }
                
                ImageIcon shadowIcon = ResourceManager.loadHeader("shadow.png");
                if (shadowIcon != null) {
                    g2d.drawImage(shadowIcon.getImage(), 0, 0, getWidth(), getHeight(), this);
                }
                
                g2d.dispose();
            }
        };
        headerContainer.setBackground(Color.BLACK);
        headerContainer.add(gameTitleOverlay, "south");

        // 2. Action Bar
        JPanel actionBar = new JPanel(new MigLayout("fillx, insets 20 30 20 30", "[200:200:200][grow]", "fill"));
        actionBar.setBackground(new Color(42, 71, 94, 200));
        
        playButton = new JButton("PLAY");
        playButton.setFont(new Font("Inter", Font.BOLD, 28));
        playButton.setBackground(new Color(90, 156, 40)); 
        playButton.setForeground(Color.WHITE);
        playButton.setFocusPainted(false);
        playButton.setBorder(new LineBorder(new Color(255, 255, 255, 50), 1));
        playButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        playButton.addActionListener(e -> playButtonMouseClicked());
        
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 20, 0));
        statsGrid.setOpaque(false);
        statsGrid.add(createStatPanel("LAST PLAYED", lastPlayedLabel = new JLabel("-")));
        statsGrid.add(createStatPanel("GENRE", genreLabel = new JLabel("-")));
        statsGrid.add(createStatPanel("PLATFORM", platformLabel = new JLabel("-")));
        statsGrid.add(createStatPanel("RELEASE DATE", releaseLabel = new JLabel("-")));

        actionBar.add(playButton, "grow, h 60!");
        actionBar.add(statsGrid, "growx, gapleft 40");

        // 3. Info Section
        JPanel infoPanel = new JPanel(new MigLayout("fill, insets 30", "[grow]", "[]10[grow]"));
        infoPanel.setOpaque(false);
        
        JLabel descTitle = new JLabel("ABOUT THIS GAME");
        descTitle.setFont(new Font("Inter", Font.BOLD, 14));
        descTitle.setForeground(new Color(103, 193, 245));
        
        descriptionArea = new JTextArea();
        descriptionArea.setEditable(false);
        descriptionArea.setOpaque(false);
        descriptionArea.setForeground(new Color(172, 178, 184));
        descriptionArea.setFont(new Font("Inter", Font.PLAIN, 15));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        
        JScrollPane scrollDesc = new JScrollPane(descriptionArea);
        scrollDesc.setBorder(null);
        scrollDesc.setOpaque(false);
        scrollDesc.getViewport().setOpaque(false);

        infoPanel.add(descTitle, "wrap");
        infoPanel.add(scrollDesc, "grow");

        rightPanel.add(headerContainer, "grow, wrap");
        rightPanel.add(actionBar, "growx, wrap");
        rightPanel.add(infoPanel, "grow");

        add(sidebar, "w 280:280:280, growy");
        add(rightPanel, "grow");

        initMenus();
    }

    private JPanel createStatPanel(String title, JLabel valueLabel) {
        JPanel p = new JPanel(new MigLayout("insets 0", "[grow]", "[]2[]"));
        p.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(new Font("Inter", Font.BOLD, 10));
        t.setForeground(new Color(143, 152, 160));
        valueLabel.setFont(new Font("Inter", Font.BOLD, 12));
        valueLabel.setForeground(Color.WHITE);
        p.add(t, "wrap");
        p.add(valueLabel);
        return p;
    }

    private void styleSidebarButton(JButton btn) {
        btn.setBackground(new Color(45, 50, 60));
        btn.setForeground(new Color(200, 200, 200));
        btn.setFont(new Font("Inter", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(5, 10, 5, 10));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(60, 65, 75)); btn.setForeground(Color.WHITE); }
            @Override
            public void mouseExited(MouseEvent e) { btn.setBackground(new Color(45, 50, 60)); btn.setForeground(new Color(200, 200, 200)); }
        });
    }

    private void initMenus() {
        listPopup = new JPopupMenu();
        JMenuItem fav = new JMenuItem("Toggle Favorite");
        fav.addActionListener(e -> {
            if (selectedGame != null) {
                selectedGame.setFavorite(!selectedGame.isFavorite());
                refreshList();
            }
        });
        listPopup.add(fav);
        
        JMenuItem edit = new JMenuItem("Modify Game...");
        edit.addActionListener(e -> {
            if (selectedGame != null) {
                new GameGUI(context, selectedGame, this).setVisible(true);
            }
        });
        listPopup.add(edit);
        
        JMenuItem delete = new JMenuItem("Delete Game");
        delete.addActionListener(e -> {
            if (selectedGame != null) {
                int option = JOptionPane.showConfirmDialog(this, 
                    "Are you sure you want to delete " + selectedGame.getTitle() + "?", 
                    "Delete Game", JOptionPane.YES_NO_OPTION);
                if (option == JOptionPane.YES_OPTION) {
                    context.getLibraryService().removeGame(user, selectedGame);
                    refreshList();
                }
            }
        });
        listPopup.add(delete);
        
        sortMenu = new JPopupMenu();
        sortMenu.add(new JMenuItem("By Name")).addActionListener(e -> { context.getLibraryService().sortByName(user); refreshList(); });
        sortMenu.add(new JMenuItem("By Last Played")).addActionListener(e -> { context.getLibraryService().sortByLastPlayed(user); refreshList(); });
        sortMenu.add(new JMenuItem("By Play Count")).addActionListener(e -> { context.getLibraryService().sortByPlayCount(user); refreshList(); });
    }

    public void refreshList() {
        Game previouslySelected = gamesList.getSelectedValue();
        gamesListModel.removeAllElements();
        user.getGameList().forEach(gamesListModel::addElement);
        if (previouslySelected != null && gamesListModel.contains(previouslySelected)) {
            gamesList.setSelectedValue(previouslySelected, true);
        } else if (!gamesListModel.isEmpty()) {
            gamesList.setSelectedIndex(0);
        }
    }
}
