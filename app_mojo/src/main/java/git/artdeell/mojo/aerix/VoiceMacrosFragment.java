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
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import java.util.List;
import java.util.UUID;

/**
 * #3 Touch-to-Talk Voice Macros management screen.
 */
public class VoiceMacrosFragment extends Fragment {
    public static final String TAG = "VoiceMacrosFragment";
    private GridLayout mGrid;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(AerixUi.BG_DARK);
        int p = AerixUi.dp(c, 16);
        root.setPadding(p, AerixUi.dp(c, 8), p, p);

        LinearLayout hdr = AerixUi.header(c, "VOICE MACROS", v -> requireActivity().onBackPressed());
        Button add = AerixUi.primaryButton(c, "+ NEW MACRO");
        add.setOnClickListener(v -> showAddDialog());
        hdr.addView(add);
        root.addView(hdr);

        ScrollView sv = new ScrollView(c);
        mGrid = new GridLayout(c);
        mGrid.setColumnCount(2);
        sv.addView(mGrid);
        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        render();
        return root;
    }

    private void render() {
        Context c = getContext();
        if (c == null || mGrid == null) return;
        mGrid.removeAllViews();
        List<AerixStore.VoiceMacro> list = AerixStore.loadVoiceMacros(c);
        for (AerixStore.VoiceMacro m : list) {
            LinearLayout card = AerixUi.card(c, 12);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
            glp.width = 0;
            glp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            int mar = AerixUi.dp(c, 5);
            glp.setMargins(mar, mar, mar, mar);
            card.setLayoutParams(glp);

            LinearLayout info = new LinearLayout(c);
            info.setOrientation(LinearLayout.VERTICAL);
            info.addView(AerixUi.title(c, "\"Aerix, " + m.phrase + "\"", 12.5f));
            info.addView(AerixUi.body(c, m.subtitle, 10.5f, AerixUi.MUTED));
            card.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            SwitchCompat sw = new SwitchCompat(c);
            sw.setChecked(m.enabled);
            sw.setOnCheckedChangeListener((b, ch) -> {
                m.enabled = ch;
                AerixStore.saveVoiceMacros(c, list);
            });
            card.addView(sw);
            mGrid.addView(card);
        }
    }

    private void showAddDialog() {
        Context c = requireContext();
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(AerixUi.CARD_BG);
        int p = AerixUi.dp(c, 16);
        box.setPadding(p, p, p, p);
        EditText phrase = AerixUi.input(c, "Spoken trigger (e.g. open youtube)");
        EditText url = AerixUi.input(c, "URL to open (https://...)");
        box.addView(phrase);
        box.addView(url);
        new AlertDialog.Builder(c).setTitle("New Voice Macro").setView(box)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Add", (d, w) -> {
                    String ph = phrase.getText().toString().trim();
                    String u = url.getText().toString().trim();
                    if (ph.isEmpty() || u.isEmpty()) return;
                    if (!u.startsWith("http")) u = "https://" + u;
                    List<AerixStore.VoiceMacro> list = AerixStore.loadVoiceMacros(c);
                    list.add(new AerixStore.VoiceMacro(UUID.randomUUID().toString(), ph, "open_url", u, "Open " + u, true));
                    AerixStore.saveVoiceMacros(c, list);
                    render();
                }).show();
    }
}
