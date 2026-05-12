package hasmik.hakobyan.unihelp;

import androidx.appcompat.app.AlertDialog;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ForumAdapter extends RecyclerView.Adapter<ForumAdapter.ViewHolder> {
    List<ForumPost> forumPostListView;
    private Context context;

    public ForumAdapter(List<ForumPost> forumPostListView, Context context) {
        this.forumPostListView = forumPostListView;
        this.context = context;
    }
    public void updateList(List<ForumPost> newList) {
        this.forumPostListView = newList;
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public ForumAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_forum_post, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ForumAdapter.ViewHolder holder, int position) {
        ForumPost forumPost = forumPostListView.get(position);
        holder.tvUserName.setText(forumPost.userName != null ? forumPost.userName : "Anonymous");
        holder.tvCategory.setText(forumPost.category);
        String postId = forumPost.id;
        DatabaseReference commentsRef = FirebaseDatabase.getInstance("https://unihelp-da855-default-rtdb.europe-west1.firebasedatabase.app/")
                .getReference("comments")
                .child(postId);

        commentsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                long count = snapshot.getChildrenCount();
                holder.tvCommentCount.setText(String.valueOf(count));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                holder.tvCommentCount.setText("0");
            }
        });        if (forumPost.getSpannableStoryText() != null) {
            holder.tvStoryText.setText(forumPost.getSpannableStoryText());
        } else {
            holder.tvStoryText.setText(forumPost.storyText);
        }        holder.tvLikeCount.setText(String.valueOf(forumPost.likeCount));

        DatabaseReference databaseReference = FirebaseDatabase.getInstance("https://unihelp-da855-default-rtdb.europe-west1.firebasedatabase.app/")
                .getReference("forum_posts");

        int color = getCategoryColor(holder.itemView.getContext(), forumPost.category);
        holder.tvCategory.setTextColor(color);

        // 5. Date Formatting
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
        holder.tvTimestamp.setText(sdf.format(new Date(forumPost.timestamp)));
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            // 6. Delete Button Logic
            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
            if (currentUser != null && forumPost.userName != null && forumPost.userName.equals(currentUser.getDisplayName())) {
                holder.btnDelete.setVisibility(View.VISIBLE);
                holder.btnDelete.setOnClickListener(v -> showDeleteDialog(forumPost.id, holder.getAdapterPosition()));
            } else {
                holder.btnDelete.setVisibility(View.GONE);
            }
            boolean userHasLiked = forumPost.likedBy.containsKey(currentUser.getDisplayName());

            if (userHasLiked) {
                holder.tvLike.setImageResource(R.drawable.liked_filled);
            } else {
                holder.tvLike.setImageResource(R.drawable.liked);
            }

            holder.tvLike.setOnClickListener(v -> {
                if (forumPost.likedBy.containsKey(currentUser.getDisplayName())) {
                    forumPost.isLiked = false;
                    forumPost.likeCount--;
                    databaseReference.child(forumPost.id).child("likedBy").child(currentUser.getDisplayName()).removeValue();
                    forumPost.likedBy.remove(currentUser.getDisplayName());
                    holder.tvLike.setImageResource(R.drawable.liked);
                } else {
                    forumPost.isLiked = true;
                    forumPost.likeCount++;
                    holder.tvLike.setImageResource(R.drawable.liked_filled);
                    forumPost.likedBy.put(currentUser.getDisplayName(), true);

                    databaseReference.child(forumPost.id).child("likedBy").child(currentUser.getDisplayName()).setValue(true);
                }

                // Update UI (Convert int to String)
                holder.tvLikeCount.setText(String.valueOf(forumPost.likeCount));

                // Update Firebase
                if (forumPost.id != null) {
                    databaseReference.child(forumPost.id).child("likeCount").setValue(forumPost.likeCount);
                }
            });
            holder.ivComment.setOnClickListener(v ->{
                Intent intent = new Intent(v.getContext(), CommentsActivity.class);
                intent.putExtra("POST_ID", forumPost.id);
                v.getContext().startActivity(intent);
            });
        }
    }

    @Override
    public int getItemCount() {
        return forumPostListView.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvUserName, tvCategory, tvStoryText, tvTimestamp, tvLikeCount,tvCommentCount;
        ImageView btnDelete, tvLike,ivComment;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvStoryText = itemView.findViewById(R.id.tvStoryText);
            tvCommentCount = itemView.findViewById(R.id.tvCommentCount);
            ivComment = itemView.findViewById(R.id.ivComment);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
            tvLike = itemView.findViewById(R.id.tvLike);
            tvLikeCount = itemView.findViewById(R.id.tvLikeCount);
            btnDelete = itemView.findViewById(R.id.tvDelete);
        }
    }

    private int getCategoryColor(Context context, String category) {
        if (category == null) return ContextCompat.getColor(context, android.R.color.darker_gray);
        switch (category) {
            case "Technology & IT":
                return ContextCompat.getColor(context, R.color.it);
            case "Healthcare & Medicine":
                return ContextCompat.getColor(context, R.color.light_green);
            case "Science & Research":
                return ContextCompat.getColor(context, R.color.science);
            case "Business & Finance":
                return ContextCompat.getColor(context, R.color.finance);
            case "Education & Training":
                return ContextCompat.getColor(context, R.color.green);
            case "Engineering":
                return ContextCompat.getColor(context, R.color.engineering);
            case "Design & Arts":
                return ContextCompat.getColor(context, R.color.arts);
            case "Sales & Marketing":
                return ContextCompat.getColor(context, R.color.marketing);
            case "Law & Gov":
                return ContextCompat.getColor(context, R.color.law);
            default:
                return ContextCompat.getColor(context, android.R.color.darker_gray);
        }
    }

    private void showDeleteDialog(String postId, int position) {
        new AlertDialog.Builder(context, com.google.android.material.R.style.Theme_MaterialComponents_DayNight_Dialog_Alert)
                .setTitle("Delete Post")
                .setMessage("Are you sure you want to delete this post?")
                .setPositiveButton("Delete", (dialog, which) -> deletePostFromFirebase(postId, position))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deletePostFromFirebase(String postId, int position) {
        DatabaseReference ref = FirebaseDatabase.getInstance("https://unihelp-da855-default-rtdb.europe-west1.firebasedatabase.app/")
                .getReference("forum_posts");

        ref.child(postId).removeValue().addOnSuccessListener(aVoid -> {
            if (position != RecyclerView.NO_POSITION && position < forumPostListView.size()) {
                forumPostListView.remove(position);
                notifyItemRemoved(position);
            }
            Toast.makeText(context, "Post deleted", Toast.LENGTH_SHORT).show();
        });
    }
}