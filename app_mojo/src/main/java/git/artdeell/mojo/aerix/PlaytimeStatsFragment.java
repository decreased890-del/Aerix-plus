package git.artdeell.mojo.aerix;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * #12 Playtime Stats & Session Journal (automatically records sessions from GameActivity).
 */
public class PlaytimeStatsFragment extends Fragment {
    public static final String TAG = "PlaytimeStatsFragment";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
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
        String topInst = "—";
        long topSec = 0;
        for (Map.Entry<String, Long> e : byInst.entrySet()) {
            if (e.getValue() > topSec) { topSec = e.getValue(); topInst = e.getKey(); }
        }

        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(AerixUi.BG_DARK);
        int p = AerixUi.dp(c, 16);
        root.setPadding(p, AerixUi.dp(c, 8), p, p);

        root.addView(AerixUi.header(c, "STATS & SESSION JOURNAL", v -> requireActivity().onBackPressed()));

        LinearLayout kpis = new LinearLayout(c);
        kpis.setOrientation(LinearLayout.HORIZONTAL);
        addKpi(c, kpis, "TOTAL PLAYTIME", AerixStore.formatDuration(totalSec));
        addKpi(c, kpis, "LONGEST SESSION", AerixStore.formatDuration(longestSec));
        addKpi(c, kpis, "TOP INSTANCE", topInst);
        addKpi(c, kpis, "SESSIONS", String.valueOf(sessions.size()));
        root.addView(kpis);

        LinearLayout mid = new LinearLayout(c);
        mid.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AerixUi.dp(c, 150));
        mlp.topMargin = AerixUi.dp(c, 10);

        LinearLayout chartCard = AerixUi.card(c, 12);
        chartCard.addView(AerixUi.label(c, "WEEKLY ACTIVITY (HOURS)"));
        WeeklyBarChartView chart = new WeeklyBarChartView(c);
        chart.setHours(dayHours);
        chartCard.addView(chart, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        mid.addView(chartCard, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        root.addView(mid, mlp);

        TextView rLbl = AerixUi.label(c, "RECENT SESSIONS (TAP TO ADD NOTE)");
        rLbl.setPadding(0, AerixUi.dp(c, 10), 0, AerixUi.dp(c, 4));
        root.addView(rLbl);

        ScrollView sv = new ScrollView(c);
        LinearLayout jList = new LinearLayout(c);
        jList.setOrientation(LinearLayout.VERTICAL);
        SimpleDateFormat sdf = new SimpleDateFormat("MMM d, HH:mm", Locale.US);
        if (sessions.isEmpty()) {
            jList.addView(AerixUi.body(c, "No sessions recorded yet. Launch any instance to start tracking playtime automatically.", 12f, AerixUi.SUBTLE));
        }
        for (AerixStore.PlaySession s : sessions) {
            LinearLayout row = AerixUi.card(c, 10);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = AerixUi.dp(c, 5);
            String note = (s.note == null || s.note.isEmpty()) ? "Tap to add note" : s.note;
            LinearLayout info = new LinearLayout(c);
            info.setOrientation(LinearLayout.VERTICAL);
            info.addView(AerixUi.title(c, sdf.format(new Date(s.startMs)) + "  •  " + s.instanceName, 12f));
            info.addView(AerixUi.body(c, note, 10.5f, AerixUi.MUTED));
            row.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(AerixUi.badge(c, AerixStore.formatDuration(s.durationSec), AerixUi.INK, AerixUi.CREAM));
            row.setOnClickListener(v -> {
                EditText et = AerixUi.input(c, "What did you build or do?");
                et.setText(s.note);
                new AlertDialog.Builder(c).setTitle("Session Note").setView(et)
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Save", (d, w) -> {
                            s.note = et.getText().toString().trim();
                            AerixStore.savePlaySessions(c, sessions);
                            requireActivity().onBackPressed();
                        }).show();
            });
            jList.addView(row, rlp);
        }
        sv.addView(jList);
        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return root;
    }

    private void addKpi(Context c, LinearLayout row, String lbl, String val) {
        LinearLayout card = AerixUi.card(c, 10);
        card.addView(AerixUi.label(c, lbl));
        TextView tv = AerixUi.title(c, val, 15f);
        tv.setSingleLine(true);
        card.addView(tv);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMarginEnd(AerixUi.dp(c, 6));
        row.addView(card, lp);
    }
}
