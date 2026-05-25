package com.gamehub.social.domain;

import com.gamehub.core.storage.JsonConvertible;
import lombok.*;
import org.json.JSONException;
import org.json.JSONObject;

import javax.swing.*;

/**
 * Represents a game achievement.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Achievement implements JsonConvertible, Comparable<Achievement> {

    private String name;
    private int condition;
    @Builder.Default
    private String description = "";
    private AchievType type;
    @EqualsAndHashCode.Include
    private int id;
    private static int count = 0;
    private Icon icon;

    public Achievement(String name, String description, AchievType type, int condition) {
        this.name = name;
        this.condition = condition;
        this.description = description;
        this.id = count++;
        this.type = type;
    }

    public boolean checkCondition(int valueCondition) {
        return valueCondition >= condition;
    }

    public static void setCount(int count) {
        Achievement.count = count;
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public JSONObject toJson() {
        JSONObject achievement = new JSONObject();
        try {
            achievement.put("id", id);
            achievement.put("name", name);
            achievement.put("description", description);
            achievement.put("type", type);
            achievement.put("condition", condition);
            achievement.put("count", count);
        } catch (JSONException e) {
            System.err.println("Error serializing achievement: " + e.getMessage());
        }
        return achievement;
    }

    @Override
    public int compareTo(Achievement o) {
        return this.name.compareTo(o.name);
    }
}
