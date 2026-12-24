package git.artdeell.mojo.aerix;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.compose.ui.platform.ComposeView;
import androidx.compose.ui.platform.ViewCompositionStrategy;
import androidx.fragment.app.Fragment;

import git.artdeell.mojo.Tools;
import git.artdeell.mojo.aerix.compose.AuroraHubBridge;

/**
 * AERIX Tools Hub powered by Jetpack Compose + Material 3 Liquid Glass (Aurora Console).
 */
public class AerixHubFragment extends Fragment {
    public static final String TAG = "AerixHubFragment";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        ComposeView cv = new ComposeView(requireContext());
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);
        AuroraHubBridge.bind(cv, toolId -> {
            if (!isAdded()) return;
            switch (toolId) {
                case "stats":
                    Tools.swapFragment(requireActivity(), PlaytimeStatsFragment.class, PlaytimeStatsFragment.TAG, null);
                    break;
                case "updates":
                    Tools.swapFragment(requireActivity(), ModUpdatesFragment.class, ModUpdatesFragment.TAG, null);
                    break;
                case "cleaner":
                    Tools.swapFragment(requireActivity(), StorageCleanerFragment.class, StorageCleanerFragment.TAG, null);
                    break;
                case "crosshair":
                    Tools.swapFragment(requireActivity(), CrosshairSettingsFragment.class, CrosshairSettingsFragment.TAG, null);
                    break;
                case "overlay":
                    Tools.swapFragment(requireActivity(), FloatingOverlaySettingsFragment.class, FloatingOverlaySettingsFragment.TAG, null);
                    break;
                case "controls":
                    Tools.swapFragment(requireActivity(), ControlMarketplaceFragment.class, ControlMarketplaceFragment.TAG, null);
                    break;
                case "macros":
                    Tools.swapFragment(requireActivity(), VoiceMacrosFragment.class, VoiceMacrosFragment.TAG, null);
                    break;
                case "quickapps":
                    Tools.swapFragment(requireActivity(), QuickAppsFragment.class, QuickAppsFragment.TAG, null);
                    break;
                case "ai_settings":
                    Tools.swapFragment(requireActivity(), AerixAiSettingsFragment.class, AerixAiSettingsFragment.TAG, null);
                    break;
            }
        });
        return cv;
    }
}
