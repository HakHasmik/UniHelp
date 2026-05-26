package hasmik.hakobyan.unihelp;

import android.os.Bundle;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.text.util.Linkify;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class UniversityDetailActivity extends AppCompatActivity {

    private ImageView imgBanner;
    private TextView tvName, tvLocation, tvDescription, tvMatchPercentage, tvMatchReason;
    private ChipGroup examsChipGroup;
    private FirebaseFirestore db;
    TextView textView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_university_detail);

        imgBanner = findViewById(R.id.imgUniversityBanner);
        tvName = findViewById(R.id.tvDetailName);
        tvLocation = findViewById(R.id.tvDetailLocation);
        tvDescription = findViewById(R.id.tvDetailDescription);
        tvMatchPercentage = findViewById(R.id.tvMatchPercentage);
        tvMatchReason = findViewById(R.id.tvMatchReason);
        examsChipGroup = findViewById(R.id.examsChipGroup);
        textView = findViewById(R.id.link);
        findViewById(R.id.toolbar).setOnClickListener(v -> finish());
        String uniId = getIntent().getStringExtra("university_id");
        if (getIntent().getStringExtra("match_percent") != null) {
            String matchPercentStr = getIntent().getStringExtra("match_percent");
            if (matchPercentStr != null) {
                tvMatchPercentage.setText(matchPercentStr);
                generateMatchReason(matchPercentStr);
            }
        }

        db = FirebaseFirestore.getInstance();
        if (uniId != null) {
            loadUniversityDetails(uniId);
        }
    }

    private void loadUniversityDetails(String id) {
        db.collection("universities").document(id).get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        String name = document.getString("name");
                        String country = document.getString("country");
                        String desc = document.getString("description");
                        String imageUrl = document.getString("background_url");
                        String url = document.getString("link");
                        String htmlText = "<a href=\"" + url + "\">Visit Website</a>";
                        textView.setText(Html.fromHtml(htmlText, Html.FROM_HTML_MODE_COMPACT));
                        textView.setMovementMethod(LinkMovementMethod.getInstance());
                        tvName.setText(name);
                        tvLocation.setText(country);
                        tvDescription.setText(desc);

                        if (imageUrl != null && !imageUrl.isEmpty()) {
                            Glide.with(this).load(imageUrl).into(imgBanner);
                        }

                        List<String> exams = (List<String>) document.get("exams");
                        if (exams != null) {
                            examsChipGroup.removeAllViews();
                            for (String exam : exams) {
                                addExamChip(exam);
                            }
                        }
                    }
                });
    }

    private void generateMatchReason(String percentText) {
        try {
            int val = Integer.parseInt(percentText.replaceAll("[^0-9]", ""));
            if (val >= 80) {
                tvMatchReason.setText("This university is an outstanding choice for your future! Your test results indicate that your academic interests and personal strengths are perfectly aligned with the profile of this institution, ensuring a high potential for success.");
            } else if (val >= 50) {
                tvMatchReason.setText("This is a solid and reliable option for your education. Your current skills and background largely align with what this university offers, suggesting that you will be able to perform well and grow professionally in this environment.");
            } else {
                tvMatchReason.setText("While this university is a reputable institution, it may be worth considering as a secondary or backup option. Your unique talents and professional potential might find a more natural and fulfilling fit in a different field of study.");
            }
        } catch (Exception e) {
            tvMatchReason.setText("Based on your comprehensive test results, this university provides a stable foundation that effectively supports your ongoing professional development and career goals.");
        }
    }

    private void addExamChip(String examName) {
        Chip chip = new Chip(this);
        chip.setText(examName);
        chip.setChipBackgroundColorResource(android.R.color.transparent);
        chip.setChipStrokeColorResource(R.color.light_green);
        chip.setChipStrokeWidth(2.0f);
        examsChipGroup.addView(chip);
    }
}