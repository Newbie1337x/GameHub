package com.gamehub;

import com.formdev.flatlaf.intellijthemes.FlatOneDarkIJTheme;
import com.gamehub.core.ApplicationContext;
import com.gamehub.core.storage.JsonUtil;
import com.gamehub.identity.domain.User;
import com.gamehub.ui.auth.LoginGUI;

import javax.swing.*;

/**
 * Main entry point for GameHub.
 */
public class Main {
    public static void main(String[] args) {
        FlatOneDarkIJTheme.setup();

        ApplicationContext context = new ApplicationContext();

        // Load existing state
        var state = JsonUtil.leerEstado();
        if (state != null) {
            context.getAuthService().getAllUsers().addAll(state.users());
            context.getStorageService().load(context.getAuthService(), context.getAchievementService());
        }

        // Create default test user "a" only if not already present
        if (context.getAuthService().findByName("a").isEmpty()) {
            context.getAuthService().register(new User("a", "a"));
        }

        SwingUtilities.invokeLater(() -> {
            LoginGUI loginGUI = new LoginGUI(context);
            loginGUI.setVisible(true);
        });
    }
}
