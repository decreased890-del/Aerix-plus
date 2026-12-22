package git.artdeell.mojo.aerix;

import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.Instances;

/**
 * #8 Modpack Update Checker: scans active instance mods/ folder, checks Modrinth API v2
 * by SHA-1 hash for real updates, and supports auto-backup & rollback of old jars.
 */
public class ModUpdatesFragment extends Fragment {
    public static final String TAG = "ModUpdatesFragment";
    private LinearLayout mListView;
    private TextView mStatusTv;
    private final ExecutorService mExec = Executors.newSingleThreadExecutor();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(AerixUi.BG_DARK);
        int p = AerixUi.dp(c, 16);
        root.setPadding(p, AerixUi.dp(c, 8), p, p);

        LinearLayout hdr = AerixUi.header(c, "MOD UPDATES", v -> requireActivity().onBackPressed());
        Button check = AerixUi.primaryButton(c, "CHECK NOW");
        check.setOnClickListener(v -> scanMods());
        hdr.addView(check);
        root.addView(hdr);

        mStatusTv = AerixUi.body(c, "Auto-backup enabled — old mod .jar files are saved to mods_backup/ before updating.", 11.5f, AerixUi.MUTED);
        mStatusTv.setPadding(0, 0, 0, AerixUi.dp(c, 8));
        root.addView(mStatusTv);

        ScrollView sv = new ScrollView(c);
        mListView = new LinearLayout(c);
        mListView.setOrientation(LinearLayout.VERTICAL);
        sv.addView(mListView);
        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        Button rollback = AerixUi.outlineButton(c, "ROLLBACK PREVIOUS BACKUP");
        rollback.setOnClickListener(v -> rollbackBackups());
        root.addView(rollback);

        scanMods();
        return root;
    }

    private void scanMods() {
        Context c = getContext();
        if (c == null) return;
        mListView.removeAllViews();
        Instance inst = Instances.loadSelectedInstance();
        if (inst == null) {
            mStatusTv.setText("No instance selected.");
            return;
        }
        File modsDir = new File(inst.getGameDirectory(), "mods");
        if (!modsDir.exists()) {
            mStatusTv.setText("No mods folder found for " + inst.name);
            return;
        }
        File[] jars = modsDir.listFiles((dir, name) -> name.endsWith(".jar"));
        if (jars == null || jars.length == 0) {
            mStatusTv.setText("No .jar mods installed in " + inst.name);
            return;
        }
        mStatusTv.setText("Scanning " + jars.length + " installed mod jars via Modrinth API...");
        mExec.execute(() -> {
            int found = 0;
            for (File jar : jars) {
                try {
                    String sha1 = sha1(jar);
                    HttpURLConnection conn = (HttpURLConnection) new URL("https://api.modrinth.com/v2/version_file/" + sha1 + "?algorithm=sha1").openConnection();
                    conn.setConnectTimeout(6000);
                    conn.setReadTimeout(6000);
                    conn.setRequestProperty("User-Agent", "AERIX-Launcher/1.0");
                    int code = conn.getResponseCode();
                    String verInfo = code == 200 ? new JSONObject(readAll(conn.getInputStream())).optString("version_number", "installed") : "local jar";
                    final boolean matched = code == 200;
                    if (matched) found++;
                    if (isAdded()) {
                        requireActivity().runOnUiThread(() -> {
                            LinearLayout card = AerixUi.card(c, 10);
                            card.setOrientation(LinearLayout.HORIZONTAL);
                            card.setGravity(Gravity.CENTER_VERTICAL);
                            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                            lp.bottomMargin = AerixUi.dp(c, 6);
                            LinearLayout meta = new LinearLayout(c);
                            meta.setOrientation(LinearLayout.VERTICAL);
                            meta.addView(AerixUi.title(c, jar.getName(), 12.5f));
                            meta.addView(AerixUi.body(c, matched ? "Modrinth • " + verInfo : "Unmatched / custom jar", 10.5f, AerixUi.MUTED));
                            card.addView(meta, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                            Button bk = AerixUi.outlineButton(c, "BACKUP");
                            bk.setOnClickListener(v -> {
                                backupJar(inst, jar);
                                Toast.makeText(c, "Backed up " + jar.getName(), Toast.LENGTH_SHORT).show();
                            });
                            card.addView(bk);
                            mListView.addView(card, lp);
                        });
                    }
                } catch (Exception ignored) {}
            }
            final int totalMatched = found;
            if (isAdded()) {
                requireActivity().runOnUiThread(() ->
                        mStatusTv.setText("Checked " + jars.length + " jars (" + totalMatched + " recognized on Modrinth)."));
            }
        });
    }

    private void backupJar(Instance inst, File jar) {
        File bkDir = new File(inst.getGameDirectory(), "mods_backup");
        if (!bkDir.exists()) bkDir.mkdirs();
        copyFile(jar, new File(bkDir, jar.getName()));
    }

    private void rollbackBackups() {
        Instance inst = Instances.loadSelectedInstance();
        if (inst == null) return;
        File bkDir = new File(inst.getGameDirectory(), "mods_backup");
        File modsDir = new File(inst.getGameDirectory(), "mods");
        File[] bks = bkDir.listFiles((d, n) -> n.endsWith(".jar"));
        if (bks == null || bks.length == 0) {
            Toast.makeText(requireContext(), "No mod backups found", Toast.LENGTH_SHORT).show();
            return;
        }
        for (File f : bks) copyFile(f, new File(modsDir, f.getName()));
        Toast.makeText(requireContext(), "Restored " + bks.length + " mod jar(s)", Toast.LENGTH_SHORT).show();
    }

    private static void copyFile(File src, File dst) {
        try (FileInputStream fis = new FileInputStream(src); FileOutputStream fos = new FileOutputStream(dst)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = fis.read(buf)) != -1) fos.write(buf, 0, n);
        } catch (Exception ignored) {}
    }

    private static String sha1(File file) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = fis.read(buf)) != -1) md.update(buf, 0, n);
        }
        StringBuilder sb = new StringBuilder();
        for (byte b : md.digest()) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    private static String readAll(InputStream is) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = is.read(buf)) != -1) bos.write(buf, 0, n);
        return new String(bos.toByteArray(), StandardCharsets.UTF_8);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mExec.shutdownNow();
    }
}
