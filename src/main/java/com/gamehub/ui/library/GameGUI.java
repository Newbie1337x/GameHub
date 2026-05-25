package com.gamehub.ui.library;

import com.gamehub.catalog.domain.Game;
import com.gamehub.catalog.domain.Genre;
import com.gamehub.core.ApplicationContext;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;
import java.io.File;

/**
 * Dialog for managing game information.
 * Refactored to use ApplicationContext and LibraryService.
 */
public class GameGUI extends JDialog {

    private final LibraryGUI libraryGUI;
    private final ApplicationContext context;
    private final Game initialGame;
    private final Game currentGame;

    // UI Components
    private JTextField pathField;
    private JButton searchPathButton;
    private JTextField titleField;
    private JTextField steamField;
    private JTextField igdbField;
    private JTextField releaseField;
    private JTextArea descriptionField;
    private JComboBox<Genre> genreBox;
    private JButton okButton;
    private JButton cancelButton;

    public GameGUI(ApplicationContext context, Game selectedGame, LibraryGUI libraryGUI) {
        this.context = context;
        this.initialGame = selectedGame;
        this.libraryGUI = libraryGUI;
        this.currentGame = selectedGame != null ? selectedGame : new Game();
        
        initComponents();
        if (selectedGame != null) {
            setLabels(selectedGame);
        }
    }

    public GameGUI(ApplicationContext context, LibraryGUI libraryGUI) {
        this(context, null, libraryGUI);
    }

    private void cancelButtonMouseClicked() {
        dispose();
    }

    private void searchPathButtonMouseClicked() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = chooser.getSelectedFile();
            Game tempGame = context.getLibraryService().createGameFromFile(selectedFile);
            
            // Copy metadata from enriched tempGame to currentGame
            currentGame.setPath(tempGame.getPath());
            currentGame.setTitle(tempGame.getTitle());
            currentGame.setAppid(tempGame.getAppid());
            currentGame.setAppidIGDB(tempGame.getAppidIGDB());
            currentGame.setDescription(tempGame.getDescription());
            currentGame.setReleaseDate(tempGame.getReleaseDate());
            currentGame.setHeaderURL(tempGame.getHeaderURL());
            currentGame.setImageURL(tempGame.getImageURL());
            currentGame.setGenre(tempGame.getGenre());
            currentGame.setIcon(tempGame.getIcon());
            currentGame.setHeader(tempGame.getHeader());
            currentGame.setImage(tempGame.getImage());

            setLabels(currentGame);
            pathField.setText(selectedFile.getAbsolutePath());
        }
    }

    private void setLabels(Game game) {
        titleField.setText(game.getTitle());
        releaseField.setText(game.getReleaseDate());
        descriptionField.setText(game.getDescription());
        igdbField.setText(game.getAppidIGDB());
        steamField.setText(game.getAppid());
        pathField.setText(game.getPath() != null ? game.getPath().getAbsolutePath() : "");
        genreBox.setSelectedItem(game.getGenre());
    }

    private void okButtonMouseClicked() {
        currentGame.setTitle(titleField.getText());
        currentGame.setReleaseDate(releaseField.getText());
        currentGame.setAppidIGDB(igdbField.getText());
        currentGame.setDescription(descriptionField.getText());
        currentGame.setAppid(steamField.getText());
        
        String pathText = pathField.getText();
        if (pathText != null && !pathText.isEmpty()) {
            currentGame.setPath(new File(pathText));
        }
        currentGame.setGenre((Genre) genreBox.getSelectedItem());
        
        // Finalize metadata extraction
        currentGame.setIcon(currentGame.extractIcon());
        
        if (currentGame.getHeaderURL() == null || currentGame.getHeaderURL().isEmpty()) {
            context.getLibraryService().enrichGameData(currentGame);
        } else {
            currentGame.setImages();
        }

        if (initialGame != null) {
            context.getLibraryService().removeGame(libraryGUI.user, initialGame);
        }
        
        libraryGUI.addGame(currentGame);
        dispose();
    }

    private void initComponents() {
        setTitle(initialGame == null ? "Add New Game" : "Modify Game");
        setModal(true);
        setResizable(true);
        setLayout(new BorderLayout());

        JPanel contentPanel = new JPanel(new MigLayout("wrap 2, fillx, insets 15", "[][grow]"));
        
        pathField = new JTextField();
        pathField.setEditable(false);
        searchPathButton = new JButton("...");
        searchPathButton.addActionListener(e -> searchPathButtonMouseClicked());

        titleField = new JTextField();
        steamField = new JTextField();
        igdbField = new JTextField();
        releaseField = new JTextField();
        
        descriptionField = new JTextArea(8, 20);
        descriptionField.setLineWrap(true);
        descriptionField.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(descriptionField);
        
        genreBox = new JComboBox<>(Genre.values());
        genreBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        contentPanel.add(new JLabel("File Path:"));
        JPanel pathPanel = new JPanel(new BorderLayout(5, 0));
        pathPanel.add(pathField, BorderLayout.CENTER);
        pathPanel.add(searchPathButton, BorderLayout.EAST);
        contentPanel.add(pathPanel, "growx");

        contentPanel.add(new JLabel("Title:"));
        contentPanel.add(titleField, "growx");

        contentPanel.add(new JLabel("Genre:"));
        contentPanel.add(genreBox, "growx");

        contentPanel.add(new JLabel("Steam AppID:"));
        contentPanel.add(steamField, "growx");

        contentPanel.add(new JLabel("IGDB AppID:"));
        contentPanel.add(igdbField, "growx");

        contentPanel.add(new JLabel("Release Date:"));
        contentPanel.add(releaseField, "growx");

        contentPanel.add(new JLabel("Description:"), "top");
        contentPanel.add(scrollPane, "growx, growy");

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        okButton = new JButton("OK");
        okButton.addActionListener(e -> okButtonMouseClicked());
        cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> cancelButtonMouseClicked());
        
        buttonBar.add(okButton);
        buttonBar.add(cancelButton);

        add(contentPanel, BorderLayout.CENTER);
        add(buttonBar, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(getParent());
    }
}
