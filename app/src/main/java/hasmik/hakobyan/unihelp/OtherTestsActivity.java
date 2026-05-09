package hasmik.hakobyan.unihelp;

import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Map;

public class OtherTestsActivity extends AppCompatActivity {
    TextView tv_total_percent, tv_social_val, tv_emotional_val, tv_life_val, tv_result_description;
    ProgressBar progress_total, progress_social, progress_emotional, progress_life;
    ImageView step;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_other_tests);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        ImageView btnBack = findViewById(R.id.btn_back);
         step = findViewById(R.id.step);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Закрываем текущую Activity
                finish();
                overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
            }
        });
        tv_total_percent = findViewById(R.id.tv_total_percent);
        tv_social_val = findViewById(R.id.tv_social_val);
        tv_emotional_val = findViewById(R.id.tv_emotional_val);
        tv_life_val = findViewById(R.id.tv_life_val);
        tv_result_description = findViewById(R.id.tv_result_description);

        progress_total = findViewById(R.id.progress_total);
        progress_social = findViewById(R.id.progress_social);
        progress_emotional = findViewById(R.id.progress_emotional);
        progress_life = findViewById(R.id.progress_life);

        Map<String, Integer> map = TestManager.sortedSpecificMap(this);

        updateCategory(map, "Social", tv_social_val, progress_social);

        updateCategory(map, "Emotional", tv_emotional_val, progress_emotional);

        updateCategory(map, "Life Skills", tv_life_val, progress_life);

        int totalPoints = 0;
        if (map != null) {
            for (int val : map.values()) {
                if (val >= 0) {
                    totalPoints += val;
                }
            }
        }
        int percentTotal = Math.max(0, (int) Math.ceil((totalPoints / 75.0) * 100));
        tv_total_percent.setText(percentTotal + "%");
        ObjectAnimator animation = ObjectAnimator.ofInt(progress_total, "progress", 0, percentTotal);

        animation.setDuration(1000);

        animation.start();
        updateResultsUI(percentTotal);

    }

    private void updateCategory(Map<String, Integer> map, String key, TextView tv, ProgressBar pb) {
        if (map != null && map.containsKey(key)) {
            int rawScore = map.get(key);

            double percentage = (rawScore / 25.0) * 100;

            int finalPercent = Math.max(0, (int) Math.ceil(percentage));

            tv.setText(finalPercent + "%");
            pb.setProgress(finalPercent);
            ObjectAnimator animation = ObjectAnimator.ofInt(pb, "progress", 0, finalPercent);

            animation.setDuration(1000);

            animation.start();

        } else {
            tv.setText("0%");
            pb.setProgress(0);
        }

    }

    private void updateResultsUI(int percent) {
        String message;
        int backgroundRes;

        if (percent <= 35) {
            backgroundRes = R.drawable.step1;
            message = "Starting Point: Moving toward your future is a huge challenge, and it's perfectly normal to feel a bit lost right now. You are at the very beginning of a great discovery. Don't rush! Use this time to explore different fields, talk to people from various professions, and listen to your intuition. Every big journey starts with a single step of curiosity.";
        } else if (percent <= 60) {
            backgroundRes = R.drawable.step2;
            message = "Growing Stronger: You have a solid foundation now! You've started to filter out what doesn't fit and focus on what actually matters. Your vision is becoming clearer every day. You are no longer just dreaming; you are analyzing your options. Keep gathering information and don't be afraid to ask questions — you're moving in the right direction.";
        } else if (percent <= 85) {
            backgroundRes = R.drawable.step3;
            message = "Well Prepared: You are independent and highly focused. At this stage, you've done the hard work of researching universities and career paths. You understand the requirements and you have the skills to meet them. You're not just a student anymore; you're a strategist preparing for a successful launch. Just a few more details, and you're there";
        } else {
            backgroundRes = R.drawable.step4;
            message = "Future Professional: You are fully ready! Your goals are crystal clear, and your determination is at its peak. You have matched your passions with a concrete plan of action. There’s no more room for doubt—only for action. The world of opportunities is wide open for you, and you have everything you need to conquer it. Go forth and make your mark!";
        }

        // Now apply both changes in one place
        step.setBackgroundResource(backgroundRes);
        tv_result_description.setText(message);
    }
}