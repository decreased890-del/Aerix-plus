package git.artdeell.mojo;

import android.Manifest;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.SurfaceTexture;
import android.graphics.drawable.ColorDrawable;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.system.Os;
import android.view.Gravity;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.compose.ui.platform.ComposeView;
import androidx.compose.ui.platform.ViewCompositionStrategy;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentContainerView;
import androidx.fragment.app.FragmentManager;

import com.kdt.mcgui.ProgressLayout;

import java.io.File;
import java.io.FileInputStream;

import git.artdeell.mojo.aerix.AerixAiFragment;
import git.artdeell.mojo.aerix.AerixAiSettingsFragment;
import git.artdeell.mojo.aerix.AerixAiVoiceFragment;
import git.artdeell.mojo.aerix.AerixHubFragment;
import git.artdeell.mojo.aerix.AerixStore;
import git.artdeell.mojo.aerix.AerixUi;
import git.artdeell.mojo.aerix.BackgroundPickerFragment;
import git.artdeell.mojo.aerix.ControlMarketplaceFragment;
import git.artdeell.mojo.aerix.CrosshairSettingsFragment;
import git.artdeell.mojo.aerix.FloatingOverlaySettingsFragment;
import git.artdeell.mojo.aerix.ModUpdatesFragment;
import git.artdeell.mojo.aerix.PlaytimeStatsFragment;
import git.artdeell.mojo.aerix.ProjectDetailFragment;
import git.artdeell.mojo.aerix.ProjectVersionsFragment;
import git.artdeell.mojo.aerix.QuickAppsFragment;
import git.artdeell.mojo.aerix.ServersFragment;
import git.artdeell.mojo.aerix.SkinPickerFragment;
import git.artdeell.mojo.aerix.StorageCleanerFragment;
import git.artdeell.mojo.aerix.VoiceMacrosFragment;
import git.artdeell.mojo.aerix.compose.AuroraBackdropBridge;
import git.artdeell.mojo.aerix.compose.AuroraNavBridge;
import git.artdeell.mojo.aerix.compose.AuroraState;
import git.artdeell.mojo.authenticator.accounts.Account;
import git.artdeell.mojo.authenticator.accounts.Accounts;
import git.artdeell.mojo.extra.ExtraConstants;
import git.artdeell.mojo.extra.ExtraCore;
import git.artdeell.mojo.extra.ExtraListener;
import git.artdeell.mojo.fragments.InstanceEditorFragment;
import git.artdeell.mojo.fragments.LibraryFragment;
import git.artdeell.mojo.fragments.LocalLoginFragment;
import git.artdeell.mojo.fragments.MainMenuFragment;
import git.artdeell.mojo.fragments.MicrosoftLoginFragment;
import git.artdeell.mojo.fragments.ProfileTypeSelectFragment;
import git.artdeell.mojo.fragments.SearchModFragment;
import git.artdeell.mojo.fragments.SelectAuthFragment;
import git.artdeell.mojo.fragments.WebViewCompletionFragment;
import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.InstanceInstaller;
import git.artdeell.mojo.instances.Instances;
import git.artdeell.mojo.modding.modpacks.imagecache.IconCacheJanitor;
import git.artdeell.mojo.prefs.LauncherPreferences;
import git.artdeell.mojo.prefs.screens.LauncherPreferenceFragment;
import git.artdeell.mojo.progresskeeper.ProgressKeeper;
import git.artdeell.mojo.progresskeeper.TaskCountListener;
import git.artdeell.mojo.services.ProgressServiceKeeper;
import git.artdeell.mojo.tasks.AsyncVersionList;
import git.artdeell.mojo.tasks.mojson.MoJsonDownloader;
import git.artdeell.mojo.tasks.mojson.MoJsonExtras;
import git.artdeell.mojo.utils.NotificationUtils;
import git.artdeell.mojo.utils.lifecycle.ContextAwareDoneListener;
import git.artdeell.mojo.utils.lifecycle.ContextExecutor;

public class LauncherActivity extends BaseActivity {
    public static final String SETTING_FRAGMENT_TAG = "SETTINGS_FRAGMENT";

    private FragmentContainerView mFragmentView;
    private ComposeView mAuroraBackdropView;
    private ComposeView mAuroraTopNavView;
    private View mTopLeftAnchor;
    private View mTopRightAnchor;
    private ImageView mBgImageView;
    private TextureView mBgVideoView;
    private View mBgScrimView;
    private MediaPlayer mBgMediaPlayer;
    private Surface mBgSurface;
    private String mActiveBgVideoPath = "";
    private String mTargetBgVideoPath = "";
    private boolean mBgVideoListenerAttached = false;
    private ProgressLayout mProgressLayout;
    private ProgressServiceKeeper mProgressServiceKeeper;
    private NotificationManager mNotificationManager;
    private static ActivityResultLauncher<String> mRequestPermissionLauncher;

    /* Updates active top glass pill highlight & transparency per visible fragment */
    private final FragmentManager.FragmentLifecycleCallbacks mFragmentCallbackListener = new FragmentManager.FragmentLifecycleCallbacks() {
        @Override
        public void onFragmentResumed(@NonNull FragmentManager fm, @NonNull Fragment f) {
            updateShellForFragment(f);
        }
    };

    /* Listener for the back button in settings */
    private final ExtraListener<String> mBackPreferenceListener = (key, value) -> {
        if (value.equals("true")) onBackPressed();
        return false;
    };

    /* Listener for the auth method selection screen */
    private final ExtraListener<Boolean> mSelectAuthMethod = (key, value) -> {
        FragmentManager manager = getSupportFragmentManager();
        if (!value || manager.isStateSaved()) return false;
        Fragment fragment = manager.findFragmentById(mFragmentView.getId());
        if (!(fragment instanceof MainMenuFragment)) return false;
        Tools.swapFragment(this, SelectAuthFragment.class, SelectAuthFragment.TAG, null);
        return false;
    };

    private final ExtraListener<Boolean> mLaunchGameListener = (key, value) -> {
        if (!ProgressLayout.ensureNoOngoingTasks(this)) return false;

        Instance selectedInstance = Instances.loadSelectedInstance();
        if (selectedInstance == null) {
            Toast.makeText(this, R.string.no_instance, Toast.LENGTH_LONG).show();
            return false;
        }
        if (selectedInstance.installer != null) {
            selectedInstance.installer.start();
            return false;
        }
        if (!Tools.isValidString(selectedInstance.versionId)) {
            Toast.makeText(this, R.string.error_no_version, Toast.LENGTH_LONG).show();
            return false;
        }
        if (Accounts.getCurrent() == null) {
            Toast.makeText(this, R.string.no_saved_accounts, Toast.LENGTH_LONG).show();
            ExtraCore.setValue(ExtraConstants.SELECT_AUTH_METHOD, true);
            return false;
        }
        String normalizedVersionId = MoJsonExtras.normalizeVersionId(selectedInstance.versionId);
        JVersionList.Version mcVersion = MoJsonExtras.getListedVersion(normalizedVersionId);
        new MoJsonDownloader().start(
                this.getAssets(),
                mcVersion,
                normalizedVersionId,
                new ContextAwareDoneListener(this, normalizedVersionId)
        );
        return false;
    };

    private final TaskCountListener mDoubleLaunchPreventionListener = taskCount -> {
        if (taskCount > 0) {
            Tools.runOnUiThread(() ->
                    mNotificationManager.cancel(NotificationUtils.NOTIFICATION_ID_GAME_START)
            );
        }
        return false;
    };

    @Override
    protected boolean shouldIgnoreNotch() {
        return true;
    }

    @Override
    public boolean setFullscreen() {
        return true;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AuroraState.syncFromStore(this);
        setContentView(R.layout.activity_mojo_ui);
        MoJsonDownloader.prepareSubstitutionMap(getAssets());

        try {
            Os.setenv("TMPDIR", Tools.DIR_CACHE.getAbsolutePath(), true);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        IconCacheJanitor.runJanitor();

        getWindow().setBackgroundDrawable(null);
        bindViews();
        setupAuroraComposeShell();
        applyCustomBackgroundNow();

        mRequestPermissionLauncher = this.registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isAllowed -> {
                    if (!isAllowed) {
                        Tools.runOnUiThread(() -> Toast.makeText(this, R.string.notification_permission_toast, Toast.LENGTH_LONG).show());
                    }
                }
        );
        checkNotificationPermission();
        if (LauncherPreferences.PREF_MIGRATION_NOTICE) {
            MojoApplication.sExecutorService.submit(this::checkPreviousInstalls);
        }

        mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        ProgressKeeper.addTaskCountListener(mDoubleLaunchPreventionListener);
        ProgressKeeper.addTaskCountListener((mProgressServiceKeeper = new ProgressServiceKeeper(this)));

        ProgressKeeper.addTaskCountListener(mProgressLayout);
        ExtraCore.addExtraListener(ExtraConstants.BACK_PREFERENCE, mBackPreferenceListener);
        ExtraCore.addExtraListener(ExtraConstants.SELECT_AUTH_METHOD, mSelectAuthMethod);
        ExtraCore.addExtraListener(ExtraConstants.LAUNCH_GAME, mLaunchGameListener);

        new AsyncVersionList().getVersionList(versions -> ExtraCore.setValue(ExtraConstants.RELEASE_TABLE, versions));

        mProgressLayout.observe(ProgressLayout.DOWNLOAD_GAME);
        mProgressLayout.observe(ProgressLayout.UNPACK_RUNTIME);
        mProgressLayout.observe(ProgressLayout.INSTALL_MODPACK);
        mProgressLayout.observe(ProgressLayout.AUTHENTICATE);
        mProgressLayout.observe(ProgressLayout.DOWNLOAD_VERSION_LIST);
        mProgressLayout.observe(ProgressLayout.INSTANCE_INSTALL);
        mProgressLayout.observe(ProgressLayout.DATA_MIGRATION);

        Fragment initial = getSupportFragmentManager().findFragmentById(mFragmentView.getId());
        if (initial != null) updateShellForFragment(initial);
    }

    private void setupAuroraComposeShell() {
        mAuroraBackdropView.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);
        AuroraBackdropBridge.bindBackdrop(mAuroraBackdropView);

        mAuroraTopNavView.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);
        AuroraNavBridge.setBackHandler(() -> getOnBackPressedDispatcher().onBackPressed());
        AuroraNavBridge.bindTopBar(
                mAuroraTopNavView,
                this::navigateToTab,
                () -> {
                    FragmentManager fm = getSupportFragmentManager();
                    if (fm.isStateSaved()) return;
                    Fragment cur = fm.findFragmentById(mFragmentView.getId());
                    if (!(cur instanceof AerixHubFragment)) {
                        Tools.swapFragment(this, AerixHubFragment.class, AerixHubFragment.TAG, null);
                    }
                },
                () -> {
                    FragmentManager fm = getSupportFragmentManager();
                    if (fm.isStateSaved()) return;
                    Fragment cur = fm.findFragmentById(mFragmentView.getId());
                    if (cur instanceof LauncherPreferenceFragment && cur.getClass() == LauncherPreferenceFragment.class) {
                        Tools.backToMainMenu(this);
                    } else {
                        Tools.swapFragment(this, LauncherPreferenceFragment.class, SETTING_FRAGMENT_TAG, null);
                    }
                },
                this::showAccountSwitcherMenu,
                this::showHomeEditMenu,
                this::getCurrentAccountAvatar
        );
    }

    private void navigateToTab(String tabId) {
        FragmentManager fm = getSupportFragmentManager();
        if (fm.isStateSaved()) return;
        Fragment cur = fm.findFragmentById(mFragmentView.getId());
        switch (tabId) {
            case "play":
                if (!(cur instanceof MainMenuFragment)) Tools.backToMainMenu(this);
                break;
            case "library":
                if (!(cur instanceof LibraryFragment)) {
                    Tools.swapFragment(this, LibraryFragment.class, LibraryFragment.TAG, null);
                }
                break;
            case "discover":
                if (!(cur instanceof SearchModFragment)) {
                    Tools.swapFragment(this, SearchModFragment.class, SearchModFragment.TAG, null);
                }
                break;
            case "servers":
                if (!(cur instanceof ServersFragment)) {
                    Tools.swapFragment(this, ServersFragment.class, ServersFragment.TAG, null);
                }
                break;
            case "ai":
                if (!(cur instanceof AerixAiFragment)) {
                    Tools.swapFragment(this, AerixAiFragment.class, AerixAiFragment.TAG, null);
                }
                break;
        }
    }

    private Bitmap getCurrentAccountAvatar() {
        try {
            Account cur = Accounts.getCurrent();
            if (cur != null) {
                AuroraState.updateAccountName(cur.username);
                return cur.getSkinFace();
            }
        } catch (Exception ignored) {}
        return null;
    }

    private void updateShellForFragment(@NonNull Fragment f) {
        boolean isHome = f instanceof MainMenuFragment;
        boolean isComposeNative = isHome
                || f instanceof LibraryFragment
                || f instanceof AerixHubFragment
                || f instanceof SearchModFragment
                || f instanceof ProjectDetailFragment
                || f instanceof ProjectVersionsFragment
                || f instanceof ServersFragment
                || f instanceof AerixAiFragment
                || f instanceof AerixAiVoiceFragment
                || f instanceof AerixAiSettingsFragment
                || f instanceof VoiceMacrosFragment
                || f instanceof PlaytimeStatsFragment
                || f instanceof CrosshairSettingsFragment
                || f instanceof ModUpdatesFragment
                || f instanceof StorageCleanerFragment
                || f instanceof ControlMarketplaceFragment
                || f instanceof FloatingOverlaySettingsFragment
                || f instanceof QuickAppsFragment
                || f instanceof SkinPickerFragment
                || f instanceof BackgroundPickerFragment
                || f instanceof InstanceEditorFragment
                || f instanceof ProfileTypeSelectFragment
                || f instanceof SelectAuthFragment
                || (f.getClass() == LauncherPreferenceFragment.class);
        boolean isAuthFullscreen = f instanceof SelectAuthFragment
                || f instanceof LocalLoginFragment
                || f instanceof WebViewCompletionFragment;
        boolean isInstances = f instanceof LibraryFragment || f instanceof InstanceEditorFragment || f instanceof ProfileTypeSelectFragment;
        boolean isMods = f instanceof SearchModFragment || f instanceof ProjectDetailFragment || f instanceof ProjectVersionsFragment;
        boolean isAi = f instanceof AerixAiFragment || f instanceof AerixAiVoiceFragment || f instanceof AerixAiSettingsFragment || f instanceof VoiceMacrosFragment;
        boolean isServers = f instanceof ServersFragment;
        boolean isTools = f instanceof AerixHubFragment || f instanceof QuickAppsFragment
                || f instanceof FloatingOverlaySettingsFragment || f instanceof CrosshairSettingsFragment
                || f instanceof ModUpdatesFragment || f instanceof ControlMarketplaceFragment
                || f instanceof StorageCleanerFragment || f instanceof PlaytimeStatsFragment;
        boolean isSettings = f instanceof LauncherPreferenceFragment;

        mAuroraTopNavView.setVisibility(isAuthFullscreen ? View.GONE : View.VISIBLE);

        if (isHome) AuroraState.setTab("play");
        else if (isInstances) AuroraState.setTab("library");
        else if (isMods) AuroraState.setTab("discover");
        else if (isServers) AuroraState.setTab("servers");
        else if (isAi) AuroraState.setTab("ai");
        else if (isTools) AuroraState.setTab("tools");
        else if (isSettings) AuroraState.setTab("settings");

        String barTitle = "Aerix Plus";
        if (f instanceof LibraryFragment) barTitle = "Version List";
        else if (f instanceof InstanceEditorFragment) barTitle = "Instance Settings";
        else if (f instanceof ProfileTypeSelectFragment) barTitle = "Install New";
        else if (f instanceof SearchModFragment) barTitle = "Discover";
        else if (f instanceof ProjectDetailFragment) barTitle = "Project Details";
        else if (f instanceof ProjectVersionsFragment) barTitle = "Versions";
        else if (f instanceof ServersFragment) barTitle = "Multiplayer Servers";
        else if (f instanceof AerixAiFragment) barTitle = "Aerix AI";
        else if (f instanceof AerixAiVoiceFragment) barTitle = "AI Voice";
        else if (f instanceof AerixAiSettingsFragment) barTitle = "AI Settings";
        else if (f instanceof VoiceMacrosFragment) barTitle = "Voice Macros";
        else if (f instanceof AerixHubFragment) barTitle = "Tools & Utilities";
        else if (f instanceof PlaytimeStatsFragment) barTitle = "Playtime Stats";
        else if (f instanceof ModUpdatesFragment) barTitle = "Mod Updates";
        else if (f instanceof StorageCleanerFragment) barTitle = "Storage Cleaner";
        else if (f instanceof CrosshairSettingsFragment) barTitle = "Crosshair Studio";
        else if (f instanceof FloatingOverlaySettingsFragment) barTitle = "Floating Overlay";
        else if (f instanceof ControlMarketplaceFragment) barTitle = "Control Layouts";
        else if (f instanceof QuickAppsFragment) barTitle = "Quick Apps";
        else if (f instanceof SkinPickerFragment) barTitle = "Skin Studio";
        else if (f instanceof BackgroundPickerFragment) barTitle = "Wallpapers";
        else if (f instanceof LauncherPreferenceFragment) barTitle = "Settings";
        AuroraState.updateTopBarMeta(barTitle, !isHome);

        // Softly dim wallpaper on inner screens so M3 cards pop cleanly; stay bright on Home
        if (mBgScrimView != null && mBgScrimView.getVisibility() == View.VISIBLE) {
            boolean isDarkMode = AuroraState.INSTANCE.getThemeMode() != git.artdeell.mojo.aerix.compose.ThemeMode.LIGHT;
            if (isHome) {
                mBgScrimView.setBackgroundColor(isDarkMode ? 0x120E140B : 0x08FFFFFF);
            } else {
                mBgScrimView.setBackgroundColor(isDarkMode ? 0x9E10160D : 0x9CEEF4E6);
            }
        }

        // Automatically soften opaque dark legacy backgrounds so M3 surface / wallpaper shows cleanly
        if (f.getView() != null && !isComposeNative && !isAuthFullscreen) {
            applySurfaceTransparency(f.getView());
            int topSafePx = dp(12);
            int botSafePx = dp(68);
            f.getView().setPadding(
                    f.getView().getPaddingLeft(),
                    Math.max(f.getView().getPaddingTop(), topSafePx),
                    f.getView().getPaddingRight(),
                    Math.max(f.getView().getPaddingBottom(), botSafePx)
            );
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onResume() {
        super.onResume();
        AuroraState.syncFromStore(this);
        ContextExecutor.setActivity(this);
        InstanceInstaller.postInstallCheck(this);
        if (mBgMediaPlayer != null) {
            try {
                if (!mBgMediaPlayer.isPlaying()) mBgMediaPlayer.start();
            } catch (Exception e) {
                applyCustomBackgroundNow();
            }
        } else {
            AerixStore.ThemeSettings ts = AerixStore.loadTheme(this);
            if (ts.bgPath != null && !ts.bgPath.isEmpty()) {
                File f = new File(ts.bgPath);
                if (f.isFile() && (ts.bgIsVideo || AerixStore.isVideoFile(f))) {
                    applyCustomBackgroundNow();
                }
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        ContextExecutor.clearActivity();
        if (mBgMediaPlayer != null) {
            try { if (mBgMediaPlayer.isPlaying()) mBgMediaPlayer.pause(); } catch (Exception ignored) {}
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        getSupportFragmentManager().registerFragmentLifecycleCallbacks(mFragmentCallbackListener, true);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        releaseBgVideo();
        mProgressLayout.cleanUpObservers();
        ProgressKeeper.removeTaskCountListener(mProgressLayout);
        ProgressKeeper.removeTaskCountListener(mProgressServiceKeeper);
        ExtraCore.removeExtraListenerFromValue(ExtraConstants.BACK_PREFERENCE, mBackPreferenceListener);
        ExtraCore.removeExtraListenerFromValue(ExtraConstants.SELECT_AUTH_METHOD, mSelectAuthMethod);
        ExtraCore.removeExtraListenerFromValue(ExtraConstants.LAUNCH_GAME, mLaunchGameListener);
        getSupportFragmentManager().unregisterFragmentLifecycleCallbacks(mFragmentCallbackListener);
    }

    @Override
    public void onBackPressed() {
        MicrosoftLoginFragment fragment = (MicrosoftLoginFragment) getVisibleFragment(MicrosoftLoginFragment.TAG);
        if (fragment != null && fragment.canGoBack()) {
            fragment.goBack();
            return;
        }
        super.onBackPressed();
    }

    @SuppressWarnings("SameParameterValue")
    private Fragment getVisibleFragment(String tag) {
        Fragment fragment = getSupportFragmentManager().findFragmentByTag(tag);
        if (fragment != null && fragment.isVisible()) return fragment;
        return null;
    }

    public void askForPermission(int minApi, final String permission) {
        if (Build.VERSION.SDK_INT < minApi) return;
        mRequestPermissionLauncher.launch(permission);
    }

    public boolean checkForPermission(int minApi, final String permission) {
        return Build.VERSION.SDK_INT < minApi ||
                ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_DENIED;
    }

    public boolean checkForPermissionRationale(int minApi, final String permission) {
        return checkForPermission(minApi, permission) || ActivityCompat.shouldShowRequestPermissionRationale(this, permission);
    }

    private void checkNotificationPermission() {
        if (LauncherPreferences.PREF_SKIP_NOTIFICATION_PERMISSION_CHECK ||
                this.checkForPermission(33, Manifest.permission.POST_NOTIFICATIONS)) {
            return;
        }
        showNotificationPermissionReasoning();
    }

    private void checkPreviousInstalls() {
        final String[] packages = {"git.artdeell.mjlaunch", "git.artdeell.mjlaunch.debug", "git.artdeell.mjlaunch.pub"};
        for (String s : packages) {
            Intent i = getPackageManager().getLaunchIntentForPackage(s);
            if (i == null) continue;
            Tools.runOnUiThread(() ->
                    new AlertDialog.Builder(this)
                            .setTitle(R.string.migration_progress_warning_title)
                            .setMessage(R.string.migration_notice)
                            .setPositiveButton(android.R.string.ok, (d, button) -> LauncherPreferences.DEFAULT_PREF.edit().putBoolean("migrationNotice", false).apply())
                            .setOnDismissListener(d -> LauncherPreferences.PREF_MIGRATION_NOTICE = false)
                            .show());
            break;
        }
    }

    private void showNotificationPermissionReasoning() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.notification_permission_dialog_title)
                .setMessage(R.string.notification_permission_dialog_text)
                .setPositiveButton(android.R.string.ok, (d, w) ->
                        askForPermission(33, Manifest.permission.POST_NOTIFICATIONS))
                .setNegativeButton(android.R.string.cancel, (d, w) -> handleNoNotificationPermission())
                .show();
    }

    private void handleNoNotificationPermission() {
        LauncherPreferences.PREF_SKIP_NOTIFICATION_PERMISSION_CHECK = true;
        LauncherPreferences.DEFAULT_PREF.edit()
                .putBoolean(LauncherPreferences.PREF_KEY_SKIP_NOTIFICATION_CHECK, true)
                .apply();
    }

    private void bindViews() {
        mFragmentView = findViewById(R.id.container_fragment);
        mAuroraBackdropView = findViewById(R.id.aurora_backdrop_compose);
        mAuroraTopNavView = findViewById(R.id.aurora_top_nav_compose);
        mTopLeftAnchor = findViewById(R.id.aurora_top_left_anchor);
        mTopRightAnchor = findViewById(R.id.aurora_top_right_anchor);
        mBgImageView = findViewById(R.id.aerix_bg_image);
        mBgVideoView = findViewById(R.id.aerix_bg_video);
        mBgScrimView = findViewById(R.id.aerix_bg_scrim);
        mProgressLayout = findViewById(R.id.progress_layout);
    }

    private void showHomeEditMenu() {
        LinearLayout menu = new LinearLayout(this);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setBackground(AerixUi.glassGradient(0xF0181F16, 0xF0141A12, 0x33A8EA42, AerixUi.dp(this, 18), 1));
        int p = AerixUi.dp(this, 8);
        menu.setPadding(p, p, p, p);

        PopupWindow popup = new PopupWindow(menu, AerixUi.dp(this, 196), ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setElevation(AerixUi.dp(this, 14));

        menu.addView(buildPopupOption(R.drawable.ic_aerix_image, "Backgrounds", () -> {
            popup.dismiss();
            Tools.swapFragment(this, BackgroundPickerFragment.class, BackgroundPickerFragment.TAG, null);
        }));
        menu.addView(buildPopupOption(R.drawable.ic_aerix_user, "Skins & 3D", () -> {
            popup.dismiss();
            Tools.swapFragment(this, SkinPickerFragment.class, SkinPickerFragment.TAG, null);
        }));
        menu.addView(buildPopupOption(R.drawable.ic_aerix_sliders, "Themes", () -> {
            popup.dismiss();
            Tools.swapFragment(this, LauncherPreferenceFragment.class, SETTING_FRAGMENT_TAG, null);
        }));
        popup.showAsDropDown(mTopLeftAnchor, 0, AerixUi.dp(this, 6), Gravity.START);
    }

    private void showAccountSwitcherMenu() {
        LinearLayout menu = new LinearLayout(this);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setBackground(AerixUi.glassGradient(0xF2181F16, 0xF2141A12, 0x33A8EA42, AerixUi.dp(this, 18), 1));
        int p = AerixUi.dp(this, 8);
        menu.setPadding(p, p, p, p);

        PopupWindow popup = new PopupWindow(menu, AerixUi.dp(this, 236), ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setElevation(AerixUi.dp(this, 14));

        try {
            Accounts loaded = Accounts.load();
            for (int i = 0; i < loaded.accounts.size(); i++) {
                final Account acc = loaded.accounts.get(i);
                final boolean active = (i == loaded.selectionIndex);
                String label = active ? "●  " + acc.username : acc.username;
                menu.addView(buildPopupOption(R.drawable.ic_aerix_user, label, () -> {
                    popup.dismiss();
                    Accounts.setCurrent(acc);
                    AuroraState.updateAccountName(acc.username);
                    Toast.makeText(this, "Switched to " + acc.username, Toast.LENGTH_SHORT).show();
                }));
            }
        } catch (Exception ignored) {}

        menu.addView(buildPopupOption(R.drawable.ic_add, "Add / Manage Account", () -> {
            popup.dismiss();
            Tools.swapFragment(this, SelectAuthFragment.class, SelectAuthFragment.TAG, null);
        }));

        popup.showAsDropDown(mTopRightAnchor, -AerixUi.dp(this, 218), AerixUi.dp(this, 6), Gravity.START);
    }

    private View buildPopupOption(int iconRes, String label, Runnable action) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(AerixUi.roundRect(0x18FFFFFF, 0x00000000, AerixUi.dp(this, 12), 0));
        row.setPadding(AerixUi.dp(this, 12), AerixUi.dp(this, 10), AerixUi.dp(this, 12), AerixUi.dp(this, 10));

        ImageView ic = new ImageView(this);
        ic.setImageResource(iconRes);
        ic.setColorFilter(Color.WHITE);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(AerixUi.dp(this, 18), AerixUi.dp(this, 18));
        ilp.setMarginEnd(AerixUi.dp(this, 10));
        row.addView(ic, ilp);

        TextView tv = AerixUi.body(this, label, 13f, Color.WHITE);
        row.addView(tv);
        row.setOnClickListener(v -> action.run());
        return row;
    }

    /** Immediately applies (or clears) custom full-res image/video background with zero restart. */
    public void applyCustomBackgroundNow() {
        AerixStore.ThemeSettings ts = AerixStore.loadTheme(this);
        File bgFile = (ts.bgPath != null && !ts.bgPath.isEmpty()) ? new File(ts.bgPath) : null;
        boolean exists = bgFile != null && bgFile.isFile() && bgFile.length() > 0;
        AuroraState.setCustomBgActive(exists);

        if (!exists) {
            mTargetBgVideoPath = "";
            releaseBgVideo();
            AuroraState.setCustomBgActive(true);
            if (mBgVideoView != null) mBgVideoView.setVisibility(View.GONE);
            if (mBgImageView != null) {
                mBgImageView.setImageResource(R.drawable.aerix_default_wallpaper);
                mBgImageView.setVisibility(View.VISIBLE);
            }
            if (mBgScrimView != null) {
                Fragment cur = getSupportFragmentManager().findFragmentById(mFragmentView.getId());
                boolean isHome = cur == null || cur instanceof MainMenuFragment;
                boolean isDarkMode = AuroraState.INSTANCE.getThemeMode() != git.artdeell.mojo.aerix.compose.ThemeMode.LIGHT;
                mBgScrimView.setBackgroundColor(isHome
                        ? (isDarkMode ? 0x120E140B : 0x08FFFFFF)
                        : (isDarkMode ? 0x9E10160D : 0x9CEEF4E6));
                mBgScrimView.setVisibility(View.VISIBLE);
            }
            return;
        }

        // Verify actual file type by magic bytes so videos always play as videos even if flag drifted
        String fmt = AerixStore.sniffMediaFormat(bgFile);
        if ("html".equals(fmt)) {
            mTargetBgVideoPath = "";
            releaseBgVideo();
            AuroraState.setCustomBgActive(false);
            if (mBgVideoView != null) mBgVideoView.setVisibility(View.GONE);
            if (mBgImageView != null) {
                mBgImageView.setImageDrawable(null);
                mBgImageView.setVisibility(View.GONE);
            }
            return;
        }
        boolean isVideo = "mp4".equals(fmt) || "webm".equals(fmt) || (fmt.isEmpty() && ts.bgIsVideo);
        if (ts.bgIsVideo != isVideo) {
            ts.bgIsVideo = isVideo;
            AerixStore.saveTheme(this, ts);
        }

        if (mBgScrimView != null) {
            Fragment cur = getSupportFragmentManager().findFragmentById(mFragmentView.getId());
            boolean isHome = cur == null || cur instanceof MainMenuFragment;
            boolean isDarkMode = AuroraState.INSTANCE.getThemeMode() != git.artdeell.mojo.aerix.compose.ThemeMode.LIGHT;
            mBgScrimView.setBackgroundColor(isHome
                    ? (isDarkMode ? 0x120E140B : 0x08FFFFFF)
                    : (isDarkMode ? 0x9E10160D : 0x9CEEF4E6));
            mBgScrimView.setVisibility(View.VISIBLE);
        }

        if (isVideo) {
            mTargetBgVideoPath = bgFile.getAbsolutePath();
            if (mBgImageView != null) {
                mBgImageView.setImageDrawable(null);
                mBgImageView.setVisibility(View.GONE);
            }
            if (mBgVideoView != null) {
                mBgVideoView.setOpaque(true);
                ensureBgVideoListener();
                mBgVideoView.setVisibility(View.VISIBLE);
                if (mBgVideoView.isAvailable()) {
                    SurfaceTexture st = mBgVideoView.getSurfaceTexture();
                    if (st != null) startBgVideo(mTargetBgVideoPath, st);
                }
            }
        } else {
            mTargetBgVideoPath = "";
            releaseBgVideo();
            if (mBgVideoView != null) mBgVideoView.setVisibility(View.GONE);
            if (mBgImageView != null) {
                mBgImageView.setVisibility(View.VISIBLE);
                final String path = bgFile.getAbsolutePath();
                MojoApplication.sExecutorService.execute(() -> {
                    Bitmap bmp = BitmapFactory.decodeFile(path);
                    if (bmp != null) {
                        Tools.runOnUiThread(() -> {
                            if (!isDestroyed() && mBgImageView != null) mBgImageView.setImageBitmap(bmp);
                        });
                    }
                });
            }
        }
    }

    private void ensureBgVideoListener() {
        if (mBgVideoView == null || mBgVideoListenerAttached) return;
        mBgVideoListenerAttached = true;
        mBgVideoView.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> applyVideoCenterCrop());
        mBgVideoView.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            @Override
            public void onSurfaceTextureAvailable(@NonNull SurfaceTexture surface, int width, int height) {
                if (!mTargetBgVideoPath.isEmpty()) {
                    startBgVideo(mTargetBgVideoPath, surface);
                }
            }

            @Override
            public void onSurfaceTextureSizeChanged(@NonNull SurfaceTexture surface, int width, int height) {
                applyVideoCenterCrop();
            }

            @Override
            public boolean onSurfaceTextureDestroyed(@NonNull SurfaceTexture surface) {
                releaseBgVideo();
                return true;
            }

            @Override
            public void onSurfaceTextureUpdated(@NonNull SurfaceTexture surface) {}
        });
    }

    private void startBgVideo(String path, SurfaceTexture st) {
        if (path == null || path.isEmpty() || st == null) return;
        if (path.equals(mActiveBgVideoPath) && mBgMediaPlayer != null) {
            try {
                if (!mBgMediaPlayer.isPlaying()) mBgMediaPlayer.start();
                applyVideoCenterCrop();
            } catch (Exception ignored) {
                releaseBgVideo();
            }
            return;
        }
        releaseBgVideo();
        mActiveBgVideoPath = path;
        File videoFile = new File(path);
        if (!videoFile.isFile()) return;
        try {
            Surface surface = new Surface(st);
            mBgSurface = surface;
            MediaPlayer mp = new MediaPlayer();
            mBgMediaPlayer = mp;
            try (FileInputStream fis = new FileInputStream(videoFile)) {
                mp.setDataSource(fis.getFD());
            }
            mp.setSurface(surface);
            mp.setLooping(true);
            mp.setVolume(0f, 0f);
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                    .build());
            mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT);
            mp.setOnPreparedListener(player -> {
                if (player != mBgMediaPlayer || isDestroyed()) {
                    try { player.release(); } catch (Exception ignored) {}
                    return;
                }
                applyVideoCenterCrop();
                try {
                    player.seekTo(0);
                    player.start();
                } catch (Exception ignored) {}
            });
            mp.setOnVideoSizeChangedListener((player, w, h) -> {
                if (player == mBgMediaPlayer) applyVideoCenterCrop();
            });
            mp.setOnCompletionListener(player -> {
                if (player == mBgMediaPlayer) {
                    try {
                        player.seekTo(0);
                        player.start();
                    } catch (Exception ignored) {}
                }
            });
            mp.setOnErrorListener((player, what, extra) -> {
                if (player == mBgMediaPlayer) releaseBgVideo();
                return true;
            });
            mp.prepareAsync();
        } catch (Exception e) {
            releaseBgVideo();
        }
    }

    private void applyVideoCenterCrop() {
        if (mBgMediaPlayer == null || mBgVideoView == null) return;
        int vw, vh;
        try {
            vw = mBgMediaPlayer.getVideoWidth();
            vh = mBgMediaPlayer.getVideoHeight();
        } catch (Exception ignored) {
            return;
        }
        int cw = mBgVideoView.getWidth();
        int ch = mBgVideoView.getHeight();
        if (vw <= 0 || vh <= 0 || cw <= 0 || ch <= 0) return;

        float scaleX = (float) cw / vw;
        float scaleY = (float) ch / vh;
        float scale = Math.max(scaleX, scaleY);
        float scaledW = vw * scale;
        float scaledH = vh * scale;
        float dx = (cw - scaledW) / 2f;
        float dy = (ch - scaledH) / 2f;

        Matrix matrix = new Matrix();
        matrix.setScale(scaledW / cw, scaledH / ch);
        matrix.postTranslate(dx, dy);
        mBgVideoView.setTransform(matrix);
    }

    private void releaseBgVideo() {
        mActiveBgVideoPath = "";
        MediaPlayer mp = mBgMediaPlayer;
        mBgMediaPlayer = null;
        if (mp != null) {
            try { mp.setOnPreparedListener(null); } catch (Exception ignored) {}
            try { mp.setOnCompletionListener(null); } catch (Exception ignored) {}
            try { mp.setOnErrorListener(null); } catch (Exception ignored) {}
            try { mp.setOnVideoSizeChangedListener(null); } catch (Exception ignored) {}
            try { if (mp.isPlaying()) mp.stop(); } catch (Exception ignored) {}
            try { mp.reset(); } catch (Exception ignored) {}
            try { mp.release(); } catch (Exception ignored) {}
        }
        Surface s = mBgSurface;
        mBgSurface = null;
        if (s != null) {
            try { s.release(); } catch (Exception ignored) {}
        }
    }

    /** Turns opaque dark/black root surfaces translucent so the Aurora horizon / live video shines through. */
    private void applySurfaceTransparency(View root) {
        if (root == null) return;
        android.graphics.drawable.Drawable bg = root.getBackground();
        if (bg instanceof ColorDrawable) {
            int col = ((ColorDrawable) bg).getColor();
            int alpha = Color.alpha(col);
            int lum = (Color.red(col) + Color.green(col) + Color.blue(col)) / 3;
            if (alpha > 200 && lum < 36) {
                root.setBackgroundColor(Color.TRANSPARENT);
            }
        }
    }
}
