package com.gamehub.identity.domain;

import com.gamehub.catalog.domain.Game;
import com.gamehub.social.domain.Achievement;
import com.gamehub.social.domain.Feed;
import com.gamehub.core.exception.DuplicateElementException;
import com.gamehub.core.exception.UyMeLlameAmiMismoException;
import com.gamehub.core.storage.JsonConvertible;
import com.gamehub.core.utils.ImageFormatter;
import com.gamehub.core.storage.JsonUtil;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import javax.swing.*;
import java.util.*;

/**
 * Representa un usuario en el sistema de gestión de juegos.
 */
public class User implements JsonConvertible, Comparable<User> {
    protected int id;
    protected ArrayList<Game> gameList;
    protected String name = "";
    protected String nickname = "";
    protected String password = "";
    protected int gamesQuant = 0;
    protected String description = "";
    protected Feed feed;
    protected TreeSet<String> friends;
    private TreeSet<Achievement> myAchievements;
    protected int favoriteAchievement = 0;
    protected static int count = 0;
    private Icon profileImage;

    public User() {
        this.gameList = new ArrayList<>();
        this.feed = new Feed();
        this.friends = new TreeSet<>();
        this.myAchievements = new TreeSet<>();
        this.id = count;
        this.nickname = name;
        count++;
    }

    public User(String name) {
        this();
        this.name = name;
    }

    public User(String name, String password) {
        this(name);
        this.password = password;
    }

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Feed getFeed() { return feed; }
    public void setFeed(Feed feed) { this.feed = feed; }

    public TreeSet<String> getFriends() { return friends; }
    public void setFriends(TreeSet<String> friends) { this.friends = friends; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public TreeSet<Achievement> getMyAchievements() { return myAchievements; }

    public ArrayList<Game> getGameList() { return gameList; }
    public void setGameList(ArrayList<Game> gameList) { this.gameList = gameList; }

    public int getGamesQuant() { return gamesQuant; }
    public void setGamesQuant(int gamesQuant) { this.gamesQuant = gamesQuant; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getFavoriteAchievement() { return favoriteAchievement; }
    public void setFavoriteAchievement(int favoriteAchievement) { this.favoriteAchievement = favoriteAchievement; }

    public Icon getProfileImage() { return profileImage; }
    public void setProfileImage(Icon profileImage) { this.profileImage = profileImage; }

    // Domain Methods

    public int getNumberOfPost() {
        return feed.getPosts().size();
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
        feed.createPost(content, name);
    }

    public Game getLastPlayed() {
        return gameList.stream()
                .filter(g -> g.getLastTime() != null)
                .max(Comparator.comparing(Game::getLastTime))
                .orElse(null);
    }

    // Persistence Delegation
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
    public JSONObject toJson() {
        JSONObject user = new JSONObject();
        user.put("id", id);
        user.put("name", name);
        user.put("gamesQuant", gamesQuant);
        user.put("description", description);
        user.put("favoriteAchievements", favoriteAchievement);
        user.put("password", password);
        user.put("nickname", nickname.isEmpty() ? name : nickname);
        user.put("feed", feed.toJson());
        user.put("friend", new JSONArray(friends));
        user.put("gameList", JsonUtil.toJsonArray(gameList));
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
