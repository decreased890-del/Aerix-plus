package git.artdeell.mojo.aerix;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.compose.ui.platform.ComposeView;
import androidx.compose.ui.platform.ViewCompositionStrategy;
import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import git.artdeell.mojo.aerix.compose.AuroraPlaytimeBridge;
import git.artdeell.mojo.aerix.compose.AuroraSessionItem;
import git.artdeell.mojo.aerix.compose.AuroraTopInstanceStat;

/**
 * Aurora Console Liquid Glass Playtime & Session Journal powered by Jetpack Compose + Material 3.
 */
public class PlaytimeStatsFragment extends Fragment {
    public static final String TAG = "PlaytimeStatsFragment";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
        ComposeView cv = new ComposeView(c);
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);

        AuroraPlaytimeBridge.bind(
                cv,
                () -> requireActivity().onBackPressed(),
                sessionId -> showEditNoteDialog(sessionId)
        );
        refresh();
        return cv;
    }

    private void refresh() {
        Context c = getContext();
        if (c == null) return;
        List<AerixStore.PlaySession> sessions = AerixStore.loadPlaySessions(c);

        long totalSec = 0, longestSec = 0;
        float[] dayHours = new float[7];
        Map<String, Long> byInst = new HashMap<>();
        for (AerixStore.PlaySession p : sessions) {
            totalSec += p.durationSec;
            if (p.durationSec > longestSec) longestSec = p.durationSec;
            dayHours[AerixStore.dayIndexMonFirst(p.startMs)] += p.durationSec / 3600f;
            Long prev = byInst.get(p.instanceName);
            byInst.put(p.instanceName, (prev == null ? 0L : prev) + p.durationSec);
        }

        List<Map.Entry<String, Long>> sortedInsts = new ArrayList<>(byInst.entrySet());
        Collections.sort(sortedInsts, (a, b) -> Long.compare(b.getValue(), a.getValue()));
        String topInst = sortedInsts.isEmpty() ? "—" : sortedInsts.get(0).getKey();
        long topSec = sortedInsts.isEmpty() ? 1L : Math.max(1L, sortedInsts.get(0).getValue());

        List<AuroraTopInstanceStat> topStats = new ArrayList<>();
        for (Map.Entry<String, Long> e : sortedInsts) {
            topStats.add(new AuroraTopInstanceStat(
                    e.getKey(),
                    AerixStore.formatDuration(e.getValue()),
                    (float) e.getValue() / (float) topSec
            ));
        }

        SimpleDateFormat sdf = new SimpleDateFormat("MMM d, HH:mm", Locale.US);
        List<AuroraSessionItem> rows = new ArrayList<>(sessions.size());
        for (AerixStore.PlaySession s : sessions) {
            rows.add(new AuroraSessionItem(
                    s.id == null ? String.valueOf(s.startMs) : s.id,
                    s.instanceName == null ? "Instance" : s.instanceName,
                    sdf.format(new Date(s.startMs)),
                    AerixStore.formatDuration(s.durationSec),
                    s.note == null ? "" : s.note
            ));
        }

        AuroraPlaytimeBridge.update(
                AerixStore.formatDuration(totalSec),
                AerixStore.formatDuration(longestSec),
                topInst,
                sessions.size(),
                dayHours,
                topStats,
                rows
        );
    }

    private void showEditNoteDialog(String sessionId) {
        Context c = getContext();
        if (c == null) return;
        List<AerixStore.PlaySession> sessions = AerixStore.loadPlaySessions(c);
        AerixStore.PlaySession target = null;
        for (AerixStore.PlaySession s : sessions) {
            String key = s.id == null ? String.valueOf(s.startMs) : s.id;
            if (key.equals(sessionId)) { target = s; break; }
        }
        if (target == null) return;
        final AerixStore.PlaySession finalTarget = target;
        EditText et = AerixUi.input(c, "What did you build or do?");
        et.setText(finalTarget.note);
        new AlertDialog.Builder(c)
                .setTitle("Session Note")
                .setView(et)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (d, w) -> {
                    finalTarget.note = et.getText().toString().trim();
                    AerixStore.savePlaySessions(c, sessions);
                    refresh();
                }).show();
    }
}
