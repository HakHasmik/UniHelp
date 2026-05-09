package hasmik.hakobyan.unihelp;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AccountActivity extends AppCompatActivity {
    TextView header, description;
    ImageView btnBack;
    MaterialButton btn_get_suggestions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_account);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        ArrayList<Double> p = new ArrayList<>();
        Map<String, Integer> map = TestManager.sortedMap(this);
        List<String> keyList = new ArrayList<>(map.keySet());
        List<Integer> valueList = new ArrayList<>(map.values());
        ConstraintLayout mainLayout = findViewById(R.id.main);
        header = findViewById(R.id.header);
        description = findViewById(R.id.description);
        btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Закрываем текущую Activity
                finish();
                overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
            }
        });
        btn_get_suggestions = findViewById(R.id.btn_get_suggestions);
        btn_get_suggestions.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);

            intent.putExtra("TARGET_FRAGMENT", "education");

            // Optional: This clears the activity stack so the user doesn't
            // get "stuck" in a loop when pressing the back button.
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

            startActivity(intent);
        });
        HashMap<String, CategoryData> hash = new HashMap<>();
        hash.putIfAbsent("Technology & IT", new CategoryData(R.drawable.result_it, R.drawable.result_it_image, R.color.it, "Technology & IT", "Design software, AI, and cybersecurity. Become a Developer or Data Scientist.", getString(R.string.desc_it)));
        hash.putIfAbsent("Healthcare & Medicine", new CategoryData(R.drawable.result_medecine, R.drawable.result_medicine_image, R.color.light_green, "Healthcare & Medicine", "Provide expert care and save lives. Work as a Doctor, Surgeon, or Pharmacist.", getString(R.string.desc_medicine)));
        hash.putIfAbsent("Science & Research", new CategoryData(R.drawable.result_science, R.drawable.result_science_image, R.color.science, "Science & Research", "Conduct research to solve global challenges. Become a Researcher or Biologist.", getString(R.string.desc_science)));
        hash.putIfAbsent("Business & Finance", new CategoryData(R.drawable.result_finance, R.drawable.result_finance_image, R.color.finance, "Business & Finance", "Manage wealth and lead organizations. Work as an Analyst or Business Manager.", getString(R.string.desc_finance)));
        hash.putIfAbsent("Education & Training", new CategoryData(R.drawable.result_education, R.drawable.result_education_image, R.color.green, "Education & Training", "Inspire future generations. Become a Teacher, Professor, or Corporate Mentor.", getString(R.string.desc_education)));
        hash.putIfAbsent("Engineering", new CategoryData(R.drawable.result_engineering, R.drawable.result_engineering_image, R.color.engineering, "Engineering & Construction", "Build the physical and digital world. Work as a Civil or Robotics Engineer.", getString(R.string.desc_engineering)));
        hash.putIfAbsent("Design & Arts", new CategoryData(R.drawable.result_arts, R.drawable.result_arts_image, R.color.arts, "Arts & Design ", "Define visual styles and media. Become a Graphic Designer or Creative Director.", getString(R.string.desc_marketing)));
        hash.putIfAbsent("Sales & Marketing", new CategoryData(R.drawable.result_marketing, R.drawable.result_marketing_image, R.color.marketing, "Sales & Marketing", "Influence brands and digital trends. Work as a Social Media or Brand Manager.", getString(R.string.desc_arts)));
        hash.putIfAbsent("Law & Gov", new CategoryData(R.drawable.result_law, R.drawable.result_law_image, R.color.law, "Law, Govt & Public Safety", "Uphold justice and human rights. Become a Lawyer, Judge, or Policy Advisor.", getString(R.string.desc_law)));
        RecyclerView recyclerView = findViewById(R.id.recyclerView);

        recyclerView.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));

        List<String> filteredKeys = new ArrayList<>();
        for (String key : keyList) {
            Integer score = map.get(key);
            if (score != null && score > 0) {
                filteredKeys.add(key);
            }
        }
        if (!keyList.isEmpty()) {
            ResultAdapter adapter = new ResultAdapter(filteredKeys, map, hash);
            recyclerView.setAdapter(adapter);
            String topKey = keyList.get(0);

            CategoryData topData = hash.get(topKey);

            if (topData != null) {
                int topColor = androidx.core.content.ContextCompat.getColor(this, topData.color);
                Drawable topBackground = androidx.core.content.ContextCompat.getDrawable(this, topData.background);

                header.setText("Your best choice: " + topData.title);
                header.setTextColor(topColor);
                description.setTextColor(topColor);
                description.setText(topData.main_description);
                mainLayout.setBackground(topBackground);
            }

        }
        else {

            header.setTextColor(Color.BLACK);
            header.setText("Nothing here yet");
            description.setTextColor(Color.BLACK);
            description.setText("Pass tests");
        }
    }
}