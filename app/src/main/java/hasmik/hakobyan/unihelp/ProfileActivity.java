package hasmik.hakobyan.unihelp;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ProfileActivity extends AppCompatActivity {
    TextView display_name, display_email, display_password;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);
        ImageView btnBack = findViewById(R.id.btn_back);

        // Вешаем слушатель клика
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Закрываем текущую Activity
                finish();

                // Добавляем красивую анимацию ухода экрана (необязательно)
                overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
            }
        });
        display_name = findViewById(R.id.display_name);
        display_email = findViewById(R.id.display_email);
        display_password = findViewById(R.id.display_password);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String name = user.getDisplayName();
            String email = user.getEmail();
            display_name.setText(name);
            display_email.setText(email);
            display_password.setText("••••••••");
        } else {
            display_name.setText("");
            display_email.setText("");
        }
    }
}