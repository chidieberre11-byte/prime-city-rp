package ro.alynsampmobile.launcher.ui.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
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
public class InformationPageFragment extends Fragment {

    private static final String SERVER_HOST = "188.127.241.74";
    private static final String SERVER_PORT = "2712";
    private static final String DISCORD_LINK = "https://discord.gg/UXfdpv5dE";
    private static final int GOLD = Color.rgb(212, 175, 55);

    private TextView loginButton;
    private TextView serverStatus;
    private boolean registerMode = false;

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private SharedPreferences account() {
        return requireActivity().getSharedPreferences("prime_account", Context.MODE_PRIVATE);
    }

    private boolean isLoggedIn() {
        return account().getBoolean("logged_in", false);
    }

    private ImageView image(int res, int widthDp, int heightDp) {
        ImageView v = new ImageView(getContext());
        v.setImageResource(res);
        v.setScaleType(ImageView.ScaleType.FIT_CENTER);
        v.setLayoutParams(new FrameLayout.LayoutParams(dp(widthDp), dp(heightDp)));
        return v;
    }

    private FrameLayout.LayoutParams at(int gravity, int left, int top, int right, int bottom) {
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.gravity = gravity;
        p.setMargins(dp(left), dp(top), dp(right), dp(bottom));
        return p;
    }

    private GradientDrawable box(int color, int radius, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radius));
        if (stroke > 0) g.setStroke(dp(stroke), GOLD);
        return g;
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(getContext());
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(null, Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        FrameLayout root = new FrameLayout(getContext());
        hideBottomBar();

        ImageView bg = new ImageView(getContext());
        bg.setImageResource(R.drawable.prime_home_bg);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(bg, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        View shade = new View(getContext());
        shade.setBackgroundColor(Color.argb(70, 0, 0, 0));
        root.addView(shade, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        ImageView logo = image(R.drawable.prime_logo, 170, 170);
        root.addView(logo, at(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, 2, 0, 0));

        loginButton = text(isLoggedIn() ? account().getString("username", "PLAYER") : "LOGIN", 15, Color.WHITE);
        loginButton.setPadding(dp(18), dp(9), dp(18), dp(9));
        loginButton.setBackground(box(Color.argb(190, 15, 10, 25), 10, 2));
        loginButton.setOnClickListener(v -> showAccount(false, ""));
        root.addView(loginButton, at(Gravity.TOP | Gravity.START, 14, 14, 0, 0));

        TextView ready = text("GAME DATA READY", 12, GOLD);
        ready.setPadding(dp(12), dp(6), dp(12), dp(6));
        ready.setBackground(box(Color.argb(170, 10, 10, 10), 8, 1));
        root.addView(ready, at(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, 172, 0, 0));

        TextView menu = text("MENU", 15, Color.WHITE);
        menu.setPadding(dp(18), dp(9), dp(18), dp(9));
        menu.setBackground(box(Color.argb(190, 15, 10, 25), 10, 2));
        menu.setOnClickListener(v -> getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new SettingsPageFragment())
                .setReorderingAllowed(true)
                .addToBackStack(null)
                .commit());
        root.addView(menu, at(Gravity.TOP | Gravity.END, 0, 14, 14, 0));

        LinearLayout social = new LinearLayout(getContext());
        social.setOrientation(LinearLayout.VERTICAL);
        int[] icons = {R.drawable.icon_discord, R.drawable.ic_website,
                R.drawable.icon_settings, R.drawable.icon_server};
        for (int icon : icons) {
            ImageView iv = new ImageView(getContext());
            iv.setImageResource(icon);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(46), dp(46));
            lp.setMargins(0, dp(4), 0, dp(4));
            iv.setLayoutParams(lp);
            iv.setOnClickListener(v -> openLink(DISCORD_LINK));
            social.addView(iv);
        }
        root.addView(social, at(Gravity.START | Gravity.CENTER_VERTICAL, 10, 30, 0, 0));

        TextView news = text("CITY NEWS\nPrime City RP is coming. Stay ready.", 13, Color.WHITE);
        news.setGravity(Gravity.START);
        news.setPadding(dp(14), dp(10), dp(14), dp(10));
        news.setBackground(box(Color.argb(190, 12, 8, 24), 12, 2));
        root.addView(news, at(Gravity.BOTTOM | Gravity.START, 10, 0, 0, 10));

        LinearLayout right = new LinearLayout(getContext());
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.END);

        ImageView download = button(R.drawable.btn_download, 230, 58);
        download.setOnClickListener(v -> {
            try {
                startActivity(new Intent(requireActivity(),
                        Class.forName("ro.alynsampmobile.launcher.UpdateActivity")));
            } catch (Exception e) {
                Toast.makeText(getContext(), "Download resources from the main screen button", Toast.LENGTH_LONG).show();
            }
        });
        right.addView(download);

        ImageView coin = button(R.drawable.btn_coin, 230, 58);
        coin.setOnClickListener(v -> Toast.makeText(getContext(), "Coin Shop coming soon", Toast.LENGTH_SHORT).show());
        right.addView(coin);

        FrameLayout serverBox = new FrameLayout(getContext());
        serverBox.addView(button(R.drawable.btn_server, 230, 58));
        serverStatus = text("", 11, Color.WHITE);
        serverStatus.setShadowLayer(5, 0, 2, Color.BLACK);
        FrameLayout.LayoutParams sp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        sp.bottomMargin = dp(3);
        serverBox.addView(serverStatus, sp);
        right.addView(serverBox);

        ImageView play = button(R.drawable.btn_play, 250, 64);
        play.setOnClickListener(v -> playGame());
        right.addView(play);

        root.addView(right, at(Gravity.BOTTOM | Gravity.END, 0, 0, 12, 10));

        requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE)
                .edit().putBoolean("offline_mode", false).apply();

        checkServer();
        return root;
    }

    private EditText input(String hint, boolean password) {
        EditText e = new EditText(getContext());
        e.setHint(hint);
        e.setHintTextColor(Color.rgb(170, 170, 170));
        e.setTextColor(Color.WHITE);
        e.setTextSize(15);
        e.setSingleLine(true);
        e.setPadding(dp(14), 0, dp(14), 0);
        e.setBackground(box(Color.argb(220, 18, 14, 30), 10, 1));
        if (password) e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(320), dp(46));
        p.setMargins(0, dp(4), 0, dp(4));
        e.setLayoutParams(p);
        return e;
    }

    private void showAccount(boolean register, String message) {
        registerMode = register;

        LinearLayout panel = new LinearLayout(getContext());
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(22), dp(12), dp(22), dp(18));
        panel.setBackground(box(Color.argb(242, 12, 8, 24), 18, 2));

        ImageView logo = new ImageView(getContext());
        logo.setImageResource(R.drawable.prime_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logo.setLayoutParams(new LinearLayout.LayoutParams(dp(110), dp(110)));
        panel.addView(logo);

        if (!message.isEmpty()) {
            panel.addView(text(message, 13, GOLD));
        }

        LinearLayout tabs = new LinearLayout(getContext());
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        TextView loginTab = text("LOGIN", 15, registerMode ? Color.WHITE : Color.BLACK);
        TextView registerTab = text("REGISTER", 15, registerMode ? Color.BLACK : Color.WHITE);
        loginTab.setBackground(box(registerMode ? Color.rgb(25, 20, 40) : GOLD, 10, 1));
        registerTab.setBackground(box(registerMode ? GOLD : Color.rgb(25, 20, 40), 10, 1));
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(dp(160), dp(42));
        tp.setMargins(dp(3), dp(6), dp(3), dp(6));
        loginTab.setLayoutParams(tp);
        registerTab.setLayoutParams(new LinearLayout.LayoutParams(dp(160), dp(42)));
        tabs.addView(loginTab);
        tabs.addView(registerTab);
        panel.addView(tabs);

        EditText username = input("Username", false);
        EditText password = input("Password", true);
        EditText confirm = input("Confirm password", true);
        confirm.setVisibility(registerMode ? View.VISIBLE : View.GONE);
        panel.addView(username);
        panel.addView(password);
        panel.addView(confirm);

        TextView main = text(registerMode ? "CREATE ACCOUNT" : "LOGIN", 16, Color.BLACK);
        GradientDrawable gold = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.rgb(255, 215, 90), GOLD, Color.rgb(160, 110, 20)});
        gold.setCornerRadius(dp(12));
        gold.setStroke(dp(2), Color.rgb(255, 230, 150));
        main.setBackground(gold);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(dp(320), dp(50));
        mp.setMargins(0, dp(8), 0, dp(2));
        main.setLayoutParams(mp);
        panel.addView(main);

        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setView(panel)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        loginTab.setOnClickListener(v -> { dialog.dismiss(); showAccount(false, ""); });
        registerTab.setOnClickListener(v -> { dialog.dismiss(); showAccount(true, ""); });

        main.setOnClickListener(v -> {
            String name = username.getText().toString().trim();
            String pass = password.getText().toString();
            if (name.length() < 3 || name.length() > 24) {
                Toast.makeText(getContext(), "Username must be 3 to 24 characters", Toast.LENGTH_LONG).show();
                return;
            }
            if (pass.length() < 4) {
                Toast.makeText(getContext(), "Password must be at least 4 characters", Toast.LENGTH_LONG).show();
                return;
            }
            if (registerMode) {
                if (!pass.equals(confirm.getText().toString())) {
                    Toast.makeText(getContext(), "Passwords do not match", Toast.LENGTH_LONG).show();
                    return;
                }
                account().edit()
                        .putString("username", name)
                        .putString("password", pass)
                        .putBoolean("logged_in", true)
                        .apply();
                Toast.makeText(getContext(), "Account created. Welcome to Prime City", Toast.LENGTH_LONG).show();
            } else {
                String savedName = account().getString("username", "");
                String savedPass = account().getString("password", "");
                if (savedName.isEmpty()) {
                    Toast.makeText(getContext(), "No account yet. Tap REGISTER first", Toast.LENGTH_LONG).show();
                    return;
                }
                if (!name.equals(savedName) || !pass.equals(savedPass)) {
                    Toast.makeText(getContext(), "Wrong username or password", Toast.LENGTH_LONG).show();
                    return;
                }
                account().edit().putBoolean("logged_in", true).apply();
                Toast.makeText(getContext(), "Welcome back, " + name, Toast.LENGTH_LONG).show();
            }
            requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE)
                    .edit().putString("nick_name", name).apply();
            if (loginButton != null) loginButton.setText(name);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void hideBottomBar() {
        if (getActivity() == null) return;
        View decor = getActivity().getWindow().getDecorView();
        decor.post(() -> hideNav(decor));
    }

    private void hideNav(View v) {
        String name = v.getClass().getName();
        if (name.contains("BottomNavigationView") || name.contains("NavigationBarView")) {
            v.setVisibility(View.GONE);
            return;
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) hideNav(g.getChildAt(i));
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        hideBottomBar();
    }

    private ImageView button(int res, int widthDp, int heightDp) {
        ImageView v = new ImageView(getContext());
        v.setImageResource(res);
        v.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(widthDp), dp(heightDp));
        lp.setMargins(0, dp(3), 0, dp(3));
        v.setLayoutParams(lp);
        return v;
    }

    private void openLink(String link) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(link)));
        } catch (Exception e) {
            Toast.makeText(getContext(), link, Toast.LENGTH_LONG).show();
        }
    }

    private void playGame() {
        if (!isLoggedIn()) {
            showAccount(false, "Please login or register first to play");
            return;
        }
        String nick = account().getString("username", "");
        requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE)
                .edit().putString("nick_name", nick).apply();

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

        requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE)
                .edit().putBoolean("offline_mode", false).apply();

        Utils.saveSettings(requireActivity());

        try {
            Intent intent = new Intent(requireActivity(), ro.alynsampmobile.game.SAMP.class);
            intent.putExtra("extra_check", "alynsampmobile1337");
            requireActivity().startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(getContext(), "Game files not downloaded yet. Tap DOWNLOAD RESOURCES first.", Toast.LENGTH_LONG).show();
        }
    }

    private void checkServer() {
        new Thread(() -> {
            try {
                SampQuery query = new SampQuery(SERVER_HOST, Integer.parseInt(SERVER_PORT));
                if (query.isOnline()) {
                    String[] info = query.getInfo();
                    String text = "ONLINE  Players: " + info[1] + " / " + info[2];
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            if (serverStatus != null) serverStatus.setText(text);
                        });
                    }
                }
                query.close();
            } catch (Exception ignored) {
            }
        }).start();
    }
}
