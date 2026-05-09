package hasmik.hakobyan.unihelp;

import android.text.SpannableString; // Нужно добавить этот импорт
import com.google.firebase.database.Exclude; // И этот для игнорирования полей базой данных

import java.util.HashMap;
import java.util.Map;

public class ForumPost {
    public String id;
    public String userName;
    public int likeCount;
    public String storyText;
    public String category;
    public long timestamp;
    public boolean isLiked = false;
    public Map<String, Boolean> likedBy = new HashMap<>();

    @Exclude
    private SpannableString spannableStoryText;

    public ForumPost(String id, String userName, String storyText, String category, long timestamp, int likeCount, Map<String, Boolean> likedBy) {
        this.id = id;
        this.userName = userName;
        this.storyText = storyText;
        this.category = category;
        this.timestamp = timestamp;
        this.likeCount = likeCount;
        this.likedBy = likedBy;
    }
    public boolean checkIfILikedIt(String myName) {
        if (likedBy != null && likedBy.containsKey(myName)) {
            return likedBy.get(myName);
        }
        return false;
    }
    public ForumPost() {
    }

    @Exclude
    public SpannableString getSpannableStoryText() {
        return spannableStoryText;
    }

    @Exclude
    public void setSpannableStoryText(SpannableString spannableStoryText) {
        this.spannableStoryText = spannableStoryText;
    }
}