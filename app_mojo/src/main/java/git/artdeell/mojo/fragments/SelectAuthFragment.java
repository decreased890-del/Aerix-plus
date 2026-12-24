package git.artdeell.mojo.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.compose.ui.platform.ComposeView;
import androidx.compose.ui.platform.ViewCompositionStrategy;
import androidx.fragment.app.Fragment;

import com.kdt.mcgui.ProgressLayout;

import git.artdeell.mojo.Tools;
import git.artdeell.mojo.aerix.compose.AuroraAuthSelectBridge;

/**
 * Aurora Console Liquid Glass Authentication Selector powered by Jetpack Compose + Material 3.
 */
public class SelectAuthFragment extends Fragment {
    public static final String TAG = "AUTH_SELECT_FRAGMENT";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        ComposeView cv = new ComposeView(requireContext());
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);
        AuroraAuthSelectBridge.bind(
                cv,
                () -> launchAuthFragment(MicrosoftLoginFragment.class, MicrosoftLoginFragment.TAG),
                () -> launchAuthFragment(ElyByLoginFragment.class, ElyByLoginFragment.TAG),
                () -> launchAuthFragment(LocalLoginFragment.class, LocalLoginFragment.TAG),
                () -> requireActivity().onBackPressed()
        );
        return cv;
    }

    private void launchAuthFragment(Class<? extends Fragment> fragmentClass, String fragmentTag) {
        if (!ProgressLayout.ensureNoOngoingTasks(requireContext(), ProgressLayout.AUTHENTICATE)) return;
        Tools.swapFragment(requireActivity(), fragmentClass, fragmentTag, null);
    }
}
