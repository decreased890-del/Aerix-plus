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
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.HorizontalScrollView;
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

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;

import git.artdeell.mojo.LauncherActivity;
import git.artdeell.mojo.Tools;

/**
 * Full-resolution Minecraft wallpaper & live-video background browser covering all 4 user sources:
 * wallsflow, motionbgs, moewalls, and desktophut.
 *
 * - Rich browser headers + CookieManager session sharing + gzip + cross-protocol redirects
 * - Multi-pattern parser covering <img>, lazy attrs, srcset, and <video poster> cards
 * - Deep MP4/WebM extraction (never silently substitutes a static JPG thumbnail for a live video!)
 * - Embedded BROWSER tab with live network + DOM video sniffer and 1-tap "USE THIS VIDEO"
 * - Magic-byte format verification + live download progress % + zero-restart playback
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
    private static final String UA = "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36";

    private static final LruCache<String, Bitmap> THUMB_CACHE = new LruCache<>(64);
    private final ExecutorService mExec = Executors.newFixedThreadPool(4);

    private LinearLayout mRoot;
    private Button[] mTabBtns;
    private ScrollView mGridScroll;
    private LinearLayout mGridHost;
    private LinearLayout mBrowserContainer;
    private WebView mWebView;
    private Button mApplySniffedBtn;
    private ProgressBar mProgress;
    private TextView mStatus;
    private int mActiveTab = 0;

    private volatile String mDetectedVideoUrl = "";
    private volatile String mDetectedVideoReferer = "";
    private volatile String mDetectedVideoTitle = "Live Background";
    private volatile boolean mDestroyed = false;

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
        mDestroyed = false;

        mRoot = new LinearLayout(c);
        mRoot.setOrientation(LinearLayout.VERTICAL);
        mRoot.setBackgroundColor(AerixUi.bgForTheme(c));
        int pad = AerixUi.dp(c, 16);
        mRoot.setPadding(pad, AerixUi.dp(c, 10), pad, AerixUi.dp(c, 10));

        // Header
        LinearLayout hdr = AerixUi.header(c, "BACKGROUNDS", v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());
        Button resetBtn = AerixUi.outlineButton(c, "RESET BLACK");
        resetBtn.setTextSize(10f);
        resetBtn.setOnClickListener(v -> resetToBlack());
        hdr.addView(resetBtn);
        mRoot.addView(hdr);

        // Source Tabs (scrollable so nothing clips on narrow landscape screens)
        HorizontalScrollView tabScroll = new HorizontalScrollView(c);
        tabScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout tabs = new LinearLayout(c);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setPadding(0, 0, 0, AerixUi.dp(c, 8));
        mTabBtns = new Button[SOURCE_NAMES.length];
        for (int i = 0; i < SOURCE_NAMES.length; i++) {
            final int idx = i;
            Button b = AerixUi.outlineButton(c, SOURCE_NAMES[i]);
            b.setTextSize(9.5f);
            b.setMinHeight(AerixUi.dp(c, 32));
            b.setMinimumHeight(AerixUi.dp(c, 32));
            b.setPadding(AerixUi.dp(c, 11), 0, AerixUi.dp(c, 11), 0);
            AerixUi.stylePill(c, b, i == 0);
            b.setOnClickListener(v -> selectTab(idx));
            mTabBtns[i] = b;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, AerixUi.dp(c, 32));
            lp.setMarginEnd(AerixUi.dp(c, 6));
            tabs.addView(b, lp);
        }
        tabScroll.addView(tabs);
        mRoot.addView(tabScroll);

        mProgress = new ProgressBar(c, null, android.R.attr.progressBarStyleHorizontal);
        mProgress.setIndeterminate(true);
        mProgress.setMax(100);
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

        // Embedded Browser container with quick site bar + live "USE THIS VIDEO" action
        mBrowserContainer = buildBrowserContainer(c);
        mBrowserContainer.setVisibility(View.GONE);
        mRoot.addView(mBrowserContainer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        selectTab(0);
        return mRoot;
    }

    private LinearLayout buildBrowserContainer(Context c) {
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);

        // Quick site switcher + nav bar + USE THIS VIDEO button
        LinearLayout bar = new LinearLayout(c);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(0, 0, 0, AerixUi.dp(c, 6));

        HorizontalScrollView siteScroll = new HorizontalScrollView(c);
        siteScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout siteBtns = new LinearLayout(c);
        siteBtns.setOrientation(LinearLayout.HORIZONTAL);

        Button backBtn = AerixUi.outlineButton(c, "◀");
        backBtn.setTextSize(10f);
        backBtn.setMinWidth(0);
        backBtn.setMinimumWidth(0);
        backBtn.setPadding(AerixUi.dp(c, 10), 0, AerixUi.dp(c, 10), 0);
        backBtn.setOnClickListener(v -> {
            if (mWebView != null && mWebView.canGoBack()) mWebView.goBack();
        });
        siteBtns.addView(backBtn, smallBarLp(c));

        Button reloadBtn = AerixUi.outlineButton(c, "↻");
        reloadBtn.setTextSize(11f);
        reloadBtn.setMinWidth(0);
        reloadBtn.setMinimumWidth(0);
        reloadBtn.setPadding(AerixUi.dp(c, 10), 0, AerixUi.dp(c, 10), 0);
        reloadBtn.setOnClickListener(v -> {
            if (mWebView != null) mWebView.reload();
        });
        siteBtns.addView(reloadBtn, smallBarLp(c));

        for (int i = 0; i < SOURCE_URLS.length; i++) {
            final String sUrl = SOURCE_URLS[i];
            Button sb = AerixUi.outlineButton(c, SOURCE_NAMES[i]);
            sb.setTextSize(9f);
            sb.setMinWidth(0);
            sb.setMinimumWidth(0);
            sb.setPadding(AerixUi.dp(c, 9), 0, AerixUi.dp(c, 9), 0);
            sb.setOnClickListener(v -> {
                clearDetectedVideo();
                if (mWebView != null) mWebView.loadUrl(sUrl);
            });
            siteBtns.addView(sb, smallBarLp(c));
        }
        siteScroll.addView(siteBtns);
        bar.addView(siteScroll, new LinearLayout.LayoutParams(0, AerixUi.dp(c, 32), 1f));

        bar.addView(AerixUi.spaceH(c, 6));
        mApplySniffedBtn = AerixUi.primaryButton(c, "USE VIDEO");
        mApplySniffedBtn.setTextSize(9.5f);
        mApplySniffedBtn.setMinHeight(AerixUi.dp(c, 32));
        mApplySniffedBtn.setMinimumHeight(AerixUi.dp(c, 32));
        mApplySniffedBtn.setPadding(AerixUi.dp(c, 12), 0, AerixUi.dp(c, 12), 0);
        mApplySniffedBtn.setVisibility(View.GONE);
        mApplySniffedBtn.setOnClickListener(v -> {
            String vidUrl = mDetectedVideoUrl;
            if (!TextUtils.isEmpty(vidUrl)) {
                downloadAndApply(vidUrl, mDetectedVideoTitle, mDetectedVideoReferer, true);
            }
        });
        bar.addView(mApplySniffedBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, AerixUi.dp(c, 32)));
        box.addView(bar);

        mWebView = createBrowserWebView(c);
        box.addView(mWebView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return box;
    }

    private LinearLayout.LayoutParams smallBarLp(Context c) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, AerixUi.dp(c, 30));
        lp.setMarginEnd(AerixUi.dp(c, 5));
        return lp;
    }

    @SuppressLint("SetJavaScriptEnabled")
    private WebView createBrowserWebView(Context c) {
        WebView wv = new WebView(c);
        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(wv, true);

        WebSettings ws = wv.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setDatabaseEnabled(true);
        ws.setLoadWithOverviewMode(true);
        ws.setUseWideViewPort(true);
        ws.setMediaPlaybackRequiresUserGesture(false);
        ws.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        ws.setUserAgentString(UA);

        wv.setWebChromeClient(new WebChromeClient());
        wv.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (isDirectVideoUrl(url)) {
                    downloadAndApply(url, inferTitle(url), view.getUrl(), true);
                    return true;
                }
                if (isDirectImageUrl(url) && !url.contains("thumb") && !url.contains("preview")) {
                    downloadAndApply(url, inferTitle(url), view.getUrl(), false);
                    return true;
                }
                return false;
            }

            @Nullable
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (isLikelyFullVideoUrl(url)) {
                    String ref = request.getRequestHeaders() != null ? request.getRequestHeaders().get("Referer") : null;
                    if (TextUtils.isEmpty(ref)) ref = "";
                    notifyVideoDetected(url, ref, null);
                }
                return super.shouldInterceptRequest(view, request);
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                clearDetectedVideo();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                try { CookieManager.getInstance().flush(); } catch (Exception ignored) {}
                sniffVideoFromPageDom(view, url);
            }
        });

        wv.setDownloadListener((url, userAgent, contentDisposition, mimetype, contentLength) -> {
            String ref = wv.getUrl();
            boolean vid = (mimetype != null && mimetype.toLowerCase(Locale.US).startsWith("video/"))
                    || isDirectVideoUrl(url)
                    || (contentDisposition != null && contentDisposition.toLowerCase(Locale.US).contains(".mp4"))
                    || (contentDisposition != null && contentDisposition.toLowerCase(Locale.US).contains(".webm"));
            boolean img = (mimetype != null && mimetype.toLowerCase(Locale.US).startsWith("image/")) || isDirectImageUrl(url);
            if (vid || img) {
                downloadAndApply(url, inferTitle(url), ref, vid);
            } else {
                // Unknown MIME download link (common for /download/ endpoints) — download and inspect magic bytes
                downloadAndApply(url, inferTitle(url), ref, true);
            }
        });
        return wv;
    }

    /** Runs JS inside the WebView to locate any <video>, <source>, og:video, or MP4 download URL. */
    private void sniffVideoFromPageDom(WebView view, String pageUrl) {
        if (mDestroyed || view == null) return;
        String js = "(function(){"
                + "var out=[];"
                + "var vids=document.querySelectorAll('video');"
                + "for(var i=0;i<vids.length;i++){"
                + "  if(vids[i].currentSrc && vids[i].currentSrc.indexOf('http')===0) out.push(vids[i].currentSrc);"
                + "  if(vids[i].src && vids[i].src.indexOf('http')===0) out.push(vids[i].src);"
                + "  var srcs=vids[i].querySelectorAll('source');"
                + "  for(var j=0;j<srcs.length;j++){if(srcs[j].src && srcs[j].src.indexOf('http')===0) out.push(srcs[j].src);}"
                + "}"
                + "var metas=document.querySelectorAll('meta[property=\"og:video\"],meta[property=\"og:video:url\"],meta[property=\"og:video:secure_url\"],meta[name=\"twitter:player:stream\"]');"
                + "for(var m=0;m<metas.length;m++){if(metas[m].content) out.push(metas[m].content);}"
                + "var links=document.querySelectorAll('a[href*=\".mp4\"],a[href*=\".webm\"],a[download]');"
                + "for(var k=0;k<links.length;k++){if(links[k].href && links[k].href.indexOf('http')===0) out.push(links[k].href);}"
                + "return JSON.stringify(out);"
                + "})();";
        view.evaluateJavascript(js, value -> {
            if (mDestroyed || value == null || "null".equals(value)) return;
            try {
                // evaluateJavascript returns a JSON-encoded string
                String unquoted = new JSONArray("[" + value + "]").getString(0);
                JSONArray arr = new JSONArray(unquoted);
                String best = "";
                for (int i = 0; i < arr.length(); i++) {
                    String cand = arr.optString(i, "");
                    if (TextUtils.isEmpty(cand) || !cand.startsWith("http")) continue;
                    String low = cand.toLowerCase(Locale.US);
                    if (low.contains(".mp4") || low.contains(".webm")) {
                        if (best.isEmpty() || (best.contains("preview") && !low.contains("preview"))) {
                            best = cand;
                        }
                    } else if (best.isEmpty()) {
                        best = cand;
                    }
                }
                if (!best.isEmpty()) {
                    notifyVideoDetected(best, pageUrl, view.getTitle());
                }
            } catch (Exception ignored) {}
        });
    }

    private void clearDetectedVideo() {
        mDetectedVideoUrl = "";
        mDetectedVideoReferer = "";
        Tools.runOnUiThread(() -> {
            if (mApplySniffedBtn != null) mApplySniffedBtn.setVisibility(View.GONE);
        });
    }

    private void notifyVideoDetected(String videoUrl, String referer, @Nullable String title) {
        if (mDestroyed || TextUtils.isEmpty(videoUrl)) return;
        // Prefer full-res over preview URLs
        if (!TextUtils.isEmpty(mDetectedVideoUrl)) {
            boolean curIsPreview = mDetectedVideoUrl.toLowerCase(Locale.US).contains("preview");
            boolean newIsPreview = videoUrl.toLowerCase(Locale.US).contains("preview");
            if (!curIsPreview && newIsPreview) return;
        }
        mDetectedVideoUrl = videoUrl;
        if (!TextUtils.isEmpty(referer)) mDetectedVideoReferer = referer;
        if (!TextUtils.isEmpty(title)) mDetectedVideoTitle = title;
        else mDetectedVideoTitle = inferTitle(videoUrl);

        Tools.runOnUiThread(() -> {
            if (!isAdded() || mApplySniffedBtn == null) return;
            mApplySniffedBtn.setVisibility(View.VISIBLE);
            if (mActiveTab == SOURCE_NAMES.length - 1) {
                mStatus.setText("Video detected! Tap 'USE VIDEO' to download full quality & play live.");
            }
        });
    }

    private void selectTab(int idx) {
        mActiveTab = idx;
        Context c = getContext();
        if (c == null) return;
        for (int i = 0; i < mTabBtns.length; i++) AerixUi.stylePill(c, mTabBtns[i], i == idx);

        if (idx == SOURCE_NAMES.length - 1) {
            mGridScroll.setVisibility(View.GONE);
            mBrowserContainer.setVisibility(View.VISIBLE);
            mProgress.setVisibility(View.GONE);
            mStatus.setText(TextUtils.isEmpty(mDetectedVideoUrl)
                    ? "Open any wallpaper page — 'USE VIDEO' appears automatically when a video is found."
                    : "Video detected! Tap 'USE VIDEO' to download full quality & play live.");
            if (mWebView != null && (mWebView.getUrl() == null || mWebView.getUrl().isEmpty())) {
                mWebView.loadUrl(SOURCE_URLS[0]);
            }
            return;
        }

        mBrowserContainer.setVisibility(View.GONE);
        mGridScroll.setVisibility(View.VISIBLE);
        fetchSourceListings(idx);
    }

    private void openInBrowser(String url, String hintMessage) {
        clearDetectedVideo();
        mStatus.setText(hintMessage);
        if (mWebView != null) mWebView.loadUrl(url);
        mActiveTab = SOURCE_NAMES.length - 1;
        Context c = getContext();
        if (c != null) {
            for (int i = 0; i < mTabBtns.length; i++) AerixUi.stylePill(c, mTabBtns[i], i == mActiveTab);
        }
        mGridScroll.setVisibility(View.GONE);
        mBrowserContainer.setVisibility(View.VISIBLE);
        mProgress.setVisibility(View.GONE);
    }

    private void fetchSourceListings(int sourceIdx) {
        final String url = SOURCE_URLS[sourceIdx];
        mGridHost.removeAllViews();
        mProgress.setIndeterminate(true);
        mProgress.setVisibility(View.VISIBLE);
        mStatus.setText("Loading previews from " + SOURCE_NAMES[sourceIdx].toLowerCase(Locale.US) + "...");

        mExec.execute(() -> {
            List<BgItem> items = new ArrayList<>();
            String error = null;
            try {
                String html = httpGetText(url, url);
                items = parseItems(html, url, sourceIdx);
            } catch (Exception e) {
                error = e.getMessage();
            }

            final List<BgItem> finalItems = items;
            final String finalErr = error;
            Tools.runOnUiThread(() -> {
                if (mDestroyed || !isAdded() || mActiveTab != sourceIdx) return;
                mProgress.setVisibility(View.GONE);

                if (finalItems.isEmpty()) {
                    mStatus.setText(finalErr != null
                            ? SOURCE_NAMES[sourceIdx] + " blocked direct fetch (" + finalErr + "). Use Browser tab."
                            : "No direct cards found on " + SOURCE_NAMES[sourceIdx] + " — open in Browser tab to pick any video.");
                    LinearLayout empty = new LinearLayout(requireContext());
                    empty.setOrientation(LinearLayout.VERTICAL);
                    empty.setPadding(0, AerixUi.dp(requireContext(), 12), 0, 0);
                    Button openBtn = AerixUi.primaryButton(requireContext(), "OPEN " + SOURCE_NAMES[sourceIdx] + " IN BROWSER");
                    openBtn.setOnClickListener(v -> openInBrowser(url, "Pick any wallpaper page — 'USE VIDEO' will appear when video loads."));
                    empty.addView(openBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, AerixUi.dp(requireContext(), 40)));
                    mGridHost.addView(empty);
                    return;
                }

                mStatus.setText(finalItems.size() + " previews from " + SOURCE_NAMES[sourceIdx] + " · Tap any card to download & apply live");
                renderGrid(finalItems, url);
            });
        });
    }

    private void renderGrid(List<BgItem> items, String referer) {
        Context c = requireContext();
        GridLayout grid = new GridLayout(c);
        grid.setColumnCount(3);
        int gap = AerixUi.dp(c, 10);
        int cardW = Math.max(AerixUi.dp(c, 145), (getResources().getDisplayMetrics().widthPixels - AerixUi.dp(c, 114)) / 3 - gap);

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
            loadThumb(item.thumbUrl, referer, thumb);

            LinearLayout meta = new LinearLayout(c);
            meta.setOrientation(LinearLayout.HORIZONTAL);
            meta.setGravity(Gravity.CENTER_VERTICAL);
            meta.setPadding(AerixUi.dp(c, 8), AerixUi.dp(c, 6), AerixUi.dp(c, 8), AerixUi.dp(c, 8));
            TextView tv = AerixUi.body(c, item.title, 11f, AerixUi.TEXT);
            tv.setSingleLine(true);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            meta.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView badge = AerixUi.badge(c, item.isVideo ? "VIDEO" : "IMG", AerixUi.CREAM, 0xFF202026);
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
            downloadAndApply(item.mediaUrl, item.title, item.pageUrl, item.isVideo);
            return;
        }
        mProgress.setIndeterminate(true);
        mProgress.setVisibility(View.VISIBLE);
        mStatus.setText("Extracting full-resolution " + (item.isVideo ? "video" : "image") + " for " + item.title + "...");

        mExec.execute(() -> {
            String videoUrl = null;
            String imageUrl = null;
            try {
                String html = httpGetText(item.pageUrl, item.pageUrl);
                videoUrl = extractBestVideoUrl(html, item.pageUrl);
                if (videoUrl == null) {
                    imageUrl = extractBestImageUrl(html, item.pageUrl);
                }
            } catch (Exception ignored) {}

            final String finalVideo = videoUrl;
            final String finalImage = imageUrl;
            Tools.runOnUiThread(() -> {
                if (mDestroyed || !isAdded()) return;
                if (!TextUtils.isEmpty(finalVideo)) {
                    downloadAndApply(finalVideo, item.title, item.pageUrl, true);
                } else if (!item.isVideo && !TextUtils.isEmpty(finalImage)) {
                    downloadAndApply(finalImage, item.title, item.pageUrl, false);
                } else {
                    // NEVER silently substitute a static thumbnail JPG for a live video!
                    // Open the actual page in the Browser tab with live video sniffing enabled.
                    openInBrowser(item.pageUrl, "Loading video page — tap 'USE VIDEO' once the player appears.");
                    Toast.makeText(requireContext(), "Opening in Browser to grab full-res video", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Nullable
    private String extractBestVideoUrl(String html, String pageUrl) {
        if (TextUtils.isEmpty(html)) return null;
        String normalized = html.replace("\\/", "/").replace("&amp;", "&");
        List<String> candidates = new ArrayList<>();

        // 1. og:video / twitter:player:stream
        collectMatches(normalized, "<meta[^>]+(?:property|name)=[\"'](?:og:video(?::url|:secure_url)?|twitter:player:stream)[\"'][^>]+content=[\"']([^\"']+)[\"']", candidates);
        // 2. JSON-LD contentUrl
        collectMatches(normalized, "\"contentUrl\"\\s*:\\s*\"([^\"]+\\.(?:mp4|webm)[^\"]*)\"", candidates);
        // 3. <video src="..."> / <source src="...">
        collectMatches(normalized, "<(?:video|source)[^>]+(?:src|data-src)=[\"']([^\"']+)[\"']", candidates);
        // 4. data-video / data-mp4 attributes
        collectMatches(normalized, "data-(?:video|mp4|webm|file)=[\"']([^\"']+)[\"']", candidates);
        // 5. Any absolute, protocol-relative, or root-relative .mp4 / .webm URL
        collectMatches(normalized, "((?:https?:)?//[^\"'\\s<>()]+\\.(?:mp4|webm)(?:\\?[^\"'\\s<>()]*)?)", candidates);
        collectMatches(normalized, "[\"'](/[^\"'\\s<>()]+\\.(?:mp4|webm)(?:\\?[^\"'\\s<>()]*)?)[\"']", candidates);

        String fallback = null;
        for (String raw : candidates) {
            String abs = absolutize(pageUrl, decodeHtml(raw.trim()));
            String low = abs.toLowerCase(Locale.US);
            if (!low.startsWith("http")) continue;
            if (!low.contains(".mp4") && !low.contains(".webm")) continue;
            if (low.contains("ads") || low.contains("promo") || low.contains("banner")) continue;
            if (!low.contains("preview") && !low.contains("thumb") && !low.contains("small")) {
                return abs;
            }
            if (fallback == null) fallback = abs;
        }
        return fallback;
    }

    @Nullable
    private String extractBestImageUrl(String html, String pageUrl) {
        if (TextUtils.isEmpty(html)) return null;
        String normalized = html.replace("&amp;", "&");
        Matcher og = Pattern.compile("<meta[^>]+property=[\"']og:image[\"'][^>]+content=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE).matcher(normalized);
        if (og.find()) {
            String u = absolutize(pageUrl, decodeHtml(og.group(1).trim()));
            if (u.startsWith("http")) return u;
        }
        return null;
    }

    private void collectMatches(String text, String regex, List<String> out) {
        Matcher m = Pattern.compile(regex, Pattern.CASE_INSENSITIVE).matcher(text);
        while (m.find()) {
            String g = m.group(1);
            if (g != null && !g.isEmpty()) out.add(g);
        }
    }

    private void downloadAndApply(String url, String title, @Nullable String referer, boolean expectVideo) {
        mProgress.setVisibility(View.VISIBLE);
        mProgress.setIndeterminate(true);
        mStatus.setText("Downloading full quality: " + title + "...");

        mExec.execute(() -> {
            HttpURLConnection conn = null;
            File tempOut = null;
            try {
                String safe = (title == null || title.trim().isEmpty() ? "bg" : title.trim())
                        .replaceAll("[^a-zA-Z0-9_-]", "_");
                if (safe.length() > 40) safe = safe.substring(0, 40);
                tempOut = new File(AerixStore.getBackgroundsDir(requireContext()), safe + "_" + System.currentTimeMillis() + ".part");

                conn = openConnectionFollowRedirects(url, referer, 8);
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) {
                    throw new Exception("HTTP " + code);
                }

                String ct = conn.getContentType();
                if (ct != null && ct.toLowerCase(Locale.US).contains("text/html")) {
                    throw new Exception("Site returned a webpage instead of media — tap Download inside Browser tab");
                }

                long total = -1L;
                try {
                    String cl = conn.getHeaderField("Content-Length");
                    if (cl != null && !cl.trim().isEmpty()) total = Long.parseLong(cl.trim());
                } catch (Exception ignored) {}
                if (total <= 0) total = conn.getContentLength();
                if (total > 0) {
                    Tools.runOnUiThread(() -> {
                        if (isAdded() && mProgress != null) {
                            mProgress.setIndeterminate(false);
                            mProgress.setProgress(0);
                        }
                    });
                }

                long downloaded = 0;
                long lastUiUpdate = 0;
                try (InputStream is = conn.getInputStream(); FileOutputStream fos = new FileOutputStream(tempOut)) {
                    byte[] buf = new byte[32768];
                    int n;
                    while ((n = is.read(buf)) > 0) {
                        if (mDestroyed) throw new Exception("Cancelled");
                        fos.write(buf, 0, n);
                        downloaded += n;
                        long now = System.currentTimeMillis();
                        if (total > 0 && now - lastUiUpdate > 150) {
                            lastUiUpdate = now;
                            final int pct = (int) Math.min(100, (downloaded * 100L) / total);
                            final String mb = String.format(Locale.US, "%.1f / %.1f MB",
                                    downloaded / 1048576f, total / 1048576f);
                            Tools.runOnUiThread(() -> {
                                if (isAdded()) {
                                    mProgress.setProgress(pct);
                                    mStatus.setText("Downloading full quality... " + pct + "% (" + mb + ")");
                                }
                            });
                        }
                    }
                }

                if (tempOut.length() < 4096) throw new Exception("Downloaded file too small");

                // Inspect ACTUAL file magic bytes so videos are ALWAYS saved as videos!
                String realFmt = AerixStore.sniffMediaFormat(tempOut);
                if ("html".equals(realFmt)) {
                    throw new Exception("Blocked by site protection — open in Browser tab & tap USE VIDEO");
                }
                boolean actualIsVideo;
                String ext;
                if ("mp4".equals(realFmt) || "webm".equals(realFmt)) {
                    actualIsVideo = true;
                    ext = "." + realFmt;
                } else if ("jpg".equals(realFmt) || "png".equals(realFmt) || "webp".equals(realFmt)) {
                    actualIsVideo = false;
                    ext = "." + realFmt;
                } else {
                    actualIsVideo = expectVideo || isDirectVideoUrl(url);
                    ext = actualIsVideo ? (url.toLowerCase(Locale.US).contains(".webm") ? ".webm" : ".mp4") : ".jpg";
                }

                File finalFile = new File(AerixStore.getBackgroundsDir(requireContext()),
                        safe + "_" + System.currentTimeMillis() + ext);
                if (!tempOut.renameTo(finalFile)) {
                    finalFile = tempOut;
                }

                AerixStore.ThemeSettings ts = AerixStore.loadTheme(requireContext());
                ts.bgPath = finalFile.getAbsolutePath();
                ts.bgIsVideo = actualIsVideo;
                AerixStore.saveTheme(requireContext(), ts);

                final boolean savedIsVideo = actualIsVideo;
                Tools.runOnUiThread(() -> {
                    if (mDestroyed || !isAdded()) return;
                    mProgress.setVisibility(View.GONE);
                    mStatus.setText("Applied live! Full-quality " + (savedIsVideo ? "looping video" : "image") + " active.");
                    if (getActivity() instanceof LauncherActivity) {
                        ((LauncherActivity) getActivity()).applyCustomBackgroundNow();
                    }
                    mRoot.setBackgroundColor(AerixUi.bgForTheme(requireContext()));
                    Toast.makeText(requireContext(),
                            savedIsVideo ? "Live video background playing!" : "Image background applied!",
                            Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                if (tempOut != null && tempOut.exists()) //noinspection ResultOfMethodCallIgnored
                    tempOut.delete();
                Tools.runOnUiThread(() -> {
                    if (mDestroyed || !isAdded()) return;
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
        Map<String, BgItem> byThumb = new LinkedHashMap<>();
        boolean defaultVideo = (sourceIdx == 1 || sourceIdx == 2 || sourceIdx == 3);
        String clean = html.replace("&amp;", "&");

        // Pattern A: <a href="..."><video poster="...">...</video></a>
        Matcher vm = Pattern.compile(
                "<a[^>]+href=[\"']([^\"'#]+)[\"'][^>]*>[\\s\\S]{0,900}?<video[^>]+poster=[\"']([^\"']+)[\"'][^>]*>",
                Pattern.CASE_INSENSITIVE).matcher(clean);
        while (vm.find() && byThumb.size() < 30) {
            addParsedItem(byThumb, baseUrl, vm.group(1), vm.group(2), "", true);
        }

        // Pattern B: <a href="...">...<img data-src/data-lazy-src/data-original/srcset/src="...">...</a>
        Matcher im = Pattern.compile(
                "<a[^>]+href=[\"']([^\"'#]+)[\"'][^>]*>[\\s\\S]{0,900}?<img[^>]+(?:data-lazy-src|data-src|data-original|src)=[\"']([^\"']+)[\"'][^>]*?(?:alt=[\"']([^\"']*)[\"'])?[^>]*>",
                Pattern.CASE_INSENSITIVE).matcher(clean);
        while (im.find() && byThumb.size() < 30) {
            addParsedItem(byThumb, baseUrl, im.group(1), im.group(2), im.group(3), defaultVideo);
        }

        // Pattern C: capture standalone srcset image links if site only uses srcset
        if (byThumb.size() < 6) {
            Matcher sm = Pattern.compile(
                    "<a[^>]+href=[\"']([^\"'#]+)[\"'][^>]*>[\\s\\S]{0,900}?<img[^>]+srcset=[\"']([^\"'\\s,]+)",
                    Pattern.CASE_INSENSITIVE).matcher(clean);
            while (sm.find() && byThumb.size() < 30) {
                addParsedItem(byThumb, baseUrl, sm.group(1), sm.group(2), "", defaultVideo);
            }
        }

        // Also enrich any card with inline preview/direct mp4 URL found in nearby markup? (Handled cleanly on tap via resolveAndDownload)
        return new ArrayList<>(byThumb.values());
    }

    private void addParsedItem(Map<String, BgItem> map, String baseUrl, String rawHref, String rawImg, String rawAlt, boolean isVideo) {
        if (TextUtils.isEmpty(rawHref) || TextUtils.isEmpty(rawImg)) return;
        String href = absolutize(baseUrl, decodeHtml(rawHref.trim()));
        String img = absolutize(baseUrl, decodeHtml(rawImg.trim()));
        String lowHref = href.toLowerCase(Locale.US);
        String lowImg = img.toLowerCase(Locale.US);

        if (!lowHref.startsWith("http") || !lowImg.startsWith("http")) return;
        if (lowImg.startsWith("data:") || lowImg.contains("logo") || lowImg.contains("favicon")
                || lowImg.contains("avatar") || lowImg.contains("sprite") || lowImg.endsWith(".svg")) return;
        if (lowHref.contains("/tag/") || lowHref.contains("/tag:") || lowHref.contains("/tags/")
                || lowHref.contains("/category/") || lowHref.contains("/page/") || lowHref.contains("/login")
                || lowHref.contains("/register") || lowHref.contains("/privacy") || lowHref.contains("/terms")
                || lowHref.contains("/dmca") || lowHref.contains("/contact") || lowHref.contains("discord.gg")
                || lowHref.contains("twitter.com") || lowHref.contains("youtube.com") || lowHref.equals(baseUrl.toLowerCase(Locale.US))) return;
        if (map.containsKey(img)) return;

        BgItem it = new BgItem();
        it.pageUrl = href;
        it.thumbUrl = img;
        String alt = rawAlt != null ? decodeHtml(rawAlt).trim() : "";
        it.title = !alt.isEmpty() ? alt : inferTitle(href);
        it.isVideo = isVideo || isDirectVideoUrl(href);
        map.put(img, it);
    }

    private String decodeHtml(String s) {
        return s.replace("&amp;", "&")
                .replace("&#039;", "'")
                .replace("&#39;", "'")
                .replace("&quot;", "\"")
                .replace("&lt;", "<")
                .replace("&gt;", ">");
    }

    private String absolutize(String base, String rel) {
        if (rel.startsWith("//")) {
            return (base.startsWith("https:") ? "https:" : "http:") + rel;
        }
        try {
            return new URL(new URL(base), rel).toString();
        } catch (Exception e) {
            return rel;
        }
    }

    private boolean isDirectVideoUrl(String url) {
        String l = url.toLowerCase(Locale.US);
        return l.contains(".mp4") || l.contains(".webm");
    }

    private boolean isDirectImageUrl(String url) {
        String l = url.toLowerCase(Locale.US);
        int q = l.indexOf('?');
        if (q > 0) l = l.substring(0, q);
        return l.endsWith(".jpg") || l.endsWith(".jpeg") || l.endsWith(".png") || l.endsWith(".webp");
    }

    private boolean isLikelyFullVideoUrl(String url) {
        String l = url.toLowerCase(Locale.US);
        if (!l.startsWith("http")) return false;
        if (!(l.contains(".mp4") || l.contains(".webm"))) return false;
        return !l.contains("ads") && !l.contains("doubleclick") && !l.contains("googlesyndication");
    }

    private String inferTitle(String url) {
        String s = url;
        int q = s.indexOf('?');
        if (q > 0) s = s.substring(0, q);
        if (s.endsWith("/")) s = s.substring(0, s.length() - 1);
        int sl = s.lastIndexOf('/');
        if (sl >= 0 && sl < s.length() - 1) s = s.substring(sl + 1);
        String out = s.replace('-', ' ').replace('_', ' ')
                .replaceAll("\\.(html|php|mp4|webm|jpg|jpeg|png|webp)$", "").trim();
        return out.isEmpty() ? "Wallpaper" : out;
    }

    private HttpURLConnection openConnectionFollowRedirects(String rawUrl, @Nullable String referer, int maxRedirects) throws Exception {
        String current = rawUrl;
        for (int i = 0; i <= maxRedirects; i++) {
            HttpURLConnection conn = (HttpURLConnection) new URL(current).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(12000);
            conn.setReadTimeout(45000);
            conn.setRequestProperty("User-Agent", UA);
            conn.setRequestProperty("Accept", "*/*");
            conn.setRequestProperty("Accept-Language", "en-US,en;q=0.9");
            if (!TextUtils.isEmpty(referer)) {
                conn.setRequestProperty("Referer", referer);
            }
            try {
                String cookie = CookieManager.getInstance().getCookie(current);
                if (!TextUtils.isEmpty(cookie)) conn.setRequestProperty("Cookie", cookie);
            } catch (Exception ignored) {}

            int code = conn.getResponseCode();
            if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (TextUtils.isEmpty(loc)) throw new Exception("Empty redirect");
                current = absolutize(current, loc);
                continue;
            }
            return conn;
        }
        throw new Exception("Too many redirects");
    }

    private String httpGetText(String url, @Nullable String referer) throws Exception {
        HttpURLConnection c = openConnectionFollowRedirects(url, referer, 6);
        try {
            int code = c.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new Exception("HTTP " + code);
            }
            InputStream raw = c.getInputStream();
            String enc = c.getContentEncoding();
            if (enc != null && enc.toLowerCase(Locale.US).contains("gzip")) {
                raw = new GZIPInputStream(raw);
            }
            try (BufferedReader br = new BufferedReader(new InputStreamReader(raw, StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line).append('\n');
                return sb.toString();
            }
        } finally {
            c.disconnect();
        }
    }

    private void loadThumb(String url, String referer, ImageView iv) {
        if (TextUtils.isEmpty(url)) return;
        Bitmap cached = THUMB_CACHE.get(url);
        if (cached != null) { iv.setImageBitmap(cached); return; }
        iv.setTag(url);
        mExec.execute(() -> {
            HttpURLConnection c = null;
            try {
                c = openConnectionFollowRedirects(url, referer, 4);
                try (InputStream is = c.getInputStream()) {
                    Bitmap b = BitmapFactory.decodeStream(is);
                    if (b != null) {
                        THUMB_CACHE.put(url, b);
                        Tools.runOnUiThread(() -> {
                            if (!mDestroyed && url.equals(iv.getTag())) iv.setImageBitmap(b);
                        });
                    }
                }
            } catch (Exception ignored) {
            } finally {
                if (c != null) c.disconnect();
            }
        });
    }

    @Override
    public void onDestroyView() {
        mDestroyed = true;
        if (mWebView != null) { mWebView.destroy(); mWebView = null; }
        mExec.shutdownNow();
        super.onDestroyView();
    }
}
