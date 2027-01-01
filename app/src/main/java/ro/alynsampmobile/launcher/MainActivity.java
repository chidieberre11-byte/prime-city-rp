package ro.alynsampmobile.launcher;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.StrictMode;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.textview.MaterialTextView;
import com.joom.paranoid.Obfuscate;

import ro.alynsampmobile.launcher.ui.fragment.InformationPageFragment;
import ro.alynsampmobile.launcher.ui.fragment.SettingsPageFragment;
import ro.alynsampmobile.launcher.utils.Utils;

@Obfuscate
public class MainActivity extends AppCompatActivity {

    // Later we will put your real IP and port here
    private static final String SERVER_NAME = "PRIME CITY RP";
    private static final String SERVER_IP = "";
    private static final int SERVER_PORT = 7777;
    private static final String DISCORD_LINK = "https://discord.gg/UXfdpv5dE";

    private boolean settingsOpen = false;
    private Button settingsBtn;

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

        try {
            ((MaterialTextView) findViewById(R.id.ahahaha)).setText(Utils.copyright);
        } catch (Exception ignored) {
        }

        // Hide old bottom menu: Home / Play / Settings / Support
        hideView(R.id.homeLayout);
        hideView(R.id.playLayout);
        hideView(R.id.settingsLayout);
        hideView(R.id.supportLayout);

        // Main menu background page
        showHome();

        // Add our 4 buttons on the main menu
        addMainMenuButtons();
    }

    private void hideView(int id) {
        try {
            View view = findViewById(id);
            if (view != null) {
                view.setVisibility(View.GONE);
                View parent = (View) view.getParent();
                if (parent != null) {
                    parent.setVisibility(View.GONE);
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void showHome() {
        settingsOpen = false;
        if (settingsBtn != null) settingsBtn.setText("SETTINGS");

        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, InformationPageFragment.class, null)
                .commit();
    }

    private void showSettings() {
        settingsOpen = true;
        if (settingsBtn != null) settingsBtn.setText("CLOSE SETTINGS");

        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, SettingsPageFragment.class, null)
                .commit();
    }

    private Button makeButton(String text, String color) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(15);
        btn.setAllCaps(true);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(color));
        bg.setCornerRadius(35f);
        bg.setStroke(3, Color.parseColor("#FFC400"));
        btn.setBackground(bg);
        btn.setPadding(30, 18, 30, 18);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                520,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.bottomMargin = 18;
        btn.setLayoutParams(params);
        return btn;
    }

    private void addMainMenuButtons() {
        LinearLayout menu = new LinearLayout(this);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setGravity(Gravity.CENTER);

        Button selectServerBtn = makeButton("SELECT SERVER", "#111111");
        settingsBtn = makeButton("SETTINGS", "#111111");
        Button downloadBtn = makeButton("DOWNLOAD RESOURCES", "#B8860B");
        Button discordBtn = makeButton("【entity-DISCORD¦canonical_name=Discord】", "#5865F2");

        selectServerBtn.setOnClickListener(v -> showSelectServer());

        settingsBtn.setOnClickListener(v -> {
            if (settingsOpen) {
                showHome();
            } else {
                showSettings();
            }
        });

        downloadBtn.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(MainActivity.this, UpdateActivity.class);
                intent.putExtra("mode", UpdateActivity.UpdateMode.GameUpdate.name());
                startActivity(intent);
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Cannot open download", Toast.LENGTH_LONG).show();
            }
        });

        discordBtn.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(DISCORD_LINK));
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Cannot open 【entity-Discord¦canonical_name=Discord】", Toast.LENGTH_LONG).show();
            }
        });

        menu.addView(selectServerBtn);
        menu.addView(settingsBtn);
        menu.addView(downloadBtn);
        menu.addView(discordBtn);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.gravity = Gravity.CENTER_VERTICAL | Gravity.END;
        params.rightMargin = 36;

        addContentView(menu, params);
    }

    private void showSelectServer() {
        String message;
        if (SERVER_IP.isEmpty()) {
            message = SERVER_NAME + "\n\nServer is coming soon.";
        } else {
            message = SERVER_NAME + "\n\nTap CONNECT to enter the game.";
        }

        new AlertDialog.Builder(this)
                .setTitle("SELECT SERVER")
                .setMessage(message)
                .setPositiveButton("CONNECT", (dialog, which) -> {
                    if (SERVER_IP.isEmpty()) {
                        Toast.makeText(this, "IP not added yet", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "Connecting to " + SERVER_NAME, Toast.LENGTH_LONG).show();
                        // We will connect the real game here when you give IP
                    }
                })
                .setNegativeButton("CLOSE", null)
                .show();
    }

    @Override
    public void onBackPressed() {
        if (settingsOpen) {
            showHome();
        } else {
            quitApp();
        }
    }

    private long quit_time = 0;

    public void quitApp() {
        if ((System.currentTimeMillis() - quit_time) > 2000) {
            Toast.makeText(this, "Press again to quit.", Toast.LENGTH_LONG).show();
            quit_time = System.currentTimeMillis();
        } else {
            finish();
        }
    }
}
