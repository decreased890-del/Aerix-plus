package git.artdeell.mojo.aerix;

import android.app.Activity;
import android.app.ActivityOptions;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Rect;
import android.os.Build;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Launches installed Android apps requesting Freeform floating window mode when supported.
 * When a device ROM disables native Android Freeform, shows a clear choice sheet offering
 * a real draggable/resizable in-app floating WebView window (when available), Split-Screen,
 * Normal launch, or a 1-tap shortcut to Developer Options.
 */
public final class AppWindowLauncher {
    private static final int WINDOWING_MODE_FREEFORM = 5;
    private static final Map<String, String> WEB_FALLBACKS = new HashMap<>();

    static {
        WEB_FALLBACKS.put("com.discord", "https://discord.com/app");
        WEB_FALLBACKS.put("com.google.android.youtube", "https://m.youtube.com");
        WEB_FALLBACKS.put("app.revanced.android.youtube", "https://m.youtube.com");
        WEB_FALLBACKS.put("com.spotify.music", "https://open.spotify.com");
        WEB_FALLBACKS.put("tv.twitch.android.app", "https://www.twitch.tv");
        WEB_FALLBACKS.put("com.reddit.frontpage", "https://www.reddit.com");
        WEB_FALLBACKS.put("org.telegram.messenger", "https://web.telegram.org");
        WEB_FALLBACKS.put("com.whatsapp", "https://web.whatsapp.com");
        WEB_FALLBACKS.put("com.twitter.android", "https://x.com");
        WEB_FALLBACKS.put("com.instagram.android", "https://www.instagram.com");
        WEB_FALLBACKS.put("com.zhiliaoapp.musically", "https://www.tiktok.com");
        WEB_FALLBACKS.put("com.github.android", "https://github.com");
        WEB_FALLBACKS.put("com.android.chrome", "https://www.google.com");
    }

    private AppWindowLauncher() {}

    public static boolean isFreeformLikelyEnabled(Context ctx) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false;
        try {
            if (ctx.getPackageManager().hasSystemFeature(PackageManager.FEATURE_FREEFORM_WINDOW_MANAGEMENT)) {
                return true;
            }
        } catch (Exception ignored) {}
        try {
            int val = Settings.Global.getInt(ctx.getContentResolver(), "enable_freeform_support", 0);
            if (val == 1) return true;
        } catch (Exception ignored) {}
        try {
            int val2 = Settings.Global.getInt(ctx.getContentResolver(), "force_resizable_activities", 0);
            return val2 == 1;
        } catch (Exception ignored) {}
        return false;
    }

    @Nullable
    public static String getWebFallbackUrl(String packageName) {
        if (packageName == null) return null;
        return WEB_FALLBACKS.get(packageName.toLowerCase(Locale.US));
    }

    public static void launch(Context ctx, String packageName, String mode) {
        launch(ctx, packageName, packageName, mode);
    }

    public static void launch(Context ctx, String packageName, String label, String mode) {
        String webUrl = getWebFallbackUrl(packageName);

        // If user chose floating/freeform and native freeform is NOT enabled on this phone,
        // guide clearly AND offer real floating WebView window immediately!
        if ("freeform".equalsIgnoreCase(mode) && !isFreeformLikelyEnabled(ctx)) {
            if (ctx instanceof Activity) {
                showFloatingFallbackSheet((Activity) ctx, packageName, label, webUrl);
                return;
            }
        }

        if ("floating_web".equalsIgnoreCase(mode) && webUrl != null && ctx instanceof Activity) {
            openFloatingWeb((Activity) ctx, label, webUrl);
            return;
        }

        Intent intent = ctx.getPackageManager().getLaunchIntentForPackage(packageName);
        if (intent == null) {
            if (webUrl != null && ctx instanceof Activity) {
                openFloatingWeb((Activity) ctx, label, webUrl);
            } else {
                Toast.makeText(ctx, "App not found: " + packageName, Toast.LENGTH_SHORT).show();
            }
            return;
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        if ("split".equalsIgnoreCase(mode) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            intent.addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT);
            try {
                ctx.startActivity(intent);
                return;
            } catch (Exception ignored) {}
        }

        if ("freeform".equalsIgnoreCase(mode) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
                ActivityOptions opts = ActivityOptions.makeBasic();
                DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
                int w = (int) (dm.widthPixels * 0.45f);
                int h = (int) (dm.heightPixels * 0.65f);
                int left = dm.widthPixels - w - (int) (dm.density * 24);
                int top = (dm.heightPixels - h) / 2;
                opts.setLaunchBounds(new Rect(left, top, left + w, top + h));
                try {
                    Method m = ActivityOptions.class.getMethod("setLaunchWindowingMode", int.class);
                    m.invoke(opts, WINDOWING_MODE_FREEFORM);
                } catch (Throwable ignored) {}
                ctx.startActivity(intent, opts.toBundle());
                return;
            } catch (Exception e) {
                if (webUrl != null && ctx instanceof Activity) {
                    openFloatingWeb((Activity) ctx, label, webUrl);
                    return;
                }
                Toast.makeText(ctx, "Floating blocked by ROM — opening normally", Toast.LENGTH_SHORT).show();
            }
        }

        try {
            ctx.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(ctx, "Unable to launch app", Toast.LENGTH_SHORT).show();
        }
    }

    private static void showFloatingFallbackSheet(Activity act, String pkg, String label, @Nullable String webUrl) {
        java.util.ArrayList<String> opts = new java.util.ArrayList<>();
        if (webUrl != null) opts.add("Open Floating Web Window (" + label + ")");
        opts.add("Try Native Freeform Window");
        opts.add("Open in Split-Screen");
        opts.add("Open Normally");
        opts.add("Enable Freeform in Developer Options");

        new AlertDialog.Builder(act)
                .setTitle("Launch " + label + " Floating")
                .setItems(opts.toArray(new String[0]), (d, which) -> {
                    String choice = opts.get(which);
                    if (choice.startsWith("Open Floating Web")) {
                        openFloatingWeb(act, label, webUrl);
                    } else if (choice.startsWith("Try Native")) {
                        launchForceFreeform(act, pkg);
                    } else if (choice.startsWith("Open in Split")) {
                        launch(act, pkg, label, "split");
                    } else if (choice.startsWith("Open Normally")) {
                        launch(act, pkg, label, "normal");
                    } else {
                        try {
                            act.startActivity(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
                        } catch (Exception e) {
                            Toast.makeText(act, "Enable Developer Options → Freeform windows", Toast.LENGTH_LONG).show();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private static void launchForceFreeform(Context ctx, String pkg) {
        Intent intent = ctx.getPackageManager().getLaunchIntentForPackage(pkg);
        if (intent == null) {
            Toast.makeText(ctx, "App not found", Toast.LENGTH_SHORT).show();
            return;
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            intent.addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
            try {
                ActivityOptions opts = ActivityOptions.makeBasic();
                DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
                int w = (int) (dm.widthPixels * 0.45f);
                int h = (int) (dm.heightPixels * 0.65f);
                int left = dm.widthPixels - w - (int) (dm.density * 24);
                int top = (dm.heightPixels - h) / 2;
                opts.setLaunchBounds(new Rect(left, top, left + w, top + h));
                try {
                    Method m = ActivityOptions.class.getMethod("setLaunchWindowingMode", int.class);
                    m.invoke(opts, WINDOWING_MODE_FREEFORM);
                } catch (Throwable ignored) {}
                ctx.startActivity(intent, opts.toBundle());
                return;
            } catch (Exception ignored) {}
        }
        ctx.startActivity(intent);
    }

    private static void openFloatingWeb(Activity act, String label, String url) {
        ViewGroup content = act.findViewById(android.R.id.content);
        if (content instanceof FrameLayout) {
            InGameOverlayController ctrl = new InGameOverlayController(act, (FrameLayout) content);
            AerixStore.OverlaySettings ov = AerixStore.loadOverlaySettings(act);
            AerixStore.QuickWebsite w = new AerixStore.QuickWebsite(
                    UUID.randomUUID().toString(), label, url, "medium", "floating", false, true);
            ctrl.openWebsiteWindow(w, ov);
        }
    }
}
