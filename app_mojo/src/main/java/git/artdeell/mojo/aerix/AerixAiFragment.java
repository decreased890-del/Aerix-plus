package git.artdeell.mojo.aerix;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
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

import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;

/**
 * Aerix AI tab: normal chat, offline Crash Doctor log analysis, Discord fallback card
 * (https://discord.gg/cNhGmbjBzX), image generation with Gallery auto-save, and local history.
 */
public class AerixAiFragment extends Fragment {
    public static final String TAG = "AerixAiFragment";

    private List<AerixStore.AiThread> mThreads = new ArrayList<>();
    private AerixStore.AiThread mActiveThread;
    private LinearLayout mSidePanel, mThreadListView, mMessagesView;
    private ImageButton mExpandHistoryBtn, mCollapseHistoryBtn;
    private boolean mHistoryCollapsed = false;
    private ScrollView mMsgScroll;
    private EditText mInput, mSearchThreads;
    private TextView mStorageTv, mHeaderTitle;
    private Button mImageToggleBtn;
    private boolean mImageMode = false;
    private String mThreadFilter = "";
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

        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setBackgroundColor(AerixUi.BG_DARK);
        int p = AerixUi.dp(c, 10);
        root.setPadding(p, AerixUi.dp(c, 6), p, p);

        // LEFT: Local History Sidebar (smoothly collapsible!)
        mSidePanel = AerixUi.card(c, 10);
        Button newBtn = AerixUi.primaryButton(c, "+ NEW CHAT");
        newBtn.setOnClickListener(v -> createNewThread(true));
        mSidePanel.addView(newBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AerixUi.dp(c, 34)));

        mSearchThreads = AerixUi.input(c, "Search chats...");
        mSearchThreads.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                mThreadFilter = s == null ? "" : s.toString().trim().toLowerCase(Locale.US);
                renderThreads();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, AerixUi.dp(c, 34));
        slp.topMargin = AerixUi.dp(c, 8);
        mSidePanel.addView(mSearchThreads, slp);

        ScrollView tScroll = new ScrollView(c);
        mThreadListView = new LinearLayout(c);
        mThreadListView.setOrientation(LinearLayout.VERTICAL);
        tScroll.addView(mThreadListView);
        LinearLayout.LayoutParams tslp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        tslp.topMargin = AerixUi.dp(c, 8);
        mSidePanel.addView(tScroll, tslp);

        // Bottom row: "Stored locally" + small minimize chevron button (red-boxed area!)
        LinearLayout sideFoot = new LinearLayout(c);
        sideFoot.setOrientation(LinearLayout.HORIZONTAL);
        sideFoot.setGravity(Gravity.CENTER_VERTICAL);
        sideFoot.setPadding(AerixUi.dp(c, 2), AerixUi.dp(c, 6), 0, 0);

        mStorageTv = AerixUi.body(c, "Stored locally", 10f, AerixUi.SUBTLE);
        sideFoot.addView(mStorageTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        mCollapseHistoryBtn = AerixUi.iconButton(c, R.drawable.ic_aerix_back);
        mCollapseHistoryBtn.setContentDescription("Minimize chat history");
        mCollapseHistoryBtn.setBackground(AerixUi.roundRect(AerixUi.CARD_ALT, AerixUi.BORDER, AerixUi.dp(c, 7), 1));
        int cp = AerixUi.dp(c, 5);
        mCollapseHistoryBtn.setPadding(cp, cp, cp, cp);
        mCollapseHistoryBtn.setOnClickListener(v -> toggleHistorySidebar());
        sideFoot.addView(mCollapseHistoryBtn, new LinearLayout.LayoutParams(AerixUi.dp(c, 26), AerixUi.dp(c, 26)));

        mSidePanel.addView(sideFoot);
        LinearLayout.LayoutParams sideLp = new LinearLayout.LayoutParams(AerixUi.dp(c, 196), ViewGroup.LayoutParams.MATCH_PARENT);
        sideLp.setMarginEnd(AerixUi.dp(c, 10));
        root.addView(mSidePanel, sideLp);

        // RIGHT: Main Chat Area
        LinearLayout main = new LinearLayout(c);
        main.setOrientation(LinearLayout.VERTICAL);

        // Header
        LinearLayout hdr = new LinearLayout(c);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.setPadding(0, 0, 0, AerixUi.dp(c, 6));

        // Expand history button (shown smoothly when sidebar is collapsed)
        mExpandHistoryBtn = AerixUi.iconButton(c, R.drawable.ic_aerix_chevron_right);
        mExpandHistoryBtn.setContentDescription("Open chat history");
        mExpandHistoryBtn.setBackground(AerixUi.roundRect(AerixUi.CARD_ALT, AerixUi.BORDER, AerixUi.dp(c, 8), 1));
        int ep = AerixUi.dp(c, 6);
        mExpandHistoryBtn.setPadding(ep, ep, ep, ep);
        mExpandHistoryBtn.setVisibility(View.GONE);
        mExpandHistoryBtn.setOnClickListener(v -> toggleHistorySidebar());
        LinearLayout.LayoutParams exLp = new LinearLayout.LayoutParams(AerixUi.dp(c, 32), AerixUi.dp(c, 32));
        exLp.setMarginEnd(AerixUi.dp(c, 8));
        hdr.addView(mExpandHistoryBtn, exLp);

        mHeaderTitle = AerixUi.title(c, "AERIX AI", 15f);
        mHeaderTitle.setLetterSpacing(0.14f);
        hdr.addView(mHeaderTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button voiceBtn = AerixUi.outlineButton(c, "VOICE");
        voiceBtn.setMinHeight(AerixUi.dp(c, 32));
        voiceBtn.setMinimumHeight(AerixUi.dp(c, 32));
        voiceBtn.setOnClickListener(v -> Tools.swapFragment(requireActivity(), AerixAiVoiceFragment.class, AerixAiVoiceFragment.TAG, null));
        hdr.addView(voiceBtn);

        hdr.addView(AerixUi.spaceH(c, 6));
        Button macroBtn = AerixUi.outlineButton(c, "MACROS");
        macroBtn.setMinHeight(AerixUi.dp(c, 32));
        macroBtn.setMinimumHeight(AerixUi.dp(c, 32));
        macroBtn.setOnClickListener(v -> Tools.swapFragment(requireActivity(), VoiceMacrosFragment.class, VoiceMacrosFragment.TAG, null));
        hdr.addView(macroBtn);

        hdr.addView(AerixUi.spaceH(c, 6));
        ImageButton gear = AerixUi.iconButton(c, R.drawable.ic_aerix_nav_settings);
        gear.setLayoutParams(new LinearLayout.LayoutParams(AerixUi.dp(c, 32), AerixUi.dp(c, 32)));
        gear.setOnClickListener(v -> Tools.swapFragment(requireActivity(), AerixAiSettingsFragment.class, AerixAiSettingsFragment.TAG, null));
        hdr.addView(gear);
        main.addView(hdr);

        // Messages
        mMsgScroll = new ScrollView(c);
        mMessagesView = new LinearLayout(c);
        mMessagesView.setOrientation(LinearLayout.VERTICAL);
        mMsgScroll.addView(mMessagesView);
        main.addView(mMsgScroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Composer card
        LinearLayout comp = AerixUi.card(c, 8);
        LinearLayout toolsRow = new LinearLayout(c);
        toolsRow.setOrientation(LinearLayout.HORIZONTAL);
        toolsRow.setGravity(Gravity.CENTER_VERTICAL);

        Button latestLog = AerixUi.outlineButton(c, "Latest Log");
        latestLog.setTextSize(10f);
        latestLog.setMinHeight(AerixUi.dp(c, 28));
        latestLog.setMinimumHeight(AerixUi.dp(c, 28));
        latestLog.setOnClickListener(v -> analyzeLatestLog());
        toolsRow.addView(latestLog);

        toolsRow.addView(AerixUi.spaceH(c, 6));
        Button upload = AerixUi.outlineButton(c, "Upload Report");
        upload.setTextSize(10f);
        upload.setMinHeight(AerixUi.dp(c, 28));
        upload.setMinimumHeight(AerixUi.dp(c, 28));
        upload.setOnClickListener(v -> mFilePicker.launch(new String[]{"text/*", "*/*"}));
        toolsRow.addView(upload);

        toolsRow.addView(AerixUi.spaceH(c, 6));
        mImageToggleBtn = AerixUi.outlineButton(c, "IMAGE");
        mImageToggleBtn.setTextSize(10f);
        mImageToggleBtn.setMinHeight(AerixUi.dp(c, 28));
        mImageToggleBtn.setMinimumHeight(AerixUi.dp(c, 28));
        mImageToggleBtn.setOnClickListener(v -> {
            mImageMode = !mImageMode;
            AerixUi.stylePill(c, mImageToggleBtn, mImageMode);
            mInput.setHint(mImageMode ? "Describe an image to generate..." : "Ask Aerix AI, paste a crash log, or describe an image...");
        });
        toolsRow.addView(mImageToggleBtn);

        toolsRow.addView(AerixUi.spaceH(c, 6));
        Button discordBtn = AerixUi.outlineButton(c, "Discord");
        discordBtn.setTextSize(10f);
        discordBtn.setMinHeight(AerixUi.dp(c, 28));
        discordBtn.setMinimumHeight(AerixUi.dp(c, 28));
        discordBtn.setOnClickListener(v -> openDiscord());
        toolsRow.addView(discordBtn);
        comp.addView(toolsRow);

        LinearLayout inputRow = new LinearLayout(c);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams irlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        irlp.topMargin = AerixUi.dp(c, 6);

        mInput = AerixUi.input(c, "Ask Aerix AI, paste a crash log, or describe an image...");
        mInput.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEND);
        mInput.setOnEditorActionListener((v, actionId, event) -> {
            onSend();
            return true;
        });
        inputRow.addView(mInput, new LinearLayout.LayoutParams(0, AerixUi.dp(c, 38), 1f));
        inputRow.addView(AerixUi.spaceH(c, 8));
        ImageButton send = new ImageButton(c);
        send.setImageResource(R.drawable.ic_aerix_send);
        send.setBackground(AerixUi.roundRect(AerixUi.CREAM, AerixUi.CREAM, AerixUi.dp(c, 19), 0));
        int sp = AerixUi.dp(c, 9);
        send.setPadding(sp, sp, sp, sp);
        send.setScaleType(ImageView.ScaleType.FIT_CENTER);
        send.setOnClickListener(v -> onSend());
        inputRow.addView(send, new LinearLayout.LayoutParams(AerixUi.dp(c, 38), AerixUi.dp(c, 38)));
        comp.addView(inputRow, irlp);
        main.addView(comp);

        root.addView(main, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        renderThreads();
        renderMessages();
        return root;
    }

    private void createNewThread(boolean rerender) {
        AerixStore.AiThread t = new AerixStore.AiThread();
        t.id = UUID.randomUUID().toString();
        t.title = "New Chat";
        t.updatedAt = System.currentTimeMillis();
        AerixStore.AiMessage welcome = new AerixStore.AiMessage();
        welcome.isUser = false;
        welcome.timestamp = t.updatedAt;
        welcome.text = "Hi! I'm Aerix AI. Tap Latest Log or Upload Report for instant offline crash diagnosis, chat with me, use Voice Mode, or ask me to generate images (auto-saved to Pictures/AERIX AI/).";
        t.messages.add(welcome);
        mThreads.add(0, t);
        mActiveThread = t;
        AerixStore.saveAiThreads(requireContext(), mThreads);
        if (rerender) { renderThreads(); renderMessages(); }
    }

    private void renderThreads() {
        Context c = getContext();
        if (c == null || mThreadListView == null) return;
        mThreadListView.removeAllViews();
        for (AerixStore.AiThread t : mThreads) {
            if (!mThreadFilter.isEmpty() && !t.title.toLowerCase(Locale.US).contains(mThreadFilter)) continue;
            boolean active = mActiveThread != null && mActiveThread.id.equals(t.id);
            LinearLayout row = new LinearLayout(c);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(AerixUi.roundRect(active ? 0xFF232220 : AerixUi.CARD_ALT,
                    active ? AerixUi.CREAM : AerixUi.BORDER, AerixUi.dp(c, 8), 1));
            int p = AerixUi.dp(c, 8);
            row.setPadding(p, p, p / 2, p);
            TextView tv = AerixUi.body(c, t.title, 11.5f, active ? AerixUi.CREAM : AerixUi.TEXT);
            tv.setSingleLine(true);
            row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            ImageButton del = AerixUi.iconButton(c, R.drawable.ic_aerix_close);
            del.setLayoutParams(new LinearLayout.LayoutParams(AerixUi.dp(c, 22), AerixUi.dp(c, 22)));
            del.setPadding(4, 4, 4, 4);
            del.setOnClickListener(v -> {
                mThreads.remove(t);
                if (mThreads.isEmpty()) createNewThread(false);
                else if (mActiveThread == t) mActiveThread = mThreads.get(0);
                AerixStore.saveAiThreads(c, mThreads);
                renderThreads();
                renderMessages();
            });
            row.addView(del);
            row.setOnClickListener(v -> { mActiveThread = t; renderThreads(); renderMessages(); });
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = AerixUi.dp(c, 5);
            mThreadListView.addView(row, rlp);
        }
        long bytes = AerixStore.getAiChatStorageBytes(c) + AerixStore.getFolderSizeBytes(AerixStore.getAiImagesDir(c));
        mStorageTv.setText("Stored locally • " + AerixStore.formatSize(bytes));
    }

    private void renderMessages() {
        Context c = getContext();
        if (c == null || mMessagesView == null || mActiveThread == null) return;
        mMessagesView.removeAllViews();
        for (AerixStore.AiMessage m : mActiveThread.messages) {
            LinearLayout wrap = new LinearLayout(c);
            wrap.setOrientation(LinearLayout.VERTICAL);
            wrap.setGravity(m.isUser ? Gravity.END : Gravity.START);
            LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            wlp.bottomMargin = AerixUi.dp(c, 8);

            LinearLayout bubble = AerixUi.card(c, 10);
            if (m.isUser) {
                bubble.setBackground(AerixUi.roundRect(0xFF252421, AerixUi.BORDER_STRONG, AerixUi.dp(c, 12), 1));
            }
            if (m.attachmentName != null && !m.attachmentName.isEmpty()) {
                bubble.addView(AerixUi.badge(c, "Attached: " + m.attachmentName, AerixUi.CREAM, AerixUi.CARD_ALT));
            }
            if (m.diagnosisCause != null) {
                TextView cause = AerixUi.title(c, "Likely Cause: " + m.diagnosisCause, 13f);
                cause.setTextColor(AerixUi.CREAM);
                bubble.addView(cause);
                bubble.addView(AerixUi.badge(c, m.diagnosisConfidence + " CONFIDENCE • TOKENS REDACTED", AerixUi.TEXT, AerixUi.CARD_ALT));
            }
            if (m.text != null && !m.text.isEmpty()) {
                TextView tv = AerixUi.body(c, m.text, 12f, AerixUi.TEXT);
                tv.setPadding(0, AerixUi.dp(c, 4), 0, 0);
                bubble.addView(tv);
            }
            if (m.imagePath != null) {
                Bitmap bmp = BitmapFactory.decodeFile(m.imagePath);
                if (bmp != null) {
                    ImageView iv = new ImageView(c);
                    iv.setImageBitmap(bmp);
                    iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(AerixUi.dp(c, 220), AerixUi.dp(c, 180));
                    ilp.topMargin = AerixUi.dp(c, 6);
                    bubble.addView(iv, ilp);
                    bubble.addView(AerixUi.body(c, "Auto-saved to Pictures/AERIX AI/", 10f, AerixUi.OK));
                    Button share = AerixUi.outlineButton(c, "SHARE");
                    share.setMinHeight(AerixUi.dp(c, 28));
                    share.setMinimumHeight(AerixUi.dp(c, 28));
                    share.setOnClickListener(v -> shareFile(new File(m.imagePath)));
                    bubble.addView(share);
                }
            }
            if (m.showDiscordFallback) {
                LinearLayout disc = new LinearLayout(c);
                disc.setOrientation(LinearLayout.VERTICAL);
                disc.setBackground(AerixUi.roundRect(0xFF14131D, 0xFF5865F2, AerixUi.dp(c, 10), AerixUi.dp(c, 1)));
                int dp = AerixUi.dp(c, 10);
                disc.setPadding(dp, dp, dp, dp);
                disc.addView(AerixUi.title(c, "Still stuck? Ask the AERIX devs", 12.5f));
                disc.addView(AerixUi.body(c, "discord.gg/cNhGmbjBzX", 11f, 0xFF9EA8FF));
                LinearLayout row = new LinearLayout(c);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.topMargin = AerixUi.dp(c, 6);
                Button copy = AerixUi.outlineButton(c, "COPY REPORT");
                copy.setOnClickListener(v -> copyText(m.cleanReport == null ? m.text : m.cleanReport));
                Button join = AerixUi.primaryButton(c, "JOIN DISCORD");
                join.setOnClickListener(v -> openDiscord());
                row.addView(copy);
                row.addView(AerixUi.spaceH(c, 8));
                row.addView(join);
                disc.addView(row, rlp);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                dlp.topMargin = AerixUi.dp(c, 8);
                bubble.addView(disc, dlp);
            }
            wrap.addView(bubble, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            mMessagesView.addView(wrap, wlp);
        }
        mMsgScroll.post(() -> mMsgScroll.fullScroll(View.FOCUS_DOWN));
    }

    private void toggleHistorySidebar() {
        if (mSidePanel == null) return;
        Context c = getContext();
        if (c == null) return;
        final int fullW = AerixUi.dp(c, 196);
        final int fullMargin = AerixUi.dp(c, 10);
        final boolean collapsing = !mHistoryCollapsed;
        mHistoryCollapsed = collapsing;

        if (!collapsing) {
            mSidePanel.setVisibility(View.VISIBLE);
            mExpandHistoryBtn.setVisibility(View.GONE);
        }
        int startW = collapsing ? mSidePanel.getWidth() : 0;
        int endW = collapsing ? 0 : fullW;
        if (startW == 0 && collapsing) startW = fullW;

        android.animation.ValueAnimator anim = android.animation.ValueAnimator.ofInt(startW, endW);
        anim.setDuration(240);
        anim.setInterpolator(new android.view.animation.DecelerateInterpolator());
        anim.addUpdateListener(va -> {
            int val = (int) va.getAnimatedValue();
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) mSidePanel.getLayoutParams();
            lp.width = val;
            lp.setMarginEnd(fullW > 0 ? (fullMargin * val / fullW) : 0);
            mSidePanel.setLayoutParams(lp);
            mSidePanel.setAlpha(fullW > 0 ? ((float) val / fullW) : 1f);
        });
        anim.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                if (collapsing) {
                    mSidePanel.setVisibility(View.GONE);
                    mExpandHistoryBtn.setVisibility(View.VISIBLE);
                }
            }
        });
        anim.start();
    }

    private void onSend() {
        String text = mInput.getText().toString().trim();
        if (text.isEmpty()) return;
        mInput.setText("");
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
                        saveAndRefresh();
                    });
                } catch (Exception e) {
                    if (isAdded()) requireActivity().runOnUiThread(() -> addBotMessage("Image generation failed: " + e.getMessage(), false, null));
                }
            });
            return;
        }

        // If looks like a pasted crash log, run Crash Doctor first
        if (settings.offlineCrashDoctor && (text.contains("Exception") || text.contains("Crash") || text.length() > 240)) {
            runCrashDoctor("Pasted Log", text);
            return;
        }

        // Works out of the box via Built-in Local AI Brain if no custom API key is set!
        if (!AerixAiClient.isConfigured(settings)) {
            String localReply = AerixLocalBrain.reply(requireContext(), text, settings);
            addBotMessage(localReply, false, null);
            return;
        }

        mExec.execute(() -> {
            try {
                String reply = AerixAiClient.chat(settings, mActiveThread.messages, text);
                if (isAdded()) requireActivity().runOnUiThread(() -> addBotMessage(reply, false, null));
            } catch (Exception e) {
                if (isAdded()) requireActivity().runOnUiThread(() -> {
                    String fallback = AerixLocalBrain.reply(requireContext(), text, settings);
                    addBotMessage("Cloud API unreachable (" + e.getMessage() + "). Falling back to Built-in AI:\n\n" + fallback, true, null);
                });
            }
        });
    }

    private void analyzeLatestLog() {
        List<File> candidates = new ArrayList<>();
        candidates.add(new File(Tools.DIR_GAME_HOME, "latestlog.txt"));
        candidates.add(new File(Tools.DIR_GAME_HOME, "logs/latest.log"));
        File crashDir = new File(Tools.DIR_GAME_HOME, "crash-reports");
        addNewestFile(candidates, crashDir);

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
                if (chosen == null || f.lastModified() > chosen.lastModified()) {
                    chosen = f;
                }
            }
        }

        if (chosen == null) {
            addUserMessage("Check latest log & device health", null);
            addBotMessage("No crash log found yet — here is your live health check instead:\n\n"
                    + AerixLocalBrain.buildDiagnostics(requireContext()), false, null);
            return;
        }
        try (FileInputStream fis = new FileInputStream(chosen)) {
            String raw = readStream(fis);
            addUserMessage("Analyze crash report: " + chosen.getName(), chosen.getName());
            runCrashDoctor(chosen.getName(), raw);
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Failed to read log: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private static void addNewestFile(List<File> out, File dir) {
        if (dir == null || !dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) return;
        Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        out.add(files[0]);
    }

    private void handlePickedLog(Uri uri) {
        try (InputStream is = requireContext().getContentResolver().openInputStream(uri)) {
            String raw = readStream(is);
            String name = uri.getLastPathSegment() == null ? "uploaded_log.txt" : uri.getLastPathSegment();
            addUserMessage("Analyze uploaded file: " + name, name);
            runCrashDoctor(name, raw);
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
        msg.text = sb.toString().trim();
        msg.cleanReport = d.cleanReport;
        msg.showDiscordFallback = true;
        mActiveThread.messages.add(msg);
        if ("New Chat".equals(mActiveThread.title)) mActiveThread.title = d.cause;
        saveAndRefresh();
    }

    private void addUserMessage(String text, @Nullable String attachment) {
        AerixStore.AiMessage m = new AerixStore.AiMessage();
        m.isUser = true;
        m.text = text;
        m.attachmentName = attachment;
        m.timestamp = System.currentTimeMillis();
        mActiveThread.messages.add(m);
        saveAndRefresh();
    }

    private void addBotMessage(String text, boolean showDiscord, @Nullable String report) {
        AerixStore.AiMessage m = new AerixStore.AiMessage();
        m.isUser = false;
        m.text = text;
        m.timestamp = System.currentTimeMillis();
        m.showDiscordFallback = showDiscord;
        m.cleanReport = report;
        mActiveThread.messages.add(m);
        saveAndRefresh();
    }

    private void saveAndRefresh() {
        mActiveThread.updatedAt = System.currentTimeMillis();
        AerixStore.saveAiThreads(requireContext(), mThreads);
        renderThreads();
        renderMessages();
    }

    private void copyText(String s) {
        ClipboardManager cm = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("AERIX Crash Report", s));
        Toast.makeText(requireContext(), "Clean report copied", Toast.LENGTH_SHORT).show();
    }

    private void openDiscord() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(AerixStore.DISCORD_INVITE_URL)));
        } catch (Exception e) {
            Toast.makeText(requireContext(), AerixStore.DISCORD_INVITE_URL, Toast.LENGTH_LONG).show();
        }
    }

    private void shareFile(File f) {
        try {
            Context c = requireContext();
            Uri uri = FileProvider.getUriForFile(c, c.getPackageName() + ".aerix.fileprovider", f);
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("image/png");
            i.putExtra(Intent.EXTRA_STREAM, uri);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(i, "Share image"));
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Saved at Pictures/AERIX AI/", Toast.LENGTH_SHORT).show();
        }
    }

    private static String readStream(InputStream is) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = is.read(buf)) != -1 && bos.size() < 256 * 1024) bos.write(buf, 0, n);
        return new String(bos.toByteArray(), StandardCharsets.UTF_8);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mExec.shutdownNow();
    }
}
