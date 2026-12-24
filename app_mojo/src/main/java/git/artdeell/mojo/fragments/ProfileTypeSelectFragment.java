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

import java.io.IOException;

import git.artdeell.mojo.Tools;
import git.artdeell.mojo.aerix.compose.AuroraProfileTypeBridge;
import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.Instances;

/**
 * Aurora Console Liquid Glass New Instance / Loader picker powered by Jetpack Compose + Material 3.
 */
public class ProfileTypeSelectFragment extends Fragment {
    public static final String TAG = "ProfileTypeSelectFragment";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        ComposeView cv = new ComposeView(requireContext());
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);
        AuroraProfileTypeBridge.bind(cv, key -> {
            switch (key) {
                case "vanilla":
                    try {
                        Instance instance = Instances.createDefaultInstance();
                        Instances.setSelectedInstance(instance);
                        Tools.swapFragment(requireActivity(), InstanceEditorFragment.class,
                                InstanceEditorFragment.TAG, new Bundle(1));
                    } catch (IOException e) {
                        Tools.showError(requireContext(), e);
                    }
                    break;
                case "optifine":
                    Tools.swapFragment(requireActivity(), OptiFineInstallFragment.class, OptiFineInstallFragment.TAG, null);
                    break;
                case "fabric":
                    Tools.swapFragment(requireActivity(), FabricInstallFragment.class, FabricInstallFragment.TAG, null);
                    break;
                case "forge":
                    Tools.swapFragment(requireActivity(), ForgeInstallFragment.class, ForgeInstallFragment.TAG, null);
                    break;
                case "modpack":
                    Tools.swapFragment(requireActivity(), SearchModFragment.class, SearchModFragment.TAG, null);
                    break;
                case "quilt":
                    Tools.swapFragment(requireActivity(), QuiltInstallFragment.class, QuiltInstallFragment.TAG, null);
                    break;
                case "bta":
                    Tools.swapFragment(requireActivity(), BTAInstallFragment.class, BTAInstallFragment.TAG, null);
                    break;
                case "neoforge":
                    Tools.swapFragment(requireActivity(), NeoforgeInstallFragment.class, NeoforgeInstallFragment.TAG, null);
                    break;
                case "legacy_fabric":
                    Tools.swapFragment(requireActivity(), LegacyFabricInstallFragment.class, LegacyFabricInstallFragment.TAG, null);
                    break;
            }
        }, () -> requireActivity().onBackPressed());
        return cv;
    }
}
