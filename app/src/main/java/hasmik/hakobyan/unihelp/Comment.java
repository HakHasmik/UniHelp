package hasmik.hakobyan.unihelp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Comment {
    private String id;
    private String userName;
    private String commentText;
    private String timestamp;
    private int likeCount; // Use ONLY this one
    private List<Comment> replies = new ArrayList<>();
    public Map<String, Boolean> likedBy = new HashMap<>();

    public Comment() {
        // Required for Firebase
    }

    public Comment(String id, String userName, String commentText, String timestamp, int likeCount, Map<String, Boolean> likedBy) {
        this.id = id;
        this.userName = userName;
        this.commentText = commentText;
        this.timestamp = timestamp;
        this.likeCount = likeCount;
        this.likedBy = (likedBy != null) ? likedBy : new HashMap<>();
    }

    // Helpers
    public String getInitial() {
        if (userName == null || userName.isEmpty()) return "?";
        return userName.substring(0, 1).toUpperCase();
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserName() { return userName; }
    public String getCommentText() { return commentText; }
    public String getTimestamp() { return timestamp; }

    public int getLikeCount() { return likeCount; }
    public void setLikeCount(int likeCount) { this.likeCount = likeCount; }

    public Map<String, Boolean> getLikedBy() {
        return likedBy == null ? new HashMap<>() : likedBy;
    }
}