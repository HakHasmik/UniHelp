package hasmik.hakobyan.unihelp;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CommentsAdapter extends RecyclerView.Adapter<CommentsAdapter.ViewHolder> {
    List<Comment> commentList;
    Context context;
    private String postId;
    private OnReplyClickListener replyClickListener; // <--- ДОБАВЛЕНО

    public interface OnReplyClickListener { // <--- ИНТЕРФЕЙС
        void onReplyClick(Comment comment);
    }

    private final int[] avatarColors = {Color.parseColor("#F44336"), Color.parseColor("#E91E63"), Color.parseColor("#9C27B0"), Color.parseColor("#673AB7"), Color.parseColor("#3F51B5"), Color.parseColor("#2196F3"), Color.parseColor("#009688"), Color.parseColor("#4CAF50"), Color.parseColor("#FF9800"), Color.parseColor("#795548")};

    public CommentsAdapter(List<Comment> commentList, String postId, OnReplyClickListener listener) {
        this.commentList = commentList;
        this.postId = postId;
        this.replyClickListener = listener;
    }

    public void setContext(Context context) {
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_comment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Comment comment = commentList.get(position);

        // --- ЛОГИКА ОТСТУПА (ИНСТА-СТИЛЬ) ---
        ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) holder.avatarContainer.getLayoutParams();
        float density = holder.itemView.getContext().getResources().getDisplayMetrics().density;

        if (comment.getParentId() != null) {
            params.setMarginStart((int) (45 * density)); // Сдвигаем аватар вправо
            params.width = (int) (45 * density); // Уменьшаем аватар
            params.height = (int) (45 * density);
            holder.tvViewReplies.setVisibility(View.GONE);
        } else {
            params.setMarginStart(0);
            params.width = (int) (70 * density);
            params.height = (int) (70 * density);
            holder.tvViewReplies.setVisibility(View.GONE); // Пока скрываем кнопку "view", так как список плоский
        }

        holder.avatarContainer.setLayoutParams(params);

        holder.tvCommentUser.setText(comment.getUserName());
        holder.tvCommentBody.setText(comment.getCommentText());
        holder.tvCommentDate.setText("• " + comment.getTimestamp());
        holder.tvInitial.setText(comment.getInitial());
        if (holder.tvLikeCount != null)
            holder.tvLikeCount.setText(String.valueOf(comment.getLikeCount()));

        int colorIndex = Math.abs(comment.getInitial().hashCode()) % avatarColors.length;
        if (holder.avatarContainer != null) {
            Drawable background = holder.avatarContainer.getBackground();
            if (background != null) background.setTint(avatarColors[colorIndex]);
        }

        // Reply Click
        holder.tvReplyAction.setOnClickListener(v -> {
            if (replyClickListener != null) replyClickListener.onReplyClick(comment);
        });

        // Like Logic (ОСТАВЛЕНА БЕЗ ИЗМЕНЕНИЙ)
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null || comment.getId() == null) return;
        if (comment.getUserName() != null && comment.getUserName().equals(currentUser.getDisplayName())) {
            holder.tvDelete.setVisibility(View.VISIBLE);
            holder.tvDelete.setOnClickListener(v ->
                    showDeleteDialog(postId, comment.getId(),position, holder)
            );
        } else {
            holder.tvDelete.setVisibility(View.GONE);
        }
        String currentUserName = currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "Anonymous";
        boolean isLiked = comment.getLikedBy().containsKey(currentUserName);
        holder.tvLikeAction.setTextColor(isLiked ? Color.BLUE : Color.GRAY);
        holder.tvLikeCount.setTextColor(isLiked ? Color.BLUE : Color.GRAY);

        DatabaseReference commentRef = FirebaseDatabase.getInstance("https://unihelp-da855-default-rtdb.europe-west1.firebasedatabase.app/")
                .getReference("comments").child(postId).child(comment.getId());

        holder.tvLikeAction.setOnClickListener(v -> {
            if (comment.getLikedBy().containsKey(currentUserName)) {
                comment.setLikeCount(comment.getLikeCount() - 1);
                comment.getLikedBy().remove(currentUserName);
            } else {
                comment.setLikeCount(comment.getLikeCount() + 1);
                comment.getLikedBy().put(currentUserName, true);
            }
            holder.tvLikeAction.setTextColor(comment.getLikedBy().containsKey(currentUserName) ? Color.BLUE : Color.GRAY);
            holder.tvLikeCount.setText(String.valueOf(comment.getLikeCount()));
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
        public TextView tvInitial, tvCommentUser, tvCommentBody, tvLikeAction, tvReplyAction, tvCommentDate, tvViewReplies, tvLikeCount;
        ImageView tvDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvLikeCount = itemView.findViewById(R.id.tvLikeCount);
            avatarContainer = itemView.findViewById(R.id.avatarContainer);
            tvInitial = itemView.findViewById(R.id.tvInitial);
            tvCommentUser = itemView.findViewById(R.id.tvCommentUser);
            tvCommentBody = itemView.findViewById(R.id.tvCommentBody);
            tvLikeAction = itemView.findViewById(R.id.tvLikeAction);
            tvReplyAction = itemView.findViewById(R.id.tvReplyAction);
            tvCommentDate = itemView.findViewById(R.id.tvCommentDate);
            tvViewReplies = itemView.findViewById(R.id.tvViewReplies);
            tvDelete = itemView.findViewById(R.id.tvDelete);
        }
    }

    private void showDeleteDialog(String postId, String commentId, int position, ViewHolder holder) {
        new AlertDialog.Builder(holder.itemView.getContext(), com.google.android.material.R.style.Theme_MaterialComponents_DayNight_Dialog_Alert)
                .setTitle("Delete Comment")
                .setMessage("Are you sure you want to delete this comment?")
                .setPositiveButton("Delete", (dialog, which) -> deleteCommentFromFirebase(postId, commentId, position, holder))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteCommentFromFirebase(String postId, String commentId, int position, ViewHolder holder) {
        DatabaseReference ref = FirebaseDatabase.getInstance("https://unihelp-da855-default-rtdb.europe-west1.firebasedatabase.app/")
                .getReference("comments")
                .child(postId);

        // 1. Delete the main comment
        ref.child(commentId).removeValue().addOnSuccessListener(aVoid -> {

            // 2. Query for all replies that have this comment as their parent
            ref.orderByChild("parentId").equalTo(commentId)
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            for (DataSnapshot ds : snapshot.getChildren()) {
                                ds.getRef().removeValue(); // Delete each reply found
                            }

                            // 3. Update the UI list
                            if (position != RecyclerView.NO_POSITION && position < commentList.size()) {
                                // Logic to remove the parent and potentially visible replies from your list
                                commentList.remove(position);
                                notifyItemRemoved(position);
                                Toast.makeText(holder.itemView.getContext(), "Deleted comment and replies", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            // Handle error
                        }
                    });

        }).addOnFailureListener(e -> {
            Toast.makeText(holder.itemView.getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}