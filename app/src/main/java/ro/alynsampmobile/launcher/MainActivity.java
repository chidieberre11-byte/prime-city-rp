package ro.alynsampmobile.launcher;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.StrictMode;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;

import com.applovin.mediation.MaxAd;
import com.applovin.mediation.MaxAdListener;
import com.applovin.mediation.MaxAdViewAdListener;
import com.applovin.mediation.MaxError;
import com.applovin.mediation.ads.MaxInterstitialAd;
import com.google.android.material.textview.MaterialTextView;
import com.joom.paranoid.Obfuscate;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

import ro.alynsampmobile.launcher.ui.dialog.RateUsDialog;
import ro.alynsampmobile.launcher.ui.fragment.InformationPageFragment;
import ro.alynsampmobile.launcher.ui.fragment.ServersPageFragment;
import ro.alynsampmobile.launcher.ui.fragment.SettingsPageFragment;
import ro.alynsampmobile.launcher.ui.fragment.SupportPageFragment;
import ro.alynsampmobile.launcher.utils.Utils;

@Obfuscate
public class MainActivity extends AppCompatActivity implements MaxAdListener, MaxAdViewAdListener {
    private MaxInterstitialAd interstitialAd = null;

    private int retryAttempt;
    private int selectedTab = 1;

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
            if (interstitialAd == null && !Utils.isTester(this)) {
                createInterstitialAd();
            }
        } catch (Exception e) {
            Log.e("MainActivity", "Error creating interstitialAd: " + e.getMessage());
        }

        ((MaterialTextView) findViewById(R.id.ahahaha)).setText(Utils.copyright);

        final LinearLayout homeLayout = findViewById(R.id.homeLayout);
        final LinearLayout playLayout = findViewById(R.id.playLayout);
        final LinearLayout settingsLayout = findViewById(R.id.settingsLayout);
        final LinearLayout supportLayout = findViewById(R.id.supportLayout);

        final ImageView homeImage = findViewById(R.id.homeImage);
        final ImageView playImage = findViewById(R.id.playImage);
        final ImageView settingsImage = findViewById(R.id.settingsImage);
        final ImageView supportImage = findViewById(R.id.supportImage);

        final TextView homeTxt = findViewById(R.id.homeTxt);
        final TextView playTxt = findViewById(R.id.playTxt);
        final TextView settingsTxt = findViewById(R.id.settingsTxt);
        final TextView supportTxt = findViewById(R.id.supportTxt);

        if (Utils.isTester(this)) {
            new AlertDialog.Builder(this).setTitle("Tester")
                    .setMessage("You are a tester! You have access to the latest features and updates.")
                    .setPositiveButton("Ok", null).setCancelable(false).show();
        }

        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, InformationPageFragment.class, null)
                .commit();

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        boolean hasRated = prefs.getBoolean("hasRated", false);
        if (!hasRated) {
            try {
                RateUsDialog rateUsDialog = new RateUsDialog(MainActivity.this);
                Objects.requireNonNull(rateUsDialog.getWindow()).setBackgroundDrawable(new ColorDrawable(ContextCompat.getColor(MainActivity.this, android.R.color.transparent)));
                rateUsDialog.setCancelable(false);
                rateUsDialog.show();
            } catch (Exception ignored) {
            }
        }

        // PRIME CITY RP - DOWNLOAD RESOURCES button
        addDownloadResourcesButton();

        homeLayout.setOnClickListener(v -> {
            if (selectedTab != 1) {
                getSupportFragmentManager().beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(R.id.fragmentContainer, InformationPageFragment.class, null)
                        .commit();

                playTxt.setVisibility(View.GONE);
                settingsTxt.setVisibility(View.GONE);
                supportTxt.setVisibility(View.GONE);

                playImage.setImageResource(R.drawable.play_icon);
                settingsImage.setImageResource(R.drawable.settings_icon);
                supportImage.setImageResource(R.drawable.support_icon);

                playLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                settingsLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                supportLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));

                homeTxt.setVisibility(View.VISIBLE);
                homeImage.setImageResource(R.drawable.home_selected_icon);
                homeLayout.setBackgroundResource(R.drawable.round_back_navbg);

                ScaleAnimation scaleAnimation = new ScaleAnimation(0.8f, 1.0f, 1f, 1f, Animation.RELATIVE_TO_SELF, 0.0f, Animation.RELATIVE_TO_SELF, 0.0f);
                scaleAnimation.setDuration(200);
                scaleAnimation.setFillAfter(true);
                homeLayout.startAnimation(scaleAnimation);

                selectedTab = 1;
            }
        });

        playLayout.setOnClickListener(v -> {
            if (selectedTab != 2) {
                getSupportFragmentManager().beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(R.id.fragmentContainer, ServersPageFragment.class, null)
                        .commit();

                homeTxt.setVisibility(View.GONE);
                settingsTxt.setVisibility(View.GONE);
                supportTxt.setVisibility(View.GONE);

                homeImage.setImageResource(R.drawable.home_icon);
                settingsImage.setImageResource(R.drawable.settings_icon);
                supportImage.setImageResource(R.drawable.support_icon);

                homeLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                settingsLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                supportLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));

                playTxt.setVisibility(View.VISIBLE);
                playImage.setImageResource(R.drawable.play_selected_icon);
                playLayout.setBackgroundResource(R.drawable.round_back_navbg);

                ScaleAnimation scaleAnimation = new ScaleAnimation(0.8f, 1.0f, 1f, 1f, Animation.RELATIVE_TO_SELF, 1.0f, Animation.RELATIVE_TO_SELF, 0.0f);
                scaleAnimation.setDuration(200);
                scaleAnimation.setFillAfter(true);
                playLayout.startAnimation(scaleAnimation);

                selectedTab = 2;
            }
        });

        settingsLayout.setOnClickListener(v -> {
            if (selectedTab != 3) {
                getSupportFragmentManager().beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(R.id.fragmentContainer, SettingsPageFragment.class, null)
                        .commit();

                homeTxt.setVisibility(View.GONE);
                playTxt.setVisibility(View.GONE);
                supportTxt.setVisibility(View.GONE);

                homeImage.setImageResource(R.drawable.home_icon);
                playImage.setImageResource(R.drawable.play_icon);
                supportImage.setImageResource(R.drawable.support_icon);

                homeLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                playLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                supportLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));

                settingsTxt.setVisibility(View.VISIBLE);
                settingsImage.setImageResource(R.drawable.settings_selected_icon);
                settingsLayout.setBackgroundResource(R.drawable.round_back_navbg);

                ScaleAnimation scaleAnimation = new ScaleAnimation(0.8f, 1.0f, 1f, 1f, Animation.RELATIVE_TO_SELF, 1.0f, Animation.RELATIVE_TO_SELF, 0.0f);
                scaleAnimation.setDuration(200);
                scaleAnimation.setFillAfter(true);
                settingsLayout.startAnimation(scaleAnimation);

                selectedTab = 3;
            }
        });

        supportLayout.setOnClickListener(v -> {
            if (selectedTab != 4) {
                getSupportFragmentManager().beginTransaction()
                        .setReorderingAllowed(true)
                        .replace(R.id.fragmentContainer, SupportPageFragment.class, null)
                        .commit();

                homeTxt.setVisibility(View.GONE);
                playTxt.setVisibility(View.GONE);
                settingsTxt.setVisibility(View.GONE);

                homeImage.setImageResource(R.drawable.home_icon);
                playImage.setImageResource(R.drawable.play_icon);
                settingsImage.setImageResource(R.drawable.settings_icon);

                homeLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                playLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));
                settingsLayout.setBackgroundColor(ContextCompat.getColor(MainActivity.this, android.R.color.transparent));

                supportTxt.setVisibility(View.VISIBLE);
                supportImage.setImageResource(R.drawable.support_selected_icon);
                supportLayout.setBackgroundResource(R.drawable.round_back_navbg);

                ScaleAnimation scaleAnimation = new ScaleAnimation(0.8f, 1.0f, 1f, 1f, Animation.RELATIVE_TO_SELF, 1.0f, Animation.RELATIVE_TO_SELF, 0.0f);
                scaleAnimation.setDuration(200);
                scaleAnimation.setFillAfter(true);
                supportLayout.startAnimation(scaleAnimation);

                selectedTab = 4;
            }
        });
    }

    private void addDownloadResourcesButton() {
        try {
            Button downloadBtn = new Button(this);
            downloadBtn.setText("DOWNLOAD RESOURCES");
            downloadBtn.setTextColor(Color.BLACK);
            downloadBtn.setTextSize(14);
            downloadBtn.setAllCaps(true);

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Color.parseColor("#FFC400"));
            bg.setCornerRadius(40f);
            bg.setStroke(3, Color.parseColor("#8A6D00"));
            downloadBtn.setBackground(bg);
            downloadBtn.setPadding(40, 20, 40, 20);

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

            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            params.gravity = Gravity.TOP | Gravity.END;
            params.topMargin = 24;
            params.rightMargin = 24;

            addContentView(downloadBtn, params);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void createInterstitialAd() {
        interstitialAd = new MaxInterstitialAd("YOUR_AD_UNIT_ID", this);
        interstitialAd.setListener(this);
        interstitialAd.loadAd();
    }

    @Override
    public void onAdLoaded(final MaxAd maxAd) {
        retryAttempt = 0;
    }

    @Override
    public void onAdLoadFailed(final String adUnitId, final MaxError error) {
        retryAttempt++;
        long delayMillis = TimeUnit.SECONDS.toMillis((long) Math.pow(2, Math.min(6, retryAttempt)));
        new Handler().postDelayed(() -> {
            if (interstitialAd != null) interstitialAd.loadAd();
        }, delayMillis);
    }

    @Override
    public void onAdDisplayFailed(final MaxAd maxAd, final MaxError error) {
        if (interstitialAd != null) interstitialAd.loadAd();
    }

    @Override
    public void onAdDisplayed(final MaxAd maxAd) {
    }

    @Override
    public void onAdClicked(final MaxAd maxAd) {
    }

    @Override
    public void onAdHidden(final MaxAd maxAd) {
        if (interstitialAd != null) interstitialAd.loadAd();
    }

    @Override
    public void onAdExpanded(final MaxAd maxAd) {
    }

    @Override
    public void onAdCollapsed(final MaxAd maxAd) {
    }

    @Override
    public void onBackPressed() {
        try {
            if (interstitialAd != null && interstitialAd.isReady()) {
                interstitialAd.showAd();
            }
        } catch (Exception e) {
            Log.e("MainActivity", "Error showing interstitialAd: " + e.getMessage());
        }
        quitApp();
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
