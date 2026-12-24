package git.artdeell.mojo.aerix;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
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
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import git.artdeell.mojo.Tools;
import git.artdeell.mojo.aerix.compose.AuroraAiVoiceBridge;

/**
 * Aurora Console Liquid Glass Voice Orb AI screen powered by Jetpack Compose + Material 3.
 */
public class AerixAiVoiceFragment extends Fragment {
    public static final String TAG = "AerixAiVoiceFragment";

    private SpeechRecognizer mRecognizer;
    private TextToSpeech mTts;
    private boolean mMuted = false;
    private boolean mListening = false;
    private AerixStore.AiSettings mSettings;
    private final ExecutorService mExec = Executors.newSingleThreadExecutor();

    private final ActivityResultLauncher<String> mMicPerm =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) startListening();
                else Toast.makeText(requireContext(), "Microphone permission required for voice chat", Toast.LENGTH_SHORT).show();
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
        mSettings = AerixStore.loadAiSettings(c);

        ComposeView cv = new ComposeView(c);
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);
        AuroraAiVoiceBridge.update("Tap orb to speak", "Try: \"Find optimization mods for Fabric 1.21.4\"", "", false);

        AuroraAiVoiceBridge.bind(
                cv,
                () -> requireActivity().onBackPressed(),
                this::toggleMic,
                () -> {
                    mMuted = !mMuted;
                    if (mMuted) stopListening();
                },
                () -> Tools.swapFragment(requireActivity(), AerixAiSettingsFragment.class, AerixAiSettingsFragment.TAG, null),
                this::handleSpoken
        );

        initTts(c);
        return cv;
    }

    private void initTts(Context c) {
        mTts = new TextToSpeech(c, status -> {
            if (status == TextToSpeech.SUCCESS && mTts != null) {
                Locale loc = Locale.forLanguageTag(mSettings.languageCode);
                mTts.setLanguage(loc);
                mTts.setSpeechRate(mSettings.voiceSpeed);
                mTts.setPitch(mSettings.voicePitch);
            }
        });
    }

    private void toggleMic() {
        if (mListening) {
            stopListening();
            return;
        }
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            mMicPerm.launch(Manifest.permission.RECORD_AUDIO);
            return;
        }
        startListening();
    }

    private void startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(requireContext())) {
            AuroraAiVoiceBridge.update("Use text bar below", "Speech recognition unavailable on this device", "", false);
            return;
        }
        if (mRecognizer == null) {
            mRecognizer = SpeechRecognizer.createSpeechRecognizer(requireContext());
            mRecognizer.setRecognitionListener(new RecognitionListener() {
                @Override public void onReadyForSpeech(Bundle params) { AuroraAiVoiceBridge.update("Listening", "", "", true); }
                @Override public void onBeginningOfSpeech() {}
                @Override public void onRmsChanged(float rmsdB) { AuroraAiVoiceBridge.updateAmplitude((rmsdB + 2f) / 12f); }
                @Override public void onBufferReceived(byte[] buffer) {}
                @Override public void onEndOfSpeech() { mListening = false; AuroraAiVoiceBridge.update("Thinking", "", "", true); }
                @Override public void onError(int error) {
                    mListening = false;
                    AuroraAiVoiceBridge.updateAmplitude(0f);
                    AuroraAiVoiceBridge.update("Tap orb to speak", "Didn't catch that — tap orb or type below", "", false);
                }
                @Override public void onResults(Bundle results) {
                    mListening = false;
                    AuroraAiVoiceBridge.updateAmplitude(0f);
                    ArrayList<String> list = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (list != null && !list.isEmpty()) handleSpoken(list.get(0));
                }
                @Override public void onPartialResults(Bundle partialResults) {
                    ArrayList<String> list = partialResults.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (list != null && !list.isEmpty()) {
                        AuroraAiVoiceBridge.update("Listening", list.get(0), "", true);
                    }
                }
                @Override public void onEvent(int eventType, Bundle params) {}
            });
        }
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, mSettings.languageCode);
        i.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        mListening = true;
        mRecognizer.startListening(i);
    }

    private void stopListening() {
        mListening = false;
        AuroraAiVoiceBridge.updateAmplitude(0f);
        if (mRecognizer != null) mRecognizer.stopListening();
        AuroraAiVoiceBridge.update("Paused", "", "", false);
    }

    private void handleSpoken(String text) {
        AuroraAiVoiceBridge.update("Thinking", text, "", true);
        String lower = text.toLowerCase(Locale.US);

        List<AerixStore.VoiceMacro> macros = AerixStore.loadVoiceMacros(requireContext());
        for (AerixStore.VoiceMacro m : macros) {
            if (m.enabled && lower.contains(m.phrase.toLowerCase(Locale.US))) {
                String msg = "Macro triggered: " + m.phrase;
                AuroraAiVoiceBridge.update("Ready", text, msg, false);
                speak(msg);
                return;
            }
        }

        mExec.execute(() -> {
            String reply = AerixAiClient.smartChat(requireContext(), mSettings, null, text);
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                AuroraAiVoiceBridge.update("Speaking", text, reply, false);
                speak(reply);
            });
        });
    }

    private void speak(String reply) {
        if (mTts != null && !mMuted && reply != null && !reply.isEmpty()) {
            mTts.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "aerix_voice_" + System.currentTimeMillis());
        }
    }

    @Override
    public void onDestroyView() {
        if (mRecognizer != null) { mRecognizer.destroy(); mRecognizer = null; }
        if (mTts != null) { mTts.stop(); mTts.shutdown(); mTts = null; }
        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        mExec.shutdownNow();
        super.onDestroy();
    }
}
