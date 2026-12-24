package git.artdeell.mojo.aerix;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.compose.ui.platform.ComposeView;
import androidx.compose.ui.platform.ViewCompositionStrategy;
import androidx.fragment.app.Fragment;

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
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import git.artdeell.mojo.aerix.compose.AuroraModUpdateItem;
import git.artdeell.mojo.aerix.compose.AuroraModUpdatesBridge;
import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.Instances;

/**
 * Aurora Console Liquid Glass Mod Updates checker powered by Jetpack Compose + Material 3.
 */
public class ModUpdatesFragment extends Fragment {
    public static final String TAG = "ModUpdatesFragment";
    private final ExecutorService mExec = Executors.newSingleThreadExecutor();
    private final List<AuroraModUpdateItem> mItems = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        ComposeView cv = new ComposeView(requireContext());
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);
        AuroraModUpdatesBridge.bind(
                cv,
                () -> requireActivity().onBackPressed(),
                this::scanMods,
                this::rollbackBackups,
                fileName -> {
                    Instance inst = Instances.loadSelectedInstance();
                    if (inst == null) return;
                    File jar = new File(new File(inst.getGameDirectory(), "mods"), fileName);
                    if (jar.isFile()) {
                        backupJar(inst, jar);
                        Toast.makeText(requireContext(), "Backed up " + fileName, Toast.LENGTH_SHORT).show();
                    }
                }
        );
        scanMods();
        return cv;
    }

    private void scanMods() {
        mItems.clear();
        AuroraModUpdatesBridge.updateList(new ArrayList<>());
        Instance inst = Instances.loadSelectedInstance();
        if (inst == null) {
            AuroraModUpdatesBridge.updateStatus("No instance selected.");
            return;
        }
        File modsDir = new File(inst.getGameDirectory(), "mods");
        if (!modsDir.exists()) {
            AuroraModUpdatesBridge.updateStatus("No mods folder found for " + inst.name);
            return;
        }
        File[] jars = modsDir.listFiles((dir, name) -> name.endsWith(".jar"));
        if (jars == null || jars.length == 0) {
            AuroraModUpdatesBridge.updateStatus("No .jar mods installed in " + inst.name);
            return;
        }
        AuroraModUpdatesBridge.updateStatus("Scanning " + jars.length + " installed mod jars via Modrinth API...");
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
                    boolean matched = code == 200;
                    if (matched) found++;
                    final AuroraModUpdateItem item = new AuroraModUpdateItem(
                            jar.getName(),
                            matched ? "Modrinth • " + verInfo : "Unmatched / custom jar",
                            matched
                    );
                    if (isAdded()) {
                        requireActivity().runOnUiThread(() -> {
                            mItems.add(item);
                            AuroraModUpdatesBridge.updateList(new ArrayList<>(mItems));
                        });
                    }
                } catch (Exception ignored) {}
            }
            final int totalMatched = found;
            if (isAdded()) {
                requireActivity().runOnUiThread(() ->
                        AuroraModUpdatesBridge.updateStatus("Checked " + jars.length + " jars (" + totalMatched + " recognized on Modrinth)."));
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
