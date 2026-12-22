package git.artdeell.mojo.aerix;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import git.artdeell.mojo.extra.ExtraConstants;
import git.artdeell.mojo.extra.ExtraCore;

/**
 * #7 Live Server Status & Auto-Reconnect screen with real server favicons,
 * optional port input (default 25565 / host:port), and tap-to-expand banner details.
 */
public class ServersFragment extends Fragment {
    public static final String TAG = "ServersFragment";
    private LinearLayout mListView;
    private final ExecutorService mExec = Executors.newFixedThreadPool(3);
    private final Map<String, MinecraftServerPinger.PingResult> mCache = new HashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(AerixUi.BG_DARK);
        int p = AerixUi.dp(c, 16);
        root.setPadding(p, AerixUi.dp(c, 10), p, p);

        LinearLayout hdr = AerixUi.header(c, "SERVERS", null);
        Button refresh = AerixUi.outlineButton(c, "PING ALL");
        refresh.setOnClickListener(v -> {
            mCache.clear();
            render();
        });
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

        if (servers.isEmpty()) {
            LinearLayout empty = AerixUi.card(c, 24);
            empty.setGravity(Gravity.CENTER);
            empty.addView(AerixUi.title(c, "No servers saved", 14f));
            empty.addView(AerixUi.body(c, "Tap + ADD SERVER to monitor live player counts and server logos.", 12f, AerixUi.MUTED));
            mListView.addView(empty);
            return;
        }

        for (AerixStore.SavedServer s : servers) {
            LinearLayout card = AerixUi.card(c, 12);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.bottomMargin = AerixUi.dp(c, 8);

            // Real Server Logo / Favicon
            ImageView logo = new ImageView(c);
            int lsz = AerixUi.dp(c, 48);
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(lsz, lsz);
            llp.setMarginEnd(AerixUi.dp(c, 12));
            logo.setBackground(AerixUi.roundRect(AerixUi.CARD_ALT, AerixUi.BORDER, AerixUi.dp(c, 10), 1));
            int lp = AerixUi.dp(c, 3);
            logo.setPadding(lp, lp, lp, lp);
            logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
            logo.setImageBitmap(AerixStore.createMonogramBitmap(s.name, 96));
            card.addView(logo, llp);

            LinearLayout info = new LinearLayout(c);
            info.setOrientation(LinearLayout.VERTICAL);
            info.addView(AerixUi.title(c, s.name, 14.5f));
            String addrText = (s.port == 25565 || s.port <= 0) ? s.address : (s.address + ":" + s.port);
            TextView statusTv = AerixUi.body(c, "Pinging " + addrText + "...", 11.5f, AerixUi.MUTED);
            TextView motdTv = AerixUi.body(c, "", 11f, AerixUi.SUBTLE);
            motdTv.setMaxLines(1);
            motdTv.setEllipsize(TextUtils.TruncateAt.END);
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

            // Tapping card opens big banner detail dialog!
            card.setOnClickListener(v -> showServerDetailDialog(s, mCache.get(s.id), servers));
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

            MinecraftServerPinger.PingResult cached = mCache.get(s.id);
            if (cached != null) {
                applyPing(cached, logo, statusTv, motdTv, pingBadge, addrText);
            } else {
                mExec.execute(() -> {
                    MinecraftServerPinger.PingResult pr = MinecraftServerPinger.ping(s.address, s.port);
                    mCache.put(s.id, pr);
                    if (!isAdded()) return;
                    requireActivity().runOnUiThread(() -> applyPing(pr, logo, statusTv, motdTv, pingBadge, addrText));
                });
            }
        }
    }

    private void applyPing(MinecraftServerPinger.PingResult pr, ImageView logo,
                           TextView statusTv, TextView motdTv, TextView pingBadge, String addrText) {
        if (pr.online) {
            if (pr.favicon != null) logo.setImageBitmap(pr.favicon);
            statusTv.setText("● ONLINE • " + pr.playersOnline + "/" + pr.playersMax + " players • " + pr.versionName);
            statusTv.setTextColor(AerixUi.OK);
            motdTv.setText(pr.motd);
            pingBadge.setText(pr.latencyMs + " ms");
            pingBadge.setTextColor(pr.latencyMs < 150 ? AerixUi.OK : (pr.latencyMs < 350 ? 0xFFF2C14E : AerixUi.DANGER));
        } else {
            statusTv.setText("● OFFLINE • " + addrText);
            statusTv.setTextColor(AerixUi.DANGER);
            motdTv.setText("Tap for server details or retry");
            pingBadge.setText("—");
            pingBadge.setTextColor(AerixUi.MUTED);
        }
    }

    private void showServerDetailDialog(AerixStore.SavedServer s, @Nullable MinecraftServerPinger.PingResult pr,
                                        List<AerixStore.SavedServer> allServers) {
        Context c = requireContext();
        LinearLayout modal = new LinearLayout(c);
        modal.setOrientation(LinearLayout.VERTICAL);
        modal.setBackground(AerixUi.roundRect(0xFF141418, AerixUi.BORDER_STRONG, AerixUi.dp(c, 16), AerixUi.dp(c, 1)));

        // Big Wide Server Banner Header
        FrameLayout banner = new FrameLayout(c);
        GradientDrawable grad = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                pr != null && pr.online
                        ? new int[]{0xFF1B2B22, 0xFF16161C, 0xFF28231B}
                        : new int[]{0xFF28191A, 0xFF16161C, 0xFF1E1E24});
        grad.setCornerRadii(new float[]{
                AerixUi.dp(c, 16), AerixUi.dp(c, 16),
                AerixUi.dp(c, 16), AerixUi.dp(c, 16),
                0, 0, 0, 0});
        banner.setBackground(grad);
        int bp = AerixUi.dp(c, 18);
        banner.setPadding(bp, bp, bp, bp);

        LinearLayout bRow = new LinearLayout(c);
        bRow.setOrientation(LinearLayout.HORIZONTAL);
        bRow.setGravity(Gravity.CENTER_VERTICAL);

        ImageView bigLogo = new ImageView(c);
        int bl = AerixUi.dp(c, 74);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(bl, bl);
        blp.setMarginEnd(AerixUi.dp(c, 16));
        bigLogo.setBackground(AerixUi.roundRect(0xFF0E0E12, AerixUi.CREAM, AerixUi.dp(c, 14), AerixUi.dp(c, 1)));
        int ip = AerixUi.dp(c, 5);
        bigLogo.setPadding(ip, ip, ip, ip);
        bigLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        Bitmap fav = (pr != null && pr.favicon != null) ? pr.favicon : AerixStore.createMonogramBitmap(s.name, 148);
        bigLogo.setImageBitmap(fav);
        bRow.addView(bigLogo, blp);

        LinearLayout titleCol = new LinearLayout(c);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView nameTv = AerixUi.title(c, s.name, 20f);
        titleCol.addView(nameTv);
        String addrFull = (s.port == 25565 || s.port <= 0) ? s.address : (s.address + ":" + s.port);
        titleCol.addView(AerixUi.body(c, addrFull, 12.5f, AerixUi.CREAM));

        LinearLayout badges = new LinearLayout(c);
        badges.setOrientation(LinearLayout.HORIZONTAL);
        badges.setPadding(0, AerixUi.dp(c, 6), 0, 0);
        if (pr != null && pr.online) {
            badges.addView(AerixUi.badge(c, "● ONLINE", AerixUi.OK, 0xFF132219));
            badges.addView(AerixUi.spaceH(c, 6));
            badges.addView(AerixUi.badge(c, pr.playersOnline + " / " + pr.playersMax + " PLAYERS", AerixUi.TEXT, 0xFF202026));
            badges.addView(AerixUi.spaceH(c, 6));
            badges.addView(AerixUi.badge(c, pr.latencyMs + " ms", AerixUi.CREAM, 0xFF202026));
        } else {
            badges.addView(AerixUi.badge(c, "● OFFLINE", AerixUi.DANGER, 0xFF241617));
        }
        titleCol.addView(badges);
        bRow.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        banner.addView(bRow);
        modal.addView(banner);

        // Detail body
        LinearLayout body = new LinearLayout(c);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(bp, AerixUi.dp(c, 12), bp, bp);

        body.addView(AerixUi.label(c, "MESSAGE OF THE DAY (MOTD)"));
        LinearLayout motdBox = AerixUi.card(c, 10);
        String motdText = (pr != null && pr.motd != null && !pr.motd.isEmpty()) ? pr.motd : "No MOTD returned by server.";
        motdBox.addView(AerixUi.body(c, motdText, 12.5f, AerixUi.TEXT));
        body.addView(motdBox);

        if (pr != null && pr.online) {
            LinearLayout metaRow = new LinearLayout(c);
            metaRow.setOrientation(LinearLayout.HORIZONTAL);
            metaRow.setPadding(0, AerixUi.dp(c, 10), 0, 0);
            metaRow.addView(AerixUi.body(c, "Version: " + (pr.versionName.isEmpty() ? "Unknown" : pr.versionName)
                    + (pr.protocol > 0 ? "  •  Protocol " + pr.protocol : ""), 11.5f, AerixUi.MUTED));
            body.addView(metaRow);

            if (!pr.playerSample.isEmpty()) {
                LinearLayout.LayoutParams pllp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                pllp.topMargin = AerixUi.dp(c, 8);
                TextView plLabel = AerixUi.label(c, "ONLINE SAMPLE (" + pr.playerSample.size() + ")");
                body.addView(plLabel, pllp);
                body.addView(AerixUi.body(c, TextUtils.join(", ", pr.playerSample), 11.5f, AerixUi.TEXT));
            }
        }

        // Actions
        LinearLayout actions = new LinearLayout(c);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alp.topMargin = AerixUi.dp(c, 14);

        AlertDialog dialog = new AlertDialog.Builder(c).setView(modal).create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        Button removeBtn = AerixUi.outlineButton(c, "REMOVE");
        removeBtn.setTextColor(AerixUi.DANGER);
        removeBtn.setOnClickListener(v -> {
            allServers.remove(s);
            mCache.remove(s.id);
            AerixStore.saveServers(c, allServers);
            dialog.dismiss();
            render();
        });
        Button refreshBtn = AerixUi.outlineButton(c, "REFRESH");
        refreshBtn.setOnClickListener(v -> {
            mCache.remove(s.id);
            dialog.dismiss();
            render();
        });
        Button joinBtn = AerixUi.primaryButton(c, "JOIN SERVER");
        joinBtn.setOnClickListener(v -> {
            dialog.dismiss();
            Toast.makeText(c, "Launching selected instance for " + s.address, Toast.LENGTH_SHORT).show();
            ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true);
        });

        actions.addView(removeBtn);
        actions.addView(AerixUi.spaceH(c, 8));
        actions.addView(refreshBtn);
        View sp = new View(c);
        actions.addView(sp, new LinearLayout.LayoutParams(0, 1, 1f));
        actions.addView(joinBtn);
        body.addView(actions, alp);
        modal.addView(body);

        dialog.show();
    }

    private void showAddServerDialog() {
        Context c = requireContext();
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(AerixUi.CARD_BG);
        int p = AerixUi.dp(c, 16);
        box.setPadding(p, p, p, p);

        box.addView(AerixUi.label(c, "SERVER NAME"));
        EditText name = AerixUi.input(c, "My Server");
        box.addView(name);

        TextView al = AerixUi.label(c, "SERVER ADDRESS");
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = AerixUi.dp(c, 8);
        box.addView(al, lp);
        EditText addr = AerixUi.input(c, "mc.hypixel.net");
        box.addView(addr);

        TextView pl = AerixUi.label(c, "PORT (OPTIONAL)");
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp2.topMargin = AerixUi.dp(c, 8);
        box.addView(pl, lp2);
        EditText port = AerixUi.input(c, "Leave blank for default 25565");
        box.addView(port);

        new AlertDialog.Builder(c).setTitle("Add Server").setView(box)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Add", (d, w) -> {
                    String n = name.getText().toString().trim();
                    String a = addr.getText().toString().trim();
                    if (a.isEmpty()) {
                        Toast.makeText(c, "Server address is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int po = 25565;
                    String portRaw = port.getText().toString().trim();
                    if (!portRaw.isEmpty()) {
                        try { po = Integer.parseInt(portRaw); } catch (Exception ignored) { po = 25565; }
                    } else if (a.contains(":") && !a.startsWith("[")) {
                        int idx = a.lastIndexOf(':');
                        try {
                            po = Integer.parseInt(a.substring(idx + 1).trim());
                            a = a.substring(0, idx).trim();
                        } catch (Exception ignored) {}
                    }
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
