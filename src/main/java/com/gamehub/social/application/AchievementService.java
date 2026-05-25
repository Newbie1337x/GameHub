package com.gamehub.social.application;

import com.gamehub.core.exception.DuplicateElementException;
import com.gamehub.core.utils.ResourceManager;
import com.gamehub.identity.domain.User;
import com.gamehub.social.domain.AchievType;
import com.gamehub.social.domain.Achievement;
import javax.swing.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for handling game achievements and user progress.
 */
public class AchievementService {

    private final Map<AchievType, ArrayList<Achievement>> catalog;

    public AchievementService() {
        this.catalog = new HashMap<>();
        initializeCatalog();
    }

    private void initializeCatalog() {
        ArrayList<Achievement> gameLaunches = new ArrayList<>();
        ArrayList<Achievement> games = new ArrayList<>();
        ArrayList<Achievement> posts = new ArrayList<>();

        gameLaunches.add(new Achievement("Dame Masa", "Open your first game!", AchievType.GAME_LAUNCHES, 1));
        gameLaunches.add(new Achievement("Casi Main", "Open any game 10 times.", AchievType.GAME_LAUNCHES, 10));
        gameLaunches.add(new Achievement("Tryhard", "Open a game 50 times.", AchievType.GAME_LAUNCHES, 50));
        gameLaunches.add(new Achievement("Full Vicio", "Open games 100 times.", AchievType.GAME_LAUNCHES, 100));
        gameLaunches.add(new Achievement("Gordo Virgo", "Open a game 500 times.", AchievType.GAME_LAUNCHES, 500));

        games.add(new Achievement("Newbie", "Add your first game.", AchievType.GAMES, 1));
        games.add(new Achievement("Empezando el Vicio", "Get 10 games.", AchievType.GAMES, 10));
        games.add(new Achievement("Ballena Jr.", "Reach 50 games.", AchievType.GAMES, 50));
        games.add(new Achievement("Biblioteca Insana", "Get to 100 games.", AchievType.GAMES, 100));
// POSTS
posts.add(new Achievement("Primer Bait", "Create your first post.", AchievType.POSTS, 1));
posts.add(new Achievement("Baitmaster", "Reach 10 posts.", AchievType.POSTS, 10));

// WELCOME (Generic/Always available)
ArrayList<Achievement> welcome = new ArrayList<>();
welcome.add(new Achievement("Welcome to GameHub", "Glad to have you here!", AchievType.GAMES, 0));

catalog.put(AchievType.GAME_LAUNCHES, gameLaunches);
catalog.put(AchievType.GAMES, games);
catalog.put(AchievType.POSTS, posts);

// Combine welcome into games for simple verification logic
catalog.get(AchievType.GAMES).add(welcome.get(0));

loadIcons();
}

private void loadIcons() {
// Safe icon loading
for (int i = 1; i <= 5; i++) {
    assignIcon(AchievType.POSTS, i, "badgeP" + i + ".png");
    assignIcon(AchievType.GAME_LAUNCHES, i, "badgeC" + i + ".jpg");
}
for (int i = 1; i <= 4; i++) {
    assignIcon(AchievType.GAMES, i, "badgeG" + i + ".png");
}
// Use the first game badge as a placeholder for Welcome if a specific one doesn't exist
assignIcon(AchievType.GAMES, 5, "badgeG1.png"); 
}

    private void assignIcon(AchievType type, int index, String fileName) {
        ArrayList<Achievement> list = catalog.get(type);
        if (list != null && list.size() >= index) {
            ImageIcon icon = ResourceManager.loadBadge(fileName);
            if (icon != null) {
                list.get(index - 1).setIcon(icon);
            }
        }
    }

    public void verifyUserAchievements(User user) {
        check(user, AchievType.POSTS, user.getNumberOfPost());
        check(user, AchievType.GAMES, user.getGamesQuant());
        check(user, AchievType.GAME_LAUNCHES, user.getGameLaunches());
    }

    private void check(User user, AchievType type, int value) {
        catalog.getOrDefault(type, new ArrayList<>()).stream()
                .filter(a -> a.checkCondition(value) && !user.getMyAchievements().contains(a))
                .forEach(a -> {
                    try {
                        user.addAchievement(a);
                    } catch (DuplicateElementException ignored) {}
                });
    }

    public Map<AchievType, ArrayList<Achievement>> getCatalog() {
        return catalog;
    }
}
