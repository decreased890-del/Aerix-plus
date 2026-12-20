package git.artdeell.mojo.fragments;

import static git.artdeell.mojo.Tools.openPath;
import static git.artdeell.mojo.Tools.shareLog;

import android.content.Context;
import android.content.Intent;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Outline;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.kdt.mcgui.ProgressLayout;

import git.artdeell.mojo.CustomControlsActivity;
import git.artdeell.mojo.MojoApplication;
import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.contracts.OpenDocumentWithExtension;
import git.artdeell.mojo.extra.ExtraConstants;
import git.artdeell.mojo.extra.ExtraCore;
import git.artdeell.mojo.extra.ExtraListener;
import git.artdeell.mojo.instances.DisplayInstance;
import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.InstanceIconProvider;
import git.artdeell.mojo.instances.Instances;
import git.artdeell.mojo.utils.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainMenuFragment extends Fragment {
    public static final String TAG = "MainMenuFragment";

    private static final Pattern MC_VERSION_PATTERN = Pattern.compile("(\\d+\\.\\d+(?:\\.\\d+)?)");

    private ImageView mLastPlayedThumb;
    private TextView mLastPlayedTitle;
    private TextView mLastPlayedSubtitle;
    private TextView mInstancesCountText;
    private TextView mVersionSelectorText;
    private View mVersionSelectorPill;
    private View mInstancesCard;
    private View mLastPlayedCard;

    private Instances mCachedInstances;
    private PopupWindow mActivePopup;

    private final ColorMatrixColorFilter mGrayscaleFilter;

    private final ExtraListener<Void> mRefreshListener = (key, value) -> {
        loadInstances();
        ExtraCore.consumeValue(key);
        return false;
    };

    private final ActivityResultLauncher<Object> mModInstallerLauncher =
            registerForActivityResult(new OpenDocumentWithExtension("jar"), (data) -> {
                if (data != null) Tools.launchModInstaller(requireContext(), data);
            });

    public MainMenuFragment() {
        super(R.layout.fragment_launcher);
        ColorMatrix matrix = new ColorMatrix();
        matrix.setSaturation(0f);
        mGrayscaleFilter = new ColorMatrixColorFilter(matrix);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mLastPlayedThumb = view.findViewById(R.id.last_played_thumb);
        mLastPlayedTitle = view.findViewById(R.id.last_played_title);
        mLastPlayedSubtitle = view.findViewById(R.id.last_played_subtitle);
        mInstancesCountText = view.findViewById(R.id.instances_count_text);
        mVersionSelectorText = view.findViewById(R.id.version_selector_text);
        mVersionSelectorPill = view.findViewById(R.id.version_selector_pill);
        mInstancesCard = view.findViewById(R.id.instances_card);
        mLastPlayedCard = view.findViewById(R.id.last_played_card);
        View playButton = view.findViewById(R.id.play_button);

        // Clip last-played thumbnail to crisp 8dp rounded corners
        final int thumbRadius = dp(8);
        mLastPlayedThumb.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View v, Outline outline) {
                outline.setRoundRect(0, 0, v.getWidth(), v.getHeight(), thumbRadius);
            }
        });
        mLastPlayedThumb.setClipToOutline(true);

        playButton.setOnClickListener(v -> ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true));
        mVersionSelectorPill.setOnClickListener(v -> showInstancePicker(v, true));
        mInstancesCard.setOnClickListener(v -> showInstancePicker(v, false));
        mLastPlayedCard.setOnClickListener(this::showQuickActionsPopup);

        ExtraCore.addExtraListener(ExtraConstants.REFRESH_VERSION_SPINNER, mRefreshListener);
        loadInstances();
    }

    /** Public hook so the sidebar rail's Instances icon can open the same picker. */
    public void openInstancePicker(@NonNull View anchor) {
        if (!isAdded()) return;
        showInstancePicker(anchor, false);
    }

    private void loadInstances() {
        MojoApplication.sExecutorService.execute(() -> {
            try {
                Instances instances = Instances.loadDisplay();
                Tools.runOnUiThread(() -> applyInstances(instances));
            } catch (IOException e) {
                Tools.runOnUiThread(() -> {
                    if (!isAdded() || mLastPlayedTitle == null) return;
                    mCachedInstances = null;
                    mLastPlayedTitle.setText(R.string.aerix_no_instances);
                    mLastPlayedSubtitle.setText(R.string.aerix_new_instance_subtitle);
                    mInstancesCountText.setText(getString(R.string.aerix_instances_installed, 0));
                    mVersionSelectorText.setText(R.string.aerix_version_not_set);
                });
            }
        });
    }

    private void applyInstances(@NonNull Instances instances) {
        if (!isAdded() || mLastPlayedTitle == null) return;
        mCachedInstances = instances;

        int count = instances.list.size();
        if (count == 1) {
            mInstancesCountText.setText(R.string.aerix_instances_installed_one);
        } else {
            mInstancesCountText.setText(getString(R.string.aerix_instances_installed, count));
        }

        if (count == 0 || instances.selectedIndex < 0 || instances.selectedIndex >= count) {
            mLastPlayedThumb.setColorFilter(null);
            mLastPlayedThumb.setImageResource(R.drawable.aerix_last_played_thumb);
            mLastPlayedTitle.setText(R.string.aerix_no_instances);
            mLastPlayedSubtitle.setText(R.string.aerix_new_instance_subtitle);
            mVersionSelectorText.setText(R.string.aerix_version_not_set);
            return;
        }

        DisplayInstance selected = instances.list.get(instances.selectedIndex);
        mLastPlayedTitle.setText(displayName(selected));
        mLastPlayedSubtitle.setText(formatLastPlayed(selected.getLastActivityTimestamp()));
        mVersionSelectorText.setText(formatVersionBadge(selected.versionId));

        if (selected.hasCustomIcon()) {
            Drawable icon = InstanceIconProvider.fetchIcon(getResources(), selected);
            mLastPlayedThumb.setColorFilter(mGrayscaleFilter);
            mLastPlayedThumb.setImageDrawable(icon);
        } else {
            mLastPlayedThumb.setColorFilter(null);
            mLastPlayedThumb.setImageResource(R.drawable.aerix_last_played_thumb);
        }
    }

    private void dismissActivePopup() {
        if (mActivePopup != null) {
            mActivePopup.dismiss();
            mActivePopup = null;
        }
    }

    private void showInstancePicker(@NonNull View anchor, boolean aboveAnchor) {
        dismissActivePopup();
        Context context = requireContext();
        Instances instances = mCachedInstances;

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundResource(R.drawable.aerix_popup_bg);
        root.setPadding(dp(8), dp(8), dp(8), dp(8));

        ScrollView scrollView = new ScrollView(context);
        LinearLayout listContainer = new LinearLayout(context);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        scrollView.addView(listContainer);

        LayoutInflater inflater = LayoutInflater.from(context);
        int maxListHeight = dp(200);

        if (instances != null && !instances.list.isEmpty()) {
            for (int i = 0; i < instances.list.size(); i++) {
                final DisplayInstance instance = instances.list.get(i);
                final boolean isSelected = (i == instances.selectedIndex);
                View row = inflater.inflate(R.layout.item_aerix_instance_row, listContainer, false);

                ImageView iconView = row.findViewById(R.id.instance_row_icon);
                TextView nameView = row.findViewById(R.id.instance_row_name);
                TextView versionView = row.findViewById(R.id.instance_row_version);
                View dotView = row.findViewById(R.id.instance_row_dot);

                iconView.setImageDrawable(InstanceIconProvider.fetchIcon(getResources(), instance));
                nameView.setText(displayName(instance));
                versionView.setText(formatVersionBadge(instance.versionId));
                dotView.setVisibility(isSelected ? View.VISIBLE : View.GONE);

                row.setOnClickListener(v -> {
                    dismissActivePopup();
                    Instances.setSelectedInstance(instance);
                    loadInstances();
                });
                listContainer.addView(row);
            }
        }

        scrollView.measure(
                View.MeasureSpec.makeMeasureSpec(dp(256), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int scrollHeight = Math.min(scrollView.getMeasuredHeight(), maxListHeight);
        root.addView(scrollView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, scrollHeight));

        // Subtle divider
        View divider = new View(context);
        divider.setBackgroundColor(0xFF28282B);
        LinearLayout.LayoutParams divParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        divParams.setMargins(dp(8), dp(6), dp(8), dp(6));
        root.addView(divider, divParams);

        if (instances != null && !instances.list.isEmpty()) {
            root.addView(buildActionRow(context, R.drawable.ic_px_edit,
                    getString(R.string.aerix_edit_instance), () -> {
                        dismissActivePopup();
                        Tools.swapFragment(requireActivity(),
                                InstanceEditorFragment.class, InstanceEditorFragment.TAG, null);
                    }));
        }

        root.addView(buildActionRow(context, R.drawable.ic_add,
                getString(R.string.create_instance), () -> {
                    dismissActivePopup();
                    Tools.swapFragment(requireActivity(),
                            ProfileTypeSelectFragment.class, ProfileTypeSelectFragment.TAG, null);
                }));

        int popupWidth = dp(264);
        PopupWindow popup = new PopupWindow(root, popupWidth, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(0x00000000));
        popup.setOutsideTouchable(true);
        popup.setElevation(dp(12));
        popup.setOnDismissListener(() -> {
            if (mActivePopup == popup) mActivePopup = null;
        });

        root.measure(
                View.MeasureSpec.makeMeasureSpec(popupWidth, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int popupHeight = root.getMeasuredHeight();

        mActivePopup = popup;
        if (aboveAnchor) {
            int[] loc = new int[2];
            anchor.getLocationOnScreen(loc);
            int x = loc[0] + (anchor.getWidth() - popupWidth) / 2;
            int y = Math.max(dp(12), loc[1] - popupHeight - dp(10));
            popup.showAtLocation(anchor, Gravity.NO_GRAVITY, x, y);
        } else {
            int xOff = anchor.getId() == R.id.instances_card ? anchor.getWidth() - popupWidth : 0;
            popup.showAsDropDown(anchor, xOff, dp(8));
        }
    }

    private void showQuickActionsPopup(@NonNull View anchor) {
        dismissActivePopup();
        Context context = requireContext();

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundResource(R.drawable.aerix_popup_bg);
        root.setPadding(dp(8), dp(8), dp(8), dp(8));

        ScrollView scroll = new ScrollView(context);
        LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);

        list.addView(buildActionRow(context, R.drawable.ic_px_folder,
                getString(R.string.aerix_worlds), () -> {
                    dismissActivePopup();
                    openSelectedFolder("saves");
                }));
        list.addView(buildActionRow(context, R.drawable.ic_px_image,
                getString(R.string.aerix_resource_packs), () -> {
                    dismissActivePopup();
                    openSelectedFolder("resourcepacks");
                }));
        list.addView(buildActionRow(context, R.drawable.ic_px_edit,
                getString(R.string.aerix_edit_instance), () -> {
                    dismissActivePopup();
                    Tools.swapFragment(requireActivity(),
                            InstanceEditorFragment.class, InstanceEditorFragment.TAG, null);
                }));
        list.addView(buildActionRow(context, R.drawable.ic_px_file_dl,
                getString(R.string.main_install_jar_file), () -> {
                    dismissActivePopup();
                    runInstallerWithConfirmation();
                }));
        list.addView(buildActionRow(context, R.drawable.ic_px_gamepad,
                getString(R.string.mcl_option_customcontrol), () -> {
                    dismissActivePopup();
                    startActivity(new Intent(requireContext(), CustomControlsActivity.class));
                }));
        list.addView(buildActionRow(context, R.drawable.ic_px_control_size,
                getString(R.string.aerix_controller_mapping), () -> {
                    dismissActivePopup();
                    Tools.swapFragment(requireActivity(),
                            GamepadMapperFragment.class, GamepadMapperFragment.TAG, null);
                }));
        list.addView(buildActionRow(context, R.drawable.ic_px_folder,
                getString(R.string.mcl_button_open_directory), () -> {
                    dismissActivePopup();
                    openGameDirectory(requireContext());
                }));
        list.addView(buildActionRow(context, R.drawable.ic_px_sharelog,
                getString(R.string.main_share_logs), () -> {
                    dismissActivePopup();
                    shareLog(requireContext());
                }));

        int maxHeight = dp(240);
        scroll.measure(
                View.MeasureSpec.makeMeasureSpec(dp(236), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.min(scroll.getMeasuredHeight(), maxHeight)));

        PopupWindow popup = new PopupWindow(root, dp(244), ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(0x00000000));
        popup.setOutsideTouchable(true);
        popup.setElevation(dp(12));
        popup.setOnDismissListener(() -> {
            if (mActivePopup == popup) mActivePopup = null;
        });
        mActivePopup = popup;
        popup.showAsDropDown(anchor, 0, dp(8));
    }

    private View buildActionRow(@NonNull Context context, int iconRes,
                                @NonNull String label, @NonNull Runnable action) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackgroundResource(R.drawable.aerix_rail_item_ripple);
        row.setPadding(dp(12), dp(9), dp(12), dp(9));
        row.setMinimumHeight(dp(40));

        ImageView icon = new ImageView(context);
        icon.setImageResource(iconRes);
        icon.setColorFilter(ContextCompat.getColor(context, R.color.secondary_text));
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(18), dp(18));
        iconParams.setMarginEnd(dp(12));
        row.addView(icon, iconParams);

        TextView text = new TextView(context);
        text.setText(label);
        text.setTextColor(ContextCompat.getColor(context, R.color.primary_text));
        text.setTextSize(13f);
        text.setMaxLines(1);
        text.setEllipsize(android.text.TextUtils.TruncateAt.END);
        row.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        row.setOnClickListener(v -> action.run());
        return row;
    }

    private String displayName(DisplayInstance instance) {
        String name = Tools.validOrNullString(instance.name);
        if (name != null) return name;
        String version = Tools.validOrNullString(instance.versionId);
        if (Instance.VERSION_LATEST_RELEASE.equalsIgnoreCase(version)) {
            return getString(R.string.profiles_latest_release);
        }
        if (Instance.VERSION_LATEST_SNAPSHOT.equalsIgnoreCase(version)) {
            return getString(R.string.profiles_latest_snapshot);
        }
        return version != null ? version : getString(R.string.aerix_instance_default);
    }

    private String formatVersionBadge(@Nullable String versionId) {
        String raw = Tools.validOrNullString(versionId);
        if (raw == null) return getString(R.string.aerix_version_not_set).toUpperCase(Locale.ROOT);
        if (Instance.VERSION_LATEST_RELEASE.equalsIgnoreCase(raw)) {
            return getString(R.string.profiles_latest_release).toUpperCase(Locale.ROOT);
        }
        if (Instance.VERSION_LATEST_SNAPSHOT.equalsIgnoreCase(raw)) {
            return getString(R.string.profiles_latest_snapshot).toUpperCase(Locale.ROOT);
        }

        String lower = raw.toLowerCase(Locale.ROOT);
        Matcher mcMatcher = MC_VERSION_PATTERN.matcher(raw);
        String mcVer = mcMatcher.find() ? mcMatcher.group(1) : null;

        if (lower.contains("neoforge")) {
            return mcVer != null ? "NEOFORGE " + mcVer : raw.toUpperCase(Locale.ROOT);
        }
        if (lower.contains("fabric")) {
            return mcVer != null ? "FABRIC " + mcVer : raw.toUpperCase(Locale.ROOT);
        }
        if (lower.contains("quilt")) {
            return mcVer != null ? "QUILT " + mcVer : raw.toUpperCase(Locale.ROOT);
        }
        if (lower.contains("forge")) {
            return mcVer != null ? "FORGE " + mcVer : raw.toUpperCase(Locale.ROOT);
        }
        if (lower.contains("optifine")) {
            return mcVer != null ? "OPTIFINE " + mcVer : raw.toUpperCase(Locale.ROOT);
        }
        if (raw.matches("\\d+\\.\\d+(?:\\.\\d+)?")) {
            return "VANILLA " + raw;
        }
        return raw.toUpperCase(Locale.ROOT);
    }

    private String formatLastPlayed(long timestampMs) {
        if (timestampMs <= 0L) return getString(R.string.aerix_ready_to_play);
        long diffMs = System.currentTimeMillis() - timestampMs;
        if (diffMs < 0) return getString(R.string.aerix_played_today);
        long days = TimeUnit.MILLISECONDS.toDays(diffMs);
        if (days <= 0) return getString(R.string.aerix_played_today);
        if (days == 1) return getString(R.string.aerix_played_yesterday);
        if (days <= 365) return getString(R.string.aerix_played_days_ago, (int) days);
        return getString(R.string.aerix_ready_to_play);
    }

    private void openSelectedFolder(String folderName) {
        Instance instance = Instances.loadSelectedInstance();
        if (instance == null) {
            Toast.makeText(requireContext(), R.string.no_instance, Toast.LENGTH_LONG).show();
            return;
        }
        File folder = new File(instance.getGameDirectory(), folderName);
        if (!FileUtils.ensureDirectorySilently(folder)) {
            Toast.makeText(requireContext(), R.string.gamedir_open_failed, Toast.LENGTH_LONG).show();
            return;
        }
        openPath(requireContext(), folder, false);
    }

    private void openGameDirectory(Context context) {
        Instance instance = Instances.loadSelectedInstance();
        if (instance == null) {
            Toast.makeText(context, R.string.no_instance, Toast.LENGTH_LONG).show();
            return;
        }
        File gameDirectory = instance.getGameDirectory();
        if (FileUtils.ensureDirectorySilently(gameDirectory)) {
            openPath(context, gameDirectory, false);
        } else {
            Toast.makeText(context, R.string.gamedir_open_failed, Toast.LENGTH_LONG).show();
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onResume() {
        super.onResume();
        ExtraCore.setValue(ExtraConstants.REFRESH_ACCOUNT_SPINNER, true);
        loadInstances();
    }

    @Override
    public void onDestroyView() {
        dismissActivePopup();
        ExtraCore.removeExtraListenerFromValue(ExtraConstants.REFRESH_VERSION_SPINNER, mRefreshListener);
        mLastPlayedThumb = null;
        mLastPlayedTitle = null;
        mLastPlayedSubtitle = null;
        mInstancesCountText = null;
        mVersionSelectorText = null;
        mVersionSelectorPill = null;
        mInstancesCard = null;
        mLastPlayedCard = null;
        super.onDestroyView();
    }

    private void runInstallerWithConfirmation() {
        if (!ProgressLayout.ensureNoOngoingTasks(requireContext())) return;
        mModInstallerLauncher.launch(null);
    }
}
