package hasmik.hakobyan.unihelp;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ForumActivity extends AppCompatActivity {
    List<ForumPost> forumPosts;
    private RecyclerView rvForum;
    private ForumAdapter forumAdapter;
    AutoCompleteTextView spinnerSort;
    ImageView search_button;
    ExtendedFloatingActionButton fabMyPosts,fabAddPost;
    LinearLayout searchBlock, liked;
    EditText etSearch;
    String selectedSort;
    FirebaseUser user;
    private Button all, btnIT, btnMed, btnScience, btnBusiness, btnEdu, btnEng, btnArts, btnSales, btnLaw;
    DatabaseReference ref = FirebaseDatabase.getInstance("https://unihelp-da855-default-rtdb.europe-west1.firebasedatabase.app")
            .getReference("forum_posts");
    private boolean isLikedFilterActive = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forum);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        forumPosts = new ArrayList<>();
        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();

                overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
            }
        });

// Java

        fabMyPosts = findViewById(R.id.fabMyPost);
        fabMyPosts.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.white));

        fabMyPosts.setOnClickListener(v -> {
            fetchMyPosts();
            fabMyPosts.setTextColor(ContextCompat.getColor(this, R.color.white));
            v.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.green));
        });
// Java
        fabMyPosts.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.white));

        spinnerSort = findViewById(R.id.spinnerSort);
        search_button = findViewById(R.id.search_button);
        searchBlock = findViewById(R.id.searchBlock);
        etSearch = findViewById(R.id.etSearch);
        LinearLayout likedContainer = findViewById(R.id.liked);
        ImageView checkButton = findViewById(R.id.check_button);

        likedContainer.setOnClickListener(v -> {
            // Toggle your logic variable
            isLikedFilterActive = !isLikedFilterActive;

            // Toggle the image source
            if (isLikedFilterActive) {
                // ADD the checkmark
                checkButton.setImageResource(R.drawable.check);
            } else {
                checkButton.setImageDrawable(null);
                // Reset background
            }
            fabMyPosts.setTextColor(ContextCompat.getColor(this, R.color.green));
            fabMyPosts.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.white));
            filter_posts(etSearch.getText().toString());
        });
        search_button.setOnClickListener(v -> {
            if (searchBlock.getVisibility() == GONE) searchBlock.setVisibility(VISIBLE);
            else {
                searchBlock.setVisibility(GONE);
                forumAdapter.updateList(forumPosts);
                filter_posts(etSearch.getText().toString());
                etSearch.setText("");
            }
            fabMyPosts.setTextColor(ContextCompat.getColor(this, R.color.green));
            fabMyPosts.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.white));

        });
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {

            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().toLowerCase().trim();
                filter_posts(query);
            }


        });
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.sort_options, android.R.layout.simple_spinner_item);

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerSort.setAdapter(adapter);
        spinnerSort.setOnItemClickListener((parent, view, position, id) -> {
            selectedSort = parent.getItemAtPosition(position).toString();

            applyCurrentSort(forumPosts);

            filter_posts(etSearch.getText().toString());
        });


        loadAllPosts();

        rvForum = findViewById(R.id.rvForum);
        rvForum.setLayoutManager(new LinearLayoutManager(this));

        forumAdapter = new ForumAdapter(forumPosts, this);
        rvForum.setAdapter(forumAdapter);
        fabAddPost = findViewById(R.id.fabAddPost);
        fabAddPost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(ForumActivity.this, AddPostActivity.class);
                startActivity(i);

            }
        });
        all = findViewById(R.id.all);
        btnIT = findViewById(R.id.btnIT);
        btnMed = findViewById(R.id.btnMed);
        btnScience = findViewById(R.id.btnScience);
        btnBusiness = findViewById(R.id.btnBusiness);
        btnEdu = findViewById(R.id.btnEdu);
        btnEng = findViewById(R.id.btnEng);
        btnArts = findViewById(R.id.btnArts);
        btnSales = findViewById(R.id.btnSales);
        btnLaw = findViewById(R.id.btnLaw);
        btnIT.setOnClickListener(v -> {
            updateButtonStyles(btnIT);
            loadProfessions("Technology & IT");
        });

        btnMed.setOnClickListener(v -> {
            loadProfessions("Healthcare & Medicine");
            updateButtonStyles(btnMed);
        });

        btnScience.setOnClickListener(v -> {
            loadProfessions("Science & Research");
            updateButtonStyles(btnScience);
        });

        btnBusiness.setOnClickListener(v -> {
            loadProfessions("Business & Finance");
            updateButtonStyles(btnBusiness);
        });

        btnEdu.setOnClickListener(v -> {
            loadProfessions("Education & Training");
            updateButtonStyles(btnEdu);
        });

        btnEng.setOnClickListener(v -> {
            loadProfessions("Engineering");
            updateButtonStyles(btnEng);
        });

        btnArts.setOnClickListener(v -> {
            loadProfessions("Design & Arts");
            updateButtonStyles(btnArts);
        });

        btnSales.setOnClickListener(v -> {
            loadProfessions("Sales & Marketing");
            updateButtonStyles(btnSales);
        });

        btnLaw.setOnClickListener(v -> {
            updateButtonStyles(btnLaw);
            loadProfessions("Law & Gov");
        });

        all.setOnClickListener(v -> {
            loadAllPosts();
            updateButtonStyles(all);
        });

    }

    private void updateButtonStyles(Button selectedButton) {
        Button[] categoryButtons = {btnIT, btnMed, btnScience, btnBusiness, btnEdu, btnEng, btnArts, btnSales, btnLaw, all};
        fabMyPosts.setTextColor(ContextCompat.getColor(this, R.color.green));
        fabMyPosts.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.white));
        for (Button btn : categoryButtons) {
            // Приводим к MaterialButton, чтобы получить доступ к Stroke
            MaterialButton mBtn = (MaterialButton) btn;

            if (btn == selectedButton) {
                mBtn.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#000000")));

                mBtn.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.light_green)));
                mBtn.setTextColor(Color.WHITE);
                mBtn.setStrokeWidth(0); // ТЕПЕРЬ СРАБОТАЕТ
            } else {
                mBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1200FF00")));
                mBtn.setTextColor(Color.parseColor("#5CFF5C"));
                mBtn.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#1200FF00")));
                mBtn.setStrokeWidth(1); // Возвращаем обводку 1dp
            }
        }
    }

    private void filter_posts(String query) {

        List<ForumPost> filteredList = new ArrayList<>();
        String lowerCaseQuery = query.toLowerCase().trim();

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        String myName = FirebaseAuth.getInstance().getCurrentUser().getDisplayName();

        for (ForumPost post : forumPosts) {
            String fullText = post.storyText;
            String lowerCaseText = fullText.toLowerCase();
            boolean likedByMe = post.likedBy != null && post.likedBy.containsKey(myName) && post.likedBy.get(myName);

            if (isLikedFilterActive && !likedByMe) {
                continue;
            }
            if (lowerCaseQuery.isEmpty()) {
                post.setSpannableStoryText(new SpannableString(fullText));
                filteredList.add(post);
            } else if (lowerCaseText.contains(lowerCaseQuery)) {
                SpannableString spannable = new SpannableString(fullText);
                int startIndex = lowerCaseText.indexOf(lowerCaseQuery);

                while (startIndex != -1) {
                    int endIndex = startIndex + lowerCaseQuery.length();
                    spannable.setSpan(new ForegroundColorSpan(Color.RED),
                            startIndex, endIndex,
                            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

                    startIndex = lowerCaseText.indexOf(lowerCaseQuery, endIndex);
                }
                filteredList.add(post);

                post.setSpannableStoryText(spannable);
            }

        }
        applyCurrentSort(filteredList);

        forumAdapter.updateList(filteredList);
    }

    private void loadAllPosts() {
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    forumPosts.clear();
                    forumAdapter.notifyDataSetChanged();
                    return;
                }

                forumPosts.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    ForumPost p = data.getValue(ForumPost.class);
                    if (p != null) {
                        forumPosts.add(p);
                    }
                }
                applyCurrentSort(forumPosts);


                forumAdapter.updateList(forumPosts);
                filter_posts(etSearch.getText().toString());
                forumAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FIREBASE_JSON", "Error: " + error.getMessage());
            }
        });
    }

    private void loadProfessions(String category) {
        Log.d("FIREBASE_JSON", "Looking for category: " + category);

        Query query = ref.orderByChild("category").equalTo(category);

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Log.d("FIREBASE_JSON", "Raw Data from Firebase: " + snapshot.getValue());

                if (!snapshot.exists()) {
                    Log.e("FIREBASE_JSON", "No posts found for category: " + category);
                    forumPosts.clear();
                    forumAdapter.updateList(forumPosts);
                    filter_posts(etSearch.getText().toString());
                    forumAdapter.notifyDataSetChanged();
                    return;
                }

                forumPosts.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    ForumPost p = data.getValue(ForumPost.class);
                    if (p != null) {
                        forumPosts.add(p);
                    }
                }
                applyCurrentSort(forumPosts);
                forumAdapter.updateList(forumPosts);
                filter_posts(etSearch.getText().toString());

                forumAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FIREBASE_JSON", "Error: " + error.getMessage());
            }
        });
    }

    private void applyCurrentSort(List<ForumPost> forumPosts) {
        if (forumPosts == null || forumPosts.isEmpty()) return;


        if ("Oldest".equals(selectedSort)) {
            Collections.sort(forumPosts, new SortByDate());
        } else if ("Newest".equals(selectedSort)) {
            Collections.sort(forumPosts, Collections.reverseOrder(new SortByDate()));
        }
    }
    private void fetchMyPosts() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        ref.orderByChild("userName").equalTo(user.getDisplayName())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<ForumPost> myPosts = new ArrayList<>();
                        for (DataSnapshot data : snapshot.getChildren()) {
                            ForumPost p = data.getValue(ForumPost.class);
                            if (p != null) myPosts.add(p);
                        }
                        applyCurrentSort(forumPosts);

                        forumAdapter.updateList(myPosts);
                        forumAdapter.notifyDataSetChanged();

                    }


                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }
}
