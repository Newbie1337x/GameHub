package com.gamehub.core.utils;

import javax.swing.*;
import java.net.URL;

/**
 * Centralized resource management for the application.
 * Ensures safe loading of icons and assets.
 */
public class ResourceManager {

    /**
     * Safely loads an icon from the classpath.
     * Returns a default icon or null if the resource is missing, preventing NPE.
     */
    public static ImageIcon loadIcon(String path) {
        try {
            URL url = ResourceManager.class.getResource(path);
            if (url != null) {
                return new ImageIcon(url);
            }
            System.err.println(">>> [ResourceManager] Resource not found: " + path);
        } catch (Exception e) {
            System.err.println(">>> [ResourceManager] Error loading resource " + path + ": " + e.getMessage());
        }
        return null;
    }

    /**
     * Specialized loader for common headers.
     */
    public static ImageIcon loadHeader(String fileName) {
        return loadIcon("/com/gamehub/images/headers/" + fileName);
    }

    /**
     * Specialized loader for achievement badges.
     */
    public static ImageIcon loadBadge(String fileName) {
        return loadIcon("/com/gamehub/images/achievements/" + fileName);
    }
}
