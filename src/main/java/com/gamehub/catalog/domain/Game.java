package com.gamehub.catalog.domain;

import com.gamehub.core.storage.JsonConvertible;
import com.gamehub.catalog.infrastructure.api.IGDBHelper;
import com.gamehub.catalog.infrastructure.api.SteamHelper;
import lombok.*;
import com.gamehub.core.utils.ImageFormatter;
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

/**
 * Represents a game in the application catalog.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Game implements JsonConvertible {

    @EqualsAndHashCode.Include
    private int id;
    @EqualsAndHashCode.Include
    private String title;
    @Builder.Default
    private String description = "";
    @Builder.Default
    private boolean favorite = false;
    
    public boolean isFavorite() { return favorite; }
    public boolean getFavorite() { return favorite; }

    public static void setCountID(int count) { Game.countID = count; }

    public void setImages() {
        if (header == null && headerURL != null && !headerURL.isEmpty()) {
            this.header = ImageFormatter.urlToIcon(headerURL);
        }
        if (image == null && imageURL != null && !imageURL.isEmpty()) {
            this.image = ImageFormatter.urlToIcon(imageURL);
        }
    }
    @Builder.Default
    private Genre genre = Genre.UNKNOWN;
    private Timestamp lastTime;
    @Builder.Default
    private int gameLaunches = 0;
    private File path;
    private static int countID = 1;
    private Icon icon;
    @Builder.Default
    private String appid = "";
    @Builder.Default
    private String appidIGDB = "";
    @Builder.Default
    private String url = "";
    @Builder.Default
    private String releaseDate = "";

    // Pictures
    private Icon header;
    private Icon image;
    private String headerURL;
    private String imageURL;

    public Game() {
        this.description = "";
        this.favorite = false;
        this.genre = Genre.UNKNOWN;
        this.gameLaunches = 0;
        this.appid = "";
        this.appidIGDB = "";
        this.url = "";
        this.releaseDate = "";
    }

    public Game(File path) {
        this();
        this.path = path;
        this.id = countID++;
        this.title = getPathTitle();
        this.lastTime = Timestamp.valueOf(LocalDateTime.now());
    }

    public String getPathTitle() {
        if (path == null) return "";
        String name = path.getName();
        int pos = name.lastIndexOf(".");
        return (pos > 0) ? name.substring(0, pos) : name;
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
                String os = System.getProperty("os.name").toLowerCase();
                if (os.contains("win")) {
                    ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", "start", "", path.getAbsolutePath());
                    pb.directory(path.getParentFile());
                    pb.start();
                } else {
                    Desktop.getDesktop().open(path);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public String getLastTimeFormatted() {
        if (lastTime == null) return "Never";
        return new SimpleDateFormat("dd/MM/yyyy HH:mm").format(lastTime);
    }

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

    public void saveImageGame() {}
    public void saveHeader() {}
    public void loadImageGame() {
        if (image == null && imageURL != null && !imageURL.isEmpty()) {
            this.image = ImageFormatter.urlToIcon(imageURL);
        }
    }
    public void loadHeaderGame() {
        if (header == null && headerURL != null && !headerURL.isEmpty()) {
            this.header = ImageFormatter.urlToIcon(headerURL);
        }
    }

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
    public String toString() {
        return title;
    }

    public String getPlatform() {
        return "PC";
    }
}
