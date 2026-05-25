package com.gamehub.catalog.domain;

import com.gamehub.core.storage.JsonConvertible;
import com.gamehub.catalog.infrastructure.api.IGDBHelper;
import com.gamehub.catalog.infrastructure.api.SteamHelper;
import org.json.JSONException;
import org.json.JSONObject;

import javax.swing.*;
import javax.swing.filechooser.FileSystemView;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a game in the game hub application.
 */
public class Game implements JsonConvertible {

    private int id;
    private String title;
    private String description = "";
    private boolean favorite = false;
    private Genre genre = Genre.UNKNOWN;
    private Timestamp lastTime;
    private int gameLaunches = 0;
    private File path;
    private static int countID = 1;
    private Icon icon;
    private String appid = "";
    private String appidIGDB = "";
    private String url = "";
    private String releaseDate = "";

    // Pictures
    private Icon header;
    private Icon image;
    private String headerURL;
    private String imageURL;

    public Game(File path) {
        this.path = path;
        this.id = countID++;
        this.title = getPathTitle();
        this.lastTime = Timestamp.valueOf(LocalDateTime.now());
    }

    public Game() {
        this.lastTime = Timestamp.valueOf(LocalDateTime.now());
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean getFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }

    public Genre getGenre() { return genre; }
    public void setGenre(Genre genre) { this.genre = genre; }

    public Timestamp getLastTime() { return lastTime; }
    public void setLastTime(Timestamp lastTime) { this.lastTime = lastTime; }

    public int getGameLaunches() { return gameLaunches; }
    public void setGameLaunches(int gameLaunches) { this.gameLaunches = gameLaunches; }

    public File getPath() { return path; }
    public void setPath(File path) { this.path = path; }

    public static int getCountID() { return countID; }
    public static void setCountID(int countID) { Game.countID = countID; }

    public Icon getIcon() { return icon; }
    public void setIcon(Icon icon) { this.icon = icon; }

    public String getAppid() { return appid; }
    public void setAppid(String appid) { this.appid = appid; }

    public String getAppidIGDB() { return appidIGDB; }
    public void setAppidIGDB(String appidIGDB) { this.appidIGDB = appidIGDB; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getReleaseDate() { return releaseDate; }
    public void setReleaseDate(String releaseDate) { this.releaseDate = releaseDate; }

    public String getPlatform() { return "PC"; }

    public Icon getHeader() { return header; }
    public void setHeader(Icon header) { this.header = header; }

    public Icon getImage() { return image; }
    public void setImage(Icon image) { this.image = image; }

    public String getHeaderURL() { return headerURL; }
    public void setHeaderURL(String headerURL) { this.headerURL = headerURL; }

    public String getImageURL() { return imageURL; }
    public void setImageURL(String imageURL) { this.imageURL = imageURL; }

    // Domain Logic

    public String getPathTitle() {
        if (path == null) return "";
        String name = path.getName();
        int pos = name.lastIndexOf(".");
        if (pos > 0) {
            name = name.substring(0, pos);
        }
        return name;
    }

    public Icon extractIcon() {
        if (path != null && path.exists()) {
            return FileSystemView.getFileSystemView().getSystemIcon(path);
        }
        return null;
    }

    public void run() {
        if (path != null && path.exists()) {
            try {
                Desktop.getDesktop().open(path);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public String getLastTimeFormatted() {
        if (lastTime == null) return "Never";
        return new SimpleDateFormat("dd/MM/yyyy HH:mm").format(lastTime);
    }

    // Infrastructure Delegation

    public void generateSteamData() {
        if (appid != null && !appid.isEmpty()) {
            this.description = SteamHelper.getGameInfo(appid, "description");
            this.releaseDate = SteamHelper.getGameInfo(appid, "release");
            this.headerURL = SteamHelper.getGameInfo(appid, "header");
            this.imageURL = SteamHelper.getGameInfo(appid, "image");
        }
    }

    public void generateIGDBData() {
        if (appidIGDB != null && !appidIGDB.isEmpty()) {
            this.description = IGDBHelper.getGameInfo(appidIGDB, "summary");
            this.releaseDate = IGDBHelper.getGameInfo(appidIGDB, "release_dates");
            this.headerURL = IGDBHelper.getGameInfo(appidIGDB, "cover");
            this.imageURL = IGDBHelper.getGameInfo(appidIGDB, "screenshots");
        }
    }

    public void setImages() {
        // To be implemented in ImageFormatter
    }

    public void saveImageGame() {}
    public void saveHeader() {}
    public void loadImageGame() {}
    public void loadHeaderGame() {}

    @Override
    public JSONObject toJson() {
        JSONObject game = new JSONObject();
        try {
            game.put("id", id);
            game.put("title", title);
            game.put("description", description);
            game.put("favorite", favorite);
            game.put("genre", genre.name());
            game.put("lastTime", lastTime != null ? lastTime.toString() : "");
            game.put("gameLaunches", gameLaunches);
            game.put("path", path != null ? path.getAbsolutePath() : "");
            game.put("appid", appid);
            game.put("appidIGDB", appidIGDB);
            game.put("url", url);
            game.put("releaseDate", releaseDate);
            game.put("headerURL", headerURL);
            game.put("imageURL", imageURL);
            game.put("countID", countID);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return game;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Game game = (Game) o;
        return Objects.equals(title, game.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title);
    }

    @Override
    public String toString() {
        return title;
    }
}
