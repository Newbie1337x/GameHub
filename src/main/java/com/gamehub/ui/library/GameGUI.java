package com.gamehub.ui.library;
import com.gamehub.identity.domain.User;

import com.gamehub.catalog.domain.Genre;
import com.gamehub.catalog.domain.Game;
import net.miginfocom.swing.MigLayout;

import java.awt.*;
import java.awt.event.*;
import java.io.File;
import javax.swing.*;
import javax.swing.border.*;

/**
 * Dialog for managing game information.
 * Refactored to pure Java using MigLayout.
 */
public class GameGUI extends JDialog {

    private final LibraryGUI libraryGUI;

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

    public GameGUI(Game selectedGame, LibraryGUI libraryGUI) {
        this.libraryGUI = libraryGUI;
        initComponents();
        if (selectedGame != null) {
            setLabels(selectedGame);
        }
    }

    public GameGUI(LibraryGUI libraryGUI) {
        this(null, libraryGUI);
    }

    private void cancelButtonMouseClicked(MouseEvent e) {
        dispose();
    }

    private void searchPathButtonMouseClicked(MouseEvent e) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            setLabels(chooser.getSelectedFile());
        }
    }

    private void setLabels(Game game) {
        titleField.setText(game.getTitle());
        releaseField.setText(game.getReleaseDate());
        descriptionField.setText(game.getDescription());
        igdbField.setText(game.getAppidIGDB());
        steamField.setText(game.getAppid());
        pathField.setText(game.getPath().getAbsolutePath());
        genreBox.setSelectedItem(game.getGenre());
    }

    private void setLabels(File file) {
        pathField.setText(file.getAbsolutePath());
        Game game = new Game(file);
        descriptionField.setText(game.getDescription());
        titleField.setText(game.getTitle());
        releaseField.setText(game.getReleaseDate());
        igdbField.setText(game.getAppidIGDB());
        steamField.setText(game.getAppid());
        genreBox.setSelectedItem(game.getGenre());
    }

    private void okButtonMouseClicked(MouseEvent e) {
        Game game = new Game();
        game.setTitle(titleField.getText());
        game.setReleaseDate(releaseField.getText());
        game.setAppidIGDB(igdbField.getText());
        game.setDescription(descriptionField.getText());
        game.setAppid(steamField.getText());
        game.setPath(new File(pathField.getText()));
        game.setGenre((Genre) genreBox.getSelectedItem());
        game.setIcon(game.extractIcon());
        game.setImages();

        if (game.equals(libraryGUI.selectedGame)) {
            libraryGUI.user.deleteGame(game);
            libraryGUI.gamesListModel.remove(libraryGUI.gamesListModel.indexOf(game));
        }
        libraryGUI.addGame(game);
        dispose();
    }

    private void initComponents() {
        setTitle("Game Details");
        setModal(true);
        setResizable(true);
        setLayout(new BorderLayout());

        JPanel contentPanel = new JPanel(new MigLayout("wrap 2, fillx, insets 15", "[][grow]"));
        
        // Components
        pathField = new JTextField();
        pathField.setEditable(false);
        searchPathButton = new JButton("...");
        searchPathButton.addActionListener(this::searchPathButtonMouseClicked);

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

        // Adding to layout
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

        // Buttons
        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        okButton = new JButton("OK");
        okButton.addActionListener(this::okButtonMouseClicked);
        cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(this::cancelButtonMouseClicked);
        
        buttonBar.add(okButton);
        buttonBar.add(cancelButton);

        add(contentPanel, BorderLayout.CENTER);
        add(buttonBar, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(getParent());
    }

    // Helper for action listeners (compatibility)
    private void searchPathButtonMouseClicked(ActionEvent e) { searchPathButtonMouseClicked((MouseEvent)null); }
    private void okButtonMouseClicked(ActionEvent e) { okButtonMouseClicked((MouseEvent)null); }
    private void cancelButtonMouseClicked(ActionEvent e) { cancelButtonMouseClicked((MouseEvent)null); }
}
