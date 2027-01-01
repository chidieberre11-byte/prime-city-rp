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
import android.view.MotionEvent;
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
    private static final String TELEGRAM_LINK = "https://t.me/";
    private static final int GOLD = Color.rgb(255, 196, 0);

    private TextView playerName;
    private TextView serverText;
    private TextView serverDot;

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private FrameLayout.LayoutParams at(int gravity, int l, int t, int r, int b) {
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.gravity = gravity;
        p.setMargins(dp(l), dp(t), dp(r), dp(b));
        return p;
    }

    private TextView text(String s, int size, int color) {
        TextView t = new TextView(getContext());
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(null, Typeface.BOLD);
        t.setShadowLayer(5, 0, 2, Color.BLACK);
        return t;
    }

    private GradientDrawable shape(int color, int radius, int strokeColor, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radius));
        if (stroke > 0) g.setStroke(dp(stroke), strokeColor);
        return g;
    }

    private void press(View v) {
        v.setOnTouchListener((view, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                view.animate().scaleX(0.94f).scaleY(0.94f).setDuration(80).start();
            } else if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL) {
                view.animate().scaleX(1f).scaleY(1f).setDuration(80).start();
            }
            return false;
        });
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        FrameLayout root = new FrameLayout(getContext());
        root.setBackgroundColor(Color.BLACK);

        ImageView bg = new ImageView(getContext());
        bg.setImageResource(R.drawable.bg_prime_home);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(bg, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Top left nickname and pencil
        LinearLayout nameBox = new LinearLayout(getContext());
        nameBox.setOrientation(LinearLayout.HORIZONTAL);
        nameBox.setGravity(Gravity.CENTER_VERTICAL);
        String nick = requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE)
                .getString("nick_name", "");
        playerName = text(nick.isEmpty() ? "Destiny_Chinaza" : nick, 13, Color.WHITE);
        TextView pencil = text("  ✎", 14, Color.WHITE);
        nameBox.addView(playerName);
        nameBox.addView(pencil);
        nameBox.setOnClickListener(v -> askNickname(null));
        press(nameBox);
        root.addView(nameBox, at(Gravity.TOP | Gravity.START, 16, 10, 0, 0));

        // Top centre game data
        LinearLayout dataBox = new LinearLayout(getContext());
        dataBox.setOrientation(LinearLayout.HORIZONTAL);
        dataBox.setGravity(Gravity.CENTER_VERTICAL);
        boolean ready = false;
        try { ready = Utils.appStatus(); } catch (Exception ignored) {}
        TextView check = text("✓", 11, Color.WHITE);
        check.setGravity(Gravity.CENTER);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(ready ? Color.rgb(0, 200, 90) : Color.rgb(220, 40, 40));
        check.setBackground(circle);
        check.setLayoutParams(new LinearLayout.LayoutParams(dp(18), dp(18)));
        TextView dataText = text(ready ? "  Game data ready" : "  Game data not ready", 12, Color.WHITE);
        dataBox.addView(check);
        dataBox.addView(dataText);
        if (!ready) {
            dataBox.setOnClickListener(v -> openDownload());
            press(dataBox);
        }
        root.addView(dataBox, at(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, 10, 0, 0));

        // Top right menu
        TextView menu = text("⚙  Menu", 13, Color.WHITE);
        menu.setPadding(dp(12), dp(6), dp(12), dp(6));
        menu.setBackground(shape(Color.argb(120, 0, 0, 0), 20, Color.argb(120, 255, 255, 255), 1));
        menu.setOnClickListener(v -> getParentFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, new SettingsPageFragment())
                .setReorderingAllowed(true).addToBackStack(null).commit());
        press(menu);
        root.addView(menu, at(Gravity.TOP | Gravity.END, 0, 8, 14, 0));

        // Left vertical icons
        LinearLayout left = new LinearLayout(getContext());
        left.setOrientation(LinearLayout.VERTICAL);
        String[] icons = {"✈", "⚙", "💬", "🌐"};
        for (int i = 0; i < icons.length; i++) {
            TextView icon = text(icons[i], 16, Color.WHITE);
            icon.setGravity(Gravity.CENTER);
            GradientDrawable c = new GradientDrawable();
            c.setShape(GradientDrawable.OVAL);
            c.setColor(Color.argb(140, 10, 10, 20));
            c.setStroke(dp(1), Color.argb(160, 255, 255, 255));
            icon.setBackground(c);
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(38), dp(38));
            ip.bottomMargin = dp(8);
            icon.setLayoutParams(ip);
            final int index = i;
            icon.setOnClickListener(v -> {
                if (index == 0) openLink(TELEGRAM_LINK);
                else if (index == 1) menu.performClick();
                else openLink(DISCORD_LINK);
            });
            press(icon);
            left.addView(icon);
        }
        root.addView(left, at(Gravity.START | Gravity.CENTER_VERTICAL, 12, 20, 0, 0));

        // Bottom left city news
        LinearLayout news = new LinearLayout(getContext());
        news.setOrientation(LinearLayout.HORIZONTAL);
        news.setGravity(Gravity.CENTER_VERTICAL);
        TextView newsIcon = text("▦", 22, Color.LTGRAY);
        LinearLayout newsTexts = new LinearLayout(getContext());
        newsTexts.setOrientation(LinearLayout.VERTICAL);
        newsTexts.addView(text("  CITY NEWS", 11, GOLD));
        newsTexts.addView(text("  Welcome to Prime City Roleplay!", 11, Color.WHITE));
        news.addView(newsIcon);
        news.addView(newsTexts);
        root.addView(news, at(Gravity.BOTTOM | Gravity.START, 16, 0, 0, 14));

        // Bottom right buttons
        LinearLayout right = new LinearLayout(getContext());
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.END);

        TextView coin = text("👑  COIN SHOP  👜", 16, GOLD);
        coin.setGravity(Gravity.CENTER);
        coin.setBackground(shape(Color.argb(220, 15, 10, 0), 12, GOLD, 2));
        coin.setLayoutParams(new LinearLayout.LayoutParams(dp(200), dp(46)));
        coin.setOnClickListener(v -> Toast.makeText(getContext(), "Coin Shop coming soon", Toast.LENGTH_SHORT).show());
        press(coin);
        right.addView(coin);

        LinearLayout bottomRow = new LinearLayout(getContext());
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams brp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        brp.topMargin = dp(8);
        bottomRow.setLayoutParams(brp);

        LinearLayout serverBox = new LinearLayout(getContext());
        serverBox.setOrientation(LinearLayout.HORIZONTAL);
        serverBox.setGravity(Gravity.CENTER);
        serverBox.setBackground(shape(Color.argb(230, 10, 10, 10), 12, GOLD, 2));
        serverDot = text("● ", 13, Color.RED);
        serverText = text("SERVER OFFLINE", 13, Color.WHITE);
        serverBox.addView(serverDot);
        serverBox.addView(serverText);
        LinearLayout.LayoutParams sbp = new LinearLayout.LayoutParams(dp(180), dp(50));
        sbp.rightMargin = dp(8);
        serverBox.setLayoutParams(sbp);
        press(serverBox);
        bottomRow.addView(serverBox);

        TextView play = text("▶  PLAY", 18, Color.BLACK);
        play.setGravity(Gravity.CENTER);
        play.setBackground(shape(GOLD, 12, GOLD, 0));
        play.setLayoutParams(new LinearLayout.LayoutParams(dp(150), dp(54)));
        play.setOnClickListener(v -> playGame());
        press(play);
        bottomRow.addView(play);

        right.addView(bottomRow);
        root.addView(right, at(Gravity.BOTTOM | Gravity.END, 0, 0, 14, 12));

        checkServer();
        return root;
    }

    private void openDownload() {
        try {
            startActivity(new Intent(requireActivity(),
                    Class.forName("ro.alynsampmobile.launcher.UpdateActivity")));
        } catch (Exception e) {
            Toast.makeText(getContext(), "Cannot open download", Toast.LENGTH_LONG).show();
        }
    }

    private void openLink(String link) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(link)));
        } catch (Exception e) {
            Toast.makeText(getContext(), link, Toast.LENGTH_LONG).show();
        }
    }

    private void askNickname(Runnable after) {
        EditText input = new EditText(getContext());
        input.setHint("Your player name, example Destiny_Chinaza");
        String nick = requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE)
                .getString("nick_name", "");
        input.setText(nick);
        new AlertDialog.Builder(getContext())
                .setTitle("Player Name")
                .setView(input)
                .setPositiveButton("Save", (d, w) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty() || name.length() > 24) {
                        Toast.makeText(getContext(), "Name must be 1 to 24 characters", Toast.LENGTH_LONG).show();
                        return;
                    }
                    requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE)
                            .edit().putString("nick_name", name).apply();
                    if (playerName != null) playerName.setText(name);
                    if (after != null) after.run();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void playGame() {
        String nick = requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE)
                .getString("nick_name", "");
        if (nick.isEmpty()) {
            askNickname(this::playGame);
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
        requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE)
                .edit().putBoolean("offline_mode", false).apply();
        Utils.saveSettings(requireActivity());
        try {
            Intent intent = new Intent(requireActivity(), ro.alynsampmobile.game.SAMP.class);
            intent.putExtra("extra_check", "alynsampmobile1337");
            requireActivity().startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(getContext(), "Game files not downloaded yet", Toast.LENGTH_LONG).show();
        }
    }

    private void checkServer() {
        new Thread(() -> {
            try {
                SampQuery query = new SampQuery(SERVER_HOST, Integer.parseInt(SERVER_PORT));
                if (query.isOnline()) {
                    String[] info = query.getInfo();
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            if (serverDot != null) serverDot.setTextColor(Color.GREEN);
                            if (serverText != null) serverText.setText("SERVER ONLINE  " + info[1] + "/" + info[2]);
                        });
                    }
                }
                query.close();
            } catch (Exception ignored) {
            }
        }).start();
    }
}
