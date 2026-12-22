package git.artdeell.mojo.aerix;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import git.artdeell.mojo.R;

/**
 * Floating Bar & Window customization settings with live preview panel.
 */
public class FloatingOverlaySettingsFragment extends Fragment {
    public static final String TAG = "FloatingOverlaySettingsFragment";

    private AerixStore.OverlaySettings mSettings;
    private View mPreviewDock;
    private View mPreviewWindow;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        android.content.Context c = requireContext();
        mSettings = AerixStore.loadOverlaySettings(c);

        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(AerixUi.BG_DARK);
        int p = AerixUi.dp(c, 16);
        root.setPadding(p, AerixUi.dp(c, 8), p, p);

        root.addView(AerixUi.header(c, "Floating Overlay Settings", v -> requireActivity().onBackPressed()));

        LinearLayout cols = new LinearLayout(c);
        cols.setOrientation(LinearLayout.HORIZONTAL);

        // LEFT: Controls
        ScrollView leftScroll = new ScrollView(c);
        LinearLayout left = new LinearLayout(c);
        left.setOrientation(LinearLayout.VERTICAL);
        leftScroll.addView(left);

        LinearLayout posCard = AerixUi.card(c, 12);
        posCard.addView(AerixUi.label(c, "BAR POSITION"));
        String[] positions = {"left", "right", "top", "bottom"};
        String[] posLabels = {"Left", "Right", "Top", "Bottom"};
        LinearLayout posRow = new LinearLayout(c);
        posRow.setOrientation(LinearLayout.HORIZONTAL);
        Button[] posBtns = new Button[4];
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            Button b = AerixUi.outlineButton(c, posLabels[i]);
            b.setTextSize(10.5f);
            AerixUi.stylePill(c, b, positions[i].equals(mSettings.barPosition));
            b.setOnClickListener(v -> {
                mSettings.barPosition = positions[idx];
                for (int j = 0; j < 4; j++) AerixUi.stylePill(c, posBtns[j], j == idx);
                updatePreview(c);
            });
            posBtns[i] = b;
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, AerixUi.dp(c, 34), 1f);
            blp.setMarginEnd(i < 3 ? AerixUi.dp(c, 4) : 0);
            posRow.addView(b, blp);
        }
        LinearLayout.LayoutParams prlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        prlp.topMargin = AerixUi.dp(c, 6);
        posCard.addView(posRow, prlp);

        AerixUi.sliderRow(c, posCard, "WINDOW OPACITY", 40, 100, mSettings.opacityPercent, "%", v -> {
            mSettings.opacityPercent = v;
            updatePreview(c);
        });
        AerixUi.sliderRow(c, posCard, "DEFAULT SIZE", 35, 85, mSettings.defaultSizePercent, "%", v -> {
            mSettings.defaultSizePercent = v;
            updatePreview(c);
        });
        AerixUi.sliderRow(c, posCard, "CORNER RADIUS", 0, 28, mSettings.cornerRadiusDp, "dp", v -> {
            mSettings.cornerRadiusDp = v;
            updatePreview(c);
        });
        left.addView(posCard);

        LinearLayout togCard = AerixUi.card(c, 12);
        LinearLayout.LayoutParams tclp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tclp.topMargin = AerixUi.dp(c, 10);
        AerixUi.switchRow(c, togCard, "Show Floating Dock In Game", mSettings.dockEnabled, (b, ch) -> mSettings.dockEnabled = ch);
        AerixUi.switchRow(c, togCard, "Auto-Hide When Idle", mSettings.autoHideIdle, (b, ch) -> mSettings.autoHideIdle = ch);
        AerixUi.switchRow(c, togCard, "Ignore Back Button", mSettings.ignoreBack, (b, ch) -> mSettings.ignoreBack = ch);
        AerixUi.switchRow(c, togCard, "Remember Last Position", mSettings.rememberPosition, (b, ch) -> mSettings.rememberPosition = ch);
        AerixUi.switchRow(c, togCard, "Show Real App Logos", mSettings.showRealLogos, (b, ch) -> mSettings.showRealLogos = ch);
        left.addView(togCard, tclp);

        cols.addView(leftScroll, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.2f));
        cols.addView(AerixUi.spaceH(c, 12));

        // RIGHT: Live Preview
        LinearLayout right = AerixUi.card(c, 12);
        right.addView(AerixUi.label(c, "LIVE PREVIEW"));
        FrameLayout frame = new FrameLayout(c);
        frame.setBackground(AerixUi.roundRect(0xFF1A221A, AerixUi.BORDER, AerixUi.dp(c, 10), AerixUi.dp(c, 1)));
        ImageView bg = new ImageView(c);
        bg.setImageResource(R.drawable.aerix_world_oak);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        bg.setAlpha(0.75f);
        frame.addView(bg, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout win = new LinearLayout(c);
        win.setOrientation(LinearLayout.VERTICAL);
        win.setBackground(AerixUi.roundRect(0xEB121216, 0xFF3A3A42, AerixUi.dp(c, 12), AerixUi.dp(c, 1)));
        int wp = AerixUi.dp(c, 10);
        win.setPadding(wp, wp, wp, wp);
        win.addView(AerixUi.title(c, "Minecraft Wiki", 11.5f));
        win.addView(AerixUi.body(c, "Floating mini-window preview", 10f, AerixUi.MUTED));
        mPreviewWindow = win;
        frame.addView(win, new FrameLayout.LayoutParams(AerixUi.dp(c, 150), AerixUi.dp(c, 105), Gravity.CENTER));

        LinearLayout dock = new LinearLayout(c);
        dock.setOrientation(LinearLayout.VERTICAL);
        dock.setGravity(Gravity.CENTER);
        dock.setBackground(AerixUi.roundRect(0xDD141418, 0xFF32323A, AerixUi.dp(c, 12), AerixUi.dp(c, 1)));
        int dp = AerixUi.dp(c, 5);
        dock.setPadding(dp, dp, dp, dp);
        String[] letters = {"D", "Y", "S"};
        for (String l : letters) {
            TextView tv = AerixUi.body(c, l, 10f, AerixUi.CREAM);
            tv.setGravity(Gravity.CENTER);
            tv.setBackground(AerixUi.roundRect(0xFF282830, AerixUi.BORDER, AerixUi.dp(c, 6), 1));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(AerixUi.dp(c, 22), AerixUi.dp(c, 22));
            lp.setMargins(2, 2, 2, 2);
            dock.addView(tv, lp);
        }
        mPreviewDock = dock;
        frame.addView(dock, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.END | Gravity.CENTER_VERTICAL));

        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        flp.topMargin = AerixUi.dp(c, 8);
        right.addView(frame, flp);
        cols.addView(right, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        root.addView(cols, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Footer buttons
        LinearLayout foot = new LinearLayout(c);
        foot.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams footLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        footLp.topMargin = AerixUi.dp(c, 10);
        Button reset = AerixUi.outlineButton(c, "RESET DEFAULTS");
        reset.setOnClickListener(v -> {
            mSettings = new AerixStore.OverlaySettings();
            AerixStore.saveOverlaySettings(c, mSettings);
            Toast.makeText(c, "Overlay settings reset", Toast.LENGTH_SHORT).show();
            requireActivity().onBackPressed();
        });
        Button save = AerixUi.primaryButton(c, "SAVE SETTINGS");
        save.setOnClickListener(v -> {
            AerixStore.saveOverlaySettings(c, mSettings);
            Toast.makeText(c, "Floating overlay settings saved", Toast.LENGTH_SHORT).show();
            requireActivity().onBackPressed();
        });
        foot.addView(reset, new LinearLayout.LayoutParams(0, AerixUi.dp(c, 40), 0.7f));
        foot.addView(AerixUi.spaceH(c, 10));
        foot.addView(save, new LinearLayout.LayoutParams(0, AerixUi.dp(c, 40), 1f));
        root.addView(foot, footLp);

        updatePreview(c);
        return root;
    }

    private void updatePreview(android.content.Context c) {
        if (mPreviewWindow == null || mPreviewDock == null) return;
        float alpha = Math.max(0.4f, mSettings.opacityPercent / 100f);
        mPreviewWindow.setAlpha(alpha);
        mPreviewWindow.setBackground(AerixUi.roundRect(0xEB121216, 0xFF3A3A42, AerixUi.dp(c, mSettings.cornerRadiusDp), 1));
        int w = AerixUi.dp(c, 90 + mSettings.defaultSizePercent);
        FrameLayout.LayoutParams wlp = (FrameLayout.LayoutParams) mPreviewWindow.getLayoutParams();
        wlp.width = w;
        mPreviewWindow.setLayoutParams(wlp);

        boolean horiz = "top".equals(mSettings.barPosition) || "bottom".equals(mSettings.barPosition);
        ((LinearLayout) mPreviewDock).setOrientation(horiz ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        FrameLayout.LayoutParams dlp = (FrameLayout.LayoutParams) mPreviewDock.getLayoutParams();
        if ("left".equals(mSettings.barPosition)) dlp.gravity = Gravity.START | Gravity.CENTER_VERTICAL;
        else if ("top".equals(mSettings.barPosition)) dlp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        else if ("bottom".equals(mSettings.barPosition)) dlp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        else dlp.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
        mPreviewDock.setLayoutParams(dlp);
    }
}
