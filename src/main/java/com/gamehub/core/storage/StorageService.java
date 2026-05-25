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

    public void load(AuthService authService) {
        // The current JsonUtil/Manager logic loads from file implicitly or via manual parsing
        // For now, we delegate the heavy lifting to the existing User/Game internal logic
        authService.getAllUsers().forEach(User::loadAllImages);
    }
}
