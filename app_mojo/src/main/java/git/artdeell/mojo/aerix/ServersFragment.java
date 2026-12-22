package git.artdeell.mojo.aerix;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import git.artdeell.mojo.extra.ExtraConstants;
import git.artdeell.mojo.extra.ExtraCore;

/**
 * #7 Live Server Status & Auto-Reconnect screen using real TCP Minecraft SLP pings.
 */
public class ServersFragment extends Fragment {
    public static final String TAG = "ServersFragment";
    private LinearLayout mListView;
    private final ExecutorService mExec = Executors.newFixedThreadPool(3);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(AerixUi.BG_DARK);
        int p = AerixUi.dp(c, 16);
        root.setPadding(p, AerixUi.dp(c, 8), p, p);

        LinearLayout hdr = AerixUi.header(c, "SERVERS", null);
        Button refresh = AerixUi.outlineButton(c, "PING ALL");
        refresh.setOnClickListener(v -> render());
        hdr.addView(refresh);
        hdr.addView(AerixUi.spaceH(c, 8));
        Button add = AerixUi.primaryButton(c, "+ ADD SERVER");
        add.setOnClickListener(v -> showAddServerDialog());
        hdr.addView(add);
        root.addView(hdr);

        ScrollView sv = new ScrollView(c);
        mListView = new LinearLayout(c);
        mListView.setOrientation(LinearLayout.VERTICAL);
        sv.addView(mListView);
        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        render();
        return root;
    }

    private void render() {
        Context c = getContext();
        if (c == null || mListView == null) return;
        mListView.removeAllViews();
        List<AerixStore.SavedServer> servers = AerixStore.loadServers(c);

        for (AerixStore.SavedServer s : servers) {
            LinearLayout card = AerixUi.card(c, 12);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = AerixUi.dp(c, 8);

            LinearLayout info = new LinearLayout(c);
            info.setOrientation(LinearLayout.VERTICAL);
            info.addView(AerixUi.title(c, s.name, 14f));
            TextView statusTv = AerixUi.body(c, "Pinging " + s.address + ":" + s.port + "...", 11.5f, AerixUi.MUTED);
            TextView motdTv = AerixUi.body(c, "", 11f, AerixUi.SUBTLE);
            info.addView(statusTv);
            info.addView(motdTv);
            card.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView pingBadge = AerixUi.badge(c, "…", AerixUi.MUTED, AerixUi.CARD_ALT);
            card.addView(pingBadge);
            card.addView(AerixUi.spaceH(c, 8));

            SwitchCompat auto = new SwitchCompat(c);
            auto.setChecked(s.autoReconnect);
            auto.setText("Auto ");
            auto.setTextColor(AerixUi.MUTED);
            auto.setTextSize(10f);
            auto.setOnCheckedChangeListener((b, ch) -> { s.autoReconnect = ch; AerixStore.saveServers(c, servers); });
            card.addView(auto);
            card.addView(AerixUi.spaceH(c, 8));

            Button join = AerixUi.primaryButton(c, "JOIN");
            join.setOnClickListener(v -> {
                Toast.makeText(c, "Launching selected instance for " + s.address, Toast.LENGTH_SHORT).show();
                ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true);
            });
            card.addView(join);
            card.setOnLongClickListener(v -> {
                new AlertDialog.Builder(c).setTitle("Remove " + s.name + "?")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Remove", (d, w) -> {
                            servers.remove(s);
                            AerixStore.saveServers(c, servers);
                            render();
                        }).show();
                return true;
            });

            mListView.addView(card, clp);

            mExec.execute(() -> {
                MinecraftServerPinger.PingResult pr = MinecraftServerPinger.ping(s.address, s.port);
                if (!isAdded()) return;
                requireActivity().runOnUiThread(() -> {
                    if (pr.online) {
                        statusTv.setText("● ONLINE • " + pr.playersOnline + "/" + pr.playersMax + " players • " + pr.versionName);
                        statusTv.setTextColor(AerixUi.OK);
                        motdTv.setText(pr.motd);
                        pingBadge.setText(pr.latencyMs + " ms");
                        pingBadge.setTextColor(AerixUi.OK);
                    } else {
                        statusTv.setText("● OFFLINE • " + s.address + ":" + s.port);
                        statusTv.setTextColor(AerixUi.DANGER);
                        pingBadge.setText("—");
                    }
                });
            });
        }
    }

    private void showAddServerDialog() {
        Context c = requireContext();
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(AerixUi.CARD_BG);
        int p = AerixUi.dp(c, 16);
        box.setPadding(p, p, p, p);
        EditText name = AerixUi.input(c, "Server name");
        EditText addr = AerixUi.input(c, "play.example.net");
        EditText port = AerixUi.input(c, "25565");
        port.setText("25565");
        box.addView(name);
        box.addView(addr);
        box.addView(port);
        new AlertDialog.Builder(c).setTitle("Add Server").setView(box)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Add", (d, w) -> {
                    String n = name.getText().toString().trim();
                    String a = addr.getText().toString().trim();
                    if (a.isEmpty()) return;
                    int po = 25565;
                    try { po = Integer.parseInt(port.getText().toString().trim()); } catch (Exception ignored) {}
                    List<AerixStore.SavedServer> list = AerixStore.loadServers(c);
                    list.add(new AerixStore.SavedServer(UUID.randomUUID().toString(), n.isEmpty() ? a : n, a, po, false));
                    AerixStore.saveServers(c, list);
                    render();
                }).show();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mExec.shutdownNow();
    }
}
