package com.gamehub.catalog.infrastructure.api;

import com.gamehub.core.config.EnvConfig;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.ArrayList;

/**
 * Helper class for interacting with the IGDB (Internet Game Database) API.
 */
public class IGDBHelper {

    private static final String CLIENT_ID = EnvConfig.get("IGDB_CLIENT_ID");
    private static final String CLIENT_SECRET = EnvConfig.get("IGDB_CLIENT_SECRET");

    private static String getAccessToken() {
        try {
            URL url = new URL("https://id.twitch.tv/oauth2/token?client_id=" + CLIENT_ID +
                    "&client_secret=" + CLIENT_SECRET + "&grant_type=client_credentials");
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("POST");
            int status = con.getResponseCode();

            if (status == 200) {
                return new JSONObject(new String(con.getInputStream().readAllBytes(), StandardCharsets.UTF_8))
                        .getString("access_token");
            }
        } catch (Exception e) {
            System.err.println(">>> [IGDB] Failed to acquire access token: " + e.getMessage());
        }
        return null;
    }

    private static String executeQuery(String query) {
        try {
            HttpURLConnection con = getConnection();
            if (con == null) return null;
            
            con.setDoOutput(true);
            try (OutputStream os = con.getOutputStream()) {
                os.write(query.getBytes(StandardCharsets.UTF_8));
            }
            int status = con.getResponseCode();
            if (status == 200) {
                return new String(con.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            } else {
                System.err.println(">>> [IGDB] API Error: " + status);
            }
        } catch (IOException e) {
            System.err.println(">>> [IGDB] Query execution failed: " + e.getMessage());
        }
        return null;
    }

    private static HttpURLConnection getConnection() throws IOException {
        String token = getAccessToken();
        if (token == null) return null;

        HttpURLConnection con = (HttpURLConnection) new URL("https://api.igdb.com/v4/games").openConnection();
        con.setRequestMethod("POST");
        con.setRequestProperty("Client-ID", CLIENT_ID);
        con.setRequestProperty("Authorization", "Bearer " + token);
        con.setRequestProperty("Content-Type", "text/plain");
        return con;
    }

    public static String getAppid(String gameName) {
        if (gameName == null || gameName.isEmpty()) return null;
        
        String query = "search \"" + gameName + "\"; fields id;";
        String jsonResponse = executeQuery(query);
        
        if (jsonResponse != null && jsonResponse.trim().startsWith("[")) {
            try {
                JSONArray jsonArray = new JSONArray(jsonResponse);
                if (!jsonArray.isEmpty()) {
                    return String.valueOf(jsonArray.getJSONObject(0).getInt("id"));
                }
            } catch (JSONException e) {
                System.err.println(">>> [IGDB] JSON parsing error in getAppid: " + e.getMessage());
            }
        }
        return null;
    }

    public static String getGameInfo(String gameId, String infoType) {
        if (gameId == null || gameId.isEmpty()) return null;
        
        try {
            String query = "fields name, genres.name, summary, cover.url, first_release_date; where id = " + gameId + ";";
            String jsonResponse = executeQuery(query);

            if (jsonResponse != null && jsonResponse.trim().startsWith("[")) {
                JSONArray jsonArray = new JSONArray(jsonResponse);
                if (!jsonArray.isEmpty()) {
                    JSONObject gameInfo = jsonArray.getJSONObject(0);

                    return switch (infoType.toLowerCase()) {
                        case "description" -> gameInfo.optString("summary", "No description available.");
                        case "name" -> gameInfo.optString("name", "Unknown Name");
                        case "image", "header" -> {
                            JSONObject cover = gameInfo.optJSONObject("cover");
                            if (cover != null) {
                                String url = cover.optString("url", "");
                                if (url.startsWith("//")) url = "https:" + url;
                                yield url.replace("t_thumb", "t_720p");
                            }
                            yield "";
                        }
                        case "release" -> {
                            long date = gameInfo.optLong("first_release_date", 0);
                            yield (date > 0) ? new java.text.SimpleDateFormat("yyyy-MM-dd")
                                    .format(new java.util.Date(date * 1000)) : "Unknown";
                        }
                        case "genre" -> {
                            JSONArray genres = gameInfo.optJSONArray("genres");
                            if (genres != null) {
                                List<String> names = new java.util.ArrayList<>();
                                for (int i = 0; i < genres.length(); i++) {
                                    names.add(genres.getJSONObject(i).optString("name"));
                                }
                                yield String.join(", ", names);
                            }
                            yield "Unknown";
                        }
                        default -> "Unsupported info type: " + infoType;
                    };
                }
            }
        } catch (Exception e) {
            System.err.println(">>> [IGDB] Data extraction failed for ID " + gameId + ": " + e.getMessage());
        }
        return "";
    }
}
