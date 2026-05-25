package com.gamehub.core;

import com.gamehub.catalog.application.LibraryService;
import com.gamehub.core.storage.StorageService;
import com.gamehub.identity.application.AuthService;
import com.gamehub.social.application.AchievementService;
import com.gamehub.identity.domain.User;
import java.util.TreeSet;

/**
 * Modern coordinator that provides access to all decoupled services.
 * Acts as the application context for the UI layer.
 */
public class ApplicationContext {

    private final AuthService authService;
    private final AchievementService achievementService;
    private final LibraryService libraryService;
    private final StorageService storageService;

    public ApplicationContext() {
        // Initial user collection (to be loaded from storage)
        TreeSet<User> users = new TreeSet<>();
        
        this.authService = new AuthService(users);
        this.achievementService = new AchievementService();
        this.libraryService = new LibraryService();
        this.storageService = new StorageService();
    }

    public AuthService getAuthService() {
        return authService;
    }

    public AchievementService getAchievementService() {
        return achievementService;
    }

    public LibraryService getLibraryService() {
        return libraryService;
    }

    public StorageService getStorageService() {
        return storageService;
    }

    public void saveState() {
        storageService.save(authService, achievementService);
    }
}
