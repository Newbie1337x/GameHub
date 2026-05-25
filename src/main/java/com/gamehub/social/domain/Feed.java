package com.gamehub.social.domain;

import com.gamehub.core.exception.NonExistObjectException;
import com.gamehub.core.storage.JsonConvertible;
import com.gamehub.core.storage.JsonUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * Represents a user activity feed.
 */
@Data
@AllArgsConstructor
public class Feed implements JsonConvertible {
    
    private ArrayList<Post> posts;

    public Feed() {
        this.posts = new ArrayList<>();
    }

    public void createPost(String content, String username) {
        if (posts == null) {
            posts = new ArrayList<>();
        }
        posts.add(new Post(username, content));
    }

    public void deletePost(Post post) {
        if (posts != null) {
            posts.remove(post);
        }
    }

    @Override
    public JSONObject toJson() {
        JSONObject feed = new JSONObject();
        feed.put("post", JsonUtil.toJsonArray(posts));
        return feed;
    }
}
