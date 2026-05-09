package hasmik.hakobyan.unihelp;


import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;


import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class ChooseCountryActivity extends AppCompatActivity {
    ListView listView;
    String[] countries = {
            "Afghanistan", "Albania", "Algeria", "Andorra", "Angola", "Argentina", "Armenia",
            "Australia", "Austria", "Belarus", "Belgium", "Brazil", "Bulgaria",
            "Canada", "Chile", "China", "Colombia", "Croatia", "Cyprus", "Czech Republic",
            "Denmark", "Egypt", "Estonia", "Finland", "France", "Georgia", "Germany", "Greece",
            "Hungary", "Iceland", "India", "Indonesia", "Iran", "Iraq", "Ireland", "Israel",
            "Italy", "Japan", "Jordan", "Kazakhstan", "Korea, South", "Kuwait", "Kyrgyzstan",
            "Latvia", "Lebanon", "Lithuania", "Luxembourg", "Mexico", "Moldova", "Monaco",
            "Montenegro", "Morocco", "Netherlands", "New Zealand", "Norway",
            "Poland", "Portugal", "Qatar", "Romania", "Russia", "Saudi Arabia", "Serbia",
            "Singapore", "Slovakia", "Slovenia", "South Africa", "Spain", "Sweden", "Switzerland",
            "Tajikistan", "Thailand", "Turkmenistan", "UAE", "Ukraine", "United Kingdom",
            "USA", "Uzbekistan", "Vietnam"
    };

    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_choose_country);
        SearchView searchView = findViewById(R.id.search_view);
        ImageView btnBack = findViewById(R.id.btn_back_country);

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
        listView = findViewById(R.id.country_list_view);

        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, countries);

        listView.setAdapter(adapter);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                // Нам не нужно нажимать кнопку "Enter", но на всякий случай скроем клавиатуру
                searchView.clearFocus();
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Магия здесь: фильтрация происходит мгновенно при вводе каждой буквы
                adapter.getFilter().filter(newText);
                return false;
            }
        });
        listView.setOnItemClickListener((parent, view, position, id) -> {
            // ПРАВИЛЬНО: берем текст именно из того, что сейчас видит пользователь
            String selectedCountry = adapter.getItem(position);

            saveCountry(selectedCountry);
            finish(); // Закрываем экран и возвращаемся к профилю
        });

    }

    private void saveCountry(String selectedCountry) {
        getSharedPreferences("Settings", MODE_PRIVATE).edit().putString("My_Country", selectedCountry).apply();

        String uid = FirebaseAuth.getInstance().getUid();
        if (uid != null) {
            FirebaseFirestore.getInstance().collection("users").document(uid)
                    .update("userCountry", selectedCountry);
        }
    }

}