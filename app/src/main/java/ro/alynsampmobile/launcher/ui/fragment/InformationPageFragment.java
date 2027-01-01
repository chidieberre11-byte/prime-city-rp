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
import ro.alynsampmobile.launcher.utils.Utils;

@Obfuscate
public class InformationPageFragment extends Fragment {

    private static final String SERVER_HOST = "188.127.241.74";
    private static final String SERVER_PORT = "2712";
    private TextView playerName;
    private FrameLayout root;

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private TextView label(String text, int size, int color) {
        TextView t = new TextView(getContext());
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(null, Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private ImageView icon(int res, int size) {
        ImageView i = new ImageView(getContext());
        i.setImageResource(res);
        i.setScaleType(ImageView.ScaleType.FIT_CENTER);
        i.setLayoutParams(new FrameLayout.LayoutParams(dp(size), dp(size)));
        return i;
    }

    private void place(View v, int gravity, int l, int t, int r, int b) {
        FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) v.getLayoutParams();
        if (p == null) p = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.gravity = gravity;
        p.setMargins(dp(l), dp(t), dp(r), dp(b));
        root.addView(v, p);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        root = new FrameLayout(getContext());
        root.setBackgroundColor(Color.rgb(10, 10, 10));
        hideBottomBar();

        TextView logo = label("PRIME CITY RP", 30, Color.rgb(212, 175, 55));
        place(logo, Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, 14, 0, 0);

        String nick = requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE)
                .getString("nick_name", "");
        playerName = label(nick.isEmpty() ? "Tap to set name" : nick, 16, Color.WHITE);
        playerName.setOnClickListener(v -> askNickname(null));
        place(playerName, Gravity.TOP | Gravity.START, 16, 16, 0, 0);

        ImageView settings = icon(R.drawable.icon_settings, 62);
        settings.setOnClickListener(v -> getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new SettingsPageFragment())
                .addToBackStack(null).commit());
        place(settings, Gravity.TOP | Gravity.END, 0, 52, 14, 0);

        ImageView discord = icon(R.drawable.icon_discord, 68);
        discord.setOnClickListener(v -> openScreen("DISCORD", R.drawable.icon_discord,
                "Join the Prime City RP community", "JOIN DISCORD",
                () -> startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://discord.gg/UXfdpv5dE")))));
        place(discord, Gravity.BOTTOM | Gravity.START, 14, 0, 0, 96);

        ImageView download = icon(R.drawable.icon_download, 68);
        download.setOnClickListener(v -> openScreen("DOWNLOAD RESOURCES", R.drawable.icon_download,
                "Download game files before playing", "DOWNLOAD",
                () -> {
                    try {
                        startActivity(new Intent(requireActivity(),
                                Class.forName("ro.alynsampmobile.launcher.UpdateActivity")));
                    } catch (Exception e) {
                        Toast.makeText(getContext(), "Download not ready", Toast.LENGTH_LONG).show();
                    }
                }));
        place(download, Gravity.BOTTOM | Gravity.START, 14, 0, 0, 16);

        ImageView server = icon(R.drawable.icon_server, 104);
        server.setOnClickListener(v -> openScreen("PRIME CITY RP", R.drawable.icon_server,
                "Nigeria Roleplay Server\nStatus: Online", "PLAY", this::playGame));
        place(server, Gravity.BOTTOM | Gravity.END, 0, 0, 16, 16);

        return root;
    }

    private void openScreen(String title, int iconRes, String text,
                            String actionText, Runnable action) {
        FrameLayout screen = new FrameLayout(getContext());
        screen.setBackgroundColor(Color.rgb(8, 8, 8));

        TextView back = label("< BACK", 16, Color.rgb(212, 175, 55));
        back.setPadding(dp(12), dp(8), dp(12), dp(8));
        back.setOnClickListener(v -> root.removeView(screen));
        FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bp.gravity = Gravity.TOP | Gravity.START;
        bp.setMargins(dp(12), dp(12), 0, 0);
        screen.addView(back, bp);

        LinearLayout box = new LinearLayout(getContext());
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(28), dp(20), dp(28), dp(20));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.rgb(18, 18, 18));
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(2), Color.rgb(212, 175, 55));
        box.setBackground(bg);

        ImageView img = new ImageView(getContext());
        img.setImageResource(iconRes);
        img.setLayoutParams(new LinearLayout.LayoutParams(dp(82), dp(82)));
        box.addView(img);

        box.addView(label(title, 24, Color.rgb(212, 175, 55)));
        TextView info = label(text, 16, Color.WHITE);
        info.setPadding(0, dp(8), 0, dp(14));
        box.addView(info);

        TextView btn = label(actionText, 18, Color.BLACK);
        GradientDrawable bb = new GradientDrawable();
        bb.setColor(Color.rgb(212, 175, 55));
        bb.setCornerRadius(dp(12));
        btn.setBackground(bb);
        btn.setLayoutParams(new LinearLayout.LayoutParams(dp(250), dp(54)));
        btn.setOnClickListener(v -> action.run());
        box.addView(btn);

        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cp.gravity = Gravity.CENTER;
        screen.addView(box, cp);

        root.addView(screen, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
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

    private void askNickname(Runnable after) {
        EditText input = new EditText(getContext());
        input.setHint("Player name, example Destiny_Chinaza");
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
            Toast.makeText(getContext(), "Download resources first", Toast.LENGTH_LONG).show();
        }
    }
}
