package git.artdeell.mojo.aerix;

import android.content.Context;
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
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import git.artdeell.mojo.R;

/**
 * #5 Custom Crosshair & Center-Dot Overlay settings screen with live Minecraft preview.
 */
public class CrosshairSettingsFragment extends Fragment {
    public static final String TAG = "CrosshairSettingsFragment";

    private AerixStore.CrosshairSettings mSettings;
    private CrosshairOverlayView mPreview;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
        mSettings = AerixStore.loadCrosshairSettings(c);

        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(AerixUi.BG_DARK);
        int p = AerixUi.dp(c, 16);
        root.setPadding(p, AerixUi.dp(c, 8), p, p);

        LinearLayout hdr = AerixUi.header(c, "CUSTOM CROSSHAIR", v -> requireActivity().onBackPressed());
        Button toggle = AerixUi.outlineButton(c, mSettings.enabled ? "OVERLAY ON" : "OVERLAY OFF");
        AerixUi.stylePill(c, toggle, mSettings.enabled);
        toggle.setOnClickListener(v -> {
            mSettings.enabled = !mSettings.enabled;
            toggle.setText(mSettings.enabled ? "OVERLAY ON" : "OVERLAY OFF");
            AerixUi.stylePill(c, toggle, mSettings.enabled);
        });
        hdr.addView(toggle);
        root.addView(hdr);

        LinearLayout cols = new LinearLayout(c);
        cols.setOrientation(LinearLayout.HORIZONTAL);

        // LEFT: Controls
        ScrollView ls = new ScrollView(c);
        LinearLayout left = AerixUi.card(c, 12);
        left.addView(AerixUi.label(c, "SHAPE STYLE"));
        String[] shapes = {"cross", "dot", "circle", "tshape"};
        String[] labels = {"Cross", "Dot", "Circle", "T-Shape"};
        LinearLayout sRow = new LinearLayout(c);
        sRow.setOrientation(LinearLayout.HORIZONTAL);
        Button[] sBtns = new Button[4];
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            Button b = AerixUi.outlineButton(c, labels[i]);
            b.setTextSize(10f);
            AerixUi.stylePill(c, b, shapes[i].equals(mSettings.shape));
            b.setOnClickListener(v -> {
                mSettings.shape = shapes[idx];
                for (int j = 0; j < 4; j++) AerixUi.stylePill(c, sBtns[j], j == idx);
                mPreview.setPreviewSettings(mSettings);
            });
            sBtns[i] = b;
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, AerixUi.dp(c, 32), 1f);
            blp.setMarginEnd(i < 3 ? AerixUi.dp(c, 4) : 0);
            sRow.addView(b, blp);
        }
        left.addView(sRow);

        AerixUi.sliderRow(c, left, "SIZE", 4, 32, mSettings.sizePx, "px", v -> { mSettings.sizePx = v; mPreview.setPreviewSettings(mSettings); });
        AerixUi.sliderRow(c, left, "THICKNESS", 1, 6, mSettings.thicknessPx, "px", v -> { mSettings.thicknessPx = v; mPreview.setPreviewSettings(mSettings); });
        AerixUi.sliderRow(c, left, "CENTER GAP", 0, 14, mSettings.gapPx, "px", v -> { mSettings.gapPx = v; mPreview.setPreviewSettings(mSettings); });
        AerixUi.sliderRow(c, left, "OPACITY", 20, 100, mSettings.opacityPercent, "%", v -> { mSettings.opacityPercent = v; mPreview.setPreviewSettings(mSettings); });

        left.addView(AerixUi.label(c, "COLOR"));
        int[] swatches = {0xFFEDE8DF, 0xFFFFFFFF, 0xFF7BE495, 0xFF56CCF2, 0xFFFF6B6B, 0xFF202020};
        LinearLayout cRow = new LinearLayout(c);
        cRow.setOrientation(LinearLayout.HORIZONTAL);
        cRow.setPadding(0, AerixUi.dp(c, 6), 0, AerixUi.dp(c, 6));
        for (int col : swatches) {
            View sw = new View(c);
            sw.setBackground(AerixUi.roundRect(col, AerixUi.BORDER_STRONG, AerixUi.dp(c, 14), AerixUi.dp(c, 1)));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(AerixUi.dp(c, 26), AerixUi.dp(c, 26));
            lp.setMarginEnd(AerixUi.dp(c, 8));
            sw.setOnClickListener(v -> { mSettings.color = col; mPreview.setPreviewSettings(mSettings); });
            cRow.addView(sw, lp);
        }
        left.addView(cRow);

        AerixUi.switchRow(c, left, "Show Outer Outline", mSettings.outline, (b, ch) -> { mSettings.outline = ch; mPreview.setPreviewSettings(mSettings); });
        AerixUi.switchRow(c, left, "Hide While In Menus", mSettings.hideInMenus, (b, ch) -> mSettings.hideInMenus = ch);
        ls.addView(left);
        cols.addView(ls, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        cols.addView(AerixUi.spaceH(c, 12));

        // RIGHT: Live Preview
        LinearLayout right = AerixUi.card(c, 12);
        right.addView(AerixUi.label(c, "LIVE GAME PREVIEW"));
        FrameLayout frame = new FrameLayout(c);
        frame.setBackground(AerixUi.roundRect(0xFF1A221A, AerixUi.BORDER, AerixUi.dp(c, 10), 1));
        ImageView bg = new ImageView(c);
        bg.setImageResource(R.drawable.aerix_world_oak);
        bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        frame.addView(bg, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        mPreview = new CrosshairOverlayView(c);
        mPreview.setPreviewSettings(mSettings);
        frame.addView(mPreview, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        flp.topMargin = AerixUi.dp(c, 8);
        right.addView(frame, flp);

        LinearLayout presets = new LinearLayout(c);
        presets.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        plp.topMargin = AerixUi.dp(c, 8);
        String[] pNames = {"PvP Classic", "Tiny Dot", "Builder Wide", "Sniper Ring"};
        for (int i = 0; i < pNames.length; i++) {
            final int idx = i;
            Button pb = AerixUi.outlineButton(c, pNames[i]);
            pb.setTextSize(9.5f);
            pb.setOnClickListener(v -> {
                if (idx == 0) { mSettings.shape = "cross"; mSettings.sizePx = 12; mSettings.thicknessPx = 2; mSettings.gapPx = 3; }
                else if (idx == 1) { mSettings.shape = "dot"; mSettings.thicknessPx = 2; }
                else if (idx == 2) { mSettings.shape = "cross"; mSettings.sizePx = 20; mSettings.thicknessPx = 2; mSettings.gapPx = 8; }
                else { mSettings.shape = "circle"; mSettings.sizePx = 16; mSettings.thicknessPx = 2; }
                mPreview.setPreviewSettings(mSettings);
            });
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, AerixUi.dp(c, 32), 1f);
            blp.setMarginEnd(i < 3 ? AerixUi.dp(c, 4) : 0);
            presets.addView(pb, blp);
        }
        right.addView(presets, plp);
        cols.addView(right, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.1f));

        root.addView(cols, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        Button save = AerixUi.primaryButton(c, "APPLY CROSSHAIR");
        LinearLayout.LayoutParams svlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AerixUi.dp(c, 42));
        svlp.topMargin = AerixUi.dp(c, 10);
        save.setOnClickListener(v -> {
            AerixStore.saveCrosshairSettings(c, mSettings);
            Toast.makeText(c, "Crosshair saved — visible in-game", Toast.LENGTH_SHORT).show();
            requireActivity().onBackPressed();
        });
        root.addView(save, svlp);
        return root;
    }
}
