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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import git.artdeell.mojo.aerix.compose.AuroraServerItem;
import git.artdeell.mojo.aerix.compose.AuroraServersBridge;
import git.artdeell.mojo.extra.ExtraConstants;
import git.artdeell.mojo.extra.ExtraCore;

/**
 * Aurora Console Liquid Glass Live Servers screen powered by Jetpack Compose + Material 3.
 */
public class ServersFragment extends Fragment {
    public static final String TAG = "ServersFragment";
    private final ExecutorService mExec = Executors.newFixedThreadPool(3);
    private final Map<String, MinecraftServerPinger.PingResult> mCache = new HashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        ComposeView cv = new ComposeView(requireContext());
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);

        AuroraServersBridge.bind(
                cv,
                () -> {
                    mCache.clear();
                    refresh(true);
                },
                (name, address, port) -> {
                    Context c = getContext();
                    if (c == null) return;
                    List<AerixStore.SavedServer> list = AerixStore.loadServers(c);
                    String cleanAddr = address.trim();
                    int cleanPort = port > 0 ? port : 25565;
                    if (cleanAddr.contains(":")) {
                        String[] parts = cleanAddr.split(":");
                        cleanAddr = parts[0].trim();
                        if (parts.length > 1) {
                            try { cleanPort = Integer.parseInt(parts[1].trim()); } catch (Exception ignored) {}
                        }
                    }
                    list.add(new AerixStore.SavedServer(UUID.randomUUID().toString(), name, cleanAddr, cleanPort, true));
                    AerixStore.saveServers(c, list);
                    refresh(true);
                },
                id -> {
                    Context c = getContext();
                    if (c == null) return;
                    Toast.makeText(c, "Launching selected instance...", Toast.LENGTH_SHORT).show();
                    ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true);
                },
                id -> {
                    Context c = getContext();
                    if (c == null) return;
                    List<AerixStore.SavedServer> list = AerixStore.loadServers(c);
                    for (int i = list.size() - 1; i >= 0; i--) {
                        if (id.equals(list.get(i).id)) list.remove(i);
                    }
                    AerixStore.saveServers(c, list);
                    mCache.remove(id);
                    refresh(false);
                },
                (id, enabled) -> {
                    Context c = getContext();
                    if (c == null) return;
                    List<AerixStore.SavedServer> list = AerixStore.loadServers(c);
                    for (AerixStore.SavedServer s : list) {
                        if (id.equals(s.id)) s.autoReconnect = enabled;
                    }
                    AerixStore.saveServers(c, list);
                    refresh(false);
                }
        );

        refresh(true);
        return cv;
    }

    private void refresh(boolean triggerPings) {
        Context c = getContext();
        if (c == null) return;
        List<AerixStore.SavedServer> saved = AerixStore.loadServers(c);
        pushSnapshot(saved);

        if (triggerPings) {
            for (AerixStore.SavedServer s : saved) {
                if (mCache.containsKey(s.id)) continue;
                mExec.execute(() -> {
                    MinecraftServerPinger.PingResult pr = MinecraftServerPinger.ping(s.address, s.port);
                    mCache.put(s.id, pr);
                    if (!isAdded()) return;
                    requireActivity().runOnUiThread(() -> {
                        Context ctx = getContext();
                        if (ctx != null) pushSnapshot(AerixStore.loadServers(ctx));
                    });
                });
            }
        }
    }

    private void pushSnapshot(List<AerixStore.SavedServer> saved) {
        List<AuroraServerItem> out = new ArrayList<>(saved.size());
        for (AerixStore.SavedServer s : saved) {
            MinecraftServerPinger.PingResult pr = mCache.get(s.id);
            out.add(new AuroraServerItem(
                    s.id,
                    s.name,
                    s.address,
                    s.port,
                    s.autoReconnect,
                    pr != null,
                    pr != null && pr.online,
                    pr != null ? (int) pr.latencyMs : 0,
                    pr != null ? pr.playersOnline : 0,
                    pr != null ? pr.playersMax : 0,
                    pr != null && pr.versionName != null ? pr.versionName : "",
                    pr != null && pr.motd != null ? pr.motd : "",
                    pr != null && pr.favicon != null ? pr.favicon : AerixStore.createMonogramBitmap(s.name, 96)
            ));
        }
        AuroraServersBridge.updateServers(out);
    }

    @Override
    public void onDestroy() {
        mExec.shutdownNow();
        super.onDestroy();
    }
}
