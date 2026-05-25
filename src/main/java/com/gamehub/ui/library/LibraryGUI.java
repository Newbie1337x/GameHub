package com.gamehub.ui.library;

import com.gamehub.catalog.domain.Game;
import com.gamehub.catalog.domain.Genre;
import com.gamehub.core.ApplicationContext;
import com.gamehub.core.exception.DuplicateElementException;
import com.gamehub.core.exception.NonExistObjectException;
import com.gamehub.identity.domain.User;
import com.gamehub.ui.GameCellRender;
import com.gamehub.core.utils.ResourceManager;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.border.EtchedBorder;
import javax.swing.event.ListSelectionEvent;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

/**
 * Interface for managing the game library.
 * Refactored to use ApplicationContext and LibraryService.
 */
public class LibraryGUI extends JPanel {

    protected final DefaultListModel<Game> gamesListModel = new DefaultListModel<>();
    protected final ApplicationContext context;
    protected final User user;
    protected Game selectedGame;

    // UI Components
    private JList<Game> gamesList;
    private JButton playButton;
    private JLabel lastPlayedL;
    private JLabel genreL;
    private JLabel platformL;
    private JLabel releaseL;
    private JTextArea descriptionL;
    public static JLayeredPane imageLayered;
    private JLabel imageL;
    private JLabel addGamePlus;
    private JButton addGame;
    private JButton sortButton;
    private JPopupMenu popupList;
    private JPopupMenu sortMenu;

    public LibraryGUI(ApplicationContext context, User user) {
        this.context = context;
        this.user = user;
        initComponents();
        
        gamesList.setModel(gamesListModel);
        gamesList.setCellRenderer(new GameCellRender());

        refreshList();
    }

    public void addGame(Game game) {
        try {
            context.getLibraryService().addGame(user, game);
            refreshList();
        } catch (DuplicateElementException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addGameMouseClicked() {
        GameGUI addgame = new GameGUI(context, this);
        addgame.setVisible(true);
    }

    private void updateInfo() {
        if (selectedGame != null) {
            lastPlayedL.setText(selectedGame.getLastTime() != null ? selectedGame.getLastTimeFormatted() : "Never played.");
            genreL.setText(selectedGame.getGenre() != null ? selectedGame.getGenre().toString() : "Unknown.");
            platformL.setText(selectedGame.getPlatform());
            releaseL.setText(selectedGame.getReleaseDate() != null ? selectedGame.getReleaseDate() : "Unknown.");
            descriptionL.setText(selectedGame.getDescription() != null ? selectedGame.getDescription() : "No description available.");
        }
    }

    private void playButtonMouseClicked() {
        if (selectedGame != null) {
            context.getLibraryService().launchGame(user, selectedGame);
            updateInfo();
        } else {
            JOptionPane.showMessageDialog(this, "No game selected.");
        }
    }

    private void selectedGameChanged(ListSelectionEvent e) {
        if (!e.getValueIsAdjusting()) {
            selectedGame = gamesList.getSelectedValue();
            updateInfo();
            updatePics();
        }
    }

    private void updatePics() {
        if (selectedGame != null && selectedGame.getImage() != null) {
            imageL.setIcon(selectedGame.getImage());
        }
    }

    private void gamesListRightClick(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON3) {
            int index = gamesList.locationToIndex(e.getPoint());
            if (index != -1) {
                gamesList.setSelectedIndex(index);
                selectedGame = gamesList.getSelectedValue();
                popupList.show(e.getComponent(), e.getX(), e.getY());
            }
        }
    }

    private void orderByFavorite() {
        ArrayList<Game> games = new ArrayList<>();
        ArrayList<Game> others = new ArrayList<>();

        for (int i = 0; i < gamesListModel.getSize(); i++) {
            Game g = gamesListModel.getElementAt(i);
            if (g.getFavorite()) games.add(g);
            else others.add(g);
        }
        gamesListModel.removeAllElements();
        gamesListModel.addAll(games);
        gamesListModel.addAll(others);
    }

    private void initComponents() {
        setLayout(new MigLayout("fill, insets 0", "[250:250:250][grow]", "[grow][]"));

        // LEFT PANEL
        JPanel leftPanel = new JPanel(new MigLayout("fill, insets 5", "[grow]", "[]0[grow]"));
        
        sortButton = new JButton("Sort");
        sortButton.setIcon(UIManager.getIcon("InternalFrame.minimizeIcon"));
        sortButton.addActionListener(e -> sortMenu.show(sortButton, 0, sortButton.getHeight()));
        
        gamesList = new JList<>();
        gamesList.addListSelectionListener(this::selectedGameChanged);
        gamesList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { gamesListRightClick(e); }
        });
        JScrollPane scrollList = new JScrollPane(gamesList);
        
        leftPanel.add(sortButton, "left, wrap");
        leftPanel.add(scrollList, "grow");

        // RIGHT PANEL
        JPanel rightPanel = new JPanel(new MigLayout("fill, insets 0", "[grow]", "[300:300:300][100:100:100][grow]"));
        
        imageLayered = new JLayeredPane();
        imageL = new JLabel();
        imageL.setHorizontalAlignment(SwingConstants.CENTER);
        imageL.setBounds(0, 0, 800, 300);
        imageLayered.add(imageL, JLayeredPane.DEFAULT_LAYER);
        
        ImageIcon shadowIcon = ResourceManager.loadHeader("shadow.png");
        JLabel shadow = new JLabel(shadowIcon);
        shadow.setBounds(0, 0, 800, 300);
        imageLayered.add(shadow, JLayeredPane.PALETTE_LAYER);
        
        JPanel statsPanel = new JPanel(new MigLayout("fillx, insets 10", "[150:150:150][grow]", "[]"));
        playButton = new JButton("PLAY");
        playButton.setFont(new Font("Yu Gothic UI Light", Font.BOLD, 24));
        playButton.setBackground(new Color(0x44c335));
        playButton.setForeground(Color.white);
        playButton.addActionListener(e -> playButtonMouseClicked());
        
        JPanel infoGrid = new JPanel(new GridLayout(2, 4, 10, 5));
        infoGrid.setOpaque(false);
        infoGrid.add(createLabel("Last Played", true));
        infoGrid.add(createLabel("Genre", true));
        infoGrid.add(createLabel("Platform", true));
        infoGrid.add(createLabel("Release Date", true));
        
        lastPlayedL = createLabel("-", false);
        genreL = createLabel("-", false);
        platformL = createLabel("-", false);
        releaseL = createLabel("-", false);
        
        infoGrid.add(lastPlayedL);
        infoGrid.add(genreL);
        infoGrid.add(platformL);
        infoGrid.add(releaseL);
        
        statsPanel.add(playButton, "growy, width 150!");
        statsPanel.add(infoGrid, "growx");

        descriptionL = new JTextArea();
        descriptionL.setEditable(false);
        descriptionL.setLineWrap(true);
        descriptionL.setWrapStyleWord(true);
        descriptionL.setMargin(new Insets(10, 10, 10, 10));
        JScrollPane scrollDesc = new JScrollPane(descriptionL);
        scrollDesc.setBorder(new EtchedBorder());

        rightPanel.add(imageLayered, "growx, wrap");
        rightPanel.add(statsPanel, "growx, wrap");
        rightPanel.add(scrollDesc, "grow");

        // BOTTOM BAR
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        addGamePlus = new JLabel("+");
        addGamePlus.setFont(new Font("Arial", Font.BOLD, 20));
        addGame = new JButton("Add a Game");
        addGame.setBorder(null);
        addGame.setContentAreaFilled(false);
        addGame.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addGame.addActionListener(e -> addGameMouseClicked());
        
        bottomBar.add(addGamePlus);
        bottomBar.add(addGame);

        add(leftPanel, "growy");
        add(rightPanel, "grow");
        add(bottomBar, "span 2, growx");

        initMenus();
    }

    private JLabel createLabel(String text, boolean title) {
        JLabel label = new JLabel(text);
        if (title) {
            label.setFont(new Font("JetBrains Mono", Font.BOLD, 14));
            label.setForeground(new Color(0xbabbb4));
        } else {
            label.setFont(new Font("JetBrains Mono", Font.PLAIN, 12));
            label.setForeground(Color.GRAY);
        }
        return label;
    }

    private void initMenus() {
        popupList = new JPopupMenu();
        JMenuItem play = new JMenuItem("Play");
        play.addActionListener(e -> playButtonMouseClicked());
        JMenuItem favorite = new JMenuItem("Toggle Favorite");
        favorite.addActionListener(e -> {
            selectedGame.setFavorite(!selectedGame.getFavorite());
            orderByFavorite();
        });
        JMenuItem modify = new JMenuItem("Modify");
        modify.addActionListener(e -> {
            GameGUI gui = new GameGUI(context, selectedGame, this);
            gui.setVisible(true);
        });
        JMenuItem delete = new JMenuItem("Delete");
        delete.addActionListener(e -> {
            try {
                context.getLibraryService().removeGame(user, selectedGame);
                refreshList();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        popupList.add(play);
        popupList.add(favorite);
        popupList.add(modify);
        popupList.add(delete);

        sortMenu = new JPopupMenu();
        JMenuItem name = new JMenuItem("Name");
        name.addActionListener(e -> {
            context.getLibraryService().sortByName(user);
            refreshList();
        });
        JMenuItem last = new JMenuItem("Last Played");
        last.addActionListener(e -> {
            context.getLibraryService().sortByLastPlayed(user);
            refreshList();
        });
        JMenuItem count = new JMenuItem("Play Count");
        count.addActionListener(e -> {
            context.getLibraryService().sortByPlayCount(user);
            refreshList();
        });
        sortMenu.add(name);
        sortMenu.add(last);
        sortMenu.add(count);
    }

    public void refreshList() {
        gamesListModel.removeAllElements();
        gamesListModel.addAll(user.getGameList());
    }
}
