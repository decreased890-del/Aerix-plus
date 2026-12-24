package git.artdeell.mojo.aerix;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.compose.ui.platform.ComposeView;
import androidx.compose.ui.platform.ViewCompositionStrategy;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import git.artdeell.mojo.R;
import git.artdeell.mojo.aerix.compose.AuroraProjectVersionsBridge;
import git.artdeell.mojo.aerix.compose.AuroraVersionRow;
import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.Instances;

/**
 * Full Versions browser + Instance Multi-Select & Dependencies Installer:
 * - Sort/filter pills: ALL, RELEASE, BETA, ALPHA
 * - Tap any version -> window listing ALL instances/modpacks with checkboxes,
 *   Required Dependencies, Optional Dependencies (checkboxes), Incompatible warnings,
 *   and 3 actions: INSTALL | WITH DEPENDENCIES | WITH SELECTIONS
 */
public class ProjectVersionsFragment extends Fragment {
    public static final String TAG = "ProjectVersionsFragment";

    private static class VersionEntry {
        String id, name, versionNumber, versionType, datePublished, fileUrl, fileName;
        String gameVersions = "", loaders = "";
        List<DepEntry> deps = new ArrayList<>();
    }

    private static class DepEntry {
        String projectId, versionId, depType; // required, optional, incompatible, embedded
        String resolvedName;
    }

    private final ExecutorService mExec = Executors.newFixedThreadPool(3);
    private final List<VersionEntry> mAllVersions = new ArrayList<>();
    private String mFilterType = "all";
    private String mProjectId, mTitle, mContentType;
    private LinearLayout mListView;
    private ProgressBar mProgress;
    private Button mBtnAll, mBtnRel, mBtnBeta, mBtnAlpha;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
        Bundle a = getArguments() != null ? getArguments() : new Bundle();
        mProjectId = a.getString(ProjectDetailFragment.ARG_ID, "");
        mTitle = a.getString(ProjectDetailFragment.ARG_TITLE, "Project");
        mContentType = a.getString(ProjectDetailFragment.ARG_CONTENT_TYPE, "mod");

        AuroraProjectVersionsBridge.update(mTitle + " • Versions", true, "", new ArrayList<>());

        ComposeView cv = new ComposeView(c);
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);
        AuroraProjectVersionsBridge.bind(
                cv,
                () -> requireActivity().onBackPressed(),
                filterType -> {
                    mFilterType = filterType;
                    renderVersions();
                },
                versionId -> {
                    for (VersionEntry v : mAllVersions) {
                        if (versionId.equals(v.id)) {
                            openInstallTargetDialog(v);
                            break;
                        }
                    }
                }
        );

        fetchVersions();
        return cv;
    }

    private void fetchVersions() {
        mExec.execute(() -> {
            try {
                String raw = httpGet("https://api.modrinth.com/v2/project/" + mProjectId + "/version");
                JSONArray arr = new JSONArray(raw);
                List<VersionEntry> list = new ArrayList<>();
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject v = arr.optJSONObject(i);
                    if (v == null) continue;
                    JSONArray files = v.optJSONArray("files");
                    if (files == null || files.length() == 0) continue;
                    JSONObject primary = files.optJSONObject(0);
                    for (int k = 0; k < files.length(); k++) {
                        JSONObject f = files.optJSONObject(k);
                        if (f != null && f.optBoolean("primary", false)) { primary = f; break; }
                    }
                    if (primary == null) continue;

                    VersionEntry e = new VersionEntry();
                    e.id = v.optString("id");
                    e.name = v.optString("name", v.optString("version_number"));
                    e.versionNumber = v.optString("version_number", e.name);
                    e.versionType = v.optString("version_type", "release").toLowerCase(Locale.US);
                    String dp = v.optString("date_published", "");
                    e.datePublished = dp.length() >= 10 ? dp.substring(0, 10) : dp;
                    e.fileUrl = primary.optString("url", "");
                    e.fileName = primary.optString("filename", e.versionNumber + ".jar");
                    e.gameVersions = joinJson(v.optJSONArray("game_versions"), 3);
                    e.loaders = joinJson(v.optJSONArray("loaders"), 3);

                    JSONArray deps = v.optJSONArray("dependencies");
                    if (deps != null) {
                        for (int d = 0; d < deps.length(); d++) {
                            JSONObject dj = deps.optJSONObject(d);
                            if (dj == null) continue;
                            DepEntry de = new DepEntry();
                            de.projectId = dj.optString("project_id", "");
                            de.versionId = dj.optString("version_id", "");
                            de.depType = dj.optString("dependency_type", "optional");
                            de.resolvedName = de.projectId.isEmpty() ? de.versionId : de.projectId;
                            if (!de.projectId.isEmpty() || !de.versionId.isEmpty()) e.deps.add(de);
                        }
                    }
                    list.add(e);
                }
                if (!isAdded()) return;
                requireActivity().runOnUiThread(() -> {
                    mAllVersions.clear();
                    mAllVersions.addAll(list);
                    renderVersions();
                });
            } catch (Exception e) {
                if (isAdded()) requireActivity().runOnUiThread(() ->
                        AuroraProjectVersionsBridge.update(mTitle + " • Versions", false,
                                "Failed to load versions: " + e.getMessage(), new ArrayList<>()));
            }
        });
    }

    private void renderVersions() {
        List<AuroraVersionRow> rows = new ArrayList<>();
        for (VersionEntry v : mAllVersions) {
            if (!"all".equals(mFilterType) && !mFilterType.equals(v.versionType)) continue;
            rows.add(new AuroraVersionRow(
                    v.id,
                    v.versionNumber,
                    v.gameVersions + "  •  " + v.loaders + "  •  " + v.datePublished,
                    v.versionType
            ));
        }
        AuroraProjectVersionsBridge.update(mTitle + " • Versions", false, "", rows);
    }

    private void openInstallTargetDialog(VersionEntry version) {
        Context c = requireContext();
        List<Instance> instances;
        try {
            instances = Instances.loadAllInstances();
        } catch (Exception e) {
            instances = new ArrayList<>();
        }
        Instance selected = Instances.loadSelectedInstance();

        LinearLayout modal = new LinearLayout(c);
        modal.setOrientation(LinearLayout.VERTICAL);
        modal.setBackground(AerixUi.roundRect(0xFF16161A, AerixUi.BORDER_STRONG, AerixUi.dp(c, 18), AerixUi.dp(c, 1)));
        int p = AerixUi.dp(c, 18);
        modal.setPadding(p, p, p, p);

        AlertDialog dialog = new AlertDialog.Builder(c).setView(modal).create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        LinearLayout hdr = new LinearLayout(c);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        TextView ht = AerixUi.title(c, "SELECT INSTANCES & DEPENDENCIES", 15f);
        ht.setLetterSpacing(0.10f);
        hdr.addView(ht, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageButton x = AerixUi.iconButton(c, R.drawable.ic_aerix_close);
        x.setOnClickListener(v -> dialog.dismiss());
        hdr.addView(x);
        modal.addView(hdr);

        ScrollView sv = new ScrollView(c);
        LinearLayout content = new LinearLayout(c);
        content.setOrientation(LinearLayout.VERTICAL);
        sv.addView(content);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AerixUi.dp(c, 210));
        slp.topMargin = AerixUi.dp(c, 8);
        modal.addView(sv, slp);

        // Instances checkboxes
        content.addView(AerixUi.label(c, "INSTALL INTO INSTANCES / MODPACKS"));
        final List<CheckBox> instChecks = new ArrayList<>();
        final List<Instance> finalInstances = instances;
        if (instances.isEmpty()) {
            content.addView(AerixUi.body(c, "No instances found. Create one in Library first.", 12f, AerixUi.DANGER));
        } else {
            for (Instance inst : instances) {
                CheckBox cb = new CheckBox(c);
                String name = (inst.name == null || inst.name.isEmpty()) ? inst.versionId : inst.name;
                cb.setText(name + "  (MC " + inst.versionId + ")");
                cb.setTextColor(AerixUi.TEXT);
                cb.setTextSize(12.5f);
                boolean isSel = selected != null && selected.getGameDirectory().equals(inst.getGameDirectory())
                        && String.valueOf(selected.name).equals(String.valueOf(inst.name));
                cb.setChecked(isSel || instances.size() == 1);
                content.addView(cb);
                instChecks.add(cb);
            }
        }

        // Dependencies sections
        final List<DepEntry> requiredDeps = new ArrayList<>();
        final List<DepEntry> optionalDeps = new ArrayList<>();
        final List<DepEntry> incompatibleDeps = new ArrayList<>();
        for (DepEntry d : version.deps) {
            if ("required".equals(d.depType)) requiredDeps.add(d);
            else if ("optional".equals(d.depType)) optionalDeps.add(d);
            else if ("incompatible".equals(d.depType)) incompatibleDeps.add(d);
        }

        final Map<DepEntry, TextView> nameViews = new HashMap<>();
        final List<CheckBox> optChecks = new ArrayList<>();

        if (!requiredDeps.isEmpty()) {
            content.addView(AerixUi.label(c, "REQUIRED DEPENDENCIES"));
            for (DepEntry d : requiredDeps) {
                LinearLayout row = AerixUi.card(c, 8);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                TextView tv = AerixUi.body(c, d.resolvedName, 12f, AerixUi.TEXT);
                row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                row.addView(AerixUi.badge(c, "REQUIRED", AerixUi.OK, 0xFF132219));
                content.addView(row);
                nameViews.put(d, tv);
            }
        }

        if (!optionalDeps.isEmpty()) {
            content.addView(AerixUi.label(c, "OPTIONAL DEPENDENCIES"));
            for (DepEntry d : optionalDeps) {
                CheckBox cb = new CheckBox(c);
                cb.setText(d.resolvedName + " (optional)");
                cb.setTextColor(AerixUi.TEXT);
                cb.setTextSize(12f);
                content.addView(cb);
                optChecks.add(cb);
                nameViews.put(d, cb);
            }
        }

        if (!incompatibleDeps.isEmpty()) {
            content.addView(AerixUi.label(c, "CANNOT BE INSTALLED WITH (INCOMPATIBLE)"));
            for (DepEntry d : incompatibleDeps) {
                LinearLayout warn = new LinearLayout(c);
                warn.setOrientation(LinearLayout.HORIZONTAL);
                warn.setGravity(Gravity.CENTER_VERTICAL);
                warn.setBackground(AerixUi.roundRect(0xFF281617, AerixUi.DANGER, AerixUi.dp(c, 8), 1));
                int wp = AerixUi.dp(c, 8);
                warn.setPadding(wp, wp, wp, wp);
                TextView tv = AerixUi.body(c, "⚠ " + d.resolvedName, 12f, 0xFFFFB2AE);
                warn.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                warn.addView(AerixUi.badge(c, "INCOMPATIBLE", AerixUi.DANGER, 0xFF3A1A1C));
                LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                wlp.bottomMargin = AerixUi.dp(c, 5);
                content.addView(warn, wlp);
                nameViews.put(d, tv);
            }
        }

        // Resolve human-readable Modrinth project titles asynchronously
        if (!nameViews.isEmpty()) {
            mExec.execute(() -> {
                for (Map.Entry<DepEntry, TextView> ent : nameViews.entrySet()) {
                    DepEntry d = ent.getKey();
                    if (d.projectId == null || d.projectId.isEmpty()) continue;
                    try {
                        String raw = httpGet("https://api.modrinth.com/v2/project/" + d.projectId);
                        String t = new JSONObject(raw).optString("title", d.projectId);
                        d.resolvedName = t;
                        if (isAdded()) requireActivity().runOnUiThread(() -> {
                            if ("incompatible".equals(d.depType)) ent.getValue().setText("⚠ " + t);
                            else if ("optional".equals(d.depType)) ent.getValue().setText(t + " (optional)");
                            else ent.getValue().setText(t);
                        });
                    } catch (Exception ignored) {}
                }
            });
        }

        // 3 action buttons: INSTALL | WITH DEPENDENCIES | WITH SELECTIONS
        LinearLayout actions = new LinearLayout(c);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin = AerixUi.dp(c, 12);

        Button btnOnly = AerixUi.outlineButton(c, "INSTALL");
        Button btnWithReq = AerixUi.outlineButton(c, "WITH DEPS");
        Button btnWithSel = AerixUi.primaryButton(c, "WITH SELECTIONS");

        btnOnly.setOnClickListener(v -> runInstall(dialog, version, finalInstances, instChecks, requiredDeps, optionalDeps, optChecks, false, false));
        btnWithReq.setOnClickListener(v -> runInstall(dialog, version, finalInstances, instChecks, requiredDeps, optionalDeps, optChecks, true, false));
        btnWithSel.setOnClickListener(v -> runInstall(dialog, version, finalInstances, instChecks, requiredDeps, optionalDeps, optChecks, true, true));

        actions.addView(btnOnly, new LinearLayout.LayoutParams(0, AerixUi.dp(c, 40), 1f));
        actions.addView(AerixUi.spaceH(c, 6));
        actions.addView(btnWithReq, new LinearLayout.LayoutParams(0, AerixUi.dp(c, 40), 1f));
        actions.addView(AerixUi.spaceH(c, 6));
        actions.addView(btnWithSel, new LinearLayout.LayoutParams(0, AerixUi.dp(c, 40), 1.2f));
        modal.addView(actions, alp);

        dialog.show();
    }

    private void runInstall(AlertDialog dialog, VersionEntry mainVer,
                            List<Instance> allInst, List<CheckBox> instChecks,
                            List<DepEntry> reqDeps, List<DepEntry> optDeps, List<CheckBox> optChecks,
                            boolean includeRequired, boolean includeOptional) {
        List<Instance> targets = new ArrayList<>();
        for (int i = 0; i < allInst.size(); i++) {
            if (instChecks.get(i).isChecked()) targets.add(allInst.get(i));
        }
        if (targets.isEmpty()) {
            Toast.makeText(requireContext(), "Tick at least one instance first!", Toast.LENGTH_SHORT).show();
            return;
        }
        List<DepEntry> depsToInstall = new ArrayList<>();
        if (includeRequired) depsToInstall.addAll(reqDeps);
        if (includeOptional) {
            for (int i = 0; i < optDeps.size(); i++) {
                if (optChecks.get(i).isChecked()) depsToInstall.add(optDeps.get(i));
            }
        }
        dialog.dismiss();
        Toast.makeText(requireContext(), "Downloading " + mainVer.fileName + " to " + targets.size() + " instance(s)...", Toast.LENGTH_LONG).show();

        String folderName = "mods";
        if ("shader".equals(mContentType)) folderName = "shaderpacks";
        else if ("resourcepack".equals(mContentType)) folderName = "resourcepacks";
        else if ("world".equals(mContentType) || "datapack".equals(mContentType)) folderName = "datapacks";
        final String targetSubdir = folderName;

        mExec.execute(() -> {
            int ok = 0;
            try {
                byte[] mainBytes = httpGetBytes(mainVer.fileUrl);
                for (Instance inst : targets) {
                    File dir = new File(inst.getGameDirectory(), targetSubdir);
                    if (!dir.exists()) //noinspection ResultOfMethodCallIgnored
                        dir.mkdirs();
                    writeBytes(new File(dir, mainVer.fileName), mainBytes);
                }
                ok++;

                for (DepEntry d : depsToInstall) {
                    try {
                        String verJson = !d.versionId.isEmpty()
                                ? httpGet("https://api.modrinth.com/v2/version/" + d.versionId)
                                : null;
                        JSONObject chosen = null;
                        if (verJson != null) {
                            chosen = new JSONObject(verJson);
                        } else if (!d.projectId.isEmpty()) {
                            JSONArray arr = new JSONArray(httpGet("https://api.modrinth.com/v2/project/" + d.projectId + "/version"));
                            if (arr.length() > 0) chosen = arr.getJSONObject(0);
                        }
                        if (chosen == null) continue;
                        JSONArray files = chosen.optJSONArray("files");
                        if (files == null || files.length() == 0) continue;
                        JSONObject f = files.getJSONObject(0);
                        byte[] bytes = httpGetBytes(f.getString("url"));
                        String fn = f.getString("filename");
                        for (Instance inst : targets) {
                            File dir = new File(inst.getGameDirectory(), "mods");
                            if (!dir.exists()) //noinspection ResultOfMethodCallIgnored
                                dir.mkdirs();
                            writeBytes(new File(dir, fn), bytes);
                        }
                        ok++;
                    } catch (Exception ignored) {}
                }
            } catch (Exception e) {
                if (isAdded()) requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(), "Download failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
                return;
            }
            int finalOk = ok;
            if (isAdded()) requireActivity().runOnUiThread(() ->
                    Toast.makeText(requireContext(), "Installed " + finalOk + " file(s) into " + targets.size() + " instance(s)!", Toast.LENGTH_LONG).show());
        });
    }

    private static void writeBytes(File out, byte[] data) throws Exception {
        try (FileOutputStream fos = new FileOutputStream(out)) {
            fos.write(data);
        }
    }

    private static byte[] httpGetBytes(String url) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(45000);
        conn.setRequestProperty("User-Agent", "AERIX-Launcher");
        try (InputStream is = conn.getInputStream()) {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) != -1) bos.write(buf, 0, n);
            return bos.toByteArray();
        } finally {
            conn.disconnect();
        }
    }

    private static String httpGet(String url) throws Exception {
        return new String(httpGetBytes(url), StandardCharsets.UTF_8);
    }

    private static String joinJson(@Nullable JSONArray arr, int max) {
        if (arr == null || arr.length() == 0) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(arr.length(), max); i++) {
            if (i > 0) sb.append(", ");
            sb.append(arr.optString(i));
        }
        return sb.toString();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mExec.shutdownNow();
    }
}
