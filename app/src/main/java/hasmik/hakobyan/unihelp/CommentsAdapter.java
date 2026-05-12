package hasmik.hakobyan.unihelp;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.List;

public class CommentsAdapter extends RecyclerView.Adapter<CommentsAdapter.ViewHolder> {
    List<Comment> commentList;
    private final int[] avatarColors = {
            Color.parseColor("#F44336"), // Red
            Color.parseColor("#E91E63"), // Pink
            Color.parseColor("#9C27B0"), // Purple
            Color.parseColor("#673AB7"), // Deep Purple
            Color.parseColor("#3F51B5"), // Indigo
            Color.parseColor("#2196F3"), // Blue
            Color.parseColor("#009688"), // Teal
            Color.parseColor("#4CAF50"), // Green
            Color.parseColor("#FF9800"), // Orange
            Color.parseColor("#795548")  // Brown
    };


    @NonNull
    @Override
    public CommentsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_comment, parent, false);
        return new CommentsAdapter.ViewHolder(view);
    }

    // Inside CommentsAdapter.java
    private String postId;

    public CommentsAdapter(List<Comment> commentList, String postId) {
        this.commentList = commentList;
        this.postId = postId;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Comment comment = commentList.get(position);

        // Set Basic Data
        holder.tvCommentUser.setText(comment.getUserName());
        holder.tvCommentBody.setText(comment.getCommentText());
        holder.tvCommentDate.setText("• " + comment.getTimestamp());
        holder.tvInitial.setText(comment.getInitial());

        // Set Like Count UI safely
        if (holder.tvLikeCount != null) {
            holder.tvLikeCount.setText(String.valueOf(comment.getLikeCount()));
        }
        int colorIndex = Math.abs(comment.getInitial().hashCode()) % avatarColors.length;
        int selectedColor = avatarColors[colorIndex];
        if (holder.avatarContainer != null) {
            Drawable background = holder.avatarContainer.getBackground();
            if (background != null) {
                background.setTint(selectedColor);
            }
        }
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null || comment.getId() == null) return;

        String currentUserName = currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "Anonymous";

        // Check Like State
        boolean isLiked = comment.getLikedBy().containsKey(currentUserName);
        holder.tvLikeAction.setTextColor(isLiked ? Color.BLUE : Color.GRAY);
        holder.tvLikeCount.setTextColor(isLiked ? Color.BLUE : Color.GRAY);

        // Database Reference (Correct path: comments -> postId -> commentId)
        DatabaseReference commentRef = FirebaseDatabase.getInstance("https://unihelp-da855-default-rtdb.europe-west1.firebasedatabase.app/")
                .getReference("comments")
                .child(postId)
                .child(comment.getId());

        holder.tvLikeAction.setOnClickListener(v -> {
            if (comment.getLikedBy().containsKey(currentUserName)) {
                // Unlike
                comment.setLikeCount(comment.getLikeCount() - 1);
                comment.getLikedBy().remove(currentUserName);
            } else {
                // Like
                comment.setLikeCount(comment.getLikeCount() + 1);
                comment.getLikedBy().put(currentUserName, true);
            }

            // Update UI
            holder.tvLikeAction.setTextColor(comment.getLikedBy().containsKey(currentUserName) ? Color.BLUE : Color.GRAY);
            if (holder.tvLikeCount != null) {
                holder.tvLikeCount.setText(String.valueOf(comment.getLikeCount()));
            }

            // Save to Firebase
            commentRef.child("likedBy").setValue(comment.getLikedBy());
            commentRef.child("likeCount").setValue(comment.getLikeCount());
        });
    }

    @Override
    public int getItemCount() {
        return commentList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public FrameLayout avatarContainer;
        public TextView tvInitial;
        public TextView tvCommentUser;
        public TextView tvCommentBody;
        public LinearLayout llActions;
        public TextView tvLikeAction;
        public TextView tvReplyAction;
        public TextView tvCommentDate;
        public TextView tvViewReplies;
        public TextView tvLikeCount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvLikeCount = itemView.findViewById(R.id.tvLikeCount);
            avatarContainer = itemView.findViewById(R.id.avatarContainer);
            tvInitial = itemView.findViewById(R.id.tvInitial);
            tvCommentUser = itemView.findViewById(R.id.tvCommentUser);
            tvCommentBody = itemView.findViewById(R.id.tvCommentBody);
            llActions = itemView.findViewById(R.id.llActions);
            tvLikeAction = itemView.findViewById(R.id.tvLikeAction);
            tvReplyAction = itemView.findViewById(R.id.tvReplyAction);
            tvCommentDate = itemView.findViewById(R.id.tvCommentDate);
            tvViewReplies = itemView.findViewById(R.id.tvViewReplies);
        }
    }
}
