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

import git.artdeell.mojo.aerix.compose.AuroraOverlaySettingsBridge;

/**
 * Aurora Console Liquid Glass Floating Overlay Studio powered by Jetpack Compose + Material 3.
 */
public class FloatingOverlaySettingsFragment extends Fragment {
    public static final String TAG = "FloatingOverlaySettingsFragment";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
        AerixStore.OverlaySettings s = AerixStore.loadOverlaySettings(c);
        AuroraOverlaySettingsBridge.load(
                s.barPosition, s.opacityPercent, s.defaultSizePercent, s.cornerRadiusDp,
                s.dockEnabled, s.autoHideIdle, s.ignoreBack, s.rememberPosition, s.showRealLogos
        );

        ComposeView cv = new ComposeView(c);
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);
        AuroraOverlaySettingsBridge.bind(
                cv,
                () -> requireActivity().onBackPressed(),
                () -> {
                    AerixStore.OverlaySettings def = new AerixStore.OverlaySettings();
                    AerixStore.saveOverlaySettings(c, def);
                    Toast.makeText(c, "Overlay settings reset", Toast.LENGTH_SHORT).show();
                    requireActivity().onBackPressed();
                },
                (pos, op, size, corner, dock, autoHide, ignoreB, remPos, realLogos) -> {
                    AerixStore.OverlaySettings ns = AerixStore.loadOverlaySettings(c);
                    ns.barPosition = pos;
                    ns.opacityPercent = op;
                    ns.defaultSizePercent = size;
                    ns.cornerRadiusDp = corner;
                    ns.dockEnabled = dock;
                    ns.autoHideIdle = autoHide;
                    ns.ignoreBack = ignoreB;
                    ns.rememberPosition = remPos;
                    ns.showRealLogos = realLogos;
                    AerixStore.saveOverlaySettings(c, ns);
                    Toast.makeText(c, "Floating overlay settings saved", Toast.LENGTH_SHORT).show();
                    requireActivity().onBackPressed();
                }
        );
        return cv;
    }
}
