package ro.alynsampmobile.launcher.ui.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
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
    private static final String DISCORD_LINK = "https://discord.gg/UXfdpv5dE";

    private TextView playerName;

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

    private ImageView icon(int res, int size) {
        ImageView v = new ImageView(getContext());
        v.setImageResource(res);
        v.setScaleType(ImageView.ScaleType.FIT_CENTER);
        v.setLayoutParams(new FrameLayout.LayoutParams(dp(size), dp(size)));
        return v;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        FrameLayout root = new FrameLayout(getContext());

        ImageView bg = new ImageView(getContext());
        bg.setImageResource(R.drawable.bg_main);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(bg, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        View shade = new View(getContext());
        shade.setBackgroundColor(Color.argb(45, 0, 0, 0));
        root.addView(shade, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView title = new TextView(getContext());
        title.setText("PRIME CITY RP");
        title.setTextColor(Color.rgb(255, 196, 0));
        title.setTextSize(28);
        title.setTypeface(null, Typeface.BOLD);
        title.setShadowLayer(8, 0, 3, Color.BLACK);
        root.addView(title, at(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, 12, 0, 0));

        String nick = requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE)
                .getString("nick_name", "");
        playerName = new TextView(getContext());
        playerName.setText(nick.isEmpty() ? "Tap to set name" : nick);
        playerName.setTextColor(Color.WHITE);
        playerName.setTextSize(16);
        playerName.setTypeface(null, Typeface.BOLD);
        playerName.setShadowLayer(6, 0, 2, Color.BLACK);
        playerName.setOnClickListener(v -> askNickname(null));
        root.addView(playerName, at(Gravity.TOP | Gravity.START, 16, 16, 0, 0));

        ImageView settings = icon(R.drawable.icon_settings, 62);
        settings.setOnClickListener(v -> getParentFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, new SettingsPageFragment())
                .setReorderingAllowed(true)
                .addToBackStack(null)
                .commit());
        root.addView(settings, at(Gravity.TOP | Gravity.END, 0, 12, 14, 0));

        LinearLayout left = new LinearLayout(getContext());
        left.setOrientation(LinearLayout.VERTICAL);

        ImageView discord = icon(R.drawable.icon_discord, 62);
        discord.setOnClickListener(v -> openLink(DISCORD_LINK));
        left.addView(discord);

        ImageView download = icon(R.drawable.icon_download, 62);
        download.setOnClickListener(v -> {
            try {
                startActivity(new Intent(requireActivity(),
                        Class.forName("ro.alynsampmobile.launcher.UpdateActivity")));
            } catch (Exception e) {
                Toast.makeText(getContext(), "Cannot open download", Toast.LENGTH_LONG).show();
            }
        });
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(62), dp(62));
        dlp.topMargin = dp(10);
        download.setLayoutParams(dlp);
        left.addView(download);

        root.addView(left, at(Gravity.BOTTOM | Gravity.START, 14, 0, 0, 14));

        ImageView server = icon(R.drawable.icon_server, 96);
        server.setOnClickListener(v -> playGame());
        root.addView(server, at(Gravity.BOTTOM | Gravity.END, 0, 0, 14, 14));

        return root;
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
            Toast.makeText(getContext(), "Game files not downloaded yet. Tap download icon first.", Toast.LENGTH_LONG).show();
        }
    }
}
