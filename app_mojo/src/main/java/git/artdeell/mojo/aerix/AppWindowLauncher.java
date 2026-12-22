package git.artdeell.mojo.aerix;

import android.app.ActivityOptions;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Build;
import android.util.DisplayMetrics;
import android.widget.Toast;

import java.lang.reflect.Method;

/**
 * Launches installed Android apps requesting Freeform floating window mode when supported,
 * with safe fallback to adjacent (split-screen) or standard launch.
 */
public final class AppWindowLauncher {
    private static final int WINDOWING_MODE_FREEFORM = 5;

    private AppWindowLauncher() {}

    public static void launch(Context ctx, String packageName, String mode) {
        Intent intent = ctx.getPackageManager().getLaunchIntentForPackage(packageName);
        if (intent == null) {
            Toast.makeText(ctx, "App not found: " + packageName, Toast.LENGTH_SHORT).show();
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
                Toast.makeText(ctx, "Freeform blocked by system — opening normally", Toast.LENGTH_SHORT).show();
            }
        }

        try {
            ctx.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(ctx, "Unable to launch app", Toast.LENGTH_SHORT).show();
        }
    }
}
