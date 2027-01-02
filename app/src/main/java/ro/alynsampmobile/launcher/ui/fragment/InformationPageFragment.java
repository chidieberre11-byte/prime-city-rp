package ro.alynsampmobile.launcher.ui.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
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

    private TextView playerName;
    private TextView serverStatus;
    private ImageView serverImage;

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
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

    private void pressEffect(View v) {
        v.setOnTouchListener((view, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80).start();
            } else if (event.getAction() == MotionEvent.ACTION_UP
                    || event.getAction() == MotionEvent.ACTION_CANCEL) {
                view.animate().scaleX(1f).scaleY(1f).setDuration(80).start();
            }
            return false;
        });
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

        ImageView logo = image(R.drawable.prime_logo, 300, 54);
        root.addView(logo, at(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, 6, 0, 0));

        String nick = requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE)
                .getString("nick_name", "");
        playerName = new TextView(getContext());
        playerName.setText(nick.isEmpty() ? "Tap to set name" : nick);
        playerName.setTextColor(Color.WHITE);
        playerName.setTextSize(16);
        playerName.setTypeface(null, android.graphics.Typeface.BOLD);
        playerName.setShadowLayer(6, 0, 2, Color.BLACK);
        playerName.setOnClickListener(v -> askNickname(null));
        root.addView(playerName, at(Gravity.TOP | Gravity.START, 14, 14, 0, 0));

        ImageView edit = image(R.drawable.prime_edit, 30, 30);
        edit.setOnClickListener(v -> askNickname(null));
        root.addView(edit, at(Gravity.TOP | Gravity.START, 14, 40, 0, 0));

        ImageView menu = image(R.drawable.prime_menu, 118, 56);
        pressEffect(menu);
        menu.setOnClickListener(v -> getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new SettingsPageFragment())
                .setReorderingAllowed(true)
                .addToBackStack(null)
                .commit());
        root.addView(menu, at(Gravity.TOP | Gravity.END, 0, 8, 10, 0));

        LinearLayout social = new LinearLayout(getContext());
        social.setOrientation(LinearLayout.VERTICAL);
        int[] icons = {R.drawable.prime_telegram, R.drawable.prime_discord,
                R.drawable.prime_youtube, R.drawable.prime_website_icon};
        for (int icon : icons) {
            ImageView iv = new ImageView(getContext());
            iv.setImageResource(icon);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(46), dp(46));
            lp.setMargins(0, dp(4), 0, dp(4));
            iv.setLayoutParams(lp);
            pressEffect(iv);
            iv.setOnClickListener(v -> openLink(DISCORD_LINK));
            social.addView(iv);
        }
        root.addView(social, at(Gravity.START | Gravity.CENTER_VERTICAL, 10, 30, 0, 0));

        ImageView news = image(R.drawable.prime_city_news, 300, 66);
        root.addView(news, at(Gravity.BOTTOM | Gravity.START, 10, 0, 0, 10));

        LinearLayout right = new LinearLayout(getContext());
        right.setOrientation(LinearLayout.VERTICAL);
        right.setGravity(Gravity.END);

        ImageView download = button(R.drawable.btn_download, 215, 46);
        download.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(requireActivity(),
                        Class.forName("ro.alynsampmobile.launcher.UpdateActivity"));
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(getContext(), "Download resources is not available", Toast.LENGTH_LONG).show();
            }
        });
        right.addView(download);

        ImageView coin = button(R.drawable.btn_coin, 215, 50);
        coin.setOnClickListener(v -> Toast.makeText(getContext(), "Coin Shop coming soon", Toast.LENGTH_SHORT).show());
        right.addView(coin);

        FrameLayout serverBox = new FrameLayout(getContext());
        serverImage = button(R.drawable.btn_server, 215, 42);
        serverBox.addView(serverImage);
        serverStatus = new TextView(getContext());
        serverStatus.setText("");
        serverStatus.setTextColor(Color.WHITE);
        serverStatus.setTextSize(11);
        serverStatus.setTypeface(null, android.graphics.Typeface.BOLD);
        serverStatus.setShadowLayer(5, 0, 2, Color.BLACK);
        FrameLayout.LayoutParams sp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        sp.bottomMargin = dp(1);
        serverBox.addView(serverStatus, sp);
        right.addView(serverBox);

        ImageView play = button(R.drawable.btn_play, 235, 70);
        play.setOnClickListener(v -> playGame());
        right.addView(play);

        root.addView(right, at(Gravity.BOTTOM | Gravity.END, 0, 0, 12, 8));

        requireActivity().getSharedPreferences("samp_settings", Context.MODE_PRIVATE)
                .edit().putBoolean("offline_mode", false).apply();

        checkServer();
        return root;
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
        lp.setMargins(0, dp(2), 0, dp(2));
        v.setLayoutParams(lp);
        pressEffect(v);
        return v;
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
            e.printStackTrace();
            Toast.makeText(getContext(), "Game files not downloaded yet. Tap DOWNLOAD RESOURCES first.", Toast.LENGTH_LONG).show();
        }
    }

    private void checkServer() {
        new Thread(() -> {
            try {
                SampQuery query = new SampQuery(SERVER_HOST, Integer.parseInt(SERVER_PORT));
                if (query.isOnline()) {
                    String[] info = query.getInfo();
                    String text = "Players: " + info[1] + " / " + info[2];
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            if (serverImage != null) {
                                serverImage.setImageResource(R.drawable.btn_server_online);
                            }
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
