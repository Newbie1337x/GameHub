package com.gamehub.core.storage;

import com.gamehub.identity.domain.User;
import com.gamehub.social.domain.Achievement;
import com.gamehub.social.domain.AchievType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.TreeSet;

/**
 * Data transfer object for the application's persistent state.
 */
public record PersistenceState(
    TreeSet<User> users,
    HashMap<AchievType, ArrayList<Achievement>> achievements
) {}
