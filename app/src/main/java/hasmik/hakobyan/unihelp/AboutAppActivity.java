package hasmik.hakobyan.unihelp;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

public class AboutAppActivity extends AppCompatActivity {
    TextView tv_app_description;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_about_app);

        ImageView btnBack = findViewById(R.id.btn_back_home);
        tv_app_description = findViewById(R.id.tv_app_description);

        FirebaseFirestore.getInstance().collection("app_strings").document("onboarding_text")
                .get().addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String text = doc.getString("unihelp_description");
                        if (text != null) {
                            tv_app_description.setText(text);
                        }
                    }
                });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();

                overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
            }
        });
    }
}