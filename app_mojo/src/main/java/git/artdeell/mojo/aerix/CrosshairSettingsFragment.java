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

import git.artdeell.mojo.aerix.compose.AuroraCrosshairBridge;

/**
 * Aurora Console Liquid Glass Crosshair Studio powered by Jetpack Compose + Material 3.
 */
public class CrosshairSettingsFragment extends Fragment {
    public static final String TAG = "CrosshairSettingsFragment";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
        AerixStore.CrosshairSettings s = AerixStore.loadCrosshairSettings(c);
        AuroraCrosshairBridge.load(
                s.enabled, s.shape, s.sizePx, s.thicknessPx, s.gapPx, s.opacityPercent, s.color, s.outline, s.hideInMenus
        );

        ComposeView cv = new ComposeView(c);
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);
        AuroraCrosshairBridge.bind(
                cv,
                () -> requireActivity().onBackPressed(),
                (enabled, shape, sizePx, thicknessPx, gapPx, opacityPct, colorArgb, outline, hideInMenus) -> {
                    AerixStore.CrosshairSettings ns = AerixStore.loadCrosshairSettings(c);
                    ns.enabled = enabled;
                    ns.shape = shape;
                    ns.sizePx = sizePx;
                    ns.thicknessPx = thicknessPx;
                    ns.gapPx = gapPx;
                    ns.opacityPercent = opacityPct;
                    ns.color = colorArgb;
                    ns.outline = outline;
                    ns.hideInMenus = hideInMenus;
                    AerixStore.saveCrosshairSettings(c, ns);
                    Toast.makeText(c, "Crosshair saved", Toast.LENGTH_SHORT).show();
                }
        );
        return cv;
    }
}
