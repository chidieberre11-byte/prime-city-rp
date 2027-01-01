package ro.alynsampmobile.launcher;

import android.os.Bundle;
import android.os.StrictMode;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.joom.paranoid.Obfuscate;

import ro.alynsampmobile.launcher.ui.fragment.InformationPageFragment;

@Obfuscate
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().permitAll().build());
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);

        String extraCheck = getIntent().getStringExtra("extra_check");
        if (!"alynsampmobile1337".equals(extraCheck)) {
            Log.e("MainActivity", "Not joined from launcher!");
            finish();
            return;
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Hide old bottom menu and copyright text
        hideView(R.id.ahahaha);
        hideView(R.id.homeLayout);
        hideView(R.id.playLayout);
        hideView(R.id.settingsLayout);
        hideView(R.id.supportLayout);

        // Only one main menu screen with icons
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, InformationPageFragment.class, null)
                .commit();
    }

    private void hideView(int id) {
        try {
            View view = findViewById(id);
            if (view != null) {
                view.setVisibility(View.GONE);
            }
        } catch (Exception ignored) {
        }
    }

    private long quit_time = 0;

    @Override
    public void onBackPressed() {
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
            return;
        }

        if ((System.currentTimeMillis() - quit_time) > 2000) {
            android.widget.Toast.makeText(this, "Press again to quit.", android.widget.Toast.LENGTH_LONG).show();
            quit_time = System.currentTimeMillis();
        } else {
            finish();
        }
    }
}
