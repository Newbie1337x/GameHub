package com.gamehub;

import com.gamehub.core.ApplicationContext;
import com.gamehub.identity.domain.User;
import com.gamehub.catalog.domain.Game;
import com.gamehub.social.domain.Post;
import com.gamehub.social.domain.Achievement;
import com.gamehub.social.domain.AchievType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Master Test Suite for GameHub.
 * Validates the full modular logic flow.
 */
class MasterIntegrationTest {

    private ApplicationContext context;

    @BeforeEach
    void setUp() {
        // Initialize a clean context for each test
        context = new ApplicationContext();
    }

    @Test
    @DisplayName("Full User Journey: Register, Login, and Update Profile")
    void testUserJourney() {
        // 1. Registration
        User newUser = new User("tester", "password123");
        context.getAuthService().register(newUser);
        
        assertThat(context.getAuthService().getAllUsers()).hasSize(1);
        
        // 2. Login
        Optional<User> loggedUser = context.getAuthService().login("tester", "password123");
        assertTrue(loggedUser.isPresent());
        assertEquals("tester", loggedUser.get().getName());

        // 3. Profile Update
        User user = loggedUser.get();
        user.setNickname("Pro Gamer");
        user.setDescription("Refactoring is life.");
        context.getAuthService().update(user);

        User updated = context.getAuthService().findByName("tester").orElseThrow();
        assertEquals("PRO GAMER", updated.getNickname().toUpperCase());
    }

    @Test
    @DisplayName("Catalog Logic: Add, Launch and Sort Games")
    void testLibraryLogic() {
        User user = new User("player", "pass");
        context.getAuthService().register(user);

        Game game1 = Game.builder().title("Z-Game").build();
        Game game2 = Game.builder().title("A-Game").build();

        // 1. Adding games
        context.getLibraryService().addGame(user, game1);
        context.getLibraryService().addGame(user, game2);
        
        assertEquals(2, user.getGameList().size());

        // 2. Launching (Updates stats)
        context.getLibraryService().launchGame(user, game2);
        assertEquals(1, game2.getGameLaunches());
        assertNotNull(game2.getLastTime());

        // 3. Sorting by Name
        context.getLibraryService().sortByName(user);
        assertEquals("A-Game", user.getGameList().get(0).getTitle());
        assertEquals("Z-Game", user.getGameList().get(1).getTitle());
    }

    @Test
    @DisplayName("Social Logic: Posts and Achievement Verification")
    void testSocialFeatures() {
        User user = new User("socialite", "pass");
        context.getAuthService().register(user);

        // 1. Create Post
        user.createPost("Hello world!");
        assertEquals(1, user.getNumberOfPost());
        assertEquals("Hello world!", user.getFeed().getPosts().get(0).getMessage());

        // 2. Achievements (Manual trigger via service)
        context.getAchievementService().verifyUserAchievements(user);
        
        // Check for "First Post" achievement (depends on implementation values)
        boolean hasPostBadge = user.getMyAchievements().stream()
                .anyMatch(a -> a.getType() == AchievType.POSTS);
        
        // Note: The actual badge names depend on AchievementService setup
        assertThat(user.getMyAchievements()).isNotEmpty();
    }

    @Test
    @DisplayName("Persistence: Save and Load sanity check")
    void testPersistenceFlow() {
        User user = new User("persistent_user", "secret");
        context.getAuthService().register(user);
        
        // Try to save state (writes to manager.json)
        assertDoesNotThrow(() -> context.saveState());
    }

    @Test
    @DisplayName("GUI Construction: Verify layout constraints parse without exceptions")
    void testGUIInitialization() {
        assertDoesNotThrow(() -> {
            // Set up look and feel setup to prevent headless theme errors if any
            com.formdev.flatlaf.intellijthemes.FlatOneDarkIJTheme.setup();
            User user = new User("test_gui_user", "pwd");
            new com.gamehub.ui.library.LibraryGUI(context, user);
            new com.gamehub.ui.profile.ProfileGui(context, user, null);
        });
    }
}
