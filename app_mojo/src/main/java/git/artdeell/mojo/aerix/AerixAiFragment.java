package git.artdeell.mojo.aerix;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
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
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import git.artdeell.mojo.Tools;
import git.artdeell.mojo.aerix.compose.AuroraAiChatBridge;
import git.artdeell.mojo.aerix.compose.AuroraAiMsgItem;
import git.artdeell.mojo.aerix.compose.AuroraAiThreadItem;

/**
 * Aurora Console Liquid Glass Aerix AI workspace powered by Jetpack Compose + Material 3.
 * Preserves chat threads, smartChat, Crash Doctor log analysis, Discord fallback, and image generation.
 */
public class AerixAiFragment extends Fragment {
    public static final String TAG = "AerixAiFragment";
    private static final String DISCORD_URL = "https://discord.gg/cNhGmbjBzX";

    private List<AerixStore.AiThread> mThreads = new ArrayList<>();
    private AerixStore.AiThread mActiveThread;
    private boolean mImageMode = false;
    private final ExecutorService mExec = Executors.newSingleThreadExecutor();

    private final ActivityResultLauncher<String[]> mFilePicker =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) handlePickedLog(uri);
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
        mThreads = AerixStore.loadAiThreads(c);
        if (mThreads.isEmpty()) createNewThread(false);
        else mActiveThread = mThreads.get(0);

        ComposeView cv = new ComposeView(c);
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);

        AuroraAiChatBridge.bind(
                cv,
                () -> createNewThread(true),
                this::selectThread,
                this::deleteThread,
                this::sendMessage,
                () -> {
                    mImageMode = !mImageMode;
                    pushSnapshot();
                },
                this::analyzeLatestLog,
                () -> mFilePicker.launch(new String[]{"text/*", "application/octet-stream", "*/*"}),
                () -> Tools.swapFragment(requireActivity(), AerixAiVoiceFragment.class, AerixAiVoiceFragment.TAG, null),
                () -> Tools.swapFragment(requireActivity(), VoiceMacrosFragment.class, VoiceMacrosFragment.TAG, null),
                () -> Tools.swapFragment(requireActivity(), AerixAiSettingsFragment.class, AerixAiSettingsFragment.TAG, null),
                this::openDiscord,
                this::copyText
        );

        pushSnapshot();
        return cv;
    }

    private void createNewThread(boolean push) {
        AerixStore.AiThread t = new AerixStore.AiThread();
        t.id = UUID.randomUUID().toString();
        t.title = "New Chat";
        t.updatedAt = System.currentTimeMillis();
        mThreads.add(0, t);
        mActiveThread = t;
        Context c = getContext();
        if (c != null) AerixStore.saveAiThreads(c, mThreads);
        if (push) pushSnapshot();
    }

    private void selectThread(String id) {
        for (AerixStore.AiThread t : mThreads) {
            if (id.equals(t.id)) {
                mActiveThread = t;
                pushSnapshot();
                return;
            }
        }
    }

    private void deleteThread(String id) {
        for (int i = mThreads.size() - 1; i >= 0; i--) {
            if (id.equals(mThreads.get(i).id)) mThreads.remove(i);
        }
        if (mThreads.isEmpty()) createNewThread(false);
        else if (mActiveThread == null || id.equals(mActiveThread.id)) mActiveThread = mThreads.get(0);
        Context c = getContext();
        if (c != null) AerixStore.saveAiThreads(c, mThreads);
        pushSnapshot();
    }

    private void sendMessage(String text) {
        if (mActiveThread == null) createNewThread(false);
        if ("New Chat".equals(mActiveThread.title)) {
            mActiveThread.title = text.length() > 26 ? text.substring(0, 26) + "…" : text;
        }
        addUserMessage(text, null);

        AerixStore.AiSettings settings = AerixStore.loadAiSettings(requireContext());
        boolean wantsImage = mImageMode || text.toLowerCase(Locale.US).startsWith("generate image")
                || text.toLowerCase(Locale.US).startsWith("/image ");

        if (wantsImage) {
            Toast.makeText(requireContext(), "Generating image...", Toast.LENGTH_SHORT).show();
            mExec.execute(() -> {
                try {
                    String saved = AerixAiClient.generateAndSaveImage(requireContext(), settings, text);
                    if (!isAdded()) return;
                    requireActivity().runOnUiThread(() -> {
                        AerixStore.AiMessage msg = new AerixStore.AiMessage();
                        msg.isUser = false;
                        msg.timestamp = System.currentTimeMillis();
                        msg.text = "Generated for: " + text;
                        msg.imagePath = saved;
                        mActiveThread.messages.add(msg);
                        saveAndPush();
                    });
                } catch (Exception e) {
                    if (isAdded()) requireActivity().runOnUiThread(() ->
                            addBotMessage("Image generation failed: " + e.getMessage(), false, null));
                }
            });
            return;
        }

        if (settings.offlineCrashDoctor && (text.contains("Exception") || text.contains("Crash") || text.length() > 240)) {
            runCrashDoctor("Pasted Log", text);
            return;
        }

        addBotMessage("Thinking...", false, null);
        final int thinkingIdx = mActiveThread.messages.size() - 1;
        mExec.execute(() -> {
            String reply = AerixAiClient.smartChat(requireContext(), settings, mActiveThread.messages, text);
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                if (thinkingIdx >= 0 && thinkingIdx < mActiveThread.messages.size()
                        && "Thinking...".equals(mActiveThread.messages.get(thinkingIdx).text)) {
                    mActiveThread.messages.remove(thinkingIdx);
                }
                addBotMessage(reply, reply.startsWith("[Offline]"), null);
            });
        });
    }

    private void analyzeLatestLog() {
        List<File> candidates = new ArrayList<>();
        candidates.add(new File(Tools.DIR_GAME_HOME, "latestlog.txt"));
        candidates.add(new File(Tools.DIR_GAME_HOME, "logs/latest.log"));
        addNewestFile(candidates, new File(Tools.DIR_GAME_HOME, "crash-reports"));
        try {
            git.artdeell.mojo.instances.Instance inst = git.artdeell.mojo.instances.Instances.loadSelectedInstance();
            if (inst != null) {
                File dir = inst.getGameDirectory();
                candidates.add(new File(dir, "latestlog.txt"));
                candidates.add(new File(dir, "logs/latest.log"));
                addNewestFile(candidates, new File(dir, "crash-reports"));
            }
        } catch (Exception ignored) {}

        File chosen = null;
        for (File f : candidates) {
            if (f != null && f.isFile() && f.length() > 0) {
                if (chosen == null || f.lastModified() > chosen.lastModified()) chosen = f;
            }
        }
        if (chosen == null) {
            addUserMessage("Check latest log & device health", null);
            addBotMessage("No crash log found yet — live health check:\n\n"
                    + AerixLocalBrain.buildDiagnostics(requireContext()), false, null);
            return;
        }
        try (FileInputStream fis = new FileInputStream(chosen)) {
            addUserMessage("Analyze crash report: " + chosen.getName(), chosen.getName());
            runCrashDoctor(chosen.getName(), readStream(fis));
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Failed to read log: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void handlePickedLog(Uri uri) {
        try (InputStream is = requireContext().getContentResolver().openInputStream(uri)) {
            String name = uri.getLastPathSegment() == null ? "uploaded_log.txt" : uri.getLastPathSegment();
            addUserMessage("Analyze uploaded file: " + name, name);
            runCrashDoctor(name, readStream(is));
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Couldn't read selected file", Toast.LENGTH_SHORT).show();
        }
    }

    private void runCrashDoctor(String name, String raw) {
        AerixStore.AiSettings s = AerixStore.loadAiSettings(requireContext());
        CrashDoctor.Diagnosis d = CrashDoctor.analyze(raw, s.redactTokens);
        StringBuilder sb = new StringBuilder();
        sb.append(d.summary).append("\n\n");
        for (int i = 0; i < d.steps.size(); i++) {
            sb.append(i + 1).append(". ").append(d.steps.get(i)).append("\n");
        }
        AerixStore.AiMessage msg = new AerixStore.AiMessage();
        msg.isUser = false;
        msg.timestamp = System.currentTimeMillis();
        msg.diagnosisCause = d.cause;
        msg.diagnosisConfidence = d.confidence;
        msg.diagnosisAction = d.actionLabel;
        msg.text = sb.toString().trim();
        msg.showDiscordFallback = d.needsDiscord;
        mActiveThread.messages.add(msg);
        saveAndPush();
    }

    private void addUserMessage(String text, String attachName) {
        AerixStore.AiMessage m = new AerixStore.AiMessage();
        m.isUser = true;
        m.text = text;
        m.attachmentName = attachName;
        m.timestamp = System.currentTimeMillis();
        mActiveThread.messages.add(m);
        mActiveThread.updatedAt = m.timestamp;
        saveAndPush();
    }

    private void addBotMessage(String text, boolean showDiscord, String imagePath) {
        AerixStore.AiMessage m = new AerixStore.AiMessage();
        m.isUser = false;
        m.text = text;
        m.imagePath = imagePath;
        m.showDiscordFallback = showDiscord;
        m.timestamp = System.currentTimeMillis();
        mActiveThread.messages.add(m);
        mActiveThread.updatedAt = m.timestamp;
        saveAndPush();
    }

    private void saveAndPush() {
        Context c = getContext();
        if (c != null) AerixStore.saveAiThreads(c, mThreads);
        pushSnapshot();
    }

    private void pushSnapshot() {
        List<AuroraAiThreadItem> ts = new ArrayList<>(mThreads.size());
        for (AerixStore.AiThread t : mThreads) {
            ts.add(new AuroraAiThreadItem(
                    t.id,
                    t.title == null ? "Chat" : t.title,
                    t.messages.size(),
                    mActiveThread != null && t.id.equals(mActiveThread.id)
            ));
        }
        List<AuroraAiMsgItem> ms = new ArrayList<>();
        if (mActiveThread != null) {
            for (int i = 0; i < mActiveThread.messages.size(); i++) {
                AerixStore.AiMessage m = mActiveThread.messages.get(i);
                ms.add(new AuroraAiMsgItem(
                        m.timestamp + "_" + i,
                        m.isUser,
                        m.text == null ? "" : m.text,
                        m.attachmentName,
                        m.imagePath,
                        m.diagnosisCause,
                        m.diagnosisConfidence,
                        m.diagnosisAction,
                        m.showDiscordFallback
                ));
            }
        }
        AuroraAiChatBridge.update(
                ts,
                ms,
                mActiveThread == null ? "Aerix AI" : mActiveThread.title,
                mImageMode,
                mThreads.size() + " saved chats"
        );
    }

    private void openDiscord() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(DISCORD_URL)));
        } catch (Exception e) {
            Toast.makeText(requireContext(), DISCORD_URL, Toast.LENGTH_SHORT).show();
        }
    }

    private void copyText(String text) {
        if (text == null || text.isEmpty()) return;
        ClipboardManager cm = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("Aerix AI", text));
            Toast.makeText(requireContext(), "Copied", Toast.LENGTH_SHORT).show();
        }
    }

    private static void addNewestFile(List<File> out, File dir) {
        if (dir == null || !dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) return;
        Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        out.add(files[0]);
    }

    private static String readStream(InputStream is) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = is.read(buf)) != -1 && baos.size() < 256 * 1024) baos.write(buf, 0, n);
        return new String(baos.toByteArray(), StandardCharsets.UTF_8);
    }

    @Override
    public void onDestroy() {
        mExec.shutdownNow();
        super.onDestroy();
    }
}
