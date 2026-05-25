package com.gamehub.identity.domain;

import com.gamehub.catalog.domain.Game;
import com.gamehub.core.storage.JsonConvertible;
import com.gamehub.core.storage.JsonUtil;
import com.gamehub.core.utils.ImageFormatter;
import com.gamehub.core.utils.SortTool;
import com.gamehub.social.domain.Achievement;
import com.gamehub.social.domain.Feed;
import com.gamehub.core.exception.UyMeLlameAmiMismoException;
import com.gamehub.core.exception.DuplicateElementException;
import lombok.*;
import org.json.JSONArray;
import org.json.JSONObject;

import javax.swing.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.TreeSet;

/**
 * Represents a user in the game management system.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class User implements SortTool<Game>, JsonConvertible, Comparable<User> {
    
    private int id;
    @Builder.Default
    private ArrayList<Game> gameList = new ArrayList<>();
    @EqualsAndHashCode.Include
    private String name = "";
    @Builder.Default
    private String nickname = "";
    private String password = "";
    @Builder.Default
    private int gamesQuant = 0;
    @Builder.Default
    private String description = "";
    @Builder.Default
    private Feed feed = new Feed();
    @Builder.Default
    private TreeSet<String> friends = new TreeSet<>();
    @Builder.Default
    private TreeSet<Achievement> myAchievements = new TreeSet<>();
    @Builder.Default
    private int favoriteAchievement = 0;
    private static int count = 0;
    private Icon profileImage;

    public User(String name) {
        this();
        this.name = name;
        this.nickname = name;
    }

    public User(String name, String password) {
        this(name);
        this.password = password;
    }

    public int getNumberOfPost() {
        return feed != null ? feed.getPosts().size() : 0;
    }

    public int getGameLaunches() {
        return gameList.stream().mapToInt(Game::getGameLaunches).sum();
    }

    public void addAchievement(Achievement achievement) throws DuplicateElementException {
        if (!myAchievements.add(achievement)) {
            throw new DuplicateElementException("Achievement already exists.");
        }
    }

    public void addFriend(String friendName) throws UyMeLlameAmiMismoException {
        if (this.name.equals(friendName)) {
            throw new UyMeLlameAmiMismoException("You cannot add yourself.");
        }
        friends.add(friendName);
    }

    public boolean searchFriend(String friendName) {
        return friends.contains(friendName);
    }

    public boolean deleteFriend(String friendName) {
        return friends.remove(friendName);
    }

    public void createPost(String content) {
        if (feed != null) feed.createPost(content, name);
    }

    public Game getLastPlayed() {
        return gameList.stream()
                .filter(g -> g.getLastTime() != null)
                .max(Comparator.comparing(Game::getLastTime))
                .orElse(null);
    }

    public void saveAllImages() {
        saveProfilePicture();
        gameList.forEach(g -> {
            g.saveImageGame();
            g.saveHeader();
        });
    }

    public void saveProfilePicture() {
        ImageFormatter.saveProfileImageToFile(name + "_pf", profileImage);
    }

    public void loadAllImages() {
        this.profileImage = ImageFormatter.loadProfileImageFromFile(name + "_pf");
        gameList.forEach(g -> {
            g.loadImageGame();
            g.loadHeaderGame();
        });
    }

    @Override
    public void sortName() {
        gameList.sort(Comparator.comparing(Game::getTitle));
    }

    @Override
    public void sortLastTime() {
        gameList.sort(Comparator.comparing(Game::getLastTime, Comparator.nullsLast(Comparator.reverseOrder())));
    }

    @Override
    public void sortPlayCount() {
        gameList.sort(Comparator.comparingInt(Game::getGameLaunches).reversed());
    }

    @Override
    public JSONObject toJson() {
        JSONObject user = new JSONObject();
        user.put("id", id);
        user.put("name", name);
        user.put("gamesQuant", gamesQuant);
        user.put("description", description);
        user.put("favoriteAchievements", favoriteAchievement);
        user.put("password", password);
        user.put("nickname", nickname == null || nickname.isEmpty() ? name : nickname);
        user.put("feed", feed != null ? feed.toJson() : new JSONObject());
        user.put("friend", new JSONArray(friends));
        user.put("gameList", JsonUtil.toJsonArray(gameList));
        user.put("myAchievements", JsonUtil.toJsonArray(myAchievements));
        return user;
    }

    @Override
    public int compareTo(User other) {
        return this.name.compareTo(other.name);
    }

    @Override
    public String toString() {
        return name;
    }
}
