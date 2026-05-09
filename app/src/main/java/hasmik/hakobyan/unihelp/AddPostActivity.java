package hasmik.hakobyan.unihelp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class AddPostActivity extends AppCompatActivity {
    TextInputEditText etStoryContent;
    AutoCompleteTextView spinnerCategory;
    MaterialButton btnPublish;
    TextView etAuthorName, likeCount;
    FirebaseUser user;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_post);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        if (com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser() == null) {
            android.widget.Toast.makeText(this, "Please log in to post!", android.widget.Toast.LENGTH_SHORT).show();
            finish();
        } else {
            String databaseUrl = "https://unihelp-da855-default-rtdb.europe-west1.firebasedatabase.app/";

            databaseReference = FirebaseDatabase.getInstance(databaseUrl).getReference("forum_posts");
            etAuthorName = findViewById(R.id.etAuthorName);
            etStoryContent = findViewById(R.id.etStoryContent);
            btnPublish = findViewById(R.id.btnPublish);
            spinnerCategory = findViewById(R.id.spinnerCategory);
            likeCount = findViewById(R.id.tvLikeCount);

            user = FirebaseAuth.getInstance().getCurrentUser();
            etAuthorName.setText(user.getDisplayName());
            String[] categories = getResources().getStringArray(R.array.forum_categories);

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_list_item_1,
                    categories
            );

            spinnerCategory.setAdapter(adapter);

            btnPublish.setOnClickListener(v -> {
                FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                if (currentUser == null) {
                    Toast.makeText(this, "Please log in to post!", Toast.LENGTH_SHORT).show();
                    return;
                }

                String author = currentUser.getDisplayName();
                if (author == null || author.isEmpty()) author = "Anonymous";

                String content = etStoryContent.getText().toString().trim();
                String category = spinnerCategory.getText().toString().trim();


                if (content.isEmpty() || category.isEmpty()) {
                    Toast.makeText(this, "Fill all fields!", Toast.LENGTH_SHORT).show();
                    return;
                }

                String postId = databaseReference.push().getKey();
                Map<String, Boolean>  emptyLikes = new HashMap<>();
                long timestamp = System.currentTimeMillis();
                ForumPost newPost = new ForumPost(postId, author, content, category, timestamp, 0, emptyLikes);

                if (postId != null) {
                    btnPublish.setEnabled(false); // Prevent double-clicking

                    databaseReference.child(postId).setValue(newPost)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(AddPostActivity.this, "Published!", Toast.LENGTH_SHORT).show();
                                finish(); // Only close the activity once it is actually saved
                            })
                            .addOnFailureListener(e -> {
                                btnPublish.setEnabled(true);
                                Toast.makeText(AddPostActivity.this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                }
            });
        }
    }
}