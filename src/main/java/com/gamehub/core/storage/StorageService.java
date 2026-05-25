package com.gamehub.core.storage;

import com.gamehub.identity.application.AuthService;
import com.gamehub.social.application.AchievementService;
import com.gamehub.identity.domain.User;
import org.json.JSONObject;
import java.util.HashMap;

/**
 * Service responsible for permanent data storage and restoration.
 */
public class StorageService {
    
    private static final String DATA_FILE = "manager.json";

    public void save(AuthService authService, AchievementService achievementService) {
        JSONObject data = new JSONObject();
        data.put("users", JsonUtil.toJsonArray(authService.getAllUsers()));
        data.put("achievement", JsonUtil.achievementsToJSONArray(new HashMap<>(achievementService.getCatalog())));
        
        JsonUtil.guardar(DATA_FILE, data);
        
        // Save images for all users
        authService.getAllUsers().forEach(User::saveAllImages);
    }

    public void load(AuthService authService, com.gamehub.social.application.AchievementService achievementService) {
        for (User user : authService.getAllUsers()) {
            java.util.TreeSet<com.gamehub.social.domain.Achievement> reconciled = new java.util.TreeSet<>();
            for (com.gamehub.social.domain.Achievement saved : user.getMyAchievements()) {
                com.gamehub.social.domain.Achievement catalogAch = achievementService.getCatalog().values().stream()
                        .flatMap(java.util.ArrayList::stream)
                        .filter(a -> a.getId() == saved.getId() || a.getName().equals(saved.getName()))
                        .findFirst()
                        .orElse(saved);
                reconciled.add(catalogAch);
            }
            user.setMyAchievements(reconciled);
            user.loadAllImages();
        }
    }
}
