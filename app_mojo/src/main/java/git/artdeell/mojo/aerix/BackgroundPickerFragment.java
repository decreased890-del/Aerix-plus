package git.artdeell.mojo.aerix;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.LruCache;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.DownloadListener;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.GridLayout;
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

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import git.artdeell.mojo.LauncherActivity;
import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;

/**
 * Full-resolution Minecraft wallpaper & live-video background browser covering all 4 user sources:
 * wallsflow, motionbgs, moewalls, and desktophut.
 * Displays preview thumbnails before download, supports direct full-quality file download
 * (zero re-encoding), and applies live without restarting the launcher.
 */
public class BackgroundPickerFragment extends Fragment {
    public static final String TAG = "BackgroundPickerFragment";

    private static final String[] SOURCE_NAMES = {"WALLSFLOW", "MOTIONBGS", "MOEWALLS", "DESKTOPHUT", "BROWSER"};
    private static final String[] SOURCE_URLS = {
            "https://wallsflow.com/tags/minecraft/",
            "https://motionbgs.com/tag:minecraft/",
            "https://moewalls.com/tag/minecraft/",
            "https://www.desktophut.com/tag/minecraft"
    };
    private static final String UA = "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36";

    private static final LruCache<String, Bitmap> THUMB_CACHE = new LruCache<>(64);
    private final ExecutorService mExec = Executors.newFixedThreadPool(4);

    private LinearLayout mRoot;
    private Button[] mTabBtns;
    private ScrollView mGridScroll;
    private LinearLayout mGridHost;
    private WebView mWebView;
    private ProgressBar mProgress;
    private TextView mStatus;
    private int mActiveTab = 0;

    static class BgItem {
        String title;
        String pageUrl;
        String thumbUrl;
        String mediaUrl;
        boolean isVideo;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
        mRoot = new LinearLayout(c);
        mRoot.setOrientation(LinearLayout.VERTICAL);
        mRoot.setBackgroundColor(AerixUi.bgForTheme(c));
        int pad = AerixUi.dp(c, 18);
        mRoot.setPadding(pad, AerixUi.dp(c, 12), pad, AerixUi.dp(c, 12));

        // Header
        LinearLayout hdr = AerixUi.header(c, "BACKGROUNDS", v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());
        Button resetBtn = AerixUi.outlineButton(c, "RESET BLACK");
        resetBtn.setTextSize(10f);
        resetBtn.setOnClickListener(v -> resetToBlack());
        hdr.addView(resetBtn);
        mRoot.addView(hdr);

        // Source Tabs
        LinearLayout tabs = new LinearLayout(c);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setPadding(0, 0, 0, AerixUi.dp(c, 10));
        mTabBtns = new Button[SOURCE_NAMES.length];
        for (int i = 0; i < SOURCE_NAMES.length; i++) {
            final int idx = i;
            Button b = AerixUi.outlineButton(c, SOURCE_NAMES[i]);
            b.setTextSize(9.5f);
            b.setMinHeight(AerixUi.dp(c, 32));
            b.setMinimumHeight(AerixUi.dp(c, 32));
            b.setPadding(AerixUi.dp(c, 10), 0, AerixUi.dp(c, 10), 0);
            AerixUi.stylePill(c, b, i == 0);
            b.setOnClickListener(v -> selectTab(idx));
            mTabBtns[i] = b;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, AerixUi.dp(c, 32));
            lp.setMarginEnd(AerixUi.dp(c, 6));
            tabs.addView(b, lp);
        }
        mRoot.addView(tabs);

        mProgress = new ProgressBar(c, null, android.R.attr.progressBarStyleHorizontal);
        mProgress.setIndeterminate(true);
        mProgress.setVisibility(View.GONE);
        mRoot.addView(mProgress, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AerixUi.dp(c, 4)));

        mStatus = AerixUi.body(c, "Loading preview cards...", 11.5f, AerixUi.MUTED);
        mStatus.setPadding(0, AerixUi.dp(c, 4), 0, AerixUi.dp(c, 6));
        mRoot.addView(mStatus);

        // Grid Scroll Host
        mGridScroll = new ScrollView(c);
        mGridHost = new LinearLayout(c);
        mGridHost.setOrientation(LinearLayout.VERTICAL);
        mGridScroll.addView(mGridHost);
        mRoot.addView(mGridScroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Embedded WebView (used for JS/Cloudflare fallback or direct browsing)
        mWebView = createBrowserWebView(c);
        mWebView.setVisibility(View.GONE);
        mRoot.addView(mWebView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        selectTab(0);
        return mRoot;
    }

    @SuppressLint("SetJavaScriptEnabled")
    private WebView createBrowserWebView(Context c) {
        WebView wv = new WebView(c);
        WebSettings ws = wv.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setLoadWithOverviewMode(true);
        ws.setUseWideViewPort(true);
        ws.setUserAgentString(UA);
        wv.setWebChromeClient(new WebChromeClient());
        wv.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (isDirectMediaUrl(url)) {
                    downloadAndApply(url, inferTitle(url), isVideoUrl(url));
                    return true;
                }
                return false;
            }
        });
        wv.setDownloadListener((url, userAgent, contentDisposition, mimetype, contentLength) -> {
            if (isDirectMediaUrl(url) || (mimetype != null && (mimetype.startsWith("video/") || mimetype.startsWith("image/")))) {
                boolean vid = (mimetype != null && mimetype.startsWith("video/")) || isVideoUrl(url);
                downloadAndApply(url, inferTitle(url), vid);
            }
        });
        return wv;
    }

    private void selectTab(int idx) {
        mActiveTab = idx;
        Context c = getContext();
        if (c == null) return;
        for (int i = 0; i < mTabBtns.length; i++) AerixUi.stylePill(c, mTabBtns[i], i == idx);

        if (idx == SOURCE_NAMES.length - 1) {
            mGridScroll.setVisibility(View.GONE);
            mWebView.setVisibility(View.VISIBLE);
            mProgress.setVisibility(View.GONE);
            mStatus.setText("Browse any wallpaper site — tap Download on any full-res MP4/JPG to apply live.");
            if (mWebView.getUrl() == null || mWebView.getUrl().isEmpty()) {
                mWebView.loadUrl(SOURCE_URLS[0]);
            }
            return;
        }

        mWebView.setVisibility(View.GONE);
        mGridScroll.setVisibility(View.VISIBLE);
        fetchSourceListings(idx);
    }

    private void fetchSourceListings(int sourceIdx) {
        final String url = SOURCE_URLS[sourceIdx];
        mGridHost.removeAllViews();
        mProgress.setVisibility(View.VISIBLE);
        mStatus.setText("Fetching previews from " + SOURCE_NAMES[sourceIdx].toLowerCase(Locale.US) + "...");

        mExec.execute(() -> {
            List<BgItem> items = new ArrayList<>();
            String error = null;
            try {
                String html = httpGetText(url);
                items = parseItems(html, url, sourceIdx);
            } catch (Exception e) {
                error = e.getMessage();
            }

            final List<BgItem> finalItems = items;
            final String finalErr = error;
            Tools.runOnUiThread(() -> {
                if (!isAdded()) return;
                mProgress.setVisibility(View.GONE);
                if (mActiveTab != sourceIdx) return;

                if (finalItems.isEmpty()) {
                    mStatus.setText(finalErr != null
                            ? "Blocked or offline (" + finalErr + "). Opening Browser fallback..."
                            : "No direct previews scraped — tap 'OPEN IN BROWSER' to browse & download.");
                    Button openBrowser = AerixUi.primaryButton(requireContext(), "OPEN " + SOURCE_NAMES[sourceIdx] + " IN BROWSER");
                    openBrowser.setOnClickListener(v -> {
                        mWebView.loadUrl(url);
                        selectTab(SOURCE_NAMES.length - 1);
                    });
                    mGridHost.addView(openBrowser);
                    return;
                }

                mStatus.setText(finalItems.size() + " previews from " + SOURCE_NAMES[sourceIdx] + " · Tap any card to download & apply live");
                renderGrid(finalItems);
            });
        });
    }

    private void renderGrid(List<BgItem> items) {
        Context c = requireContext();
        GridLayout grid = new GridLayout(c);
        grid.setColumnCount(3);
        int gap = AerixUi.dp(c, 10);
        int cardW = Math.max(AerixUi.dp(c, 150), (getResources().getDisplayMetrics().widthPixels - AerixUi.dp(c, 118)) / 3 - gap);

        for (BgItem item : items) {
            LinearLayout card = new LinearLayout(c);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(AerixUi.roundRect(AerixUi.cardForTheme(c), AerixUi.BORDER, AerixUi.dp(c, 12), 1));
            card.setClickable(true);
            card.setFocusable(true);
            card.setOnClickListener(v -> resolveAndDownload(item));

            ImageView thumb = new ImageView(c);
            thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            thumb.setBackgroundColor(0xFF0A0A0D);
            card.addView(thumb, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AerixUi.dp(c, 88)));
            loadThumb(item.thumbUrl, thumb);

            LinearLayout meta = new LinearLayout(c);
            meta.setOrientation(LinearLayout.HORIZONTAL);
            meta.setGravity(Gravity.CENTER_VERTICAL);
            meta.setPadding(AerixUi.dp(c, 8), AerixUi.dp(c, 6), AerixUi.dp(c, 8), AerixUi.dp(c, 8));
            TextView tv = AerixUi.body(c, item.title, 11f, AerixUi.TEXT);
            tv.setSingleLine(true);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            meta.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView badge = AerixUi.badge(c, item.isVideo ? "LIVE" : "HD", AerixUi.CREAM, 0xFF202026);
            meta.addView(badge);
            card.addView(meta);

            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = cardW;
            lp.setMargins(0, 0, gap, gap);
            grid.addView(card, lp);
        }
        mGridHost.addView(grid);
    }

    private void resolveAndDownload(BgItem item) {
        if (!TextUtils.isEmpty(item.mediaUrl)) {
            downloadAndApply(item.mediaUrl, item.title, item.isVideo);
            return;
        }
        mProgress.setVisibility(View.VISIBLE);
        mStatus.setText("Finding full-resolution file for " + item.title + "...");
        mExec.execute(() -> {
            String found = null;
            boolean isVid = item.isVideo;
            try {
                String html = httpGetText(item.pageUrl);
                // Priority 1: full-res MP4/WebM source
                Matcher mp4 = Pattern.compile("(https?://[^\"'\\s<>]+\\.(?:mp4|webm)(?:\\?[^\"'\\s<>]*)?)", Pattern.CASE_INSENSITIVE).matcher(html);
                while (mp4.find()) {
                    String u = mp4.group(1);
                    if (!u.contains("preview") && !u.contains("thumb")) {
                        found = u;
                        isVid = true;
                        break;
                    }
                    if (found == null) { found = u; isVid = true; }
                }
                // Priority 2: og:image / full JPG/PNG
                if (found == null) {
                    Matcher og = Pattern.compile("<meta[^>]+property=[\"']og:image[\"'][^>]+content=[\"'](https?://[^\"']+)[\"']", Pattern.CASE_INSENSITIVE).matcher(html);
                    if (og.find()) {
                        found = og.group(1);
                        isVid = false;
                    }
                }
            } catch (Exception ignored) {}

            final String media = found != null ? found : item.thumbUrl;
            final boolean finalVid = found != null && isVid;
            Tools.runOnUiThread(() -> {
                if (!isAdded()) return;
                if (TextUtils.isEmpty(media)) {
                    mProgress.setVisibility(View.GONE);
                    mWebView.loadUrl(item.pageUrl);
                    selectTab(SOURCE_NAMES.length - 1);
                    Toast.makeText(requireContext(), "Tap Download on the page to apply", Toast.LENGTH_SHORT).show();
                } else {
                    downloadAndApply(media, item.title, finalVid);
                }
            });
        });
    }

    private void downloadAndApply(String url, String title, boolean isVideo) {
        mProgress.setVisibility(View.VISIBLE);
        mProgress.setIndeterminate(true);
        mStatus.setText("Downloading full quality: " + title + "...");

        mExec.execute(() -> {
            HttpURLConnection conn = null;
            File out = null;
            try {
                String ext = isVideo ? (url.toLowerCase(Locale.US).contains(".webm") ? ".webm" : ".mp4") : ".jpg";
                String safe = title.replaceAll("[^a-zA-Z0-9_-]", "_");
                if (safe.length() > 40) safe = safe.substring(0, 40);
                out = new File(AerixStore.getBackgroundsDir(requireContext()), safe + "_" + System.currentTimeMillis() + ext);

                conn = (HttpURLConnection) new URL(url).openConnection();
                conn.setRequestProperty("User-Agent", UA);
                conn.setInstanceFollowRedirects(true);
                conn.setConnectTimeout(12000);
                conn.setReadTimeout(45000);

                try (InputStream is = conn.getInputStream(); FileOutputStream fos = new FileOutputStream(out)) {
                    byte[] buf = new byte[16384];
                    int n;
                    while ((n = is.read(buf)) > 0) fos.write(buf, 0, n);
                }
                if (out.length() < 4096) throw new Exception("Downloaded file too small");

                AerixStore.ThemeSettings ts = AerixStore.loadTheme(requireContext());
                ts.bgPath = out.getAbsolutePath();
                ts.bgIsVideo = isVideo;
                AerixStore.saveTheme(requireContext(), ts);

                Tools.runOnUiThread(() -> {
                    if (!isAdded()) return;
                    mProgress.setVisibility(View.GONE);
                    mStatus.setText("Applied live! Full-quality " + (isVideo ? "video" : "image") + " active.");
                    if (getActivity() instanceof LauncherActivity) {
                        ((LauncherActivity) getActivity()).applyCustomBackgroundNow();
                    }
                    mRoot.setBackgroundColor(AerixUi.bgForTheme(requireContext()));
                    Toast.makeText(requireContext(), "Background applied live", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                if (out != null && out.exists()) //noinspection ResultOfMethodCallIgnored
                    out.delete();
                Tools.runOnUiThread(() -> {
                    if (!isAdded()) return;
                    mProgress.setVisibility(View.GONE);
                    mStatus.setText("Download failed: " + e.getMessage());
                    Toast.makeText(requireContext(), "Download failed — try Browser tab", Toast.LENGTH_SHORT).show();
                });
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    private void resetToBlack() {
        AerixStore.ThemeSettings ts = AerixStore.loadTheme(requireContext());
        ts.bgPath = "";
        ts.bgIsVideo = false;
        AerixStore.saveTheme(requireContext(), ts);
        if (getActivity() instanceof LauncherActivity) {
            ((LauncherActivity) getActivity()).applyCustomBackgroundNow();
        }
        mRoot.setBackgroundColor(0xFF000000);
        mStatus.setText("Reset to pure black background.");
        Toast.makeText(requireContext(), "Reset to pure black", Toast.LENGTH_SHORT).show();
    }

    private List<BgItem> parseItems(String html, String baseUrl, int sourceIdx) {
        List<BgItem> out = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        boolean defaultVideo = (sourceIdx == 1 || sourceIdx == 2 || sourceIdx == 3);

        // Match anchor tags wrapping an img thumbnail (covers all 4 wallpaper gallery grids cleanly)
        Pattern cardPat = Pattern.compile(
                "<a[^>]+href=[\"']([^\"'#]+)[\"'][^>]*>[\\s\\S]{0,600}?<img[^>]+(?:data-src|src)=[\"']([^\"']+)[\"'][^>]*?(?:alt=[\"']([^\"']*)[\"'])?[^>]*>",
                Pattern.CASE_INSENSITIVE);
        Matcher m = cardPat.matcher(html);
        while (m.find() && out.size() < 27) {
            String href = absolutize(baseUrl, m.group(1));
            String img = absolutize(baseUrl, m.group(2));
            String alt = m.group(3) != null ? m.group(3).trim() : "";
            if (img.startsWith("data:") || img.contains("logo") || img.contains("icon") || img.contains("avatar")) continue;
            if (href.contains("/tag") || href.contains("/category") || href.endsWith(".com/") || seen.contains(img)) continue;
            seen.add(img);

            BgItem it = new BgItem();
            it.pageUrl = href;
            it.thumbUrl = img;
            it.title = !alt.isEmpty() ? alt : inferTitle(href);
            it.isVideo = defaultVideo || isVideoUrl(href);
            out.add(it);
        }
        return out;
    }

    private String absolutize(String base, String rel) {
        try {
            return new URL(new URL(base), rel).toString();
        } catch (Exception e) {
            return rel;
        }
    }

    private boolean isDirectMediaUrl(String url) {
        String l = url.toLowerCase(Locale.US);
        return l.contains(".mp4") || l.contains(".webm") || l.endsWith(".jpg") || l.endsWith(".jpeg") || l.endsWith(".png") || l.endsWith(".webp");
    }

    private boolean isVideoUrl(String url) {
        String l = url.toLowerCase(Locale.US);
        return l.contains(".mp4") || l.contains(".webm");
    }

    private String inferTitle(String url) {
        String s = url;
        int q = s.indexOf('?');
        if (q > 0) s = s.substring(0, q);
        if (s.endsWith("/")) s = s.substring(0, s.length() - 1);
        int sl = s.lastIndexOf('/');
        if (sl >= 0 && sl < s.length() - 1) s = s.substring(sl + 1);
        return s.replace('-', ' ').replace('_', ' ').replaceAll("\\.(html|php|mp4|webm|jpg|png)$", "").trim();
    }

    private String httpGetText(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setRequestProperty("User-Agent", UA);
        c.setConnectTimeout(10000);
        c.setReadTimeout(12000);
        try (BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line).append('\n');
            return sb.toString();
        } finally {
            c.disconnect();
        }
    }

    private void loadThumb(String url, ImageView iv) {
        if (TextUtils.isEmpty(url)) return;
        Bitmap cached = THUMB_CACHE.get(url);
        if (cached != null) { iv.setImageBitmap(cached); return; }
        iv.setTag(url);
        mExec.execute(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
                c.setRequestProperty("User-Agent", UA);
                c.setConnectTimeout(6000);
                c.setReadTimeout(6000);
                try (InputStream is = c.getInputStream()) {
                    Bitmap b = BitmapFactory.decodeStream(is);
                    if (b != null) {
                        THUMB_CACHE.put(url, b);
                        Tools.runOnUiThread(() -> {
                            if (url.equals(iv.getTag())) iv.setImageBitmap(b);
                        });
                    }
                } finally {
                    c.disconnect();
                }
            } catch (Exception ignored) {}
        });
    }

    @Override
    public void onDestroyView() {
        if (mWebView != null) { mWebView.destroy(); mWebView = null; }
        mExec.shutdownNow();
        super.onDestroyView();
    }
}
