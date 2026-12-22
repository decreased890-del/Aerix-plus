package git.artdeell.mojo.aerix;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.text.InputType;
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
import androidx.fragment.app.Fragment;

import java.util.List;

/**
 * Aerix AI Settings, Language Options, Live Voice Profile/Speed/Pitch, and Local Storage.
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

        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(AerixUi.BG_DARK);
        int p = AerixUi.dp(c, 16);
        root.setPadding(p, AerixUi.dp(c, 8), p, p);

        root.addView(AerixUi.header(c, "AERIX AI • LANGUAGE & VOICE SETTINGS", v -> requireActivity().onBackPressed()));

        LinearLayout cols = new LinearLayout(c);
        cols.setOrientation(LinearLayout.HORIZONTAL);

        // LEFT: AI Provider + Storage
        ScrollView ls = new ScrollView(c);
        LinearLayout left = new LinearLayout(c);
        left.setOrientation(LinearLayout.VERTICAL);
        ls.addView(left);

        LinearLayout apiCard = AerixUi.card(c, 12);
        apiCard.addView(AerixUi.label(c, "AI PROVIDER (OPENAI-COMPATIBLE)"));
        boolean customOn = AerixAiClient.isConfigured(mSettings);
        apiCard.addView(AerixUi.badge(c,
                customOn ? "CUSTOM API / PROXY ACTIVE" : "BUILT-IN FREE AI ACTIVE (NO KEY NEEDED)",
                customOn ? AerixUi.CREAM : AerixUi.OK, AerixUi.CARD_ALT));
        LinearLayout modeRow = new LinearLayout(c);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams mrlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mrlp.topMargin = AerixUi.dp(c, 6);
        Button byokBtn = AerixUi.outlineButton(c, "Own API Key");
        Button proxyBtn = AerixUi.outlineButton(c, "Proxy URL");
        AerixUi.stylePill(c, byokBtn, "byok".equals(mSettings.providerMode));
        AerixUi.stylePill(c, proxyBtn, "proxy".equals(mSettings.providerMode));
        byokBtn.setOnClickListener(v -> { mSettings.providerMode = "byok"; AerixUi.stylePill(c, byokBtn, true); AerixUi.stylePill(c, proxyBtn, false); });
        proxyBtn.setOnClickListener(v -> { mSettings.providerMode = "proxy"; AerixUi.stylePill(c, byokBtn, false); AerixUi.stylePill(c, proxyBtn, true); });
        modeRow.addView(byokBtn, new LinearLayout.LayoutParams(0, AerixUi.dp(c, 34), 1f));
        modeRow.addView(AerixUi.spaceH(c, 6));
        modeRow.addView(proxyBtn, new LinearLayout.LayoutParams(0, AerixUi.dp(c, 34), 1f));
        apiCard.addView(modeRow, mrlp);

        apiCard.addView(AerixUi.label(c, "BASE URL"));
        EditText urlEt = AerixUi.input(c, "https://api.openai.com/v1");
        urlEt.setText(mSettings.baseUrl);
        apiCard.addView(urlEt);

        apiCard.addView(AerixUi.label(c, "API KEY (STORED ON DEVICE ONLY)"));
        EditText keyEt = AerixUi.input(c, "sk-...");
        keyEt.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        keyEt.setText(mSettings.apiKey);
        apiCard.addView(keyEt);

        apiCard.addView(AerixUi.label(c, "CHAT MODEL"));
        EditText chatModelEt = AerixUi.input(c, "gpt-4o-mini");
        chatModelEt.setText(mSettings.chatModel);
        apiCard.addView(chatModelEt);

        apiCard.addView(AerixUi.label(c, "IMAGE MODEL"));
        EditText imgModelEt = AerixUi.input(c, "gpt-image-1");
        imgModelEt.setText(mSettings.imageModel);
        apiCard.addView(imgModelEt);

        AerixUi.switchRow(c, apiCard, "Offline Crash Doctor", mSettings.offlineCrashDoctor, (b, ch) -> mSettings.offlineCrashDoctor = ch);
        AerixUi.switchRow(c, apiCard, "Enable Image Generation", mSettings.enableImageGen, (b, ch) -> mSettings.enableImageGen = ch);
        AerixUi.switchRow(c, apiCard, "Auto-Save Images to Pictures/AERIX AI/", mSettings.autoSaveImages, (b, ch) -> mSettings.autoSaveImages = ch);
        AerixUi.switchRow(c, apiCard, "Redact Tokens & Emails", mSettings.redactTokens, (b, ch) -> mSettings.redactTokens = ch);
        left.addView(apiCard);

        LinearLayout storCard = AerixUi.card(c, 12);
        LinearLayout.LayoutParams sclp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sclp.topMargin = AerixUi.dp(c, 10);
        storCard.addView(AerixUi.label(c, "LOCAL STORAGE & HISTORY"));
        long chatB = AerixStore.getAiChatStorageBytes(c);
        long imgB = AerixStore.getFolderSizeBytes(AerixStore.getAiImagesDir(c));
        TextView storTv = AerixUi.title(c, AerixStore.formatSize(chatB + imgB) + " used on device", 14f);
        storCard.addView(storTv);
        storCard.addView(AerixUi.body(c, "Chat History: " + AerixStore.formatSize(chatB) + "  •  Saved Images: " + AerixStore.formatSize(imgB), 11f, AerixUi.MUTED));
        Button clearBtn = AerixUi.outlineButton(c, "CLEAR CHAT HISTORY");
        clearBtn.setTextColor(AerixUi.DANGER);
        clearBtn.setOnClickListener(v -> new AlertDialog.Builder(c)
                .setTitle("Clear all AI chat history?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Clear", (d, w) -> {
                    AerixStore.clearAiChats(c);
                    storTv.setText("Cleared");
                    Toast.makeText(c, "Local AI chat history cleared", Toast.LENGTH_SHORT).show();
                }).show());
        LinearLayout.LayoutParams cblp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AerixUi.dp(c, 36));
        cblp.topMargin = AerixUi.dp(c, 8);
        storCard.addView(clearBtn, cblp);
        left.addView(storCard, sclp);

        cols.addView(ls, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        cols.addView(AerixUi.spaceH(c, 12));

        // RIGHT: Language + Live Voice
        ScrollView rs = new ScrollView(c);
        LinearLayout right = new LinearLayout(c);
        right.setOrientation(LinearLayout.VERTICAL);
        rs.addView(right);

        LinearLayout langCard = AerixUi.card(c, 12);
        langCard.addView(AerixUi.label(c, "LANGUAGE OPTIONS"));
        TextView curLang = AerixUi.title(c, mSettings.languageLabel, 13.5f);
        langCard.addView(curLang);
        Button pickLang = AerixUi.outlineButton(c, "CHOOSE LANGUAGE");
        pickLang.setOnClickListener(v -> {
            String[] names = new String[LANGS.length];
            for (int i = 0; i < LANGS.length; i++) names[i] = LANGS[i][1];
            new AlertDialog.Builder(c).setTitle("Aerix AI Language").setItems(names, (d, idx) -> {
                mSettings.languageCode = LANGS[idx][0];
                mSettings.languageLabel = LANGS[idx][1];
                curLang.setText(mSettings.languageLabel);
            }).show();
        });
        langCard.addView(pickLang);
        AerixUi.switchRow(c, langCard, "Auto-Detect Spoken Language", mSettings.autoDetectLang, (b, ch) -> mSettings.autoDetectLang = ch);
        AerixUi.switchRow(c, langCard, "Translate Crash Fixes Automatically", mSettings.translateFixes, (b, ch) -> mSettings.translateFixes = ch);
        right.addView(langCard);

        LinearLayout voiceCard = AerixUi.card(c, 12);
        LinearLayout.LayoutParams vclp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vclp.topMargin = AerixUi.dp(c, 10);
        voiceCard.addView(AerixUi.label(c, "LIVE VOICE CHAT"));
        String[] profiles = {"Atlas", "Nova", "Echo", "Sage"};
        LinearLayout pRow = new LinearLayout(c);
        pRow.setOrientation(LinearLayout.HORIZONTAL);
        Button[] pBtns = new Button[4];
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            Button b = AerixUi.outlineButton(c, profiles[i]);
            b.setTextSize(10f);
            AerixUi.stylePill(c, b, profiles[i].equals(mSettings.voiceProfile));
            b.setOnClickListener(v -> {
                mSettings.voiceProfile = profiles[idx];
                for (int j = 0; j < 4; j++) AerixUi.stylePill(c, pBtns[j], j == idx);
            });
            pBtns[i] = b;
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, AerixUi.dp(c, 34), 1f);
            blp.setMarginEnd(i < 3 ? AerixUi.dp(c, 4) : 0);
            pRow.addView(b, blp);
        }
        voiceCard.addView(pRow);
        AerixUi.sliderRow(c, voiceCard, "VOICE SPEED", 6, 18, Math.round(mSettings.voiceSpeed * 10f), "x/10",
                v -> mSettings.voiceSpeed = v / 10f);
        AerixUi.sliderRow(c, voiceCard, "VOICE PITCH", 6, 16, Math.round(mSettings.voicePitch * 10f), "x/10",
                v -> mSettings.voicePitch = v / 10f);
        AerixUi.switchRow(c, voiceCard, "Hands-Free Listening", mSettings.handsFree, (b, ch) -> mSettings.handsFree = ch);
        AerixUi.switchRow(c, voiceCard, "Show Live Captions", mSettings.showCaptions, (b, ch) -> mSettings.showCaptions = ch);
        AerixUi.switchRow(c, voiceCard, "Background Voice In Game", mSettings.bgVoice, (b, ch) -> mSettings.bgVoice = ch);
        right.addView(voiceCard, vclp);

        cols.addView(rs, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        root.addView(cols, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout btnRow = new LinearLayout(c);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams svlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AerixUi.dp(c, 42));
        svlp.topMargin = AerixUi.dp(c, 10);

        Button testBtn = AerixUi.outlineButton(c, "TEST AI");
        testBtn.setOnClickListener(v -> {
            mSettings.baseUrl = urlEt.getText().toString().trim();
            mSettings.apiKey = keyEt.getText().toString().trim();
            mSettings.chatModel = chatModelEt.getText().toString().trim();
            mSettings.imageModel = imgModelEt.getText().toString().trim();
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
        });
        btnRow.addView(testBtn, new LinearLayout.LayoutParams(AerixUi.dp(c, 140), ViewGroup.LayoutParams.MATCH_PARENT));
        btnRow.addView(AerixUi.spaceH(c, 10));

        Button save = AerixUi.primaryButton(c, "SAVE SETTINGS");
        save.setOnClickListener(v -> {
            mSettings.baseUrl = urlEt.getText().toString().trim();
            mSettings.apiKey = keyEt.getText().toString().trim();
            mSettings.chatModel = chatModelEt.getText().toString().trim();
            mSettings.imageModel = imgModelEt.getText().toString().trim();
            AerixStore.saveAiSettings(c, mSettings);
            Toast.makeText(c, "Aerix AI settings saved", Toast.LENGTH_SHORT).show();
            requireActivity().onBackPressed();
        });
        btnRow.addView(save, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        root.addView(btnRow, svlp);
        return root;
    }
}
