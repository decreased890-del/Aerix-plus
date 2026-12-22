package git.artdeell.mojo.aerix;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;
import java.util.concurrent.Executors;

import git.artdeell.mojo.R;

/**
 * Manages the in-game Quick Apps floating dock pill, draggable/resizable floating WebView
 * mini-window (stays open over Back button until closed with X), and custom crosshair overlay.
 */
public class InGameOverlayController {
    private final Activity mActivity;
    private final FrameLayout mRoot;
    private CrosshairOverlayView mCrosshair;
    private View mDockView;
    private FrameLayout mMiniWindow;
    private WebView mWebView;
    private TextView mWindowTitle;
    private ImageView mWindowIcon;
    private View mBubbleView;
    private boolean mDragLocked = false;
    private boolean mIgnoreBack = true;
    private float mCurrentOpacity = 0.92f;
    private String mActiveUrl = "";

    public InGameOverlayController(Activity activity, FrameLayout root) {
        mActivity = activity;
        mRoot = root;
    }

    public void attach() {
        refreshSettings();
    }

    public void refreshSettings() {
        if (mRoot == null) return;
        // 1. Custom Crosshair overlay (touch-through)
        AerixStore.CrosshairSettings ch = AerixStore.loadCrosshairSettings(mActivity);
        if (mCrosshair == null) {
            mCrosshair = new CrosshairOverlayView(mActivity);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            mCrosshair.setElevation(25f);
            mRoot.addView(mCrosshair, lp);
        }
        mCrosshair.setSettings(ch);

        // 2. Floating Dock pill
        AerixStore.OverlaySettings ov = AerixStore.loadOverlaySettings(mActivity);
        mIgnoreBack = ov.ignoreBack;
        mCurrentOpacity = Math.max(0.4f, Math.min(1f, ov.opacityPercent / 100f));

        if (mDockView != null) {
            mRoot.removeView(mDockView);
            mDockView = null;
        }
        if (!ov.dockEnabled) return;

        List<AerixStore.QuickWebsite> sites = AerixStore.loadWebsites(mActivity);
        List<AerixStore.QuickApp> apps = AerixStore.loadPinnedApps(mActivity);
        if (sites.isEmpty() && apps.isEmpty()) return;

        float d = mActivity.getResources().getDisplayMetrics().density;
        boolean horizontal = "top".equals(ov.barPosition) || "bottom".equals(ov.barPosition);
        LinearLayout dock = new LinearLayout(mActivity);
        dock.setOrientation(horizontal ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        dock.setGravity(Gravity.CENTER);
        int pad = (int) (5 * d);
        dock.setPadding(pad, pad, pad, pad);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.argb((int) (220 * mCurrentOpacity), 18, 18, 22));
        bg.setCornerRadius(ov.cornerRadiusDp * d);
        bg.setStroke((int) Math.max(1, d), 0xFF32323A);
        dock.setBackground(bg);
        dock.setElevation(30f);

        int iconSize = (int) (30 * d);
        int shown = 0;

        // Pinned Android Apps (real PackageManager icons)
        PackageManager pm = mActivity.getPackageManager();
        for (AerixStore.QuickApp app : apps) {
            if (shown >= 5) break;
            ImageView iv = new ImageView(mActivity);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(iconSize, iconSize);
            int m = (int) (4 * d);
            ilp.setMargins(m, m, m, m);
            iv.setLayoutParams(ilp);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            try {
                Drawable icon = pm.getApplicationIcon(app.packageName);
                iv.setImageDrawable(icon);
            } catch (Exception e) {
                iv.setImageBitmap(AerixStore.createMonogramBitmap(app.label, 64));
            }
            iv.setOnClickListener(v -> AppWindowLauncher.launch(mActivity, app.packageName, app.launchMode));
            dock.addView(iv);
            shown++;
        }

        // Quick Websites (cached favicons, async fetch if missing)
        for (AerixStore.QuickWebsite w : sites) {
            if (shown >= 6) break;
            ImageView iv = new ImageView(mActivity);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(iconSize, iconSize);
            int m = (int) (4 * d);
            ilp.setMargins(m, m, m, m);
            iv.setLayoutParams(ilp);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            Bitmap cached = AerixStore.loadCachedFavicon(mActivity, w.url);
            if (cached != null && ov.showRealLogos) {
                iv.setImageBitmap(cached);
            } else {
                iv.setImageBitmap(AerixStore.createMonogramBitmap(w.name, 64));
                if (ov.showRealLogos) {
                    Executors.newSingleThreadExecutor().execute(() -> {
                        Bitmap fetched = AerixStore.fetchAndCacheFavicon(mActivity, w.url);
                        if (fetched != null) mActivity.runOnUiThread(() -> iv.setImageBitmap(fetched));
                    });
                }
            }
            iv.setOnClickListener(v -> openWebsiteWindow(w, ov));
            dock.addView(iv);
            shown++;
        }

        FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        int edge = (int) (8 * d);
        if ("left".equals(ov.barPosition)) {
            dlp.gravity = Gravity.START | Gravity.CENTER_VERTICAL;
            dlp.leftMargin = edge;
        } else if ("top".equals(ov.barPosition)) {
            dlp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            dlp.topMargin = edge;
        } else if ("bottom".equals(ov.barPosition)) {
            dlp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            dlp.bottomMargin = edge;
        } else {
            dlp.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
            dlp.rightMargin = edge;
        }
        mDockView = dock;
        mRoot.addView(mDockView, dlp);
    }

    public boolean hasOpenWindow() {
        return mMiniWindow != null && mMiniWindow.getVisibility() == View.VISIBLE;
    }

    public boolean shouldConsumeBack() {
        if (!hasOpenWindow()) return false;
        if (mIgnoreBack) return true; // stays open until user hits X
        closeWindow();
        return true;
    }

    @SuppressLint("SetJavaScriptEnabled")
    public void openWebsiteWindow(AerixStore.QuickWebsite site, AerixStore.OverlaySettings ov) {
        float d = mActivity.getResources().getDisplayMetrics().density;
        if (mBubbleView != null) mBubbleView.setVisibility(View.GONE);
        if (mMiniWindow == null) {
            buildMiniWindow(ov, d);
        }
        int baseW = (int) (mActivity.getResources().getDisplayMetrics().widthPixels * (ov.defaultSizePercent / 100f));
        int baseH = (int) (mActivity.getResources().getDisplayMetrics().heightPixels * 0.72f);
        if ("compact".equals(site.size)) {
            baseW = (int) (baseW * 0.75f);
            baseH = (int) (baseH * 0.78f);
        } else if ("large".equals(site.size)) {
            baseW = (int) (mActivity.getResources().getDisplayMetrics().widthPixels * 0.78f);
            baseH = (int) (mActivity.getResources().getDisplayMetrics().heightPixels * 0.85f);
        }
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) mMiniWindow.getLayoutParams();
        lp.width = Math.max((int) (260 * d), baseW);
        lp.height = Math.max((int) (200 * d), baseH);
        mMiniWindow.setLayoutParams(lp);
        mMiniWindow.setAlpha(mCurrentOpacity);
        mMiniWindow.setVisibility(View.VISIBLE);
        mIgnoreBack = site.stayOpenOnBack || ov.ignoreBack;
        mWindowTitle.setText(site.name);
        Bitmap cached = AerixStore.loadCachedFavicon(mActivity, site.url);
        mWindowIcon.setImageBitmap(cached != null ? cached : AerixStore.createMonogramBitmap(site.name, 48));

        WebSettings ws = mWebView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        if (site.desktopSite) {
            ws.setUserAgentString("Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Safari/537.36");
            ws.setUseWideViewPort(true);
            ws.setLoadWithOverviewMode(true);
        } else {
            ws.setUserAgentString(null);
            ws.setUseWideViewPort(false);
        }
        String url = site.url.startsWith("http") ? site.url : "https://" + site.url;
        if (!url.equals(mActiveUrl)) {
            mActiveUrl = url;
            mWebView.loadUrl(url);
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private void buildMiniWindow(AerixStore.OverlaySettings ov, float d) {
        FrameLayout box = new FrameLayout(mActivity);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xF0121216);
        bg.setCornerRadius(ov.cornerRadiusDp * d);
        bg.setStroke((int) Math.max(1, d), 0xFF3A3A42);
        box.setBackground(bg);
        box.setElevation(40f);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            box.setClipToOutline(true);
        }

        LinearLayout inner = new LinearLayout(mActivity);
        inner.setOrientation(LinearLayout.VERTICAL);

        // Title bar (drag handle)
        LinearLayout bar = new LinearLayout(mActivity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(0xFF19191F);
        int bp = (int) (8 * d);
        bar.setPadding(bp, bp / 2, bp / 2, bp / 2);

        mWindowIcon = new ImageView(mActivity);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams((int) (20 * d), (int) (20 * d));
        iconLp.setMarginEnd((int) (8 * d));
        bar.addView(mWindowIcon, iconLp);

        mWindowTitle = new TextView(mActivity);
        mWindowTitle.setTextColor(0xFFEDE8DF);
        mWindowTitle.setTextSize(12.5f);
        mWindowTitle.setSingleLine(true);
        LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bar.addView(mWindowTitle, tLp);

        ImageButton btnMin = makeBarBtn(R.drawable.ic_aerix_minus, d);
        ImageButton btnPin = makeBarBtn(R.drawable.ic_aerix_pin, d);
        ImageButton btnRef = makeBarBtn(R.drawable.ic_aerix_refresh, d);
        ImageButton btnClose = makeBarBtn(R.drawable.ic_aerix_close, d);
        btnMin.setOnClickListener(v -> minimizeWindow());
        btnPin.setOnClickListener(v -> {
            mDragLocked = !mDragLocked;
            btnPin.setAlpha(mDragLocked ? 1f : 0.55f);
        });
        btnRef.setOnClickListener(v -> { if (mWebView != null) mWebView.reload(); });
        btnClose.setOnClickListener(v -> closeWindow());
        bar.addView(btnMin);
        bar.addView(btnPin);
        bar.addView(btnRef);
        bar.addView(btnClose);

        // Dragging on title bar
        final float[] drag = new float[2];
        bar.setOnTouchListener((v, ev) -> {
            if (mDragLocked) return false;
            if (ev.getAction() == MotionEvent.ACTION_DOWN) {
                drag[0] = box.getX() - ev.getRawX();
                drag[1] = box.getY() - ev.getRawY();
                return true;
            } else if (ev.getAction() == MotionEvent.ACTION_MOVE) {
                box.setX(Math.max(0f, Math.min(mRoot.getWidth() - box.getWidth(), ev.getRawX() + drag[0])));
                box.setY(Math.max(0f, Math.min(mRoot.getHeight() - box.getHeight(), ev.getRawY() + drag[1])));
                return true;
            }
            return false;
        });

        mWebView = new WebView(mActivity);
        mWebView.setWebViewClient(new WebViewClient());
        inner.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (36 * d)));
        inner.addView(mWebView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        box.addView(inner, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Bottom-right resize handle
        View grip = new View(mActivity);
        GradientDrawable gBg = new GradientDrawable();
        gBg.setColor(0x99EDE8DF);
        gBg.setCornerRadius(4 * d);
        grip.setBackground(gBg);
        FrameLayout.LayoutParams glp = new FrameLayout.LayoutParams((int) (20 * d), (int) (20 * d), Gravity.BOTTOM | Gravity.END);
        glp.setMargins(0, 0, (int) (4 * d), (int) (4 * d));
        final float[] rs = new float[4];
        grip.setOnTouchListener((v, ev) -> {
            if (mDragLocked) return false;
            if (ev.getAction() == MotionEvent.ACTION_DOWN) {
                rs[0] = ev.getRawX();
                rs[1] = ev.getRawY();
                rs[2] = box.getWidth();
                rs[3] = box.getHeight();
                return true;
            } else if (ev.getAction() == MotionEvent.ACTION_MOVE) {
                ViewGroup.LayoutParams lp = box.getLayoutParams();
                lp.width = Math.max((int) (220 * d), (int) (rs[2] + (ev.getRawX() - rs[0])));
                lp.height = Math.max((int) (160 * d), (int) (rs[3] + (ev.getRawY() - rs[1])));
                box.setLayoutParams(lp);
                return true;
            }
            return false;
        });
        box.addView(grip, glp);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams((int) (380 * d), (int) (280 * d), Gravity.CENTER);
        mMiniWindow = box;
        mRoot.addView(mMiniWindow, lp);
    }

    private ImageButton makeBarBtn(int resId, float d) {
        ImageButton b = new ImageButton(mActivity);
        b.setImageResource(resId);
        b.setBackgroundColor(Color.TRANSPARENT);
        b.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int p = (int) (6 * d);
        b.setPadding(p, p, p, p);
        b.setLayoutParams(new LinearLayout.LayoutParams((int) (28 * d), (int) (28 * d)));
        return b;
    }

    private void minimizeWindow() {
        if (mMiniWindow != null) mMiniWindow.setVisibility(View.GONE);
        if (mBubbleView == null) {
            float d = mActivity.getResources().getDisplayMetrics().density;
            ImageView b = new ImageView(mActivity);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xEE18181D);
            bg.setShape(GradientDrawable.OVAL);
            bg.setStroke((int) Math.max(1, d), 0xFFEDE8DF);
            b.setBackground(bg);
            b.setImageDrawable(mWindowIcon.getDrawable());
            int p = (int) (8 * d);
            b.setPadding(p, p, p, p);
            b.setElevation(42f);
            b.setOnClickListener(v -> {
                v.setVisibility(View.GONE);
                if (mMiniWindow != null) mMiniWindow.setVisibility(View.VISIBLE);
            });
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams((int) (46 * d), (int) (46 * d), Gravity.TOP | Gravity.END);
            lp.setMargins(0, (int) (18 * d), (int) (64 * d), 0);
            mBubbleView = b;
            mRoot.addView(mBubbleView, lp);
        } else {
            mBubbleView.setVisibility(View.VISIBLE);
        }
    }

    public void closeWindow() {
        if (mMiniWindow != null) mMiniWindow.setVisibility(View.GONE);
        if (mBubbleView != null) mBubbleView.setVisibility(View.GONE);
    }

    public void destroy() {
        if (mWebView != null) {
            mWebView.destroy();
            mWebView = null;
        }
    }
}
