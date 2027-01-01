package ro.alynsampmobile.launcher.ui.fragment;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.joom.paranoid.Obfuscate;

@Obfuscate
public class InformationPageFragment extends Fragment {

    private TextView playerName;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        FrameLayout root = new FrameLayout(requireContext());

        // Dark premium background, no image
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{
                        Color.parseColor("#050505"),
                        Color.parseColor("#141414"),
                        Color.parseColor("#2A2100")
                }
        );
        root.setBackground(bg);

        LinearLayout left = new LinearLayout(requireContext());
        left.setOrientation(LinearLayout.VERTICAL);
        left.setPadding(48, 36, 48, 36);

        TextView crown = new TextView(requireContext());
        crown.setText("♛");
        crown.setTextColor(Color.parseColor("#FFC400"));
        crown.setTextSize(34);
        left.addView(crown);

        TextView title = new TextView(requireContext());
        title.setText("PRIME CITY");
        title.setTextColor(Color.WHITE);
        title.setTextSize(42);
        title.setTypeface(null, Typeface.BOLD);
        left.addView(title);

        TextView title2 = new TextView(requireContext());
        title2.setText("ROLEPLAY");
        title2.setTextColor(Color.parseColor("#FFC400"));
        title2.setTextSize(42);
        title2.setTypeface(null, Typeface.BOLD);
        left.addView(title2);

        TextView sub = new TextView(requireContext());
        sub.setText("Your city. Your story. Your rules.");
        sub.setTextColor(Color.parseColor("#CCCCCC"));
        sub.setTextSize(15);
        sub.setPadding(0, 12, 0, 28);
        left.addView(sub);

        String nick = requireActivity()
                .getSharedPreferences("samp_settings", Context.MODE_PRIVATE)
                .getString("nick_name", "");

        playerName = new TextView(requireContext());
        playerName.setText(nick.isEmpty() ? "Tap to set player name" : nick);
        playerName.setTextColor(Color.BLACK);
        playerName.setTextSize(16);
        playerName.setTypeface(null, Typeface.BOLD);
        playerName.setGravity(Gravity.CENTER);
        playerName.setPadding(28, 16, 28, 16);

        GradientDrawable nameBg = new GradientDrawable();
        nameBg.setColor(Color.parseColor("#FFC400"));
        nameBg.setCornerRadius(35f);
        playerName.setBackground(nameBg);
        playerName.setOnClickListener(v -> askNickname());

        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                420,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        playerName.setLayoutParams(nameParams);
        left.addView(playerName);

        FrameLayout.LayoutParams leftParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        leftParams.gravity = Gravity.CENTER_VERTICAL | Gravity.START;
        root.addView(left, leftParams);

        return root;
    }

    private void askNickname() {
        EditText input = new EditText(requireContext());
        input.setHint("Example: Destiny_Chinaza");

        String nick = requireActivity()
                .getSharedPreferences("samp_settings", Context.MODE_PRIVATE)
                .getString("nick_name", "");
        input.setText(nick);

        new AlertDialog.Builder(requireContext())
                .setTitle("Player Name")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = input.getText().toString().trim().replace(" ", "_");
                    if (name.isEmpty() || name.length() > 24) {
                        Toast.makeText(requireContext(), "Name must be 1 to 24 characters", Toast.LENGTH_LONG).show();
                        return;
                    }
                    requireActivity()
                            .getSharedPreferences("samp_settings", Context.MODE_PRIVATE)
                            .edit()
                            .putString("nick_name", name)
                            .apply();
                    if (playerName != null) {
                        playerName.setText(name);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
