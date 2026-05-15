package hasmik.hakobyan.unihelp;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Toolbar;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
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
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CommentsActivity extends AppCompatActivity {
    private List<Comment> commentList;
    private CommentsAdapter commentsAdapter;
    private ImageButton sendButton;
    private EditText etComment;
    private TextView tvUserName, tvCategory, tvTimestamp, tvStoryText;
    private RecyclerView rvComments;
    private String postId;
    private String selectedParentId = null; // Для хранения ID комментария, на который отвечаем

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_comments);

        // Инициализация View
        tvUserName = findViewById(R.id.tvUserName);
        tvCategory = findViewById(R.id.tvCategory);
        tvTimestamp = findViewById(R.id.tvTimestamp);
        tvStoryText = findViewById(R.id.tvStoryText);
        rvComments = findViewById(R.id.rvComments);
        sendButton = findViewById(R.id.btnSend);
        etComment = findViewById(R.id.etComment);
        androidx.appcompat.widget.Toolbar  toolbar = findViewById(R.id.toolbar);
        toolbar.setOnClickListener(v -> finish());

        postId = getIntent().getStringExtra("POST_ID");
        commentList = new ArrayList<>();

        // Настройка RecyclerView
        rvComments.setLayoutManager(new LinearLayoutManager(this));
        // Инициализация адаптера с обработчиком клика на "Reply"
        commentsAdapter = new CommentsAdapter(commentList, postId, new CommentsAdapter.OnReplyClickListener() {
            @Override
            public void onReplyClick(Comment comment) {
                // Если мы отвечаем на уже существующий ответ, родителем всё равно ставим главный коммент
                selectedParentId = (comment.getParentId() == null) ? comment.getId() : comment.getParentId();
                etComment.setTextColor(Color.BLUE);
                etComment.setText("@" + comment.getUserName() + " ");
                etComment.setTextColor(Color.BLACK);

                etComment.setSelection(etComment.getText().length()); // Курсор в конец
                etComment.requestFocus();
            }
        });
        rvComments.setAdapter(commentsAdapter);
        commentsAdapter.setContext(this);

        if (postId != null) {
            loadPostDetails(postId);
            loadComments(postId);
        }

        sendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                postComment();
            }
        });

    }

    private void postComment() {
        String userText = etComment.getText().toString().trim();
        if (userText.isEmpty() || postId == null) return;

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        DatabaseReference commentsRef = FirebaseDatabase.getInstance("https://unihelp-da855-default-rtdb.europe-west1.firebasedatabase.app/")
                .getReference("comments")
                .child(postId);

        String commentId = commentsRef.push().getKey();
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        String currentTime = sdf.format(new Date());
        String authorName = user.getDisplayName() != null ? user.getDisplayName() : "Anonymous";

        Map<String, Boolean> emptyLikes = new HashMap<>();

        // Создаем объект комментария с учетом parentId
        Comment newComment = new Comment(commentId, authorName, userText, currentTime, 0, emptyLikes, selectedParentId);

        if (commentId != null) {
            commentsRef.child(commentId).setValue(newComment)
                    .addOnSuccessListener(aVoid -> {
                        etComment.setText("");
                        selectedParentId = null; // Сбрасываем состояние ответа после отправки
                    })
                    .addOnFailureListener(e -> Toast.makeText(CommentsActivity.this, "Error sending", Toast.LENGTH_SHORT).show());
        }
    }

    private void loadComments(String postId) {
        DatabaseReference ref = FirebaseDatabase.getInstance("https://unihelp-da855-default-rtdb.europe-west1.firebasedatabase.app/")
                .getReference("comments")
                .child(postId);

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Comment> allCommentsFromDb = new ArrayList<>();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    Comment comment = dataSnapshot.getValue(Comment.class);
                    if (comment != null) {
                        comment.setId(dataSnapshot.getKey());
                        allCommentsFromDb.add(comment);
                    }
                }

                // Сортировка: Сначала главные (новые сверху), затем их ответы под ними
                commentList.clear();

                // 1. Создаем список только главных комментариев
                List<Comment> mainComments = new ArrayList<>();
                for (Comment c : allCommentsFromDb) {
                    if (c.getParentId() == null) mainComments.add(c);
                }

                // Опционально: новые посты сверху
                Collections.reverse(mainComments);

                // 2. Для каждого главного комментария ищем его ответы
                for (Comment main : mainComments) {
                    commentList.add(main);
                    for (Comment potentialReply : allCommentsFromDb) {
                        if (main.getId().equals(potentialReply.getParentId())) {
                            commentList.add(potentialReply);
                        }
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

    private void loadPostDetails(String postId) {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("forum_posts").child(postId);
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String category = snapshot.child("category").getValue(String.class);
                    String userName = snapshot.child("userName").getValue(String.class);
                    String storyText = snapshot.child("storyText").getValue(String.class);
                    Object timestampObj = snapshot.child("timestamp").getValue();

                    if (timestampObj != null) {
                        long timeInMillis = (long) timestampObj;
                        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
                        tvTimestamp.setText(sdf.format(new Date(timeInMillis)));
                    }

                    tvCategory.setText(category);
                    tvCategory.setTextColor(getCategoryColor(CommentsActivity.this, category));
                    tvUserName.setText(userName != null ? userName : "Anonymous");
                    tvStoryText.setText(storyText);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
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
}