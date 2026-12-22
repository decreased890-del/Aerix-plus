package git.artdeell.mojo.aerix;

import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import git.artdeell.mojo.Tools;

/**
 * #10 Storage Cleaner & Cache Optimizer: real folder scan and safe selective deletion.
 */
public class StorageCleanerFragment extends Fragment {
    public static final String TAG = "StorageCleanerFragment";

    private static class CleanTarget {
        String label;
        File dir;
        long bytes;
        boolean selected;
        CleanTarget(String l, File d, boolean sel) { label = l; dir = d; selected = sel; }
    }

    private LinearLayout mList;
    private TextView mTotalTv, mSelTv;
    private final List<CleanTarget> mTargets = new ArrayList<>();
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

        LinearLayout hdr = AerixUi.header(c, "STORAGE CLEANER", v -> requireActivity().onBackPressed());
        Button rescan = AerixUi.outlineButton(c, "RESCAN");
        rescan.setOnClickListener(v -> scan());
        hdr.addView(rescan);
        root.addView(hdr);

        mTotalTv = AerixUi.title(c, "Scanning launcher storage...", 18f);
        root.addView(mTotalTv);

        ScrollView sv = new ScrollView(c);
        mList = new LinearLayout(c);
        mList.setOrientation(LinearLayout.VERTICAL);
        sv.addView(mList);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        slp.topMargin = AerixUi.dp(c, 10);
        root.addView(sv, slp);

        LinearLayout foot = new LinearLayout(c);
        foot.setOrientation(LinearLayout.HORIZONTAL);
        foot.setGravity(Gravity.CENTER_VERTICAL);
        mSelTv = AerixUi.body(c, "Selected: 0 B", 12.5f, AerixUi.MUTED);
        foot.addView(mSelTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Button clean = AerixUi.primaryButton(c, "CLEAN NOW");
        clean.setOnClickListener(v -> performClean());
        foot.addView(clean);
        root.addView(foot);

        scan();
        return root;
    }

    private void scan() {
        Context c = requireContext();
        mTargets.clear();
        mTargets.add(new CleanTarget("Old Crash Reports", new File(Tools.DIR_GAME_HOME, "crash-reports"), true));
        mTargets.add(new CleanTarget("Launcher Temp Cache", c.getCacheDir(), true));
        mTargets.add(new CleanTarget("Cached Website Logos", AerixStore.getFaviconDir(c), false));
        mTargets.add(new CleanTarget("AI Generated Images (Internal Copies)", AerixStore.getAiImagesDir(c), false));
        mTargets.add(new CleanTarget("AI Chat History", new File(AerixStore.getBaseDir(c), "ai_chats.json"), false));

        mExec.execute(() -> {
            long total = 0;
            for (CleanTarget t : mTargets) {
                t.bytes = AerixStore.getFolderSizeBytes(t.dir);
                total += t.bytes;
            }
            final long totalFinal = total;
            if (isAdded()) requireActivity().runOnUiThread(() -> {
                mTotalTv.setText(AerixStore.formatSize(totalFinal) + " scanned across cleanable folders");
                renderList();
            });
        });
    }

    private void renderList() {
        Context c = getContext();
        if (c == null) return;
        mList.removeAllViews();
        for (CleanTarget t : mTargets) {
            LinearLayout card = AerixUi.card(c, 10);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = AerixUi.dp(c, 6);
            CheckBox cb = new CheckBox(c);
            cb.setChecked(t.selected);
            cb.setText(t.label);
            cb.setTextColor(AerixUi.TEXT);
            cb.setOnCheckedChangeListener((b, ch) -> { t.selected = ch; updateSelected(); });
            card.addView(cb, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            card.addView(AerixUi.body(c, AerixStore.formatSize(t.bytes), 12f, AerixUi.CREAM));
            mList.addView(card, lp);
        }
        updateSelected();
    }

    private void updateSelected() {
        long sum = 0;
        for (CleanTarget t : mTargets) if (t.selected) sum += t.bytes;
        mSelTv.setText("Selected: " + AerixStore.formatSize(sum));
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
