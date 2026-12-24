package git.artdeell.mojo.aerix;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.compose.ui.platform.ComposeView;
import androidx.compose.ui.platform.ViewCompositionStrategy;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import git.artdeell.mojo.aerix.compose.AuroraMacroItem;
import git.artdeell.mojo.aerix.compose.AuroraVoiceMacrosBridge;

/**
 * Aurora Console Liquid Glass Voice Macros screen powered by Jetpack Compose + Material 3.
 */
public class VoiceMacrosFragment extends Fragment {
    public static final String TAG = "VoiceMacrosFragment";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        ComposeView cv = new ComposeView(requireContext());
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);
        AuroraVoiceMacrosBridge.bind(
                cv,
                () -> requireActivity().onBackPressed(),
                (id, enabled) -> {
                    Context c = getContext();
                    if (c == null) return;
                    List<AerixStore.VoiceMacro> list = AerixStore.loadVoiceMacros(c);
                    for (AerixStore.VoiceMacro m : list) {
                        if (id.equals(m.id)) m.enabled = enabled;
                    }
                    AerixStore.saveVoiceMacros(c, list);
                    refresh();
                },
                (phrase, url) -> {
                    Context c = getContext();
                    if (c == null) return;
                    String u = url.startsWith("http") ? url : "https://" + url;
                    List<AerixStore.VoiceMacro> list = AerixStore.loadVoiceMacros(c);
                    list.add(new AerixStore.VoiceMacro(UUID.randomUUID().toString(), phrase, "open_url", u, "Open " + u, true));
                    AerixStore.saveVoiceMacros(c, list);
                    refresh();
                }
        );
        refresh();
        return cv;
    }

    private void refresh() {
        Context c = getContext();
        if (c == null) return;
        List<AerixStore.VoiceMacro> list = AerixStore.loadVoiceMacros(c);
        List<AuroraMacroItem> out = new ArrayList<>(list.size());
        for (AerixStore.VoiceMacro m : list) {
            out.add(new AuroraMacroItem(m.id, m.phrase, m.subtitle, m.enabled));
        }
        AuroraVoiceMacrosBridge.update(out);
    }
}
