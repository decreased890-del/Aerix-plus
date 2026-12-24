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

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import git.artdeell.mojo.Tools;
import git.artdeell.mojo.aerix.compose.AuroraCleanTargetItem;
import git.artdeell.mojo.aerix.compose.AuroraStorageCleanerBridge;

/**
 * Aurora Console Liquid Glass Storage Cleaner powered by Jetpack Compose + Material 3.
 */
public class StorageCleanerFragment extends Fragment {
    public static final String TAG = "StorageCleanerFragment";

    private static class CleanTarget {
        String id;
        String label;
        File dir;
        long bytes;
        boolean selected;
        CleanTarget(String id, String l, File d, boolean sel) { this.id = id; label = l; dir = d; selected = sel; }
    }

    private final List<CleanTarget> mTargets = new ArrayList<>();
    private final ExecutorService mExec = Executors.newSingleThreadExecutor();
    private long mTotalBytes = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        ComposeView cv = new ComposeView(requireContext());
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);
        AuroraStorageCleanerBridge.bind(
                cv,
                () -> requireActivity().onBackPressed(),
                this::scan,
                (id, selected) -> {
                    for (CleanTarget t : mTargets) {
                        if (id.equals(t.id)) t.selected = selected;
                    }
                    pushSnapshot();
                },
                this::performClean
        );
        scan();
        return cv;
    }

    private void scan() {
        Context c = requireContext();
        mTargets.clear();
        mTargets.add(new CleanTarget("crashes", "Old Crash Reports", new File(Tools.DIR_GAME_HOME, "crash-reports"), true));
        mTargets.add(new CleanTarget("cache", "Launcher Temp Cache", c.getCacheDir(), true));
        mTargets.add(new CleanTarget("favicons", "Cached Website Logos", AerixStore.getFaviconDir(c), false));
        mTargets.add(new CleanTarget("ai_images", "AI Generated Images (Internal Copies)", AerixStore.getAiImagesDir(c), false));
        mTargets.add(new CleanTarget("ai_chats", "AI Chat History", new File(AerixStore.getBaseDir(c), "ai_chats.json"), false));

        mExec.execute(() -> {
            long total = 0;
            for (CleanTarget t : mTargets) {
                t.bytes = AerixStore.getFolderSizeBytes(t.dir);
                total += t.bytes;
            }
            mTotalBytes = total;
            if (isAdded()) requireActivity().runOnUiThread(this::pushSnapshot);
        });
    }

    private void pushSnapshot() {
        long sel = 0;
        List<AuroraCleanTargetItem> out = new ArrayList<>(mTargets.size());
        for (CleanTarget t : mTargets) {
            if (t.selected) sel += t.bytes;
            out.add(new AuroraCleanTargetItem(t.id, t.label, AerixStore.formatSize(t.bytes), t.selected));
        }
        AuroraStorageCleanerBridge.update(
                out,
                AerixStore.formatSize(mTotalBytes) + " scanned across cleanable folders",
                "Selected: " + AerixStore.formatSize(sel)
        );
    }

    private void performClean() {
        long freed = 0;
        for (CleanTarget t : mTargets) {
            if (!t.selected) continue;
            freed += t.bytes;
            deleteRec(t.dir);
        }
        Toast.makeText(requireContext(), "Cleaned " + AerixStore.formatSize(freed), Toast.LENGTH_SHORT).show();
        scan();
    }

    private static void deleteRec(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] kids = f.listFiles();
            if (kids != null) for (File k : kids) deleteRec(k);
        } else {
            f.delete();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mExec.shutdownNow();
    }
}
