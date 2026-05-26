package hasmik.hakobyan.unihelp;

import static com.google.firebase.auth.AuthKt.getAuth;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;


import java.time.Year;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ExploreFragment extends Fragment implements TestAdapter.OnItemClickListener {

    List<TestItem> testItemList;
    private RecyclerView recyclerView;
    private RecyclerView.Adapter testAdapter;
    FrameLayout avatar;
    private RecyclerView.LayoutManager layoutManager;
    TextView welcome_name, long_text, date;
    private CardView favorites_card, account, other;
    MaterialCardView see;
    FrameLayout forum, chat;
    TextView tvInitial;

    public ExploreFragment() {
        // Required empty public constructor
    }

    private FirebaseAuth mAuth;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_explore, container, false);
        ViewCompat.setOnApplyWindowInsetsListener(view.findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        forum = view.findViewById(R.id.forum);
        chat = view.findViewById(R.id.chat_support);
        testItemList = new ArrayList<>();
        fillTestList();
        recyclerView = view.findViewById(R.id.re_test);
        chat.setOnClickListener(v -> {
            Intent ine = new Intent(getContext(), ChatActivity.class);
            startActivity(ine);
        });
        forum.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent inte = new Intent(getContext(), ForumActivity.class);
                startActivity(inte);
            }
        });
        RecyclerView.LayoutManager layoutManager =
                new LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false);
        recyclerView.setLayoutManager(layoutManager);
        testAdapter = new TestAdapter(requireContext(), testItemList, this);
        recyclerView.setAdapter(testAdapter);
        welcome_name = view.findViewById(R.id.welcome_name);
        long_text = view.findViewById(R.id.long_text);
        //favorites_card = view.findViewById(R.id.card2);
        account = view.findViewById(R.id.card3);
        other = view.findViewById(R.id.card1);
        see = view.findViewById(R.id.see);
        see.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent year = new Intent(getContext(), TopProfsActivity.class);
                startActivity(year);
            }
        });
        date = view.findViewById(R.id.date);
        String year = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            year = "See Actual Professions for " + Year.now().getValue();
        }
        date.setText(year);
        account.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent in = new Intent(getContext(), AccountActivity.class);
                startActivity(in);
            }
        });
        other.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getContext(), OtherTestsActivity.class);
                startActivity(i);
            }
        });
        final int[] avatarColors = {Color.parseColor("#F44336"), Color.parseColor("#E91E63"), Color.parseColor("#9C27B0"), Color.parseColor("#673AB7"), Color.parseColor("#3F51B5"), Color.parseColor("#2196F3"), Color.parseColor("#009688"), Color.parseColor("#4CAF50"), Color.parseColor("#FF9800"), Color.parseColor("#795548")};

        tvInitial = view.findViewById(R.id.tvInitial);
        mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        avatar = view.findViewById(R.id.avatar);

        if (user != null) {
            String name = user.getDisplayName();
            welcome_name.setText(name);
            char initial = name.charAt(0);
            int colorIndex = initial % avatarColors.length;
            tvInitial.setText(String.valueOf(initial));
            Drawable background = avatar.getBackground();
            if (background != null) background.setTint(avatarColors[colorIndex]);

        } else {
            welcome_name.setText("Guest");
        }
//        favorites_card.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(getContext(), LikedTestsActivity.class);
//
//                intent.putExtra("all_items_list", (ArrayList<TestItem>) testItemList);
//                startActivity(intent);
//            }
//        });
        return view;
    }

    private void fillTestList() {
        TestItem t1 = new TestItem(1, "Take a test and know if living abroad is for you.", "Abroad life", R.drawable.study_abroad, R.drawable.liked);
        //TestItem t2 = new TestItem(2, "Not sure which path is right for you? We can help you!", "Future Career", R.drawable.future_career, R.drawable.liked);
        TestItem t3 = new TestItem(3, "Discover Your Interests", "Your Interests", R.drawable.interests, R.drawable.liked);
        TestItem t4 = new TestItem(4, "Help us understand your abilities", "Your Abilities", R.drawable.your_preferences, R.drawable.liked);

        testItemList.add(t1);
        //  testItemList.add(t2);
        testItemList.add(t3);
        testItemList.add(t4);

    }

    @Override
    public void onItemClick(int position) {
        Intent intent = new Intent(getContext(), TestActivity.class);
        intent.putExtra("TARGET_TAB", position);
        startActivity(intent);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (testAdapter != null) {
            testAdapter.notifyDataSetChanged();
        }
    }
}