package hasmik.hakobyan.unihelp;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CommentsActivity extends AppCompatActivity {
    List<Comment> commentList;
    private RecyclerView recyclerView;
    private CommentsAdapter commentsAdapter;
    ImageButton sendButton;
    EditText etComment;
    private TextView tvUserName, tvCategory, tvTimestamp, tvStoryText;
    private RecyclerView rvComments;
    private String postId;
    DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_comments);

        tvUserName = findViewById(R.id.tvUserName);
        tvCategory = findViewById(R.id.tvCategory);
        tvTimestamp = findViewById(R.id.tvTimestamp);
        tvStoryText = findViewById(R.id.tvStoryText);
        rvComments = findViewById(R.id.rvComments);

        postId = getIntent().getStringExtra("POST_ID");

        if (postId != null) {
            loadPostDetails(postId);
            loadComments(postId);
        }
        commentList = new ArrayList<>();
        recyclerView = findViewById(R.id.rvComments);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
// In onCreate, after getting postId
        commentsAdapter = new CommentsAdapter(commentList, postId);
        recyclerView.setAdapter(commentsAdapter);
        sendButton = findViewById(R.id.btnSend);
        etComment = findViewById(R.id.etComment);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        sendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String userText = etComment.getText().toString().trim();

                if (!userText.isEmpty() && postId != null) {
                    FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                    if (user == null) return;
                    // DON'T just use getInstance().getReference()
// DO use the URL version:
                    DatabaseReference commentsRef = FirebaseDatabase.getInstance("https://unihelp-da855-default-rtdb.europe-west1.firebasedatabase.app/")
                            .getReference("comments")
                            .child(postId);// Привязываем к ID поста

                    String commentId = commentsRef.push().getKey();

                    SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
                    String currentTime = sdf.format(new Date());

                    // 2. Создаем объект (имя берем из профиля или ставим Anonymous)
                    String authorName = user.getDisplayName() != null ? user.getDisplayName() : "Anonymous";
                    Map<String, Boolean>  emptyLikes = new HashMap<>();
                    Comment newComment = new Comment(commentId, authorName, userText, currentTime, 0,emptyLikes);

                    // 3. Отправляем в Firebase
                    if (commentId != null) {
                        commentsRef.child(commentId).setValue(newComment)
                                .addOnSuccessListener(aVoid -> {
                                    etComment.setText("");
                                    // Список обновится автоматически через loadComments или можно добавить вручную:
                                    // commentList.add(newComment);
                                    // commentsAdapter.notifyItemInserted(commentList.size() - 1);
                                })
                                .addOnFailureListener(e -> Toast.makeText(CommentsActivity.this, "Error sending", Toast.LENGTH_SHORT).show());
                    }
                }
            }
        });
    }

    private void loadPostDetails(String postId) {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("forum_posts").child(postId);
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String category = snapshot.child("category").getValue(String.class);
                    String userName = snapshot.child("userName").getValue(String.class); // Убедись, что это поле есть в БД
                    String storyText = snapshot.child("storyText").getValue(String.class);
                    Object timestampObj = snapshot.child("timestamp").getValue();
                    SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
                    long timeInMillis = (long) timestampObj;
                    String timestamp = sdf.format(new Date(timeInMillis));
                    int color = getCategoryColor(CommentsActivity.this, category);
                    tvCategory.setTextColor(color);
                    tvCategory.setText(category);
                    tvUserName.setText(userName != null ? userName : "Anonymous");
                    tvStoryText.setText(storyText);
                    tvTimestamp.setText(timestamp);
                }
            }

            private int getCategoryColor(Context context, String category) {
                if (category == null)
                    return ContextCompat.getColor(context, android.R.color.darker_gray);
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

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CommentsActivity.this, "Error loading post", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void loadComments(String postId) {
        DatabaseReference ref = FirebaseDatabase.getInstance("https://unihelp-da855-default-rtdb.europe-west1.firebasedatabase.app/")
                .getReference("comments")
                .child(postId);

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                commentList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    Comment comment = dataSnapshot.getValue(Comment.class);
                    if (comment != null) {
                        // --- THE FIX IS HERE ---
                        // This sets the unique Firebase key into the 'id' field
                        comment.setId(dataSnapshot.getKey());

                        commentList.add(0, comment);
                    }
                }
                commentsAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CommentsActivity.this, "Failed to load comments", Toast.LENGTH_SHORT).show();
            }
        });
    }
}