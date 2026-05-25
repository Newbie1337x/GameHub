package com.gamehub.catalog.application;

import com.gamehub.catalog.domain.Game;
import com.gamehub.core.exception.DuplicateElementException;
import com.gamehub.identity.domain.User;
import com.gamehub.catalog.infrastructure.api.SteamHelper;
import com.gamehub.catalog.infrastructure.api.IGDBHelper;

import java.io.File;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Comparator;

/**
 * Service responsible for managing the game library operations.
 */
public class LibraryService {

    /**
     * Adds a game to the user's library and enriches it with API data.
     */
    public void addGame(User user, Game game) {
        if (user.getGameList().contains(game)) {
            throw new DuplicateElementException("Game already in library.");
        }

        // Enrich data if missing
        enrichGameData(game);
        
        user.getGameList().add(game);
        user.setGamesQuant(user.getGameList().size());
    }

    /**
     * Removes a game from the user's library.
     */
    public void removeGame(User user, Game game) {
        user.getGameList().remove(game);
        user.setGamesQuant(user.getGameList().size());
    }

    /**
     * Creates a new game instance from a file and fetches metadata.
     */
    public Game createGameFromFile(File file) {
        Game game = new Game(file);
        enrichGameData(game);
        return game;
    }

    /**
     * Fetches metadata from external APIs (Steam/IGDB).
     */
    public void enrichGameData(Game game) {
        String title = game.getTitle();
        
        // Try Steam first
        String steamAppId = SteamHelper.getAppid(title);
        if (!steamAppId.isEmpty()) {
            game.setAppid(steamAppId);
            game.generateSteamData();
        } else {
            // Try IGDB
            String igdbId = IGDBHelper.getAppid(title);
            if (igdbId != null && !igdbId.isEmpty()) {
                game.setAppidIGDB(igdbId);
                game.generateIGDBData();
            }
        }
        
        // Load the actual icons/images from the URLs
        game.setImages();
    }

    /**
     * Records a game launch.
     */
    public void launchGame(User user, Game game) {
        game.setLastTime(Timestamp.valueOf(LocalDateTime.now()));
        game.setGameLaunches(game.getGameLaunches() + 1);
        game.run();
    }

    // Sorting Logics
    public void sortByName(User user) {
        user.getGameList().sort(Comparator.comparing(Game::getTitle, String.CASE_INSENSITIVE_ORDER));
    }

    public void sortByLastPlayed(User user) {
        user.getGameList().sort(Comparator.comparing(Game::getLastTime, Comparator.nullsLast(Comparator.reverseOrder())));
    }

    public void sortByPlayCount(User user) {
        user.getGameList().sort(Comparator.comparingInt(Game::getGameLaunches).reversed());
    }
}
