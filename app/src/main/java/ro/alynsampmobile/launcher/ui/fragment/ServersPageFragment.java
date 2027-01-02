package ro.alynsampmobile.launcher.ui.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.joom.paranoid.Obfuscate;

import ro.alynsampmobile.launcher.R;
import ro.alynsampmobile.launcher.utils.SampQuery;
import ro.alynsampmobile.launcher.utils.Utils;

@Obfuscate
public class ServersPageFragment extends Fragment {

    private static final String SERVER_HOST = "188.127.241.74";
    private static final String SERVER_PORT = "2712";
    private static final String DISCORD_LINK = "https://discord.gg/UXfdpv5dE";

    private TextView loginLabel;
    private TextView serverLabel;

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable glass(int radius, int color, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(radius));
        g.setColor(color);
        if (stroke != 0) g.setStroke(dp(1), stroke);
        return g;
    }

    private TextView text(String s, int size, int color) {
        TextView t = new TextView(getContext());
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(null, Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        t.setShadowLayer(6, 0, 2, Color.BLACK);
        return t;
    }

    private FrameLayout.LayoutParams at(int gravity, int l, int t, int r, int b) {
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.gravity = gravity;
        p.setMargins(dp(l), dp(t), dp(r), dp(b));
        return p;
    }

    private void press(View v) {
        v.setOnTouchListener((view, e) -> {
            if (e.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                view.setScaleX(0.94f); view.setScaleY(0.94f);
            } else if (e.getAction() == android.view.MotionEvent.ACTION_UP
                    || e.getAction() == android.view.MotionEvent.ACTION_CANCEL) {
                view.setScaleX(1f); view.setScaleY(1f);
            }
            return false;
        });
    }

    private LinearLayout tile(String icon, String label) {
        LinearLayout box = new LinearLayout(getContext());
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setBackground(glass(14, Color.argb(190, 10, 10, 18), Color.argb(120, 255, 255, 255)));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(72), dp(60));
        p.setMargins(dp(5), 0, dp(5), 0);
        box.setLayoutParams(p);
        box.addView(text(icon, 22, Color.WHITE));
        TextView l = text(label, 9, Color.WHITE);
        box.addView(l);
        press(box);
        return box;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        FrameLayout root = new FrameLayout(getContext());

        ImageView bg = new ImageView(getContext());
        bg.setImageResource(R.drawable.prime_home_bg);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(bg, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        View shade = new View(getContext());
        shade.setBackgroundColor(Color.argb(45, 0, 0, 0));
        root.addView(shade, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Logo top center
        LinearLayout logoBox = new LinearLayout(getContext());
        logoBox.setOrientation(LinearLayout.VERTICAL);
        logoBox.setGravity(Gravity.CENTER);
        logoBox.addView(text("PRIME CITY RP", 34, Color.rgb(255, 215, 90)));
        logoBox.addView(text("R O L E P L A Y", 12, Color.WHITE));
        TextView ready = text("●  GAME DATA READY", 11, Color.rgb(255, 215, 90));
        ready.setBackground(glass(20, Color.argb(170, 0, 0, 0), Color.rgb(212, 175, 55)));
        ready.setPadding(dp(14), dp(4), dp(14), dp(4));
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rp.topMargin = dp(6);
        ready.setLayoutParams(rp);
        logoBox.addView(ready);
        root.addView(logoBox, at(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, 10, 0, 0));

        // LOGIN top left
        String nick = prefs().getString("nick_name", "");
        boolean logged = prefs().getBoolean("prime_logged_in", false);
        loginLabel = text("♙  " + (logged && !nick.isEmpty() ? nick.toUpperCase() : "LOGIN"), 14, Color.WHITE);
        loginLabel.setBackground(glass(24, Color.argb(190, 10, 10, 18), Color.argb(140, 255, 255, 255)));
        loginLabel.setPadding(dp(18), dp(10), dp(18), dp(10));
        loginLabel.setOnClickListener(v -> showLogin(null));
        press(loginLabel);
        root.addView(loginLabel, at(Gravity.TOP | Gravity.START, 14, 14, 0, 0));

        // Settings gear top right
        TextView gear = text("⚙", 24, Color.WHITE);
        gear.setBackground(glass(30, Color.argb(190, 10, 10, 18), Color.argb(140, 255, 255, 255)));
        gear.setLayoutParams(new FrameLayout.LayoutParams(dp(52), dp(52)));
        gear.setOnClickListener(v -> getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new SettingsPageFragment())
                .addToBackStack(null).commit());
        press(gear);
        root.addView(gear, at(Gravity.TOP | Gravity.END, 0, 14, 14, 0));

        // 【entity-Discord¦canonical_name=Discord】 left middle
        TextView 【entity-discord¦canonical_name=Discord】 = text("🎮", 24, Color.WHITE);
        GradientDrawable dg = new GradientDrawable();
        dg.setShape(GradientDrawable.OVAL);
        dg.setColor(Color.rgb(88, 101, 242));
        【entity-discord¦canonical_name=Discord】.setBackground(dg);
        【entity-discord¦canonical_name=Discord】.setLayoutParams(new FrameLayout.LayoutParams(dp(54), dp(54)));
        【entity-discord¦canonical_name=Discord】.setOnClickListener(v -> openLink(DISCORD_LINK));
        press(【entity-discord¦canonical_name=Discord】);
        root.addView(【entity-discord¦canonical_name=Discord】, at(Gravity.START | Gravity.CENTER_VERTICAL, 14, 0, 0, 0));

        // City News bottom left
        LinearLayout news = new LinearLayout(getContext());
        news.setOrientation(LinearLayout.VERTICAL);
        news.setBackground(glass(14, Color.argb(185, 8, 8, 16), Color.rgb(212, 175, 55)));
        news.setPadding(dp(14), dp(8), dp(14), dp(8));
        TextView nh = text("✦ CITY NEWS", 13, Color.rgb(255, 215, 90));
        nh.setGravity(Gravity.START);
        TextView nt = text("Prime City RP is coming.\nStay ready.", 11, Color.WHITE);
        nt.setGravity(Gravity.START);
        news.addView(nh);
        news.addView(nt);
        root.addView(news, at(Gravity.BOTTOM | Gravity.START, 14, 0, 0, 16));

        // Bottom center dock
        LinearLayout dock = new LinearLayout(getContext());
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setGravity(Gravity.CENTER);
        dock.setBackground(glass(20, Color.argb(150, 5, 5, 12), Color.argb(90, 255, 255, 255)));
        dock.setPadding(dp(8), dp(8), dp(8), dp(8));

        LinearLayout download = tile("⇩", "DOWNLOAD");
        download.setOnClickListener(v -> {
            try {
                startActivity(new Intent(requireActivity(),
                        Class.forName("ro.alynsampmobile.launcher.UpdateActivity")));
            } catch (Exception e) {
                Toast.makeText(getContext(), "Download resources first", Toast.LENGTH_LONG).show();
            }
        });
        dock.addView(download);

        LinearLayout coin = tile("◆", "COIN SHOP");
        coin.setOnClickListener(v ->
                Toast.makeText(getContext(), "Coin Shop coming soon", Toast.LENGTH_SHORT).show());
        dock.addView(coin);

        LinearLayout server = tile("●", "OFFLINE");
        serverLabel = (TextView) server.getChildAt(1);
        ((TextView) server.getChildAt(0)).setTextColor(Color.rgb(255, 60, 60));
        dock.addView(server);

        root.addView(dock, at(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0, 0, 14));

        // Big round gold PLAY bottom right
        TextView play = text("▶\nPLAY", 18, Color.BLACK);
        GradientDrawable pg = new GradientDrawable();
        pg.setShape(GradientDrawable.OVAL);
        pg.setColors(new int[]{Color.rgb(255, 236, 150), Color.rgb(212, 175, 55), Color.rgb(150, 105, 0)});
        pg.setStroke(dp(3), Color.rgb(255, 243, 176));
        play.setBackground(pg);
        play.setLayoutParams(new FrameLayout.LayoutParams(dp(92), dp(92)));
        play.setOnClickListener(v -> playGame());
        press(play);
        root.addView(play, at(Gravity.BOTTOM | Gravity.END, 0, 0, 18, 16));

        prefs().edit().putBoolean("offline_mode", false).apply();
        checkServer(server);
        return root;
    }

    private SharedPreferences prefs() {
        return requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE);
    }

    private void openLink(String link) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(link)));
        } catch (Exception e) {
            Toast.makeText(getContext(), link, Toast.LENGTH_LONG).show();
        }
    }

    private void showLogin(Runnable after) {
        LinearLayout box = new LinearLayout(getContext());
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(10), dp(20), dp(10));
        EditText name = new EditText(getContext());
        name.setHint("Username");
        name.setText(prefs().getString("nick_name", ""));
        EditText pass = new EditText(getContext());
        pass.setHint("Password");
        pass.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        box.addView(name);
        box.addView(pass);

        new AlertDialog.Builder(getContext())
                .setTitle("PRIME CITY RP")
                .setMessage(after != null ? "Please login or register first to play" : "Login to your account")
                .setView(box)
                .setPositiveButton("LOGIN", (d, w) -> saveLogin(name, pass, after))
                .setNeutralButton("REGISTER", (d, w) -> saveLogin(name, pass, after))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveLogin(EditText nameInput, EditText passInput, Runnable after) {
        String name = nameInput.getText().toString().trim();
        String pass = passInput.getText().toString();
        if (name.length() < 3 || name.length() > 24) {
            Toast.makeText(getContext(), "Username must be 3 to 24 characters", Toast.LENGTH_LONG).show();
            return;
        }
        if (pass.length() < 4) {
            Toast.makeText(getContext(), "Password must be at least 4 characters", Toast.LENGTH_LONG).show();
            return;
        }
        prefs().edit().putString("nick_name", name)
                .putBoolean("prime_logged_in", true).apply();
        if (loginLabel != null) loginLabel.setText("♙  " + name.toUpperCase());
        Toast.makeText(getContext(), "Welcome to Prime City, " + name, Toast.LENGTH_SHORT).show();
        if (after != null) after.run();
    }

    private void playGame() {
        if (!prefs().getBoolean("prime_logged_in", false)
                || prefs().getString("nick_name", "").isEmpty()) {
            showLogin(this::playGame);
            return;
        }
        if (!Utils.isOnline(requireActivity())) {
            Toast.makeText(getContext(), "No internet connection!", Toast.LENGTH_LONG).show();
            return;
        }
        if (!Utils.appStatus()) {
            Utils.showAppStatusWarning(requireActivity());
            return;
        }
        SharedPreferences.Editor edit = requireActivity()
                .getSharedPreferences("samp_server", Context.MODE_PRIVATE).edit();
        edit.putString("host", SERVER_HOST);
        edit.putString("port", SERVER_PORT);
        edit.putString("password", "");
        edit.apply();
        prefs().edit().putBoolean("offline_mode", false).apply();
        Utils.saveSettings(requireActivity());
        try {
            Intent intent = new Intent(requireActivity(), ro.alynsampmobile.game.SAMP.class);
            intent.putExtra("extra_check", "alynsampmobile1337");
            requireActivity().startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(getContext(),
                    "Game files not downloaded yet. Tap DOWNLOAD first.", Toast.LENGTH_LONG).show();
        }
    }

    private void checkServer(LinearLayout serverTile) {
        new Thread(() -> {
            try {
                SampQuery query = new SampQuery(SERVER_HOST, Integer.parseInt(SERVER_PORT));
                if (query.isOnline()) {
                    String[] info = query.getInfo();
                    if (getActivity() != null) getActivity().runOnUiThread(() -> {
                        ((TextView) serverTile.getChildAt(0)).setTextColor(Color.rgb(60, 255, 90));
                        if (serverLabel != null)
                            serverLabel.setText("ONLINE " + info[1] + "/" + info[2]);
                    });
                }
                query.close();
            } catch (Exception ignored) {
            }
        }).start();
    }
}
