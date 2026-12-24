package git.artdeell.mojo.aerix;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.compose.ui.platform.ComposeView;
import androidx.compose.ui.platform.ViewCompositionStrategy;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import git.artdeell.mojo.Tools;
import git.artdeell.mojo.aerix.compose.AuroraBitmapUtils;
import git.artdeell.mojo.aerix.compose.AuroraQuickAppsBridge;
import git.artdeell.mojo.aerix.compose.AuroraQuickEntry;

/**
 * Aurora Console Liquid Glass Quick Apps & Websites powered by Jetpack Compose + Material 3.
 */
public class QuickAppsFragment extends Fragment {
    public static final String TAG = "QuickAppsFragment";

    private final ExecutorService mExec = Executors.newFixedThreadPool(3);
    private List<ResolveInfo> mInstalledApps = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
        ComposeView cv = new ComposeView(c);
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);

        AuroraQuickAppsBridge.bind(
                cv,
                () -> requireActivity().onBackPressed(),
                () -> Tools.swapFragment(requireActivity(), FloatingOverlaySettingsFragment.class, FloatingOverlaySettingsFragment.TAG, null),
                () -> showWebsiteDialog(null),
                (key, isApps) -> {
                    if (isApps && mInstalledApps.isEmpty()) loadInstalledApps();
                    else pushApps();
                },
                id -> {
                    AerixStore.QuickWebsite w = findWebsite(id);
                    if (w != null) previewWebsite(w);
                },
                id -> {
                    AerixStore.QuickWebsite w = findWebsite(id);
                    if (w != null) showWebsiteDialog(w);
                },
                id -> {
                    Context ctx = getContext();
                    if (ctx == null) return;
                    List<AerixStore.QuickWebsite> list = AerixStore.loadWebsites(ctx);
                    for (int i = list.size() - 1; i >= 0; i--) {
                        if (id.equals(list.get(i).id)) list.remove(i);
                    }
                    AerixStore.saveWebsites(ctx, list);
                    pushWebsites();
                },
                (id, enabled) -> {
                    Context ctx = getContext();
                    if (ctx == null) return;
                    List<AerixStore.QuickWebsite> list = AerixStore.loadWebsites(ctx);
                    for (AerixStore.QuickWebsite w : list) {
                        if (id.equals(w.id)) w.stayOpenOnBack = enabled;
                    }
                    AerixStore.saveWebsites(ctx, list);
                    pushWebsites();
                },
                pkg -> {
                    Context ctx = getContext();
                    if (ctx == null) return;
                    PackageManager pm = ctx.getPackageManager();
                    String label = pkg;
                    String mode = "freeform";
                    for (AerixStore.QuickApp a : AerixStore.loadPinnedApps(ctx)) {
                        if (pkg.equals(a.packageName)) { label = a.label; mode = a.launchMode; break; }
                    }
                    try {
                        label = pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString();
                    } catch (Exception ignored) {}
                    AppWindowLauncher.launch(requireActivity(), pkg, label, mode);
                },
                (pkg, pinned) -> {
                    Context ctx = getContext();
                    if (ctx == null) return;
                    List<AerixStore.QuickApp> cur = AerixStore.loadPinnedApps(ctx);
                    for (int i = cur.size() - 1; i >= 0; i--) {
                        if (cur.get(i).packageName.equals(pkg)) cur.remove(i);
                    }
                    if (pinned) {
                        String lbl = pkg;
                        try {
                            PackageManager pm = ctx.getPackageManager();
                            lbl = pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString();
                        } catch (Exception ignored) {}
                        cur.add(new AerixStore.QuickApp(pkg, lbl, "freeform"));
                    }
                    AerixStore.savePinnedApps(ctx, cur);
                    pushApps();
                }
        );

        pushWebsites();
        loadInstalledApps();
        return cv;
    }

    private AerixStore.QuickWebsite findWebsite(String id) {
        Context c = getContext();
        if (c == null) return null;
        for (AerixStore.QuickWebsite w : AerixStore.loadWebsites(c)) {
            if (id.equals(w.id)) return w;
        }
        return null;
    }

    private void pushWebsites() {
        Context c = getContext();
        if (c == null) return;
        List<AerixStore.QuickWebsite> list = AerixStore.loadWebsites(c);
        List<AuroraQuickEntry> out = new ArrayList<>(list.size());
        for (AerixStore.QuickWebsite w : list) {
            Bitmap fav = AerixStore.loadCachedFavicon(c, w.url);
            if (fav == null) {
                fav = AerixStore.createMonogramBitmap(w.name, 96);
                final String url = w.url;
                mExec.execute(() -> {
                    Bitmap fetched = AerixStore.fetchAndCacheFavicon(c, url);
                    if (fetched != null && isAdded()) requireActivity().runOnUiThread(this::pushWebsites);
                });
            }
            out.add(new AuroraQuickEntry(w.id, w.name, w.getHost(), w.stayOpenOnBack, fav, false));
        }
        AuroraQuickAppsBridge.updateWebsites(out);
    }

    private void loadInstalledApps() {
        mExec.execute(() -> {
            Context c = getContext();
            if (c == null) return;
            PackageManager pm = c.getPackageManager();
            Intent intent = new Intent(Intent.ACTION_MAIN, null);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> list = pm.queryIntentActivities(intent, 0);
            Collections.sort(list, (a, b) -> a.loadLabel(pm).toString().compareToIgnoreCase(b.loadLabel(pm).toString()));
            mInstalledApps = list;
            if (isAdded()) requireActivity().runOnUiThread(this::pushApps);
        });
    }

    private void pushApps() {
        Context c = getContext();
        if (c == null) return;
        PackageManager pm = c.getPackageManager();
        Map<String, AerixStore.QuickApp> pinMap = new HashMap<>();
        for (AerixStore.QuickApp a : AerixStore.loadPinnedApps(c)) pinMap.put(a.packageName, a);

        List<AuroraQuickEntry> out = new ArrayList<>();
        int count = 0;
        for (ResolveInfo ri : mInstalledApps) {
            if (count++ >= 80) break;
            String pkg = ri.activityInfo.packageName;
            String lbl = ri.loadLabel(pm).toString();
            Bitmap icon = AuroraBitmapUtils.drawableToBitmap(ri.loadIcon(pm), 96);
            boolean pinned = pinMap.containsKey(pkg);
            out.add(new AuroraQuickEntry(pkg, lbl, pinned ? "Pinned in dock" : pkg, pinned, icon, true));
        }
        AuroraQuickAppsBridge.updateApps(out);
    }

    private void showWebsiteDialog(@Nullable AerixStore.QuickWebsite existing) {
        Context c = requireContext();
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(AerixUi.CARD_BG);
        int p = AerixUi.dp(c, 16);
        box.setPadding(p, p, p, p);

        EditText nameEt = AerixUi.input(c, "Website name (e.g. Discord Web)");
        EditText urlEt = AerixUi.input(c, "https://discord.com/app");
        if (existing != null) {
            nameEt.setText(existing.name);
            urlEt.setText(existing.url);
        }
        box.addView(AerixUi.label(c, "WEBSITE NAME"));
        box.addView(nameEt);
        TextView ul = AerixUi.label(c, "WEBSITE URL");
        box.addView(ul);
        box.addView(urlEt);

        final boolean[] desktop = {existing != null && existing.desktopSite};
        final boolean[] stayOpen = {existing == null || existing.stayOpenOnBack};
        AerixUi.switchRow(c, box, "Desktop Site View", desktop[0], (b, ch) -> desktop[0] = ch);
        AerixUi.switchRow(c, box, "Stay Open On Back", stayOpen[0], (b, ch) -> stayOpen[0] = ch);

        new AlertDialog.Builder(c)
                .setTitle(existing == null ? "Add Website" : "Edit Website")
                .setView(box)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (d, which) -> {
                    String n = nameEt.getText().toString().trim();
                    String u = urlEt.getText().toString().trim();
                    if (n.isEmpty() || u.isEmpty()) {
                        Toast.makeText(c, "Name and URL are required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!u.startsWith("http://") && !u.startsWith("https://")) u = "https://" + u;
                    List<AerixStore.QuickWebsite> list = AerixStore.loadWebsites(c);
                    if (existing == null) {
                        list.add(new AerixStore.QuickWebsite(UUID.randomUUID().toString(), n, u, "medium", "floating", desktop[0], stayOpen[0]));
                    } else {
                        for (AerixStore.QuickWebsite item : list) {
                            if (item.id.equals(existing.id)) {
                                item.name = n; item.url = u;
                                item.desktopSite = desktop[0]; item.stayOpenOnBack = stayOpen[0];
                                break;
                            }
                        }
                    }
                    AerixStore.saveWebsites(c, list);
                    final String favUrl = u;
                    mExec.execute(() -> {
                        AerixStore.fetchAndCacheFavicon(c, favUrl);
                        if (isAdded()) requireActivity().runOnUiThread(this::pushWebsites);
                    });
                    pushWebsites();
                })
                .show();
    }

    private void previewWebsite(AerixStore.QuickWebsite w) {
        if (!isAdded()) return;
        ViewGroup decor = (ViewGroup) requireActivity().findViewById(android.R.id.content);
        if (decor instanceof FrameLayout) {
            InGameOverlayController ctrl = new InGameOverlayController(requireActivity(), (FrameLayout) decor);
            AerixStore.OverlaySettings ov = AerixStore.loadOverlaySettings(requireContext());
            ctrl.openWebsiteWindow(w, ov);
        }
    }

    @Override
    public void onDestroy() {
        mExec.shutdownNow();
        super.onDestroy();
    }
}
