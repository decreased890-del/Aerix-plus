package git.artdeell.mojo.aerix;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.LruCache;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import git.artdeell.mojo.Tools;
import git.artdeell.mojo.authenticator.accounts.Account;
import git.artdeell.mojo.authenticator.accounts.Accounts;

/**
 * MC Skin picker with username search bar, live 360-degree 3D character preview,
 * curated gallery, HIDE CHARACTER toggle, and instant apply onto the Dashboard.
 */
public class SkinPickerFragment extends Fragment {
    public static final String TAG = "SkinPickerFragment";

    private static final String[] PRESET_SKINS = {
            "Steve", "Alex", "Dream", "Technoblade",
            "Grian", "MumboJumbo", "Ph1LzA", "Illumina",
            "Sapnap", "TommyInnit", "Notch", "Herobrine"
    };

    private static final LruCache<String, Bitmap> HEAD_CACHE = new LruCache<>(48);
    private final ExecutorService mExec = Executors.newFixedThreadPool(4);

    private MinecraftSkin3DView mPreview3d;
    private TextView mSelectedName;
    private EditText mSearchInput;
    private String mActiveUsername = "Steve";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
        AerixStore.ThemeSettings ts = AerixStore.loadTheme(c);
        Account acc = Accounts.getCurrent();
        if (!ts.skinUsername.isEmpty()) mActiveUsername = ts.skinUsername;
        else if (acc != null && Tools.isValidString(acc.username)) mActiveUsername = acc.username;

        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(AerixUi.bgForTheme(c));
        int pad = AerixUi.dp(c, 18);
        root.setPadding(pad, AerixUi.dp(c, 12), pad, AerixUi.dp(c, 12));

        // Header
        root.addView(AerixUi.header(c, "SKINS", v -> requireActivity().getOnBackPressedDispatcher().onBackPressed()));

        LinearLayout split = new LinearLayout(c);
        split.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(split, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // LEFT: Search bar + curated MC skins grid
        LinearLayout left = new LinearLayout(c);
        left.setOrientation(LinearLayout.VERTICAL);

        LinearLayout searchBar = new LinearLayout(c);
        searchBar.setOrientation(LinearLayout.HORIZONTAL);
        searchBar.setGravity(Gravity.CENTER_VERTICAL);
        mSearchInput = AerixUi.input(c, "Search Minecraft username...");
        searchBar.addView(mSearchInput, new LinearLayout.LayoutParams(0, AerixUi.dp(c, 40), 1f));
        searchBar.addView(AerixUi.spaceH(c, 8));
        Button searchBtn = AerixUi.primaryButton(c, "FIND");
        searchBtn.setOnClickListener(v -> {
            String q = mSearchInput.getText().toString().trim();
            if (q.isEmpty()) return;
            previewSkin(q);
        });
        searchBar.addView(searchBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, AerixUi.dp(c, 40)));
        left.addView(searchBar);

        TextView hint = AerixUi.body(c, "Tap any skin to preview in 3D before applying.", 11f, AerixUi.MUTED);
        hint.setPadding(0, AerixUi.dp(c, 8), 0, AerixUi.dp(c, 8));
        left.addView(hint);

        ScrollView sv = new ScrollView(c);
        GridLayout grid = new GridLayout(c);
        grid.setColumnCount(4);
        int gap = AerixUi.dp(c, 8);
        for (String name : PRESET_SKINS) {
            LinearLayout card = new LinearLayout(c);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER);
            card.setBackground(AerixUi.roundRect(AerixUi.cardForTheme(c), AerixUi.BORDER, AerixUi.dp(c, 10), 1));
            int p = AerixUi.dp(c, 8);
            card.setPadding(p, p, p, p);
            card.setClickable(true);
            card.setOnClickListener(v -> previewSkin(name));

            ImageView head = new ImageView(c);
            head.setScaleType(ImageView.ScaleType.FIT_CENTER);
            card.addView(head, new LinearLayout.LayoutParams(AerixUi.dp(c, 46), AerixUi.dp(c, 46)));
            loadHead(name, head);

            TextView tv = AerixUi.body(c, name, 10.5f, AerixUi.TEXT);
            tv.setSingleLine(true);
            tv.setPadding(0, AerixUi.dp(c, 4), 0, 0);
            card.addView(tv);

            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = AerixUi.dp(c, 86);
            lp.setMargins(0, 0, gap, gap);
            grid.addView(card, lp);
        }
        sv.addView(grid);
        left.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        split.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.35f));

        split.addView(AerixUi.spaceH(c, 16));

        // RIGHT: Live 3D rotatable preview + HIDE / APPLY buttons
        LinearLayout right = AerixUi.card(c, 14);
        right.setBackground(AerixUi.roundRect(AerixUi.cardForTheme(c), AerixUi.BORDER, AerixUi.dp(c, 14), 1));
        right.setGravity(Gravity.CENTER_HORIZONTAL);

        mSelectedName = AerixUi.title(c, mActiveUsername.toUpperCase(), 13f);
        mSelectedName.setLetterSpacing(0.14f);
        right.addView(mSelectedName);

        mPreview3d = new MinecraftSkin3DView(c);
        mPreview3d.forceLoadSkinForUsername(mActiveUsername);
        LinearLayout.LayoutParams p3d = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        p3d.topMargin = AerixUi.dp(c, 6);
        p3d.bottomMargin = AerixUi.dp(c, 6);
        right.addView(mPreview3d, p3d);

        Button applyBtn = AerixUi.primaryButton(c, "APPLY SKIN");
        applyBtn.setOnClickListener(v -> {
            AerixStore.ThemeSettings cur = AerixStore.loadTheme(requireContext());
            cur.skinUsername = mActiveUsername;
            cur.showSkinOnHome = true;
            AerixStore.saveTheme(requireContext(), cur);
            Toast.makeText(requireContext(), "Applied " + mActiveUsername + " to Dashboard", Toast.LENGTH_SHORT).show();
            requireActivity().getOnBackPressedDispatcher().onBackPressed();
        });
        right.addView(applyBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AerixUi.dp(c, 40)));

        Button hideBtn = AerixUi.outlineButton(c, "HIDE CHARACTER");
        hideBtn.setOnClickListener(v -> {
            AerixStore.ThemeSettings cur = AerixStore.loadTheme(requireContext());
            cur.showSkinOnHome = false;
            AerixStore.saveTheme(requireContext(), cur);
            Toast.makeText(requireContext(), "Dashboard character hidden", Toast.LENGTH_SHORT).show();
            requireActivity().getOnBackPressedDispatcher().onBackPressed();
        });
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AerixUi.dp(c, 36));
        hlp.topMargin = AerixUi.dp(c, 6);
        right.addView(hideBtn, hlp);

        split.addView(right, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.9f));
        return root;
    }

    private void previewSkin(String username) {
        mActiveUsername = username.trim();
        mSelectedName.setText(mActiveUsername.toUpperCase());
        mPreview3d.forceLoadSkinForUsername(mActiveUsername);
    }

    private void loadHead(String name, ImageView iv) {
        Bitmap cached = HEAD_CACHE.get(name);
        if (cached != null) { iv.setImageBitmap(cached); return; }
        mExec.execute(() -> {
            try {
                String url = "https://mc-heads.net/avatar/" + URLEncoder.encode(name, "UTF-8") + "/96";
                HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
                c.setConnectTimeout(5000);
                c.setReadTimeout(6000);
                try (InputStream is = c.getInputStream()) {
                    Bitmap b = BitmapFactory.decodeStream(is);
                    if (b != null) {
                        HEAD_CACHE.put(name, b);
                        Tools.runOnUiThread(() -> iv.setImageBitmap(b));
                    }
                } finally {
                    c.disconnect();
                }
            } catch (Exception ignored) {}
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mPreview3d != null) mPreview3d.onResume();
    }

    @Override
    public void onPause() {
        if (mPreview3d != null) mPreview3d.onPause();
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        mExec.shutdownNow();
        super.onDestroyView();
    }
}
