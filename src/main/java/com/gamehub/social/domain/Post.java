package com.gamehub.social.domain;

import com.gamehub.core.storage.JsonConvertible;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.json.JSONObject;

/**
 * Represents a social post in the application.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Post implements JsonConvertible {
    
    private String message;
    @Builder.Default
    private boolean fav = false;
    private String user;

    public Post(String message) {
        this.message = message;
    }

    public Post(String user, String message) {
        this.user = user;
        this.message = message;
    }

    @Override
    public String toString() {
        return message + ": " + user;
    }

    @Override
    public JSONObject toJson() {
        JSONObject post = new JSONObject();
        post.put("message", message);
        post.put("fav", fav);
        post.put("user", user);
        return post;
    }
}
