package hasmik.hakobyan.unihelp;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class TopProfsActivity extends AppCompatActivity {
    List<Profession> profession;
    private RecyclerView rvProfessions;
    private TopProfsAdapter topProfsAdapter;
    TextView header;
    private Button btnIT, btnMed, btnScience, btnBusiness, btnEdu, btnEng, btnArts, btnSales, btnLaw;
    // Change this line in your Activity:
    DatabaseReference ref = FirebaseDatabase.getInstance("https://unihelp-da855-default-rtdb.europe-west1.firebasedatabase.app")
            .getReference("trending_professions");
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_top_profs);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
       ImageView btnBack = findViewById(R.id.btn_back);
       header = findViewById(R.id.header);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Закрываем текущую Activity
                finish();
                overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
            }
        });
        profession = new ArrayList<>();


        rvProfessions = findViewById(R.id.rvProfessions);
        rvProfessions.setLayoutManager(new LinearLayoutManager(this));

        topProfsAdapter = new TopProfsAdapter(profession);
        rvProfessions.setAdapter(topProfsAdapter);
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
            loadProfessions("Technology_IT");
            setHeader("Technology & IT");
        });

        btnMed.setOnClickListener(v -> {
            loadProfessions("Healthcare_Medicine");
            setHeader("Healthcare & Medicine");
        });

        btnScience.setOnClickListener(v -> {
            loadProfessions("Science_Research");
            setHeader("Science & Research");
        });

        btnBusiness.setOnClickListener(v -> {
            loadProfessions("Business_Finance");
            setHeader("Business, Finance & Admin");
        });

        btnEdu.setOnClickListener(v -> {
            loadProfessions("Education_Training");
            setHeader("Education & Training");
        });

        btnEng.setOnClickListener(v -> {
            loadProfessions("Engineering_Construction");
            setHeader("Engineering & Construction");
        });

        btnArts.setOnClickListener(v -> {
            loadProfessions("Arts_Design_Media");
            setHeader("Arts, Design & Media");
        });

        btnSales.setOnClickListener(v -> {
            loadProfessions("Sales_Marketing");
            setHeader("Sales & Marketing");
        });

        btnLaw.setOnClickListener(v -> {
            loadProfessions("Law_Govt_Safety");
            setHeader("Law, Govt & Public Safety");
        });
        loadProfessions("Technology_IT");
    }

    private void setHeader(String rvheader) {
        header.setText(rvheader);
    }

    private void loadProfessions(String category) {
        Log.d("FIREBASE_JSON", "Looking for category: " + category);

        ref.child(category).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // 1. PRINT THE RAW DATA TO LOGCAT
                Log.d("FIREBASE_JSON", "Raw Data from Firebase: " + snapshot.getValue());

                if (!snapshot.exists()) {
                    Log.e("FIREBASE_JSON", "ERROR: Path 'trending_professions/" + category + "' does not exist!");
                    return;
                }

                profession.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Profession p = data.getValue(Profession.class);
                    if (p != null) {
                        Log.d("FIREBASE_JSON", "Success! Loaded: " + p.getName());
                        profession.add(p);
                    }
                }
                topProfsAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FIREBASE_JSON", "Database Error: " + error.getMessage());
            }
        });
    }

}