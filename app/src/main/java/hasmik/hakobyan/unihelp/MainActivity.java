package hasmik.hakobyan.unihelp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.navigation.NavAction;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.Navigation;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {
    BottomNavigationView bottomNavigationView;
    NavController navController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sharedPref = getSharedPreferences("my_prefs", Context.MODE_PRIVATE);
        boolean isFinished = sharedPref.getBoolean("onboarding_done", false);
        if (!isFinished) {
            Intent intent = new Intent(this, StartActivity.class);
            startActivity(intent);
            finish();
            return;
        }
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
         navController = Navigation.findNavController(MainActivity.this, R.id.fragment_container);
        NavigationUI.setupWithNavController(bottomNavigationView,navController);
        if (savedInstanceState == null) {
            handleIntent(getIntent());
        }
    }
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent); // This updates the activity's intent
        handleIntent(intent);
    }
    private void handleIntent(Intent intent) {
        if (intent != null && intent.hasExtra("TARGET_FRAGMENT")) {
            String target = intent.getStringExtra("TARGET_FRAGMENT");
            if ("education".equals(target)) {

                NavOptions navOptions = new NavOptions.Builder()
                        .setLaunchSingleTop(true) // Don't launch if already on top
                        .setRestoreState(true)    // Restore state if it exists
                        .setPopUpTo(navController.getGraph().getStartDestinationId(), false, true) // Pop up to Home
                        .build();

                // Use the ID that is in your Bottom Navigation Menu
                navController.navigate(R.id.menu_Education, null, navOptions);

                // Clean up the intent so it doesn't trigger again
                intent.removeExtra("TARGET_FRAGMENT");
            }
        }
    }
}