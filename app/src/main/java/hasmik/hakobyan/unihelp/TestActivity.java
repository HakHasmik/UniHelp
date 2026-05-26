package hasmik.hakobyan.unihelp;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class TestActivity extends AppCompatActivity {
    TabLayout tabLayout;
    ViewPager2 viewPager2;
    ViewPagerTestAdapter viewPagerTestAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_test);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        ImageView btnBack = findViewById(R.id.btn_back_home);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
                overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
            }
        });
        tabLayout = findViewById(R.id.tab_layout);
        viewPager2 = findViewById(R.id.pager);
        viewPagerTestAdapter = new ViewPagerTestAdapter(this,tabLayout.getTabCount());
        viewPager2.setAdapter(viewPagerTestAdapter);

        new TabLayoutMediator(tabLayout, viewPager2, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText("Abroad life test");
                    break;
                case 1:
                    tab.setText("Interests test");
                    break;
                case 2:
                    tab.setText("Abilities test");
                    break;
            }
        }).attach();
        if (getIntent() != null && getIntent().hasExtra("TARGET_TAB")) {
            int targetTab = getIntent().getIntExtra("TARGET_TAB",0);
            viewPager2.setCurrentItem(targetTab, false);
        }
    }
}