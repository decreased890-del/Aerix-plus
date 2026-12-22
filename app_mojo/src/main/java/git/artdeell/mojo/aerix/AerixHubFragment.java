package git.artdeell.mojo.aerix;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;

/**
 * AERIX Tools Hub linking to Custom Crosshair, Mod Updates, Control Marketplace,
 * Storage Cleaner, Playtime Stats & Journal, Voice Macros, Floating Overlay, and AI Settings.
 */
public class AerixHubFragment extends Fragment {
    public static final String TAG = "AerixHubFragment";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        android.content.Context c = requireContext();
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(AerixUi.BG_DARK);
        int p = AerixUi.dp(c, 16);
        root.setPadding(p, AerixUi.dp(c, 8), p, p);

        root.addView(AerixUi.header(c, "AERIX Tools & Utilities", null));

        ScrollView sv = new ScrollView(c);
        GridLayout grid = new GridLayout(c);
        grid.setColumnCount(4);

        addTile(c, grid, R.drawable.ic_aerix_crosshair, "Custom Crosshair", "Independent PvP dot & cross",
                () -> Tools.swapFragment(requireActivity(), CrosshairSettingsFragment.class, CrosshairSettingsFragment.TAG, null));
        addTile(c, grid, R.drawable.ic_aerix_refresh, "Mod Updates", "Check, backup & rollback jars",
                () -> Tools.swapFragment(requireActivity(), ModUpdatesFragment.class, ModUpdatesFragment.TAG, null));
        addTile(c, grid, R.drawable.ic_aerix_gamepad, "Control Market", "Presets & JSON layout import",
                () -> Tools.swapFragment(requireActivity(), ControlMarketplaceFragment.class, ControlMarketplaceFragment.TAG, null));
        addTile(c, grid, R.drawable.ic_aerix_broom, "Storage Cleaner", "Reclaim cache, logs & backups",
                () -> Tools.swapFragment(requireActivity(), StorageCleanerFragment.class, StorageCleanerFragment.TAG, null));
        addTile(c, grid, R.drawable.ic_aerix_chart, "Stats & Journal", "Playtime chart & session notes",
                () -> Tools.swapFragment(requireActivity(), PlaytimeStatsFragment.class, PlaytimeStatsFragment.TAG, null));
        addTile(c, grid, R.drawable.ic_aerix_mic, "Voice Macros", "Spoken hands-free commands",
                () -> Tools.swapFragment(requireActivity(), VoiceMacrosFragment.class, VoiceMacrosFragment.TAG, null));
        addTile(c, grid, R.drawable.ic_aerix_grid, "Floating Bar", "Customize dock & mini window",
                () -> Tools.swapFragment(requireActivity(), FloatingOverlaySettingsFragment.class, FloatingOverlaySettingsFragment.TAG, null));
        addTile(c, grid, R.drawable.ic_aerix_sparkle, "AI & Language", "Models, voice, storage & keys",
                () -> Tools.swapFragment(requireActivity(), AerixAiSettingsFragment.class, AerixAiSettingsFragment.TAG, null));

        sv.addView(grid);
        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return root;
    }

    private void addTile(android.content.Context c, GridLayout grid, int iconRes, String title, String sub, Runnable onClick) {
        LinearLayout card = AerixUi.card(c, 14);
        GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
        glp.width = 0;
        glp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        int m = AerixUi.dp(c, 5);
        glp.setMargins(m, m, m, m);
        card.setLayoutParams(glp);
        card.setGravity(Gravity.START);

        ImageView iv = new ImageView(c);
        iv.setImageResource(iconRes);
        iv.setBackground(AerixUi.roundRect(AerixUi.CARD_ALT, AerixUi.BORDER, AerixUi.dp(c, 10), 1));
        int ip = AerixUi.dp(c, 8);
        iv.setPadding(ip, ip, ip, ip);
        card.addView(iv, new LinearLayout.LayoutParams(AerixUi.dp(c, 38), AerixUi.dp(c, 38)));

        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = AerixUi.dp(c, 10);
        card.addView(AerixUi.title(c, title, 13f), tlp);
        card.addView(AerixUi.body(c, sub, 10.5f, AerixUi.MUTED));
        card.setOnClickListener(v -> onClick.run());
        grid.addView(card);
    }
}
