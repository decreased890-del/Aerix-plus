package git.artdeell.mojo.aerix;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;

/**
 * Quick Apps & Websites tab: Manage Websites (real fetched favicons, floating mini-window)
 * and Manage Apps (real PackageManager icons, Freeform/Split/Normal launch modes).
 */
public class QuickAppsFragment extends Fragment {
    public static final String TAG = "QuickAppsFragment";

    private boolean mAppsTab = false;
    private Button mBtnWebsites, mBtnApps, mBtnAdd;
    private LinearLayout mContent;
    private EditText mSearchInput;
    private final ExecutorService mExec = Executors.newFixedThreadPool(3);
    private List<ResolveInfo> mInstalledApps = new ArrayList<>();
    private String mQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        android.content.Context c = requireContext();
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(AerixUi.BG_DARK);
        int pad = AerixUi.dp(c, 16);
        root.setPadding(pad, AerixUi.dp(c, 8), pad, pad);

        // Top segmented bar + settings + Add CTA
        LinearLayout top = new LinearLayout(c);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout seg = new LinearLayout(c);
        seg.setOrientation(LinearLayout.HORIZONTAL);
        seg.setBackground(AerixUi.roundRect(AerixUi.CARD_ALT, AerixUi.BORDER, AerixUi.dp(c, 10), AerixUi.dp(c, 1)));
        int sp = AerixUi.dp(c, 3);
        seg.setPadding(sp, sp, sp, sp);

        mBtnWebsites = AerixUi.outlineButton(c, "MANAGE WEBSITES");
        mBtnApps = AerixUi.outlineButton(c, "MANAGE APPS");
        mBtnWebsites.setOnClickListener(v -> { mAppsTab = false; refreshTab(); });
        mBtnApps.setOnClickListener(v -> { mAppsTab = true; refreshTab(); });
        seg.addView(mBtnWebsites);
        seg.addView(mBtnApps);
        top.addView(seg);

        top.addView(AerixUi.spaceH(c, 8));
        mSearchInput = AerixUi.input(c, "Search...");
        mSearchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                mQuery = s == null ? "" : s.toString().trim().toLowerCase(Locale.US);
                renderContent();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        top.addView(mSearchInput, new LinearLayout.LayoutParams(0, AerixUi.dp(c, 38), 1f));

        top.addView(AerixUi.spaceH(c, 8));
        ImageButton gear = AerixUi.iconButton(c, R.drawable.ic_aerix_nav_settings);
        gear.setOnClickListener(v -> Tools.swapFragment(requireActivity(),
                FloatingOverlaySettingsFragment.class, FloatingOverlaySettingsFragment.TAG, null));
        top.addView(gear);

        top.addView(AerixUi.spaceH(c, 8));
        mBtnAdd = AerixUi.primaryButton(c, "+ ADD WEBSITE");
        mBtnAdd.setOnClickListener(v -> {
            if (!mAppsTab) showWebsiteDialog(null);
            else mSearchInput.requestFocus();
        });
        top.addView(mBtnAdd);

        root.addView(top);

        ScrollView scroll = new ScrollView(c);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = AerixUi.dp(c, 12);
        mContent = new LinearLayout(c);
        mContent.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(mContent);
        root.addView(scroll, slp);

        loadInstalledAppsAsync();
        refreshTab();
        return root;
    }

    private void loadInstalledAppsAsync() {
        mExec.execute(() -> {
            if (!isAdded()) return;
            PackageManager pm = requireContext().getPackageManager();
            Intent intent = new Intent(Intent.ACTION_MAIN, null);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> list = pm.queryIntentActivities(intent, 0);
            String myPkg = requireContext().getPackageName();
            List<ResolveInfo> filtered = new ArrayList<>();
            for (ResolveInfo ri : list) {
                if (ri.activityInfo != null && !myPkg.equals(ri.activityInfo.packageName)) {
                    filtered.add(ri);
                }
            }
            Collections.sort(filtered, (a, b) ->
                    a.loadLabel(pm).toString().compareToIgnoreCase(b.loadLabel(pm).toString()));
            mInstalledApps = filtered;
            if (isAdded()) requireActivity().runOnUiThread(() -> { if (mAppsTab) renderContent(); });
        });
    }

    private void refreshTab() {
        android.content.Context c = getContext();
        if (c == null) return;
        AerixUi.stylePill(c, mBtnWebsites, !mAppsTab);
        AerixUi.stylePill(c, mBtnApps, mAppsTab);
        mBtnAdd.setText(mAppsTab ? "FILTER APPS" : "+ ADD WEBSITE");
        mBtnAdd.setVisibility(mAppsTab ? View.GONE : View.VISIBLE);
        renderContent();
    }

    private void renderContent() {
        android.content.Context c = getContext();
        if (c == null || mContent == null) return;
        mContent.removeAllViews();
        if (!mAppsTab) renderWebsites(c);
        else renderApps(c);
    }

    private void renderWebsites(android.content.Context c) {
        List<AerixStore.QuickWebsite> list = AerixStore.loadWebsites(c);
        GridLayout grid = new GridLayout(c);
        grid.setColumnCount(4);
        grid.setUseDefaultMargins(false);

        int m = AerixUi.dp(c, 5);
        for (AerixStore.QuickWebsite w : list) {
            if (!mQuery.isEmpty() && !w.name.toLowerCase(Locale.US).contains(mQuery)
                    && !w.url.toLowerCase(Locale.US).contains(mQuery)) continue;

            LinearLayout card = AerixUi.card(c, 12);
            GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
            glp.width = 0;
            glp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            glp.setMargins(m, m, m, m);
            card.setLayoutParams(glp);

            LinearLayout head = new LinearLayout(c);
            head.setOrientation(LinearLayout.HORIZONTAL);
            head.setGravity(Gravity.CENTER_VERTICAL);

            ImageView icon = new ImageView(c);
            int isz = AerixUi.dp(c, 42);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(isz, isz);
            icon.setLayoutParams(ilp);
            icon.setBackground(AerixUi.roundRect(AerixUi.CARD_ALT, AerixUi.BORDER, AerixUi.dp(c, 10), AerixUi.dp(c, 1)));
            int ip = AerixUi.dp(c, 6);
            icon.setPadding(ip, ip, ip, ip);
            Bitmap cached = AerixStore.loadCachedFavicon(c, w.url);
            icon.setImageBitmap(cached != null ? cached : AerixStore.createMonogramBitmap(w.name, 96));
            if (cached == null) {
                mExec.execute(() -> {
                    Bitmap fetched = AerixStore.fetchAndCacheFavicon(c, w.url);
                    if (fetched != null && isAdded()) {
                        requireActivity().runOnUiThread(() -> icon.setImageBitmap(fetched));
                    }
                });
            }
            head.addView(icon);

            View spacer = new View(c);
            head.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

            ImageButton more = AerixUi.iconButton(c, R.drawable.ic_aerix_dots_vertical);
            more.setLayoutParams(new LinearLayout.LayoutParams(AerixUi.dp(c, 28), AerixUi.dp(c, 28)));
            more.setOnClickListener(v -> {
                PopupMenu pm = new PopupMenu(c, v);
                pm.getMenu().add("Open Window");
                pm.getMenu().add("Edit");
                pm.getMenu().add("Delete");
                pm.setOnMenuItemClickListener(item -> {
                    CharSequence t = item.getTitle();
                    if ("Open Window".contentEquals(t)) previewWebsite(w);
                    else if ("Edit".contentEquals(t)) showWebsiteDialog(w);
                    else {
                        List<AerixStore.QuickWebsite> cur = AerixStore.loadWebsites(c);
                        for (int i = 0; i < cur.size(); i++) {
                            if (cur.get(i).id.equals(w.id)) { cur.remove(i); break; }
                        }
                        AerixStore.saveWebsites(c, cur);
                        renderContent();
                    }
                    return true;
                });
                pm.show();
            });
            head.addView(more);
            card.addView(head);

            TextView title = AerixUi.title(c, w.name, 13f);
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp.topMargin = AerixUi.dp(c, 8);
            card.addView(title, tlp);
            card.addView(AerixUi.body(c, w.getHost(), 10.5f, AerixUi.MUTED));

            LinearLayout foot = new LinearLayout(c);
            foot.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            flp.topMargin = AerixUi.dp(c, 8);
            foot.addView(AerixUi.badge(c, "bubble".equals(w.openMode) ? "Bubble" : "Floating", AerixUi.CREAM, AerixUi.CARD_ALT));
            card.addView(foot, flp);

            card.setOnClickListener(v -> previewWebsite(w));
            grid.addView(card);
        }
        mContent.addView(grid);
        TextView hint = AerixUi.body(c, "Tap any website card to preview it. All pinned websites & apps appear inside your in-game floating dock.", 11f, AerixUi.SUBTLE);
        hint.setPadding(AerixUi.dp(c, 6), AerixUi.dp(c, 10), 0, 0);
        mContent.addView(hint);
    }

    private void renderApps(android.content.Context c) {
        PackageManager pm = c.getPackageManager();
        List<AerixStore.QuickApp> pinned = AerixStore.loadPinnedApps(c);
        Map<String, AerixStore.QuickApp> pinMap = new HashMap<>();
        for (AerixStore.QuickApp a : pinned) pinMap.put(a.packageName, a);

        mContent.addView(AerixUi.label(c, "PINNED IN FLOATING DOCK (" + pinned.size() + ")"));
        if (!pinned.isEmpty()) {
            android.widget.HorizontalScrollView hsv = new android.widget.HorizontalScrollView(c);
            hsv.setHorizontalScrollBarEnabled(false);
            LinearLayout row = new LinearLayout(c);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, AerixUi.dp(c, 6), 0, AerixUi.dp(c, 10));
            for (AerixStore.QuickApp a : pinned) {
                LinearLayout card = AerixUi.card(c, 10);
                card.setGravity(Gravity.CENTER_HORIZONTAL);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(AerixUi.dp(c, 132), ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.setMarginEnd(AerixUi.dp(c, 8));
                ImageView iv = new ImageView(c);
                try {
                    iv.setImageDrawable(pm.getApplicationIcon(a.packageName));
                } catch (Exception e) {
                    iv.setImageBitmap(AerixStore.createMonogramBitmap(a.label, 64));
                }
                card.addView(iv, new LinearLayout.LayoutParams(AerixUi.dp(c, 38), AerixUi.dp(c, 38)));
                TextView tv = AerixUi.title(c, a.label, 12f);
                tv.setSingleLine(true);
                tv.setPadding(0, AerixUi.dp(c, 4), 0, AerixUi.dp(c, 4));
                card.addView(tv);

                String modeLabel = "freeform".equals(a.launchMode) ? "FLOATING" : a.launchMode.toUpperCase(Locale.US);
                Button modeBtn = AerixUi.outlineButton(c, modeLabel);
                modeBtn.setMinHeight(AerixUi.dp(c, 26));
                modeBtn.setMinimumHeight(AerixUi.dp(c, 26));
                modeBtn.setTextSize(9.5f);
                modeBtn.setOnClickListener(v -> {
                    String next = "freeform".equals(a.launchMode) ? "split" : ("split".equals(a.launchMode) ? "normal" : "freeform");
                    a.launchMode = next;
                    AerixStore.savePinnedApps(c, pinned);
                    renderContent();
                });
                card.addView(modeBtn);

                Button openBtn = AerixUi.primaryButton(c, "OPEN");
                openBtn.setMinHeight(AerixUi.dp(c, 26));
                openBtn.setMinimumHeight(AerixUi.dp(c, 26));
                openBtn.setTextSize(9.5f);
                LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AerixUi.dp(c, 28));
                olp.topMargin = AerixUi.dp(c, 5);
                openBtn.setOnClickListener(v -> AppWindowLauncher.launch(requireActivity(), a.packageName, a.label, a.launchMode));
                card.addView(openBtn, olp);

                card.setOnClickListener(v -> AppWindowLauncher.launch(requireActivity(), a.packageName, a.label, a.launchMode));
                row.addView(card, clp);
            }
            hsv.addView(row);
            mContent.addView(hsv);
        } else {
            mContent.addView(AerixUi.body(c, "Toggle any app below to pin it to your in-game floating dock.", 11.5f, AerixUi.SUBTLE));
        }

        mContent.addView(AerixUi.divider(c));
        mContent.addView(AerixUi.label(c, "INSTALLED ON DEVICE"));

        if (mInstalledApps.isEmpty()) {
            mContent.addView(AerixUi.body(c, "Loading installed apps...", 12f, AerixUi.MUTED));
            return;
        }
        int shown = 0;
        for (ResolveInfo ri : mInstalledApps) {
            String pkg = ri.activityInfo.packageName;
            String lbl = ri.loadLabel(pm).toString();
            if (!mQuery.isEmpty() && !lbl.toLowerCase(Locale.US).contains(mQuery)
                    && !pkg.toLowerCase(Locale.US).contains(mQuery)) continue;
            if (shown++ >= 80) break;

            LinearLayout item = AerixUi.card(c, 10);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ilp.topMargin = AerixUi.dp(c, 5);

            ImageView iv = new ImageView(c);
            iv.setImageDrawable(ri.loadIcon(pm));
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(AerixUi.dp(c, 34), AerixUi.dp(c, 34));
            iconLp.setMarginEnd(AerixUi.dp(c, 12));
            item.addView(iv, iconLp);

            LinearLayout meta = new LinearLayout(c);
            meta.setOrientation(LinearLayout.VERTICAL);
            meta.addView(AerixUi.title(c, lbl, 12.5f));
            meta.addView(AerixUi.body(c, pkg, 10.5f, AerixUi.SUBTLE));
            item.addView(meta, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            SwitchCompat sw = new SwitchCompat(c);
            sw.setChecked(pinMap.containsKey(pkg));
            sw.setOnCheckedChangeListener((btn, checked) -> {
                List<AerixStore.QuickApp> cur = AerixStore.loadPinnedApps(c);
                for (int i = cur.size() - 1; i >= 0; i--) {
                    if (cur.get(i).packageName.equals(pkg)) cur.remove(i);
                }
                if (checked) cur.add(new AerixStore.QuickApp(pkg, lbl, "freeform"));
                AerixStore.savePinnedApps(c, cur);
                renderContent();
            });
            item.addView(sw);
            mContent.addView(item, ilp);
        }
        mContent.addView(AerixUi.body(c,
                "Note: Freeform floating windows require system floating-window support; falls back to split-screen/normal launch.",
                10.5f, AerixUi.SUBTLE));
    }

    private void showWebsiteDialog(@Nullable AerixStore.QuickWebsite existing) {
        android.content.Context c = requireContext();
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
        LinearLayout.LayoutParams ulp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ulp.topMargin = AerixUi.dp(c, 8);
        TextView ul = AerixUi.label(c, "WEBSITE URL");
        ul.setLayoutParams(ulp);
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
                        if (isAdded()) requireActivity().runOnUiThread(this::renderContent);
                    });
                    renderContent();
                })
                .show();
    }

    private void previewWebsite(AerixStore.QuickWebsite w) {
        if (!isAdded()) return;
        ViewGroup decor = (ViewGroup) requireActivity().findViewById(android.R.id.content);
        if (decor instanceof android.widget.FrameLayout) {
            InGameOverlayController ctrl = new InGameOverlayController(requireActivity(), (android.widget.FrameLayout) decor);
            AerixStore.OverlaySettings ov = AerixStore.loadOverlaySettings(requireContext());
            ctrl.openWebsiteWindow(w, ov);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mExec.shutdownNow();
    }
}
