package git.artdeell.mojo.fragments;

import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.compose.ui.platform.ComposeView;
import androidx.compose.ui.platform.ViewCompositionStrategy;
import androidx.fragment.app.Fragment;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import git.artdeell.mojo.MojoApplication;
import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.aerix.compose.AuroraBitmapUtils;
import git.artdeell.mojo.aerix.compose.AuroraLibraryBridge;
import git.artdeell.mojo.aerix.compose.AuroraLibraryCardItem;
import git.artdeell.mojo.extra.ExtraConstants;
import git.artdeell.mojo.extra.ExtraCore;
import git.artdeell.mojo.instances.DisplayInstance;
import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.InstanceIconProvider;
import git.artdeell.mojo.instances.Instances;

/**
 * Aurora Console Liquid Glass Library screen powered by Jetpack Compose + Material 3.
 */
public class LibraryFragment extends Fragment {
    public static final String TAG = "AERIX_LIBRARY_FRAGMENT";
    private static final Pattern MC_VERSION_PATTERN = Pattern.compile("(\\d+\\.\\d+(?:\\.\\d+)?)");

    private Instances mCachedInstances;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        ComposeView cv = new ComposeView(requireContext());
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);
        AuroraLibraryBridge.bind(
                cv,
                () -> {
                    if (!isAdded()) return;
                    Tools.swapFragment(requireActivity(), ProfileTypeSelectFragment.class, ProfileTypeSelectFragment.TAG, null);
                },
                itemId -> {
                    DisplayInstance d = findById(itemId);
                    if (d != null) {
                        Instances.setSelectedInstance(d);
                        ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true);
                    }
                },
                itemId -> {
                    if (!isAdded()) return;
                    DisplayInstance d = findById(itemId);
                    if (d != null) {
                        Instances.setSelectedInstance(d);
                    }
                    Tools.swapFragment(requireActivity(), InstanceEditorFragment.class, InstanceEditorFragment.TAG, null);
                }
        );
        return cv;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadInstances();
    }

    private @Nullable DisplayInstance findById(String id) {
        Instances inst = mCachedInstances;
        if (inst == null || id == null) return null;
        try {
            int idx = Integer.parseInt(id);
            if (idx >= 0 && idx < inst.list.size()) return inst.list.get(idx);
        } catch (NumberFormatException ignored) {}
        return null;
    }

    private void loadInstances() {
        MojoApplication.sExecutorService.execute(() -> {
            try {
                Instances instances = Instances.loadDisplay();
                List<AuroraLibraryCardItem> cards = new ArrayList<>(instances.list.size());
                for (int i = 0; i < instances.list.size(); i++) {
                    DisplayInstance d = instances.list.get(i);
                    Bitmap bmp = null;
                    if (isAdded()) {
                        try {
                            Drawable dr = InstanceIconProvider.fetchIcon(getResources(), d);
                            bmp = AuroraBitmapUtils.drawableToBitmap(dr, 320);
                        } catch (Exception ignored) {}
                    }
                    long lastTs = d.getLastActivityTimestamp();
                    String meta = lastTs > 0L
                            ? DateUtils.getRelativeTimeSpanString(lastTs, System.currentTimeMillis(), DateUtils.DAY_IN_MILLIS).toString()
                            : "Ready";
                    cards.add(new AuroraLibraryCardItem(
                            String.valueOf(i),
                            displayName(d),
                            formatVersionBadge(d.versionId),
                            meta,
                            i == instances.selectedIndex,
                            bmp
                    ));
                }
                Tools.runOnUiThread(() -> {
                    if (!isAdded()) return;
                    mCachedInstances = instances;
                    AuroraLibraryBridge.updateData(cards);
                });
            } catch (IOException e) {
                Tools.runOnUiThread(() -> {
                    if (!isAdded()) return;
                    mCachedInstances = null;
                    AuroraLibraryBridge.updateData(new ArrayList<>());
                });
            }
        });
    }

    private String displayName(DisplayInstance instance) {
        String name = Tools.validOrNullString(instance.name);
        if (name != null) return name;
        String version = Tools.validOrNullString(instance.versionId);
        if (Instance.VERSION_LATEST_RELEASE.equalsIgnoreCase(version)) {
            return getString(R.string.profiles_latest_release);
        }
        if (Instance.VERSION_LATEST_SNAPSHOT.equalsIgnoreCase(version)) {
            return getString(R.string.profiles_latest_snapshot);
        }
        return version != null ? version : getString(R.string.aerix_instance_default);
    }

    private String formatVersionBadge(@Nullable String versionId) {
        String raw = Tools.validOrNullString(versionId);
        if (raw == null) return "Not set";
        String lower = raw.toLowerCase(Locale.ROOT);
        Matcher mcMatcher = MC_VERSION_PATTERN.matcher(raw);
        String mcVer = mcMatcher.find() ? mcMatcher.group(1) : null;
        if (lower.contains("neoforge")) return mcVer != null ? "NeoForge " + mcVer : raw;
        if (lower.contains("fabric")) return mcVer != null ? "Fabric " + mcVer : raw;
        if (lower.contains("quilt")) return mcVer != null ? "Quilt " + mcVer : raw;
        if (lower.contains("forge")) return mcVer != null ? "Forge " + mcVer : raw;
        if (lower.contains("optifine")) return mcVer != null ? "OptiFine " + mcVer : raw;
        if (raw.matches("\\d+\\.\\d+(?:\\.\\d+)?")) return "Vanilla " + raw;
        return raw;
    }
}
