package git.artdeell.mojo.aerix;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;

/**
 * Full Mod/Shader/ResourcePack/World/Modpack detail page with:
 * - Back button on TOP-RIGHT (per user design)
 * - Real Modrinth gallery screenshots (tap any screenshot for FULLSCREEN view)
 * - Full description, supported versions, loaders, categories, downloads
 * - INSTALL button opening ProjectVersionsFragment
 */
public class ProjectDetailFragment extends Fragment {
    public static final String TAG = "ProjectDetailFragment";
    public static final String ARG_ID = "project_id";
    public static final String ARG_TITLE = "project_title";
    public static final String ARG_DESC = "project_desc";
    public static final String ARG_ICON = "project_icon";
    public static final String ARG_SOURCE = "project_source"; // 1=Modrinth, 2=CurseForge
    public static final String ARG_CONTENT_TYPE = "content_type";

    private final ExecutorService mExec = Executors.newFixedThreadPool(3);
    private LinearLayout mBody;
    private ProgressBar mProgress;
    private String mProjectId, mTitle, mDesc, mIconUrl, mContentType;
    private int mApiSource;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
        Bundle a = getArguments() != null ? getArguments() : new Bundle();
        mProjectId = a.getString(ARG_ID, "");
        mTitle = a.getString(ARG_TITLE, "Project");
        mDesc = a.getString(ARG_DESC, "");
        mIconUrl = a.getString(ARG_ICON, "");
        mApiSource = a.getInt(ARG_SOURCE, 1);
        mContentType = a.getString(ARG_CONTENT_TYPE, "mod");

        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(AerixUi.bgForTheme(c));
        int pad = AerixUi.dp(c, 18);
        root.setPadding(pad, AerixUi.dp(c, 12), pad, pad);

        // Header: Icon + Title + INSTALL + BACK BUTTON ON TOP-RIGHT
        LinearLayout hdr = new LinearLayout(c);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);

        ImageView icon = new ImageView(c);
        int isz = AerixUi.dp(c, 54);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(isz, isz);
        ilp.setMarginEnd(AerixUi.dp(c, 14));
        icon.setBackground(AerixUi.roundRect(AerixUi.CARD_BG, AerixUi.BORDER, AerixUi.dp(c, 12), 1));
        icon.setScaleType(ImageView.ScaleType.CENTER_CROP);
        icon.setImageBitmap(AerixStore.createMonogramBitmap(mTitle, 108));
        hdr.addView(icon, ilp);
        loadImageAsync(mIconUrl, icon);

        LinearLayout tCol = new LinearLayout(c);
        tCol.setOrientation(LinearLayout.VERTICAL);
        tCol.addView(AerixUi.title(c, mTitle, 19f));
        TextView sub = AerixUi.body(c, mApiSource == 1 ? "Modrinth" : "CurseForge", 11.5f, AerixUi.MUTED);
        tCol.addView(sub);
        hdr.addView(tCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button installBtn = AerixUi.primaryButton(c, "INSTALL");
        installBtn.setOnClickListener(v -> openVersions());
        hdr.addView(installBtn);

        hdr.addView(AerixUi.spaceH(c, 10));
        // Back button explicitly on TOP-RIGHT
        ImageButton backTopRight = AerixUi.iconButton(c, R.drawable.ic_aerix_back);
        backTopRight.setContentDescription("Back");
        backTopRight.setBackground(AerixUi.roundRect(AerixUi.CARD_BG, AerixUi.BORDER, AerixUi.dp(c, 10), 1));
        int bp = AerixUi.dp(c, 9);
        backTopRight.setPadding(bp, bp, bp, bp);
        backTopRight.setOnClickListener(v -> requireActivity().onBackPressed());
        hdr.addView(backTopRight, new LinearLayout.LayoutParams(AerixUi.dp(c, 40), AerixUi.dp(c, 40)));
        root.addView(hdr);

        mProgress = new ProgressBar(c, null, android.R.attr.progressBarStyleHorizontal);
        mProgress.setIndeterminate(true);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AerixUi.dp(c, 3));
        plp.topMargin = AerixUi.dp(c, 8);
        root.addView(mProgress, plp);

        ScrollView sv = new ScrollView(c);
        mBody = new LinearLayout(c);
        mBody.setOrientation(LinearLayout.VERTICAL);
        mBody.setPadding(0, AerixUi.dp(c, 10), 0, AerixUi.dp(c, 12));
        sv.addView(mBody);
        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Initial summary card
        LinearLayout summaryCard = AerixUi.card(c, 14);
        summaryCard.addView(AerixUi.label(c, "OVERVIEW"));
        summaryCard.addView(AerixUi.body(c, mDesc, 12.5f, AerixUi.TEXT));
        mBody.addView(summaryCard);

        fetchFullDetails(sub);
        return root;
    }

    private void openVersions() {
        Bundle b = new Bundle();
        b.putString(ARG_ID, mProjectId);
        b.putString(ARG_TITLE, mTitle);
        b.putInt(ARG_SOURCE, mApiSource);
        b.putString(ARG_CONTENT_TYPE, mContentType);
        Tools.swapFragment(requireActivity(), ProjectVersionsFragment.class, ProjectVersionsFragment.TAG, b);
    }

    private void fetchFullDetails(TextView subTv) {
        if (mApiSource != 1 || mProjectId.isEmpty()) {
            mProgress.setVisibility(View.GONE);
            return;
        }
        mExec.execute(() -> {
            try {
                String raw = httpGet("https://api.modrinth.com/v2/project/" + mProjectId);
                JSONObject j = new JSONObject(raw);
                String fullBody = j.optString("body", mDesc);
                int downloads = j.optInt("downloads", 0);
                int followers = j.optInt("followers", 0);
                JSONArray gallery = j.optJSONArray("gallery");
                JSONArray loaders = j.optJSONArray("loaders");
                JSONArray cats = j.optJSONArray("categories");
                JSONArray gVers = j.optJSONArray("game_versions");
                String pType = j.optString("project_type", mContentType);
                mContentType = pType;

                List<String> shots = new ArrayList<>();
                if (gallery != null) {
                    for (int i = 0; i < gallery.length(); i++) {
                        JSONObject g = gallery.optJSONObject(i);
                        if (g != null) {
                            String url = g.optString("url", "");
                            if (!url.isEmpty()) shots.add(url);
                        }
                    }
                }

                if (!isAdded()) return;
                requireActivity().runOnUiThread(() -> {
                    Context c = getContext();
                    if (c == null) return;
                    mProgress.setVisibility(View.GONE);
                    subTv.setText(formatCount(downloads) + " downloads  •  " + formatCount(followers) + " followers  •  Modrinth");
                    mBody.removeAllViews();

                    // Screenshots gallery (tap for FULLSCREEN!)
                    if (!shots.isEmpty()) {
                        mBody.addView(AerixUi.label(c, "SCREENSHOTS (" + shots.size() + ") — TAP TO VIEW FULLSCREEN"));
                        HorizontalScrollView hsv = new HorizontalScrollView(c);
                        hsv.setHorizontalScrollBarEnabled(false);
                        LinearLayout row = new LinearLayout(c);
                        row.setOrientation(LinearLayout.HORIZONTAL);
                        row.setPadding(0, AerixUi.dp(c, 4), 0, AerixUi.dp(c, 12));
                        for (String url : shots) {
                            FrameLayout wrap = new FrameLayout(c);
                            wrap.setBackground(AerixUi.roundRect(AerixUi.CARD_BG, AerixUi.BORDER, AerixUi.dp(c, 12), 1));
                            int w = AerixUi.dp(c, 224), h = AerixUi.dp(c, 126);
                            LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(w, h);
                            wlp.setMarginEnd(AerixUi.dp(c, 10));
                            ImageView iv = new ImageView(c);
                            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                            wrap.addView(iv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

                            ImageView expand = new ImageView(c);
                            expand.setImageResource(R.drawable.ic_aerix_expand);
                            expand.setBackground(AerixUi.roundRect(0xAA0D0D0F, AerixUi.CREAM, AerixUi.dp(c, 12), 0));
                            int ep = AerixUi.dp(c, 5);
                            expand.setPadding(ep, ep, ep, ep);
                            FrameLayout.LayoutParams elp = new FrameLayout.LayoutParams(AerixUi.dp(c, 26), AerixUi.dp(c, 26), Gravity.TOP | Gravity.END);
                            elp.setMargins(0, AerixUi.dp(c, 6), AerixUi.dp(c, 6), 0);
                            wrap.addView(expand, elp);

                            wrap.setOnClickListener(v -> showFullscreenImage(url));
                            row.addView(wrap, wlp);
                            loadImageAsync(url, iv);
                        }
                        hsv.addView(row);
                        mBody.addView(hsv);
                    }

                    // Description card (clean markdown stripping)
                    LinearLayout descCard = AerixUi.card(c, 14);
                    descCard.addView(AerixUi.label(c, "DESCRIPTION"));
                    String cleanBody = stripMarkdown(fullBody);
                    descCard.addView(AerixUi.body(c, cleanBody.isEmpty() ? mDesc : cleanBody, 12.5f, AerixUi.TEXT));
                    mBody.addView(descCard);

                    // Meta chips card
                    LinearLayout metaCard = AerixUi.card(c, 14);
                    LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    mlp.topMargin = AerixUi.dp(c, 10);
                    if (loaders != null && loaders.length() > 0) {
                        addChipsSection(c, metaCard, "LOADERS", loaders, 12);
                    }
                    if (cats != null && cats.length() > 0) {
                        addChipsSection(c, metaCard, "CATEGORIES", cats, 12);
                    }
                    if (gVers != null && gVers.length() > 0) {
                        addChipsSection(c, metaCard, "MINECRAFT VERSIONS", gVers, 14);
                    }
                    mBody.addView(metaCard, mlp);
                });
            } catch (Exception e) {
                if (isAdded()) requireActivity().runOnUiThread(() -> {
                    mProgress.setVisibility(View.GONE);
                    Toast.makeText(requireContext(), "Couldn't load full details", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void addChipsSection(Context c, LinearLayout parent, String title, JSONArray arr, int max) {
        parent.addView(AerixUi.label(c, title));
        HorizontalScrollView hsv = new HorizontalScrollView(c);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, AerixUi.dp(c, 4), 0, AerixUi.dp(c, 8));
        int count = Math.min(arr.length(), max);
        for (int i = 0; i < count; i++) {
            TextView chip = AerixUi.badge(c, arr.optString(i), AerixUi.CREAM, AerixUi.CARD_ALT);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(AerixUi.dp(c, 6));
            row.addView(chip, lp);
        }
        hsv.addView(row);
        parent.addView(hsv);
    }

    private void showFullscreenImage(String url) {
        Context c = requireContext();
        FrameLayout wrap = new FrameLayout(c);
        wrap.setBackgroundColor(0xF5000000);
        int p = AerixUi.dp(c, 16);
        wrap.setPadding(p, p, p, p);

        ImageView full = new ImageView(c);
        full.setScaleType(ImageView.ScaleType.FIT_CENTER);
        wrap.addView(full, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        ImageButton close = AerixUi.iconButton(c, R.drawable.ic_aerix_close);
        close.setBackground(AerixUi.roundRect(0xAA16161A, AerixUi.CREAM, AerixUi.dp(c, 20), 1));
        int cp = AerixUi.dp(c, 8);
        close.setPadding(cp, cp, cp, cp);
        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(AerixUi.dp(c, 40), AerixUi.dp(c, 40), Gravity.TOP | Gravity.END);
        wrap.addView(close, clp);

        AlertDialog d = new AlertDialog.Builder(c, android.R.style.Theme_Black_NoTitleBar_Fullscreen).setView(wrap).create();
        if (d.getWindow() != null) d.getWindow().setBackgroundDrawable(new ColorDrawable(Color.BLACK));
        close.setOnClickListener(v -> d.dismiss());
        full.setOnClickListener(v -> d.dismiss());
        loadImageAsync(url, full);
        d.show();
    }

    private void loadImageAsync(String url, ImageView iv) {
        if (url == null || url.isEmpty()) return;
        mExec.execute(() -> {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(url).openConnection();
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(12000);
                conn.setRequestProperty("User-Agent", "AERIX-Launcher");
                try (InputStream is = conn.getInputStream()) {
                    Bitmap bmp = BitmapFactory.decodeStream(is);
                    if (bmp != null && isAdded()) {
                        requireActivity().runOnUiThread(() -> iv.setImageBitmap(bmp));
                    }
                }
            } catch (Exception ignored) {
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    private static String httpGet(String url) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(15000);
        conn.setRequestProperty("User-Agent", "AERIX-Launcher");
        try (InputStream is = conn.getInputStream()) {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) != -1) bos.write(buf, 0, n);
            return new String(bos.toByteArray(), StandardCharsets.UTF_8);
        } finally {
            conn.disconnect();
        }
    }

    private static String stripMarkdown(String md) {
        if (md == null) return "";
        return md.replaceAll("!\\[[^\\]]*\\]\\([^)]*\\)", "")
                .replaceAll("\\[([^\\]]+)\\]\\([^)]*\\)", "$1")
                .replaceAll("<[^>]+>", "")
                .replaceAll("(?m)^#{1,6}\\s*", "")
                .replace("**", "")
                .replace("`", "")
                .trim();
    }

    private static String formatCount(int n) {
        if (n >= 1_000_000) return String.format(Locale.US, "%.1fM", n / 1_000_000f);
        if (n >= 1_000) return String.format(Locale.US, "%.1fK", n / 1_000f);
        return String.valueOf(n);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mExec.shutdownNow();
    }
}
