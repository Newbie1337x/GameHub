package com.gamehub.core.storage;

import com.gamehub.identity.domain.User;
import com.gamehub.catalog.domain.Game;
import com.gamehub.social.domain.Achievement;
import com.gamehub.social.domain.Post;
import com.gamehub.social.domain.Feed;
import com.gamehub.catalog.domain.Genre;
import com.gamehub.social.domain.AchievType;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.TreeSet;

/**
 * Utility for JSON serialization/deserialization.
 */
public class JsonUtil {

    public static JSONArray toJsonArray(Collection<?> arr) {
        JSONArray jsonArray = new JSONArray();
        for (Object o : arr) {
            if (o instanceof JsonConvertible) {
                jsonArray.put(((JsonConvertible) o).toJson());
            }
        }
        return jsonArray;
    }

    public static JSONArray achievementsToJSONArray(HashMap<AchievType, ArrayList<Achievement>> achievementsMap) {
        JSONArray achievements = new JSONArray();
        for (ArrayList<Achievement> achievementList : achievementsMap.values()) {
            for (Achievement achievement : achievementList) {
                achievements.put(achievement.toJson());
            }
        }
        return achievements;
    }

    public static HashMap<AchievType, ArrayList<Achievement>> jsonToAchievementMap(JSONArray m) {
        HashMap<AchievType, ArrayList<Achievement>> map = new HashMap<>();
        for (int i = 0; i < m.length(); i++) {
            JSONObject achievementJson = m.getJSONObject(i);
            AchievType type = AchievType.valueOf(achievementJson.getString("type"));
            Achievement achievement = JSONObjectToAchievement(achievementJson);

            map.computeIfAbsent(type, k -> new ArrayList<>()).add(achievement);
        }
        return map;
    }

    public static PersistenceState jsonToState(JSONObject m) {
        TreeSet<User> users = JSONToUsers(m.getJSONArray("users"));
        HashMap<AchievType, ArrayList<Achievement>> achievements = jsonToAchievementMap(m.getJSONArray("achievement"));
        return new PersistenceState(users, achievements);
    }

    public static Feed JSONToFeed(JSONObject f) {
        Feed feed = new Feed();
        feed.setPosts(JSONtoPosts(f.getJSONArray("post")));
        return feed;
    }

    public static Post JSONtoPost(JSONObject m) {
        Post post = new Post("");
        post.setMessage(m.getString("message"));
        post.setFav(m.getBoolean("fav"));
        post.setUser (m.getString("user"));
        return post;
    }

    public static ArrayList<Post> JSONtoPosts(JSONArray m) {
        ArrayList<Post> posts = new ArrayList<>();
        for (int i = 0; i < m.length(); i++) {
            posts.add(JSONtoPost(m.getJSONObject(i)));
        }
        return posts;
    }

    public static User JSONToUser (JSONObject u) {
        User user = new User();
        user.setId(u.getInt("id"));
        user.setPassword(u.getString("password"));
        user.setName(u .getString("name"));
        user.setDescription(u.getString("description"));
        user.setFavoriteAchievement(u.getInt("favoriteAchievements"));
        user.setGamesQuant(u.getInt("gamesQuant"));
        user.setGameList(JSONArrayToGames(u.getJSONArray("gameList")));
        user.setFriends(JSONtoFriends(u.getJSONArray("friend")));
        user.setNickname(u.getString("nickname"));
        user.setFeed(JSONToFeed(u.getJSONObject("feed")));
        if (u.has("myAchievements")) {
            user.setMyAchievements(JSONToAchievements(u.getJSONArray("myAchievements")));
        }
        return user;
    }

    public static TreeSet<Achievement> JSONToAchievements(JSONArray a) {
        TreeSet<Achievement> achievements = new TreeSet<>();
        for (int i = 0; i < a.length(); i++) {
            achievements.add(JSONObjectToAchievement(a.getJSONObject(i)));
        }
        return achievements;
    }

    public static TreeSet<User> JSONToUsers(JSONArray u) {
        TreeSet<User> users = new TreeSet<>();
        for (int i = 0; i < u.length(); i++) {
            users.add(JSONToUser (u.getJSONObject(i)));
        }
        return users;
    }

    public static TreeSet<String> JSONtoFriends(JSONArray f) {
        TreeSet<String> friends = new TreeSet<>();
        for (int i = 0; i < f.length(); i++) {
            friends.add(f.getString(i));
        }
        return friends;
    }

    public static Achievement JSONObjectToAchievement(JSONObject a) {
        Achievement ach = new Achievement();
        ach.setId(a.getInt("id"));
        ach.setName(a.getString("name"));
        ach.setDescription(a.getString("description"));
        ach.setCondition(a.getInt("condition"));
        Achievement.setCount(a.getInt("count"));
        AchievType type = AchievType.valueOf(a.getString("type"));
        ach.setType(type);
        return ach;
    }

    public static Game JSONToGame(JSONObject u) {
        Game game = new Game();
        game.setGameLaunches(u.getInt("gameLaunches"));
        game.setId(u.getInt("id"));
        game.setAppid(u.getString("appid"));
        game.setAppidIGDB(u.getString("appidIGDB"));
        game.setUrl(u.getString("url"));
        game.setReleaseDate(u.getString("releaseDate"));
        game.setFavorite(u.getBoolean("favorite"));
        game.setDescription(u.getString("description"));
        game.setTitle(u.getString("title"));
        game.setPath(new File(u.getString("path")));
        Genre genre = Genre.valueOf(u.getString("genre"));
        game.setGenre(genre);
        
        String lastTimeStr = u.optString("lastTime", "");
        if (!lastTimeStr.isEmpty()) {
            game.setLastTime(Timestamp.valueOf(lastTimeStr));
        }
        
        game.setHeaderURL(u.optString("headerURL", ""));
        game.setImageURL(u.optString("imageURL", ""));
        Game.setCountID(u.getInt("countID"));
        game.setIcon(game.extractIcon());
        return game;
    }

    public static ArrayList<Game> JSONArrayToGames(JSONArray a) {
        ArrayList<Game> games = new ArrayList<>();
        for (int i = 0; i < a.length(); i++) {
            games.add(JSONToGame(a.getJSONObject(i)));
        }
        return games;
    }

    public static void guardar(String nombreArchivo, JSONObject contenido) {
        File file = new File(nombreArchivo);
        try (FileWriter fileWriter = new FileWriter(file)) {
            fileWriter.write(contenido.toString(2));
            fileWriter.flush();
        } catch (IOException e) {
            System.out.println("Error al guardar el archivo: " + e.getMessage());
        }
    }

    public static PersistenceState leerEstado() {
        File file = new File("manager.json");
        if (!file.exists()) return null;
        
        StringBuilder jsonContent = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                jsonContent.append(linea);
            }
        } catch (IOException e) {
            return null;
        }
        
        try {
            JSONObject jsonObject = new JSONObject(jsonContent.toString());
            return jsonToState(jsonObject);
        } catch (Exception e) {
            return null;
        }
    }
}
