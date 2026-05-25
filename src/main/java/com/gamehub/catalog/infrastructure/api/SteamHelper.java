package com.gamehub.catalog.infrastructure.api;

import com.gamehub.core.config.EnvConfig;
import com.gamehub.catalog.domain.Genre;
import org.json.JSONArray;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Helper class for interacting with the Steam Store API.
 */
public class SteamHelper {

    private static final String API_KEY = EnvConfig.get("STEAM_API_KEY");

    public static String getAppid(String title) {
        if (title == null || title.trim().isEmpty()) return "";
        
        try {
            String url = "https://store.steampowered.com/search/?term=" + title.replace(" ", "+");
            Document doc = Jsoup.connect(url).get();
            Element firstResult = doc.select(".search_result_row").first();

            if (firstResult != null) {
                String foundTitle = firstResult.select(".title").text();
                if (compareLetters(foundTitle, title)) {
                    return firstResult.attr("data-ds-appid");
                }
            }
        } catch (IOException e) {
            System.err.println(">>> [Steam] Search failed for " + title + ": " + e.getMessage());
        }
        return "";
    }

    public static String getGameInfo(String appId, String infoType) {
        if (appId == null || appId.isEmpty()) return null;

        try {
            String url = "https://store.steampowered.com/api/appdetails?appids=" + appId + "&key=" + API_KEY;
            Document doc = Jsoup.connect(url).ignoreContentType(true).get();
            JSONObject root = new JSONObject(doc.text());

            if (root.has(appId)) {
                JSONObject appData = root.getJSONObject(appId);
                if (appData.optBoolean("success", false)) {
                    JSONObject data = appData.getJSONObject("data");

                    return switch (infoType.toLowerCase()) {
                        case "description" -> data.optString("short_description", "");
                        case "name" -> data.optString("name", "");
                        case "image" -> data.optString("background", "");
                        case "header" -> data.optString("header_image", "");
                        case "release" -> data.optJSONObject("release_date") != null ? 
                                         data.getJSONObject("release_date").optString("date", "") : "";
                        case "genre" -> {
                            JSONArray genres = data.optJSONArray("genres");
                            List<String> genreNames = new ArrayList<>();
                            if (genres != null) {
                                for (int i = 0; i < genres.length(); i++) {
                                    genreNames.add(genres.getJSONObject(i).optString("description"));
                                }
                            }
                            yield String.join(", ", genreNames);
                        }
                        default -> "Unsupported type: " + infoType;
                    };
                }
            }
        } catch (Exception e) {
            System.err.println(">>> [Steam] Failed to get info for " + appId + ": " + e.getMessage());
        }
        return "";
    }

    private static boolean compareLetters(String str1, String str2) {
        if (str1 == null || str2 == null || str1.length() < 2 || str2.length() < 2) return false;
        return Character.toLowerCase(str1.charAt(0)) == Character.toLowerCase(str2.charAt(0)) &&
               Character.toLowerCase(str1.charAt(1)) == Character.toLowerCase(str2.charAt(1));
    }
}
