package hasmik.hakobyan.unihelp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Comment {
    private boolean isExpanded = false; // По умолчанию ответы скрыты

    private int repliesCount;
    private String id;
    private String userName;
    private String commentText;
    private String timestamp;
    private int likeCount;
    private String parentId; // <--- ДОБАВЛЕНО: ID главного комментария
    public Map<String, Boolean> likedBy = new HashMap<>();

    public Comment() { }

    public Comment(String id, String userName, String commentText, String timestamp, int likeCount, Map<String, Boolean> likedBy, String parentId) {
        this.id = id;
        this.userName = userName;
        this.commentText = commentText;
        this.timestamp = timestamp;
        this.likeCount = likeCount;
        this.likedBy = (likedBy != null) ? likedBy : new HashMap<>();
        this.parentId = parentId; // <--- ДОБАВЛЕНО
    }

    public String getInitial() {
        if (userName == null || userName.isEmpty()) return "?";
        return userName.substring(0, 1).toUpperCase();
    }

    public int getRepliesCount() {
        return repliesCount;
    }

    public void setRepliesCount(int repliesCount) {
        this.repliesCount = repliesCount;
    }

    public boolean isExpanded() { return isExpanded; }
    public void setExpanded(boolean expanded) { isExpanded = expanded; }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserName() { return userName; }
    public String getCommentText() { return commentText; }
    public String getTimestamp() { return timestamp; }
    public int getLikeCount() { return likeCount; }
    public void setLikeCount(int likeCount) { this.likeCount = likeCount; }
    public Map<String, Boolean> getLikedBy() { return likedBy == null ? new HashMap<>() : likedBy; }

    public String getParentId() { return parentId; } // <--- Геттер
    public void setParentId(String parentId) { this.parentId = parentId; } // <--- Сеттер
}