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

import git.artdeell.mojo.Tools;
import git.artdeell.mojo.aerix.compose.AuroraSkinPickerBridge;
import git.artdeell.mojo.authenticator.accounts.Account;
import git.artdeell.mojo.authenticator.accounts.Accounts;

/**
 * Aurora Console Liquid Glass 3D Skin Studio powered by Jetpack Compose + live MinecraftSkin3DView.
 */
public class SkinPickerFragment extends Fragment {
    public static final String TAG = "SkinPickerFragment";

    private MinecraftSkin3DView mPreview3d;
    private String mActiveUsername = "Steve";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
        AerixStore.ThemeSettings ts = AerixStore.loadTheme(c);
        Account acc = Accounts.getCurrent();
        if (!ts.skinUsername.isEmpty()) mActiveUsername = ts.skinUsername;
        else if (acc != null && Tools.isValidString(acc.username)) mActiveUsername = acc.username;

        mPreview3d = new MinecraftSkin3DView(c);
        mPreview3d.forceLoadSkinForUsername(mActiveUsername);
        AuroraSkinPickerBridge.setActiveUsername(mActiveUsername);

        ComposeView cv = new ComposeView(c);
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);
        AuroraSkinPickerBridge.bind(
                cv,
                mPreview3d,
                () -> requireActivity().getOnBackPressedDispatcher().onBackPressed(),
                username -> {
                    mActiveUsername = username.trim();
                    mPreview3d.forceLoadSkinForUsername(mActiveUsername);
                },
                username -> {
                    AerixStore.ThemeSettings cur = AerixStore.loadTheme(requireContext());
                    cur.skinUsername = username.trim();
                    cur.showSkinOnHome = true;
                    AerixStore.saveTheme(requireContext(), cur);
                    Toast.makeText(requireContext(), "Applied " + cur.skinUsername + " to Dashboard", Toast.LENGTH_SHORT).show();
                    requireActivity().getOnBackPressedDispatcher().onBackPressed();
                },
                () -> {
                    AerixStore.ThemeSettings cur = AerixStore.loadTheme(requireContext());
                    cur.showSkinOnHome = false;
                    AerixStore.saveTheme(requireContext(), cur);
                    Toast.makeText(requireContext(), "Dashboard character hidden", Toast.LENGTH_SHORT).show();
                    requireActivity().getOnBackPressedDispatcher().onBackPressed();
                }
        );
        return cv;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mPreview3d != null) mPreview3d.onResume();
    }

    @Override
    public void onPause() {
        if (mPreview3d != null) mPreview3d.onPause();
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        mPreview3d = null;
        super.onDestroyView();
    }
}
