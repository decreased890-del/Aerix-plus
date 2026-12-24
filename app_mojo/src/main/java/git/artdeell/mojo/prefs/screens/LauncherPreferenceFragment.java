package git.artdeell.mojo.prefs.screens;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;

import git.artdeell.mojo.BuildConfig;
import git.artdeell.mojo.LauncherActivity;
import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.aerix.AerixUi;
import android.graphics.Color;
import androidx.compose.ui.platform.ComposeView;
import androidx.compose.ui.platform.ViewCompositionStrategy;
import git.artdeell.mojo.aerix.AerixAiSettingsFragment;
import git.artdeell.mojo.aerix.BackgroundPickerFragment;
import git.artdeell.mojo.aerix.compose.AuroraSettingsBridge;
import git.artdeell.mojo.aerix.compose.AuroraState;
import git.artdeell.mojo.prefs.LauncherPreferences;

/**
 * Aurora Console Liquid Glass Settings & Atmosphere dashboard (Jetpack Compose + Material 3),
 * while sub-screens inherit PreferenceFragmentCompat with translucent glass backing.
 */
public class LauncherPreferenceFragment extends PreferenceFragmentCompat implements SharedPreferences.OnSharedPreferenceChangeListener {
    protected Runnable mVisibilityUpdater = () -> {};

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        if (getClass() == LauncherPreferenceFragment.class) {
            return buildAuroraSettingsCompose(requireContext());
        }
        return super.onCreateView(inflater, container, savedInstanceState);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        if (getClass() != LauncherPreferenceFragment.class) {
            view.setBackgroundColor(Color.argb(128, 12, 26, 36));
            int padTop = (int) (68f * getResources().getDisplayMetrics().density);
            view.setPadding(view.getPaddingLeft(), padTop, view.getPaddingRight(), view.getPaddingBottom());
            super.onViewCreated(view, savedInstanceState);
        } else {
            view.setBackgroundColor(Color.TRANSPARENT);
        }
    }

    @Override
    public void onCreatePreferences(Bundle b, String str) {
        if (getClass() == LauncherPreferenceFragment.class) {
            return;
        }
        mVisibilityUpdater = this::updateVisibility;
        addPreferencesFromResource(R.xml.pref_main);
        setupNotificationRequestPreference();
    }

    private View buildAuroraSettingsCompose(Context c) {
        AuroraState.syncFromStore(c);
        String ramTag = LauncherPreferences.PREF_RAM_ALLOCATION > 0
                ? (LauncherPreferences.PREF_RAM_ALLOCATION + " MB") : "Auto RAM";
        String rendererTag = (LauncherPreferences.PREF_RENDERER != null && !LauncherPreferences.PREF_RENDERER.isEmpty())
                ? LauncherPreferences.PREF_RENDERER.toUpperCase() : "AUTO";
        if (rendererTag.length() > 14) rendererTag = rendererTag.substring(0, 14);

        ComposeView cv = new ComposeView(c);
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);
        AuroraSettingsBridge.bind(
                cv,
                ramTag,
                rendererTag,
                catId -> {
                    if (!isAdded()) return;
                    switch (catId) {
                        case "java":
                            openPrefSubscreen(LauncherPreferenceJavaFragment.class);
                            break;
                        case "video":
                            openPrefSubscreen(LauncherPreferenceVideoFragment.class);
                            break;
                        case "controls":
                            openPrefSubscreen(LauncherPreferenceControlFragment.class);
                            break;
                        case "appearance":
                            Tools.swapFragment(requireActivity(), BackgroundPickerFragment.class, BackgroundPickerFragment.TAG, null);
                            break;
                        case "ai":
                            Tools.swapFragment(requireActivity(), AerixAiSettingsFragment.class, AerixAiSettingsFragment.TAG, null);
                            break;
                        case "misc":
                            openPrefSubscreen(LauncherPreferenceMiscellaneousFragment.class);
                            break;
                    }
                },
                () -> {
                    Activity a = getActivity();
                    if (a instanceof LauncherActivity) {
                        ((LauncherActivity) a).applyCustomBackgroundNow();
                    }
                }
        );
        return cv;
    }

    private View buildAerixSettingsDashboard(Context c) {
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(AerixUi.BG_DARK);
        int pad = AerixUi.dp(c, 20);
        root.setPadding(pad, AerixUi.dp(c, 12), pad, AerixUi.dp(c, 12));

        // Header row (no global AERIX bar)
        LinearLayout hdr = new LinearLayout(c);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.setPadding(0, 0, 0, AerixUi.dp(c, 12));

        ImageButton back = AerixUi.iconButton(c, R.drawable.ic_aerix_back);
        back.setBackground(AerixUi.roundRect(AerixUi.CARD_BG, AerixUi.BORDER, AerixUi.dp(c, 10), 1));
        int bp = AerixUi.dp(c, 9);
        back.setPadding(bp, bp, bp, bp);
        back.setOnClickListener(v -> Tools.backToMainMenu(requireActivity()));
        hdr.addView(back, new LinearLayout.LayoutParams(AerixUi.dp(c, 38), AerixUi.dp(c, 38)));

        hdr.addView(AerixUi.spaceH(c, 14));
        LinearLayout tCol = new LinearLayout(c);
        tCol.setOrientation(LinearLayout.VERTICAL);
        TextView title = AerixUi.title(c, "SETTINGS", 21f);
        title.setTextColor(AerixUi.CREAM);
        title.setLetterSpacing(0.14f);
        tCol.addView(title);
        tCol.addView(AerixUi.body(c, "Configure your game experience and launcher preferences.", 11.5f, AerixUi.MUTED));
        hdr.addView(tCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(hdr);

        ScrollView sv = new ScrollView(c);
        LinearLayout content = new LinearLayout(c);
        content.setOrientation(LinearLayout.VERTICAL);
        sv.addView(content);

        // Live summary tags
        int resScale = LauncherPreferences.PREF_SCALE_FACTOR > 0 ? Math.round(LauncherPreferences.PREF_SCALE_FACTOR * 100f) : 100;
        String ramTag = LauncherPreferences.PREF_RAM_ALLOCATION > 0 ? (LauncherPreferences.PREF_RAM_ALLOCATION + " MB") : "Auto RAM";
        String rendererTag = (LauncherPreferences.PREF_RENDERER != null && !LauncherPreferences.PREF_RENDERER.isEmpty())
                ? LauncherPreferences.PREF_RENDERER.toUpperCase() : "AUTO";

        // Row 1
        LinearLayout r1 = makeRow(c);
        r1.addView(buildSettingCard(c, R.drawable.ic_aerix_monitor,
                getString(R.string.preference_video_title),
                getString(R.string.preference_video_description),
                resScale + "%",
                () -> openPrefSubscreen(LauncherPreferenceVideoFragment.class)), cardLp(c, true));
        r1.addView(buildSettingCard(c, R.drawable.ic_aerix_cpu,
                getString(R.string.preference_java_title),
                getString(R.string.preference_java_description),
                ramTag,
                () -> openPrefSubscreen(LauncherPreferenceJavaFragment.class)), cardLp(c, false));
        content.addView(r1);

        // Row 2
        LinearLayout r2 = makeRow(c);
        r2.addView(buildSettingCard(c, R.drawable.ic_aerix_gamepad,
                getString(R.string.preference_control_title),
                getString(R.string.preference_control_description),
                null,
                () -> openPrefSubscreen(LauncherPreferenceControlFragment.class)), cardLp(c, true));
        r2.addView(buildSettingCard(c, R.drawable.ic_aerix_sliders,
                getString(R.string.preference_misc_title),
                getString(R.string.preference_misc_description),
                rendererTag.length() > 14 ? rendererTag.substring(0, 14) : rendererTag,
                () -> openPrefSubscreen(LauncherPreferenceMiscellaneousFragment.class)), cardLp(c, false));
        content.addView(r2);

        // Row 3
        LinearLayout r3 = makeRow(c);
        r3.addView(buildSettingCard(c, R.drawable.ic_aerix_flask,
                getString(R.string.preference_experimental_title),
                getString(R.string.preference_experimental_description),
                null,
                () -> openPrefSubscreen(LauncherPreferenceExperimentalFragment.class)), cardLp(c, true));
        r3.addView(buildSettingCard(c, R.drawable.ic_aerix_info,
                "About AERIX",
                "Version info, credits, and community support.",
                "v" + BuildConfig.VERSION_NAME,
                () -> new AlertDialog.Builder(c)
                        .setTitle("AERIX Launcher")
                        .setMessage("Version: " + BuildConfig.VERSION_NAME + " (" + BuildConfig.VERSION_CODE + ")\n"
                                + "Package: " + BuildConfig.APPLICATION_ID + "\n\n"
                                + "Community & Support:\nhttps://discord.gg/cNhGmbjBzX")
                        .setPositiveButton("OK", null)
                        .show()), cardLp(c, false));
        content.addView(r3);

        // Quick Toggles card (Force English + Notification Permission)
        LinearLayout quick = AerixUi.card(c, 12);
        LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        qlp.topMargin = AerixUi.dp(c, 4);

        SharedPreferences prefs = LauncherPreferences.DEFAULT_PREF;
        boolean forceEn = prefs != null && prefs.getBoolean("force_english", false);
        AerixUi.switchRow(c, quick, getString(R.string.preference_force_english_title), forceEn, (b, checked) -> {
            if (prefs != null) prefs.edit().putBoolean("force_english", checked).apply();
            LauncherPreferences.loadPreferences(c);
            Toast.makeText(c, "Restart launcher to apply language change", Toast.LENGTH_SHORT).show();
        });

        Activity act = getActivity();
        if (act instanceof LauncherActivity && !((LauncherActivity) act).checkForPermission(33, Manifest.permission.POST_NOTIFICATIONS)) {
            quick.addView(AerixUi.divider(c));
            LinearLayout notifRow = new LinearLayout(c);
            notifRow.setOrientation(LinearLayout.HORIZONTAL);
            notifRow.setGravity(Gravity.CENTER_VERTICAL);
            notifRow.setPadding(0, AerixUi.dp(c, 6), 0, AerixUi.dp(c, 2));
            ImageView ni = new ImageView(c);
            ni.setImageResource(R.drawable.ic_aerix_bell);
            ni.setColorFilter(AerixUi.CREAM);
            notifRow.addView(ni, new LinearLayout.LayoutParams(AerixUi.dp(c, 20), AerixUi.dp(c, 20)));
            notifRow.addView(AerixUi.spaceH(c, 10));
            TextView nt = AerixUi.body(c, getString(R.string.preference_ask_for_notification_title), 12.5f, AerixUi.TEXT);
            notifRow.addView(nt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            ImageView chev = new ImageView(c);
            chev.setImageResource(R.drawable.ic_aerix_chevron_right);
            notifRow.addView(chev, new LinearLayout.LayoutParams(AerixUi.dp(c, 16), AerixUi.dp(c, 16)));
            notifRow.setOnClickListener(v -> ((LauncherActivity) act).askForPermission(33, Manifest.permission.POST_NOTIFICATIONS));
            quick.addView(notifRow);
        }
        content.addView(quick, qlp);

        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return root;
    }

    private LinearLayout makeRow(Context c) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = AerixUi.dp(c, 10);
        row.setLayoutParams(lp);
        return row;
    }

    private LinearLayout.LayoutParams cardLp(Context c, boolean isLeft) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        if (isLeft) lp.setMarginEnd(AerixUi.dp(c, 5));
        else lp.setMarginStart(AerixUi.dp(c, 5));
        return lp;
    }

    private View buildSettingCard(Context c, int iconRes, String title, String desc,
                                  @Nullable String pill, Runnable onClick) {
        LinearLayout card = AerixUi.card(c, 14);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClickable(true);
        card.setFocusable(true);
        card.setMinimumHeight(AerixUi.dp(c, 108));

        LinearLayout top = new LinearLayout(c);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        ImageView icon = new ImageView(c);
        icon.setImageResource(iconRes);
        icon.setColorFilter(AerixUi.CREAM);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(AerixUi.dp(c, 26), AerixUi.dp(c, 26));
        ilp.setMarginEnd(AerixUi.dp(c, 12));
        top.addView(icon, ilp);

        LinearLayout textCol = new LinearLayout(c);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.addView(AerixUi.title(c, title, 14f));
        TextView dTv = AerixUi.body(c, desc, 11f, AerixUi.MUTED);
        dTv.setMaxLines(2);
        textCol.addView(dTv);
        top.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageView chev = new ImageView(c);
        chev.setImageResource(R.drawable.ic_aerix_chevron_right);
        top.addView(chev, new LinearLayout.LayoutParams(AerixUi.dp(c, 16), AerixUi.dp(c, 16)));
        card.addView(top);

        if (pill != null && !pill.isEmpty()) {
            LinearLayout foot = new LinearLayout(c);
            foot.setOrientation(LinearLayout.HORIZONTAL);
            foot.setGravity(Gravity.END);
            LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            flp.topMargin = AerixUi.dp(c, 8);
            foot.addView(AerixUi.badge(c, pill, AerixUi.CREAM, AerixUi.CARD_ALT));
            card.addView(foot, flp);
        }

        card.setOnClickListener(v -> onClick.run());
        return card;
    }

    private void openPrefSubscreen(Class<? extends Fragment> cls) {
        if (!isAdded()) return;
        Tools.swapFragment(requireActivity(), cls, cls.getSimpleName(), null);
    }

    private void updateVisibility(){
        Preference p = findPreference("notification_permission_request");
        if (p != null && getLauncherActivity() != null) {
            p.setVisible(!getLauncherActivity().checkForPermission(33, Manifest.permission.POST_NOTIFICATIONS));
        }
    }

    private void setupNotificationRequestPreference() {
        Preference mRequestNotificationPermissionPreference = findPreference("notification_permission_request");
        if (mRequestNotificationPermissionPreference == null) return;
        Activity activity = getActivity();
        if(activity instanceof LauncherActivity) {
            mRequestNotificationPermissionPreference.setOnPreferenceClickListener(preference -> {
                ((LauncherActivity) activity).askForPermission(33, Manifest.permission.POST_NOTIFICATIONS);
                return true;
            });
        }else{
            mRequestNotificationPermissionPreference.setVisible(false);
        }
        updateVisibility();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getClass() != LauncherPreferenceFragment.class) {
            SharedPreferences sharedPreferences = getPreferenceManager().getSharedPreferences();
            if(sharedPreferences != null) sharedPreferences.registerOnSharedPreferenceChangeListener(this);
            mVisibilityUpdater.run();
        }
    }

    @Override
    public void onPause() {
        if (getClass() != LauncherPreferenceFragment.class) {
            SharedPreferences sharedPreferences = getPreferenceManager().getSharedPreferences();
            if(sharedPreferences != null) sharedPreferences.unregisterOnSharedPreferenceChangeListener(this);
        }
        super.onPause();
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences p, String s) {
        LauncherPreferences.loadPreferences(getContext());
    }

    protected Preference requirePreference(CharSequence key) {
        Preference preference = findPreference(key);
        if(preference != null) return preference;
        throw new IllegalStateException("Preference "+key+" is null");
    }
    @SuppressWarnings("unchecked")
    protected <T extends Preference> T requirePreference(CharSequence key, Class<T> preferenceClass) {
        Preference preference = requirePreference(key);
        if(preferenceClass.isInstance(preference)) return (T)preference;
        throw new IllegalStateException("Preference "+key+" is not an instance of "+preferenceClass.getSimpleName());
    }
    protected LauncherActivity getLauncherActivity(){
        return ((LauncherActivity) getActivity());
    }
}
