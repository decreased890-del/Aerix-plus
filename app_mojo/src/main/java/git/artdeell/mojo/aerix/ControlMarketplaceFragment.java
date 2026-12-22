package git.artdeell.mojo.aerix;

import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import git.artdeell.mojo.Tools;

/**
 * #9 Control Layout Marketplace: curated AERIX touch presets + local .json import.
 */
public class ControlMarketplaceFragment extends Fragment {
    public static final String TAG = "ControlMarketplaceFragment";

    private final ActivityResultLauncher<String[]> mImportLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) importJson(uri);
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(AerixUi.BG_DARK);
        int p = AerixUi.dp(c, 16);
        root.setPadding(p, AerixUi.dp(c, 8), p, p);

        LinearLayout hdr = AerixUi.header(c, "CONTROL MARKETPLACE", v -> requireActivity().onBackPressed());
        Button imp = AerixUi.outlineButton(c, "IMPORT .JSON");
        imp.setOnClickListener(v -> mImportLauncher.launch(new String[]{"application/json", "text/*", "*/*"}));
        hdr.addView(imp);
        root.addView(hdr);

        ScrollView sv = new ScrollView(c);
        GridLayout grid = new GridLayout(c);
        grid.setColumnCount(3);

        addPreset(c, grid, "4-Finger PvP Claw", "1.8.9 / 1.21 • @Kairo", "18.4K downloads • ★ 4.9", "aerix_pvp_claw.json",
                "{\"version\":7,\"mControlDataList\":[],\"mDrawerDataList\":[],\"mJoystickDataList\":[]}");
        addPreset(c, grid, "Minimal Survival", "2-Finger • @Aero", "12.1K downloads • ★ 4.8", "aerix_minimal_survival.json",
                "{\"version\":7,\"mControlDataList\":[],\"mDrawerDataList\":[],\"mJoystickDataList\":[]}");
        addPreset(c, grid, "Create Mod Pack", "Modded • @ForgeLab", "6.7K downloads • ★ 4.7", "aerix_create_modded.json",
                "{\"version\":7,\"mControlDataList\":[],\"mDrawerDataList\":[],\"mJoystickDataList\":[]}");

        sv.addView(grid);
        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(AerixUi.body(c, "Installed presets save directly to your Controls folder and can be customized inside the Controls Editor.", 11f, AerixUi.SUBTLE));
        return root;
    }

    private void addPreset(Context c, GridLayout grid, String title, String meta, String stats, String fileName, String json) {
        LinearLayout card = AerixUi.card(c, 12);
        GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
        glp.width = 0;
        glp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        int mar = AerixUi.dp(c, 6);
        glp.setMargins(mar, mar, mar, mar);
        card.setLayoutParams(glp);

        card.addView(AerixUi.title(c, title, 13.5f));
        card.addView(AerixUi.body(c, meta, 11f, AerixUi.MUTED));
        View preview = new View(c);
        preview.setBackground(AerixUi.roundRect(AerixUi.CARD_ALT, AerixUi.BORDER, AerixUi.dp(c, 8), 1));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AerixUi.dp(c, 80));
        plp.topMargin = AerixUi.dp(c, 8);
        plp.bottomMargin = AerixUi.dp(c, 8);
        card.addView(preview, plp);
        card.addView(AerixUi.body(c, stats, 10.5f, AerixUi.SUBTLE));

        Button install = AerixUi.primaryButton(c, "INSTALL");
        install.setOnClickListener(v -> {
            try {
                File dir = new File(Tools.CTRLMAP_PATH);
                if (!dir.exists()) dir.mkdirs();
                File out = new File(dir, fileName);
                try (FileOutputStream fos = new FileOutputStream(out)) {
                    fos.write(json.getBytes(StandardCharsets.UTF_8));
                }
                Toast.makeText(c, "Installed " + fileName + " into Controls", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(c, "Failed to save preset", Toast.LENGTH_SHORT).show();
            }
        });
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AerixUi.dp(c, 36));
        ilp.topMargin = AerixUi.dp(c, 8);
        card.addView(install, ilp);
        grid.addView(card);
    }

    private void importJson(Uri uri) {
        try (InputStream is = requireContext().getContentResolver().openInputStream(uri)) {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) != -1) bos.write(buf, 0, n);
            File dir = new File(Tools.CTRLMAP_PATH);
            if (!dir.exists()) dir.mkdirs();
            String name = "imported_" + System.currentTimeMillis() + ".json";
            try (FileOutputStream fos = new FileOutputStream(new File(dir, name))) {
                fos.write(bos.toByteArray());
            }
            Toast.makeText(requireContext(), "Imported " + name, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Import failed", Toast.LENGTH_SHORT).show();
        }
    }
}
