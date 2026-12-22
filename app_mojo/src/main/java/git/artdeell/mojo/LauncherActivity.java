package git.artdeell.mojo;

import static android.content.res.Configuration.ORIENTATION_PORTRAIT;
import android.Manifest;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.system.Os;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentContainerView;
import androidx.fragment.app.FragmentManager;

import com.kdt.mcgui.ProgressLayout;

import git.artdeell.mojo.authenticator.accounts.Accounts;
import git.artdeell.mojo.extra.ExtraConstants;
import git.artdeell.mojo.extra.ExtraCore;
import git.artdeell.mojo.extra.ExtraListener;
import git.artdeell.mojo.aerix.AerixAiFragment;
import git.artdeell.mojo.aerix.AerixAiSettingsFragment;
import git.artdeell.mojo.aerix.AerixAiVoiceFragment;
import git.artdeell.mojo.aerix.AerixHubFragment;
import git.artdeell.mojo.aerix.ControlMarketplaceFragment;
import git.artdeell.mojo.aerix.CrosshairSettingsFragment;
import git.artdeell.mojo.aerix.FloatingOverlaySettingsFragment;
import git.artdeell.mojo.aerix.ModUpdatesFragment;
import git.artdeell.mojo.aerix.PlaytimeStatsFragment;
import git.artdeell.mojo.aerix.QuickAppsFragment;
import git.artdeell.mojo.aerix.ServersFragment;
import git.artdeell.mojo.aerix.StorageCleanerFragment;
import git.artdeell.mojo.aerix.VoiceMacrosFragment;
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
import git.artdeell.mojo.utils.lifecycle.ContextAwareDoneListener;
import git.artdeell.mojo.utils.lifecycle.ContextExecutor;
import git.artdeell.mojo.modding.modpacks.imagecache.IconCacheJanitor;
import git.artdeell.mojo.prefs.LauncherPreferences;
import git.artdeell.mojo.prefs.screens.LauncherPreferenceFragment;
import git.artdeell.mojo.progresskeeper.ProgressKeeper;
import git.artdeell.mojo.progresskeeper.TaskCountListener;
import git.artdeell.mojo.services.ProgressServiceKeeper;
import git.artdeell.mojo.tasks.mojson.MoJsonExtras;
import git.artdeell.mojo.tasks.AsyncVersionList;
import git.artdeell.mojo.tasks.mojson.MoJsonDownloader;
import git.artdeell.mojo.utils.NotificationUtils;

public class LauncherActivity extends BaseActivity {
    public static final String SETTING_FRAGMENT_TAG = "SETTINGS_FRAGMENT";

    private FragmentContainerView mFragmentView;
    private View mTopBar;
    private View mSidebarRail;
    private ImageButton mNavHomeButton;
    private ImageButton mNavInstancesButton;
    private ImageButton mNavModsButton;
    private ImageButton mNavQuickAppsButton;
    private ImageButton mNavAiButton;
    private ImageButton mNavServersButton;
    private ImageButton mNavToolsButton;
    private ImageButton mSettingsButton;
    private ProgressLayout mProgressLayout;
    private ProgressServiceKeeper mProgressServiceKeeper;
    private NotificationManager mNotificationManager;
    private static ActivityResultLauncher<String> mRequestPermissionLauncher;

    /* Updates active rail highlight and header layering per visible fragment */
    private final FragmentManager.FragmentLifecycleCallbacks mFragmentCallbackListener = new FragmentManager.FragmentLifecycleCallbacks() {
        @Override
        public void onFragmentResumed(@NonNull FragmentManager fm, @NonNull Fragment f) {
            updateShellForFragment(f);
        }
    };

    /* Listener for the back button in settings */
    private final ExtraListener<String> mBackPreferenceListener = (key, value) -> {
        if(value.equals("true")) onBackPressed();
        return false;
    };

    /* Listener for the auth method selection screen */
    private final ExtraListener<Boolean> mSelectAuthMethod = (key, value) -> {
        // The "false" value is used to stop auth method selection
        FragmentManager manager = getSupportFragmentManager();
        if(!value || manager.isStateSaved()) return false;
        Fragment fragment = manager.findFragmentById(mFragmentView.getId());
        // Allow starting the add account only from the main menu, should it be moved to fragment itself ?
        if(!(fragment instanceof MainMenuFragment)) return false;

        Tools.swapFragment(this, SelectAuthFragment.class, SelectAuthFragment.TAG, null);
        return false;
    };

    private final View.OnClickListener mHomeButtonListener = v -> {
        FragmentManager manager = getSupportFragmentManager();
        if (manager.isStateSaved()) return;
        Tools.backToMainMenu(this);
    };

    private final View.OnClickListener mInstancesButtonListener = v -> {
        FragmentManager manager = getSupportFragmentManager();
        if (manager.isStateSaved()) return;
        Fragment fragment = manager.findFragmentById(mFragmentView.getId());
        if (!(fragment instanceof LibraryFragment)) {
            Tools.swapFragment(this, LibraryFragment.class, LibraryFragment.TAG, null);
        }
    };

    private final View.OnClickListener mModsButtonListener = v -> {
        FragmentManager manager = getSupportFragmentManager();
        if (manager.isStateSaved()) return;
        Fragment fragment = manager.findFragmentById(mFragmentView.getId());
        if (!(fragment instanceof SearchModFragment)) {
            Tools.swapFragment(this, SearchModFragment.class, SearchModFragment.TAG, null);
        }
    };

    private final View.OnClickListener mQuickAppsButtonListener = v -> {
        FragmentManager manager = getSupportFragmentManager();
        if (manager.isStateSaved()) return;
        Fragment fragment = manager.findFragmentById(mFragmentView.getId());
        if (!(fragment instanceof QuickAppsFragment)) {
            Tools.swapFragment(this, QuickAppsFragment.class, QuickAppsFragment.TAG, null);
        }
    };

    private final View.OnClickListener mAiButtonListener = v -> {
        FragmentManager manager = getSupportFragmentManager();
        if (manager.isStateSaved()) return;
        Fragment fragment = manager.findFragmentById(mFragmentView.getId());
        if (!(fragment instanceof AerixAiFragment)) {
            Tools.swapFragment(this, AerixAiFragment.class, AerixAiFragment.TAG, null);
        }
    };

    private final View.OnClickListener mServersButtonListener = v -> {
        FragmentManager manager = getSupportFragmentManager();
        if (manager.isStateSaved()) return;
        Fragment fragment = manager.findFragmentById(mFragmentView.getId());
        if (!(fragment instanceof ServersFragment)) {
            Tools.swapFragment(this, ServersFragment.class, ServersFragment.TAG, null);
        }
    };

    private final View.OnClickListener mToolsButtonListener = v -> {
        FragmentManager manager = getSupportFragmentManager();
        if (manager.isStateSaved()) return;
        Fragment fragment = manager.findFragmentById(mFragmentView.getId());
        if (!(fragment instanceof AerixHubFragment)) {
            Tools.swapFragment(this, AerixHubFragment.class, AerixHubFragment.TAG, null);
        }
    };

    /* Listener for the settings fragment */
    private final View.OnClickListener mSettingButtonListener = v -> {
        FragmentManager manager = getSupportFragmentManager();
        if(manager.isStateSaved()) return;
        Fragment fragment = manager.findFragmentById(mFragmentView.getId());
        if(fragment instanceof LauncherPreferenceFragment){
            Tools.backToMainMenu(this);
        } else {
            Tools.swapFragment(this, LauncherPreferenceFragment.class, SETTING_FRAGMENT_TAG, null);
        }
    };

    private final ExtraListener<Boolean> mLaunchGameListener = (key, value) -> {
        if(!ProgressLayout.ensureNoOngoingTasks(this)) return false;

        Instance selectedInstance = Instances.loadSelectedInstance();

        if(selectedInstance == null) {
            Toast.makeText(this, R.string.no_instance, Toast.LENGTH_LONG).show();
            return false;
        }

        if(selectedInstance.installer != null) {
            selectedInstance.installer.start();
            return false;
        }

        if (!Tools.isValidString(selectedInstance.versionId)){
            Toast.makeText(this, R.string.error_no_version, Toast.LENGTH_LONG).show();
            return false;
        }

        if(Accounts.getCurrent() == null){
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
        // Hide the notification that starts the game if there are tasks executing.
        // Prevents the user from trying to launch the game with tasks ongoing.
        if(taskCount > 0) {
            Tools.runOnUiThread(() ->
                    mNotificationManager.cancel(NotificationUtils.NOTIFICATION_ID_GAME_START)
            );
        }
        return false;
    };

    @Override
    protected boolean shouldIgnoreNotch() {
        return getResources().getConfiguration().orientation == ORIENTATION_PORTRAIT;
    }

    @Override
    public boolean setFullscreen() {
        return true;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mojo_ui);
        MoJsonDownloader.prepareSubstitutionMap(getAssets());

        try {
            Os.setenv("TMPDIR", Tools.DIR_CACHE.getAbsolutePath(), true);
         }
        catch (Exception e) {
            throw new RuntimeException(e);
        }

        IconCacheJanitor.runJanitor();

        getWindow().setBackgroundDrawable(null);
        bindViews();
        mRequestPermissionLauncher = this.registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isAllowed -> {
                    if(!isAllowed) Tools.runOnUiThread(() -> Toast.makeText(this, R.string.notification_permission_toast, Toast.LENGTH_LONG).show());
                }
        );
        checkNotificationPermission();
        if(LauncherPreferences.PREF_MIGRATION_NOTICE)
            MojoApplication.sExecutorService.submit(this::checkPreviousInstalls);

        mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        ProgressKeeper.addTaskCountListener(mDoubleLaunchPreventionListener);
        ProgressKeeper.addTaskCountListener((mProgressServiceKeeper = new ProgressServiceKeeper(this)));

        mNavHomeButton.setOnClickListener(mHomeButtonListener);
        mNavInstancesButton.setOnClickListener(mInstancesButtonListener);
        mNavModsButton.setOnClickListener(mModsButtonListener);
        mNavQuickAppsButton.setOnClickListener(mQuickAppsButtonListener);
        mNavAiButton.setOnClickListener(mAiButtonListener);
        mNavServersButton.setOnClickListener(mServersButtonListener);
        mNavToolsButton.setOnClickListener(mToolsButtonListener);
        mSettingsButton.setOnClickListener(mSettingButtonListener);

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

    private void updateShellForFragment(@NonNull Fragment f) {
        boolean isHome = f instanceof MainMenuFragment;
        boolean isAuthFullscreen = f instanceof SelectAuthFragment
                || f instanceof LocalLoginFragment
                || f instanceof WebViewCompletionFragment;
        boolean isInstances = f instanceof LibraryFragment || f instanceof InstanceEditorFragment || f instanceof ProfileTypeSelectFragment;
        boolean isMods = f instanceof SearchModFragment;
        boolean isQuickApps = f instanceof QuickAppsFragment || f instanceof FloatingOverlaySettingsFragment;
        boolean isAi = f instanceof AerixAiFragment || f instanceof AerixAiVoiceFragment || f instanceof AerixAiSettingsFragment || f instanceof VoiceMacrosFragment;
        boolean isServers = f instanceof ServersFragment;
        boolean isTools = f instanceof AerixHubFragment || f instanceof CrosshairSettingsFragment
                || f instanceof ModUpdatesFragment || f instanceof ControlMarketplaceFragment
                || f instanceof StorageCleanerFragment || f instanceof PlaytimeStatsFragment;
        boolean isSettings = f instanceof LauncherPreferenceFragment;

        mSidebarRail.setVisibility(isAuthFullscreen ? View.GONE : View.VISIBLE);
        mTopBar.setVisibility(isAuthFullscreen ? View.GONE : View.VISIBLE);

        setRailItemActive(mNavHomeButton, isHome);
        setRailItemActive(mNavInstancesButton, isInstances);
        setRailItemActive(mNavModsButton, isMods);
        setRailItemActive(mNavQuickAppsButton, isQuickApps);
        setRailItemActive(mNavAiButton, isAi);
        setRailItemActive(mNavServersButton, isServers);
        setRailItemActive(mNavToolsButton, isTools);
        setRailItemActive(mSettingsButton, isSettings);

        ViewGroup.LayoutParams lp = mFragmentView.getLayoutParams();
        if (lp instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) lp;
            int targetTop = (isHome || isAuthFullscreen) ? 0 : dp(56);
            if (mlp.topMargin != targetTop) {
                mlp.topMargin = targetTop;
                mFragmentView.setLayoutParams(mlp);
            }
        }
        mTopBar.setBackgroundColor(isHome ? Color.TRANSPARENT : Color.parseColor("#0D0D0F"));
    }

    private void setRailItemActive(@NonNull ImageButton button, boolean active) {
        button.setBackgroundResource(active ? R.drawable.aerix_rail_item_active : R.drawable.aerix_rail_item_ripple);
        if (active) {
            button.setColorFilter(Color.parseColor("#F1EDE6"));
        } else {
            button.setColorFilter(Color.parseColor("#9C978E"));
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onResume() {
        super.onResume();
        ContextExecutor.setActivity(this);
        InstanceInstaller.postInstallCheck(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        ContextExecutor.clearActivity();
    }

    @Override
    protected void onStart() {
        super.onStart();
        getSupportFragmentManager().registerFragmentLifecycleCallbacks(mFragmentCallbackListener, true);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mProgressLayout.cleanUpObservers();
        ProgressKeeper.removeTaskCountListener(mProgressLayout);
        ProgressKeeper.removeTaskCountListener(mProgressServiceKeeper);
        ExtraCore.removeExtraListenerFromValue(ExtraConstants.BACK_PREFERENCE, mBackPreferenceListener);
        ExtraCore.removeExtraListenerFromValue(ExtraConstants.SELECT_AUTH_METHOD, mSelectAuthMethod);
        ExtraCore.removeExtraListenerFromValue(ExtraConstants.LAUNCH_GAME, mLaunchGameListener);

        getSupportFragmentManager().unregisterFragmentLifecycleCallbacks(mFragmentCallbackListener);
    }

    /** Custom implementation to feel more natural when a backstack isn't present */
    @Override
    public void onBackPressed() {
        MicrosoftLoginFragment fragment = (MicrosoftLoginFragment) getVisibleFragment(MicrosoftLoginFragment.TAG);
        if(fragment != null){
            if(fragment.canGoBack()){
                fragment.goBack();
                return;
            }
        }

        super.onBackPressed();
    }

    @SuppressWarnings("SameParameterValue")
    private Fragment getVisibleFragment(String tag){
        Fragment fragment = getSupportFragmentManager().findFragmentByTag(tag);
        if(fragment != null && fragment.isVisible()) {
            return fragment;
        }
        return null;
    }

    @SuppressWarnings("unused")
    private Fragment getVisibleFragment(int id){
        Fragment fragment = getSupportFragmentManager().findFragmentById(id);
        if(fragment != null && fragment.isVisible()) {
            return fragment;
        }
        return null;
    }

    public void askForPermission(int minApi, final String permission) {
        if(Build.VERSION.SDK_INT < minApi) return;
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
        if(LauncherPreferences.PREF_SKIP_NOTIFICATION_PERMISSION_CHECK ||
            this.checkForPermission(33, Manifest.permission.POST_NOTIFICATIONS)) {
            return;
        }
        showNotificationPermissionReasoning();
    }

    // Call async
    private void checkPreviousInstalls(){
        final String[] packages = {"git.artdeell.mjlaunch", "git.artdeell.mjlaunch.debug", "git.artdeell.mjlaunch.pub"};
        for(String s : packages){
            Intent i = getPackageManager().getLaunchIntentForPackage(s);
            if(i == null) continue;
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
                .setNegativeButton(android.R.string.cancel, (d, w)-> handleNoNotificationPermission())
                .show();
    }

    private void handleNoNotificationPermission() {
        LauncherPreferences.PREF_SKIP_NOTIFICATION_PERMISSION_CHECK = true;
        LauncherPreferences.DEFAULT_PREF.edit()
                .putBoolean(LauncherPreferences.PREF_KEY_SKIP_NOTIFICATION_CHECK, true)
                .apply();
    }

    /** Stuff all the view boilerplate here */
    private void bindViews(){
        mFragmentView = findViewById(R.id.container_fragment);
        mTopBar = findViewById(R.id.aerix_top_bar);
        mSidebarRail = findViewById(R.id.aerix_sidebar_rail);
        mNavHomeButton = findViewById(R.id.nav_home_button);
        mNavInstancesButton = findViewById(R.id.nav_instances_button);
        mNavModsButton = findViewById(R.id.nav_mods_button);
        mNavQuickAppsButton = findViewById(R.id.nav_quick_apps_button);
        mNavAiButton = findViewById(R.id.nav_ai_button);
        mNavServersButton = findViewById(R.id.nav_servers_button);
        mNavToolsButton = findViewById(R.id.nav_tools_button);
        mSettingsButton = findViewById(R.id.setting_button);
        mProgressLayout = findViewById(R.id.progress_layout);
    }
}
