package git.artdeell.mojo.fragments;

import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.compose.ui.platform.ComposeView;
import androidx.compose.ui.platform.ViewCompositionStrategy;
import androidx.fragment.app.Fragment;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import git.artdeell.mojo.MojoApplication;
import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.aerix.AerixStore;
import git.artdeell.mojo.aerix.MinecraftSkin3DView;
import git.artdeell.mojo.aerix.compose.AuroraBitmapUtils;
import git.artdeell.mojo.aerix.compose.AuroraHomeBridge;
import git.artdeell.mojo.aerix.compose.AuroraInstanceItem;
import git.artdeell.mojo.aerix.compose.AuroraState;
import git.artdeell.mojo.authenticator.accounts.Account;
import git.artdeell.mojo.authenticator.accounts.Accounts;
import git.artdeell.mojo.extra.ExtraConstants;
import git.artdeell.mojo.extra.ExtraCore;
import git.artdeell.mojo.extra.ExtraListener;
import git.artdeell.mojo.instances.DisplayInstance;
import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.InstanceIconProvider;
import git.artdeell.mojo.instances.Instances;

/**
 * Full-bleed Aurora Console Liquid Glass Dashboard powered by Jetpack Compose + Material 3.
 * Features the sculptural 3D-depth horizontal instance portal carousel and coral-gold PLAY pill.
 */
public class MainMenuFragment extends Fragment {
    public static final String TAG = "MainMenuFragment";

    private static final Pattern MC_VERSION_PATTERN = Pattern.compile("(\\d+\\.\\d+(?:\\.\\d+)?)");

    private MinecraftSkin3DView mSkin3dView;
    private Instances mCachedInstances;

    private final ExtraListener<Void> mRefreshListener = (key, value) -> {
        loadInstances();
        ExtraCore.consumeValue(key);
        return false;
    };

    public MainMenuFragment() {
        super(R.layout.fragment_launcher);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mSkin3dView = view.findViewById(R.id.hero_skin_3d);
        ComposeView composeView = view.findViewById(R.id.aurora_home_compose);
        composeView.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);

        AuroraHomeBridge.bind(
                composeView,
                index -> {
                    Instances cached = mCachedInstances;
                    if (cached == null || index < 0 || index >= cached.list.size()) return;
                    if (index != cached.selectedIndex) {
                        DisplayInstance inst = cached.list.get(index);
                        Instances.setSelectedInstance(inst);
                        loadInstancesQuiet(index);
                    }
                },
                () -> ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true),
                () -> {
                    if (!isAdded()) return;
                    Tools.swapFragment(requireActivity(), InstanceEditorFragment.class, InstanceEditorFragment.TAG, null);
                },
                () -> {
                    if (!isAdded()) return;
                    Tools.swapFragment(requireActivity(), ProfileTypeSelectFragment.class, ProfileTypeSelectFragment.TAG, null);
                }
        );

        ExtraCore.addExtraListener(ExtraConstants.REFRESH_VERSION_SPINNER, mRefreshListener);
        refreshAccountSkin();
        loadInstances();
    }

    /** Public hook kept for compatibility. */
    public void openInstancePicker(@NonNull View anchor) {
        if (!isAdded()) return;
        Tools.swapFragment(requireActivity(), LibraryFragment.class, LibraryFragment.TAG, null);
    }

    private void refreshAccountSkin() {
        if (mSkin3dView == null || getContext() == null) return;
        AerixStore.ThemeSettings ts = AerixStore.loadTheme(requireContext());
        AuroraState.syncFromStore(requireContext());

        if (!ts.showSkinOnHome) {
            mSkin3dView.setVisibility(View.GONE);
            return;
        }
        mSkin3dView.setVisibility(View.VISIBLE);
        if (ts.skinUsername != null && !ts.skinUsername.isEmpty()) {
            mSkin3dView.forceLoadSkinForUsername(ts.skinUsername);
        } else {
            Account current = Accounts.getCurrent();
            if (current != null && Tools.isValidString(current.username)) {
                mSkin3dView.loadSkinForUsername(current.username);
            }
        }
    }

    private void loadInstancesQuiet(int newSelectedIndex) {
        AuroraHomeBridge.updateSelected(newSelectedIndex);
        MojoApplication.sExecutorService.execute(() -> {
            try {
                mCachedInstances = Instances.loadDisplay();
            } catch (IOException ignored) {}
        });
    }

    private void loadInstances() {
        MojoApplication.sExecutorService.execute(() -> {
            try {
                Instances instances = Instances.loadDisplay();
                List<AuroraInstanceItem> mapped = new ArrayList<>(instances.list.size());
                for (int i = 0; i < instances.list.size(); i++) {
                    DisplayInstance d = instances.list.get(i);
                    Bitmap bmp = null;
                    if (isAdded()) {
                        try {
                            Drawable dr = InstanceIconProvider.fetchIcon(getResources(), d);
                            bmp = AuroraBitmapUtils.drawableToBitmap(dr, 320);
                        } catch (Exception ignored) {}
                    }
                    mapped.add(new AuroraInstanceItem(
                            i,
                            displayName(d),
                            formatVersionBadge(d.versionId),
                            formatLastPlayed(d.getLastActivityTimestamp()),
                            bmp
                    ));
                }
                int sel = instances.selectedIndex >= 0 && instances.selectedIndex < mapped.size()
                        ? instances.selectedIndex : 0;
                Tools.runOnUiThread(() -> {
                    if (!isAdded()) return;
                    mCachedInstances = instances;
                    AuroraHomeBridge.updateData(mapped, sel);
                });
            } catch (IOException e) {
                Tools.runOnUiThread(() -> {
                    if (!isAdded()) return;
                    mCachedInstances = null;
                    AuroraHomeBridge.updateData(new ArrayList<>(), 0);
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
        if (raw == null) return getString(R.string.aerix_version_not_set);
        if (Instance.VERSION_LATEST_RELEASE.equalsIgnoreCase(raw)) {
            return getString(R.string.profiles_latest_release);
        }
        if (Instance.VERSION_LATEST_SNAPSHOT.equalsIgnoreCase(raw)) {
            return getString(R.string.profiles_latest_snapshot);
        }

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

    private String formatLastPlayed(long timestampMs) {
        if (timestampMs <= 0L) return "Ready to play";
        long diffMs = System.currentTimeMillis() - timestampMs;
        if (diffMs < 0) return "Played today";
        long days = TimeUnit.MILLISECONDS.toDays(diffMs);
        if (days <= 0) return "Played today";
        if (days == 1) return "Played yesterday";
        if (days <= 365) return days + "d ago";
        return "Ready to play";
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mSkin3dView != null && mSkin3dView.getVisibility() == View.VISIBLE) {
            mSkin3dView.onResume();
        }
        refreshAccountSkin();
        loadInstances();
    }

    @Override
    public void onPause() {
        if (mSkin3dView != null) mSkin3dView.onPause();
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        ExtraCore.removeExtraListenerFromValue(ExtraConstants.REFRESH_VERSION_SPINNER, mRefreshListener);
        mSkin3dView = null;
        super.onDestroyView();
    }
}
