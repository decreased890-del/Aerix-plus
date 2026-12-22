package git.artdeell.mojo.aerix;

import android.Manifest;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;

/**
 * Aerix AI Live Voice Chat screen with animated waveform orb, SpeechRecognizer,
 * TextToSpeech, language switcher, and spoken Voice Macro execution.
 */
public class AerixAiVoiceFragment extends Fragment {
    public static final String TAG = "AerixAiVoiceFragment";

    private VoiceOrbView mOrb;
    private TextView mStatusTv, mUserCaption, mAiCaption;
    private Button mLangBtn;
    private SpeechRecognizer mRecognizer;
    private TextToSpeech mTts;
    private boolean mMuted = false;
    private boolean mSpeakerOn = true;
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

        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(AerixUi.bgForTheme(c));
        int p = AerixUi.dp(c, 16);
        root.setPadding(p, AerixUi.dp(c, 8), p, p);

        LinearLayout hdr = AerixUi.header(c, "AERIX AI • VOICE", v -> requireActivity().onBackPressed());
        mLangBtn = AerixUi.outlineButton(c, mSettings.languageLabel + " ▾");
        mLangBtn.setMinHeight(AerixUi.dp(c, 32));
        mLangBtn.setMinimumHeight(AerixUi.dp(c, 32));
        mLangBtn.setOnClickListener(v -> Tools.swapFragment(requireActivity(), AerixAiSettingsFragment.class, AerixAiSettingsFragment.TAG, null));
        hdr.addView(mLangBtn);
        hdr.addView(AerixUi.spaceH(c, 8));
        hdr.addView(AerixUi.badge(c, "LIVE", AerixUi.OK, AerixUi.CARD_ALT));
        root.addView(hdr);

        LinearLayout center = new LinearLayout(c);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER);

        mOrb = new VoiceOrbView(c);
        center.addView(mOrb, new LinearLayout.LayoutParams(AerixUi.dp(c, 150), AerixUi.dp(c, 150)));

        mStatusTv = AerixUi.body(c, "Tap mic to speak", 13f, AerixUi.CREAM);
        mStatusTv.setGravity(Gravity.CENTER);
        center.addView(mStatusTv);

        LinearLayout capCard = AerixUi.card(c, 12);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(AerixUi.dp(c, 460), ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = AerixUi.dp(c, 10);
        mUserCaption = AerixUi.body(c, "Try: \"Aerix, check my RAM\" or \"Why did my game crash?\"", 12.5f, AerixUi.TEXT);
        mUserCaption.setGravity(Gravity.CENTER);
        mAiCaption = AerixUi.body(c, "", 11.5f, AerixUi.MUTED);
        mAiCaption.setGravity(Gravity.CENTER);
        capCard.addView(mUserCaption);
        capCard.addView(mAiCaption);
        center.addView(capCard, clp);

        root.addView(center, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Quick Ask fallback bar (for devices without Google Speech Services)
        LinearLayout quickBar = new LinearLayout(c);
        quickBar.setOrientation(LinearLayout.HORIZONTAL);
        quickBar.setGravity(Gravity.CENTER_VERTICAL);
        quickBar.setPadding(0, 0, 0, AerixUi.dp(c, 8));
        android.widget.EditText quickInput = AerixUi.input(c, "Type anything to ask by voice...");
        quickBar.addView(quickInput, new LinearLayout.LayoutParams(0, AerixUi.dp(c, 38), 1f));
        quickBar.addView(AerixUi.spaceH(c, 8));
        Button quickSend = AerixUi.primaryButton(c, "ASK");
        quickSend.setOnClickListener(v -> {
            String q = quickInput.getText().toString().trim();
            if (!q.isEmpty()) {
                quickInput.setText("");
                handleSpoken(q);
            }
        });
        quickBar.addView(quickSend, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, AerixUi.dp(c, 38)));
        root.addView(quickBar);

        // Bottom dock
        LinearLayout dock = new LinearLayout(c);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setGravity(Gravity.CENTER);

        ImageButton muteBtn = AerixUi.iconButton(c, R.drawable.ic_aerix_mic);
        muteBtn.setOnClickListener(v -> {
            mMuted = !mMuted;
            muteBtn.setAlpha(mMuted ? 0.35f : 1f);
            if (mMuted) stopListening();
        });
        ImageButton micBtn = new ImageButton(c);
        micBtn.setImageResource(R.drawable.ic_aerix_mic);
        micBtn.setBackground(AerixUi.roundRect(AerixUi.CREAM, AerixUi.CREAM, AerixUi.dp(c, 28), 0));
        int mp = AerixUi.dp(c, 14);
        micBtn.setPadding(mp, mp, mp, mp);
        micBtn.setColorFilter(AerixUi.INK);
        micBtn.setOnClickListener(v -> toggleMic());

        ImageButton endBtn = AerixUi.iconButton(c, R.drawable.ic_aerix_close);
        endBtn.setOnClickListener(v -> requireActivity().onBackPressed());

        dock.addView(muteBtn, new LinearLayout.LayoutParams(AerixUi.dp(c, 44), AerixUi.dp(c, 44)));
        dock.addView(AerixUi.spaceH(c, 14));
        dock.addView(micBtn, new LinearLayout.LayoutParams(AerixUi.dp(c, 56), AerixUi.dp(c, 56)));
        dock.addView(AerixUi.spaceH(c, 14));
        dock.addView(endBtn, new LinearLayout.LayoutParams(AerixUi.dp(c, 44), AerixUi.dp(c, 44)));
        root.addView(dock);

        initTts(c);
        return root;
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
        if (mListening) { stopListening(); return; }
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            mMicPerm.launch(Manifest.permission.RECORD_AUDIO);
            return;
        }
        startListening();
    }

    private void startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(requireContext())) {
            Toast.makeText(requireContext(), "Speech recognition unavailable on this device", Toast.LENGTH_SHORT).show();
            return;
        }
        if (mRecognizer == null) {
            mRecognizer = SpeechRecognizer.createSpeechRecognizer(requireContext());
            mRecognizer.setRecognitionListener(new RecognitionListener() {
                @Override public void onReadyForSpeech(Bundle params) { mStatusTv.setText("Listening..."); mOrb.setActive(true); }
                @Override public void onBeginningOfSpeech() {}
                @Override public void onRmsChanged(float rmsdB) { mOrb.setAmplitude(rmsdB); }
                @Override public void onBufferReceived(byte[] buffer) {}
                @Override public void onEndOfSpeech() { mStatusTv.setText("Thinking..."); mListening = false; }
                @Override public void onError(int error) {
                    mOrb.setActive(false);
                    mListening = false;
                    String msg = "Tap mic to speak";
                    if (error == SpeechRecognizer.ERROR_NO_MATCH) msg = "Didn't catch that — tap mic to try again";
                    else if (error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) msg = "No speech detected — tap mic";
                    else if (error == SpeechRecognizer.ERROR_AUDIO) msg = "Audio error — check microphone";
                    else if (error == SpeechRecognizer.ERROR_NETWORK || error == SpeechRecognizer.ERROR_NETWORK_TIMEOUT) msg = "Speech needs internet — use Quick Ask below";
                    mStatusTv.setText(msg);
                }
                @Override public void onResults(Bundle results) {
                    mOrb.setActive(false);
                    mListening = false;
                    ArrayList<String> list = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (list != null && !list.isEmpty()) handleSpoken(list.get(0));
                }
                @Override public void onPartialResults(Bundle partialResults) {
                    ArrayList<String> list = partialResults.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (list != null && !list.isEmpty() && mSettings.showCaptions) mUserCaption.setText(list.get(0));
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
        mOrb.setActive(false);
        if (mRecognizer != null) mRecognizer.stopListening();
        mStatusTv.setText("Paused");
    }

    private void handleSpoken(String text) {
        mUserCaption.setText(text);
        String lower = text.toLowerCase(Locale.US);

        // 1. Check Voice Macros first
        List<AerixStore.VoiceMacro> macros = AerixStore.loadVoiceMacros(requireContext());
        for (AerixStore.VoiceMacro m : macros) {
            if (!m.enabled) continue;
            if (lower.contains(m.phrase.toLowerCase(Locale.US))) {
                executeMacro(m);
                return;
            }
        }

        // 2. Real AI answer to ANY question (configured API -> free real LLM -> offline fallback)
        mStatusTv.setText("Thinking...");
        mOrb.setActive(true);
        mExec.execute(() -> {
            String reply = AerixAiClient.smartChat(requireContext(), mSettings, null, text);
            if (isAdded()) {
                requireActivity().runOnUiThread(() -> {
                    mOrb.setActive(false);
                    speak(reply);
                });
            }
        });
    }

    private void executeMacro(AerixStore.VoiceMacro m) {
        Context c = requireContext();
        if ("ram".equals(m.actionType)) {
            ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            if (am != null) am.getMemoryInfo(mi);
            long freeMb = mi.availMem / (1024L * 1024L);
            long totalMb = mi.totalMem / (1024L * 1024L);
            speak("You have " + freeMb + " megabytes free out of " + totalMb + " megabytes.");
        } else if ("open_url".equals(m.actionType) && m.target != null && !m.target.isEmpty()) {
            speak("Opening " + m.phrase);
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(m.target))); } catch (Exception ignored) {}
        } else if ("mute".equals(m.actionType)) {
            AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
            if (am != null && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_TOGGLE_MUTE, 0);
            }
            speak("Toggled audio mute.");
        } else {
            speak("Triggered macro: " + m.phrase);
        }
    }

    private void speak(String reply) {
        mAiCaption.setText("Aerix AI: " + reply);
        mStatusTv.setText("Ready");
        if (mSpeakerOn && mTts != null) {
            mTts.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "aerix_voice");
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mRecognizer != null) { mRecognizer.destroy(); mRecognizer = null; }
        if (mTts != null) { mTts.shutdown(); mTts = null; }
        mExec.shutdownNow();
    }
}
