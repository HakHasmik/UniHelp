package hasmik.hakobyan.unihelp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

public class SignupActivity extends AppCompatActivity {

    private EditText editTextUsername, editTextEmail, editTextPassword, getEditTextPasswordRepeat;
    private MaterialButton buttonSignup;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        mAuth = FirebaseAuth.getInstance();
        editTextUsername = findViewById(R.id.username);
        editTextEmail = findViewById(R.id.email);
        editTextPassword = findViewById(R.id.password);
        buttonSignup = findViewById(R.id.button_start);
        getEditTextPasswordRepeat = findViewById(R.id.passwordRepeat);


        buttonSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerUser();
            }
        });
    }
    private void registerUser() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();
        String name = editTextUsername.getText().toString().trim();

        buttonSignup.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {

                            // 1. Сначала подготавливаем обновление профиля (ИМЯ)
                            UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                    .setDisplayName(name)
                                    .build();

                            // 2. ОТПРАВЛЯЕМ обновление в Firebase
                            user.updateProfile(profileUpdates).addOnCompleteListener(updateTask -> {
                                if (updateTask.isSuccessful()) {
                                    Log.d("FIREBASE", "Имя успешно сохранено!");

                                    user.sendEmailVerification()
                                            .addOnCompleteListener(verificationTask -> {
                                                buttonSignup.setEnabled(true);
                                                if (verificationTask.isSuccessful()) {
                                                    Toast.makeText(SignupActivity.this, "Успех! Письмо отправлено.", Toast.LENGTH_LONG).show();
                                                    mAuth.signOut();
                                                    startActivity(new Intent(SignupActivity.this, LoginActivity.class));
                                                    finish();
                                                } else {
                                                    Log.e("FIREBASE", "Ошибка почты: " + verificationTask.getException().getMessage());
                                                }
                                            });
                                }
                            });
                        }
                    } else {
                        buttonSignup.setEnabled(true);
                        Toast.makeText(SignupActivity.this, "Ошибка: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
