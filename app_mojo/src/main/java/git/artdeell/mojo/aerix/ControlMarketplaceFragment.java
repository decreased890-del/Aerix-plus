package git.artdeell.mojo.aerix;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.compose.ui.platform.ComposeView;
import androidx.compose.ui.platform.ViewCompositionStrategy;
import androidx.fragment.app.Fragment;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import git.artdeell.mojo.Tools;
import git.artdeell.mojo.aerix.compose.AuroraControlMarketplaceBridge;
import git.artdeell.mojo.aerix.compose.AuroraControlPreset;

/**
 * Aurora Console Liquid Glass Control Marketplace powered by Jetpack Compose + Material 3.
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
        List<AuroraControlPreset> presets = Arrays.asList(
                new AuroraControlPreset("4-Finger PvP Claw", "1.8.9 / 1.21 • @Kairo", "18.4K downloads • ★ 4.9", "aerix_pvp_claw.json",
                        "{\"version\":7,\"mControlDataList\":[],\"mDrawerDataList\":[],\"mJoystickDataList\":[]}", 0),
                new AuroraControlPreset("Minimal Survival", "2-Finger • @Aero", "12.1K downloads • ★ 4.8", "aerix_minimal_survival.json",
                        "{\"version\":7,\"mControlDataList\":[],\"mDrawerDataList\":[],\"mJoystickDataList\":[]}", 1),
                new AuroraControlPreset("Create Mod Pack", "Modded • @ForgeLab", "6.7K downloads • ★ 4.7", "aerix_create_modded.json",
                        "{\"version\":7,\"mControlDataList\":[],\"mDrawerDataList\":[],\"mJoystickDataList\":[]}", 2)
        );

        ComposeView cv = new ComposeView(requireContext());
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);
        AuroraControlMarketplaceBridge.bind(
                cv,
                presets,
                () -> requireActivity().onBackPressed(),
                () -> mImportLauncher.launch(new String[]{"application/json", "text/*", "*/*"}),
                preset -> {
                    try {
                        File dir = new File(Tools.CTRLMAP_PATH);
                        if (!dir.exists()) dir.mkdirs();
                        File out = new File(dir, preset.getFileName());
                        try (FileOutputStream fos = new FileOutputStream(out)) {
                            fos.write(preset.getJson().getBytes(StandardCharsets.UTF_8));
                        }
                        Toast.makeText(requireContext(), "Installed " + preset.getFileName() + " into Controls", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Toast.makeText(requireContext(), "Failed to save preset", Toast.LENGTH_SHORT).show();
                    }
                }
        );
        return cv;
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
