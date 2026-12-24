package git.artdeell.mojo.aerix;

import android.app.AlertDialog;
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

import git.artdeell.mojo.aerix.compose.AuroraAiSettingsBridge;

/**
 * Aurora Console Liquid Glass Aerix AI Settings powered by Jetpack Compose + Material 3.
 */
public class AerixAiSettingsFragment extends Fragment {
    public static final String TAG = "AerixAiSettingsFragment";

    private static final String[][] LANGS = {
            {"en-US", "English (US)"},
            {"ne-NP", "Nepali (नेपाली)"},
            {"hi-IN", "Hindi (हिन्दी)"},
            {"es-ES", "Spanish (Español)"},
            {"fr-FR", "French (Français)"},
            {"ja-JP", "Japanese (日本語)"},
            {"ko-KR", "Korean (한국어)"},
            {"pt-BR", "Portuguese (Português)"},
            {"de-DE", "German (Deutsch)"}
    };

    private AerixStore.AiSettings mSettings;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
        mSettings = AerixStore.loadAiSettings(c);

        long chatB = AerixStore.getAiChatStorageBytes(c);
        long imgB = AerixStore.getFolderSizeBytes(AerixStore.getAiImagesDir(c));
        AuroraAiSettingsBridge.load(
                AerixAiClient.isConfigured(mSettings),
                mSettings.providerMode,
                mSettings.baseUrl,
                mSettings.apiKey,
                mSettings.chatModel,
                mSettings.imageModel,
                mSettings.offlineCrashDoctor,
                mSettings.enableImageGen,
                mSettings.autoSaveImages,
                mSettings.redactTokens,
                AerixStore.formatSize(chatB + imgB) + " used on device",
                "Chat History: " + AerixStore.formatSize(chatB) + "  •  Saved Images: " + AerixStore.formatSize(imgB),
                mSettings.languageLabel,
                mSettings.autoDetectLang,
                mSettings.translateFixes,
                mSettings.voiceProfile,
                mSettings.voiceSpeed,
                mSettings.voicePitch,
                mSettings.handsFree,
                mSettings.showCaptions,
                mSettings.bgVoice
        );

        ComposeView cv = new ComposeView(c);
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);
        AuroraAiSettingsBridge.bind(
                cv,
                () -> requireActivity().onBackPressed(),
                () -> {
                    String[] names = new String[LANGS.length];
                    for (int i = 0; i < LANGS.length; i++) names[i] = LANGS[i][1];
                    new AlertDialog.Builder(c).setTitle("Aerix AI Language").setItems(names, (d, idx) -> {
                        mSettings.languageCode = LANGS[idx][0];
                        mSettings.languageLabel = LANGS[idx][1];
                        AuroraAiSettingsBridge.setLanguageLabel(mSettings.languageLabel);
                    }).show();
                },
                () -> new AlertDialog.Builder(c)
                        .setTitle("Clear all AI chat history?")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Clear", (d, w) -> {
                            AerixStore.clearAiChats(c);
                            AuroraAiSettingsBridge.setStorage("Cleared", "Local chat history removed");
                            Toast.makeText(c, "Local AI chat history cleared", Toast.LENGTH_SHORT).show();
                        }).show(),
                (providerMode, baseUrl, apiKey, chatModel, imageModel, crashDoc, imgGen, autoSave, redact, autoLang, transFix, vProfile, vSpeed, vPitch, hf, captions, bgV) -> {
                    applySettings(providerMode, baseUrl, apiKey, chatModel, imageModel, crashDoc, imgGen, autoSave, redact, autoLang, transFix, vProfile, vSpeed, vPitch, hf, captions, bgV);
                    Toast.makeText(c, "Testing...", Toast.LENGTH_SHORT).show();
                    new Thread(() -> {
                        try {
                            String res = AerixAiClient.testConnection(mSettings);
                            if (isAdded()) requireActivity().runOnUiThread(() ->
                                    new AlertDialog.Builder(c).setTitle("Aerix AI Status").setMessage(res).setPositiveButton("OK", null).show());
                        } catch (Exception e) {
                            if (isAdded()) requireActivity().runOnUiThread(() ->
                                    new AlertDialog.Builder(c).setTitle("Connection Error").setMessage(e.getMessage() + "\n\nBuilt-in Local AI still works offline!").setPositiveButton("OK", null).show());
                        }
                    }).start();
                },
                (providerMode, baseUrl, apiKey, chatModel, imageModel, crashDoc, imgGen, autoSave, redact, autoLang, transFix, vProfile, vSpeed, vPitch, hf, captions, bgV) -> {
                    applySettings(providerMode, baseUrl, apiKey, chatModel, imageModel, crashDoc, imgGen, autoSave, redact, autoLang, transFix, vProfile, vSpeed, vPitch, hf, captions, bgV);
                    AerixStore.saveAiSettings(c, mSettings);
                    Toast.makeText(c, "Aerix AI settings saved", Toast.LENGTH_SHORT).show();
                    requireActivity().onBackPressed();
                }
        );
        return cv;
    }

    private void applySettings(String providerMode, String baseUrl, String apiKey, String chatModel, String imageModel,
                               boolean crashDoc, boolean imgGen, boolean autoSave, boolean redact,
                               boolean autoLang, boolean transFix, String vProfile, float vSpeed, float vPitch,
                               boolean hf, boolean captions, boolean bgV) {
        mSettings.providerMode = providerMode;
        mSettings.baseUrl = baseUrl;
        mSettings.apiKey = apiKey;
        mSettings.chatModel = chatModel;
        mSettings.imageModel = imageModel;
        mSettings.offlineCrashDoctor = crashDoc;
        mSettings.enableImageGen = imgGen;
        mSettings.autoSaveImages = autoSave;
        mSettings.redactTokens = redact;
        mSettings.autoDetectLang = autoLang;
        mSettings.translateFixes = transFix;
        mSettings.voiceProfile = vProfile;
        mSettings.voiceSpeed = vSpeed;
        mSettings.voicePitch = vPitch;
        mSettings.handsFree = hf;
        mSettings.showCaptions = captions;
        mSettings.bgVoice = bgV;
    }
}
