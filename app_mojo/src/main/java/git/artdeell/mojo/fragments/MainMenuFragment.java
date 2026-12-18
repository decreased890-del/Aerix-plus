package git.artdeell.mojo.fragments;

import static git.artdeell.mojo.Tools.openPath;
import static git.artdeell.mojo.Tools.shareLog;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Menu;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.kdt.mcgui.ProgressLayout;
import com.kdt.mcgui.mcVersionSpinner;

import git.artdeell.mojo.CustomControlsActivity;
import git.artdeell.mojo.MojoApplication;
import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.contracts.OpenDocumentWithExtension;
import git.artdeell.mojo.extra.ExtraConstants;
import git.artdeell.mojo.extra.ExtraCore;
import git.artdeell.mojo.instances.DisplayInstance;
import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.InstanceIconProvider;
import git.artdeell.mojo.instances.Instances;
import git.artdeell.mojo.utils.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MainMenuFragment extends Fragment {
    public static final String TAG = "MainMenuFragment";

    private mcVersionSpinner mVersionSpinner;
    private LinearLayout mRecentInstances;

    private static final int ACTION_INSTALL_JAR = 1;
    private static final int ACTION_CONTROLS = 2;
    private static final int ACTION_OPEN_DIRECTORY = 3;
    private static final int ACTION_SHARE_LOGS = 4;
    private static final int ACTION_GAMEPAD = 5;
    private static final int ACTION_HELP = 6;
    private static final int ACTION_COMMUNITY = 7;

    private final ActivityResultLauncher<Object> mModInstallerLauncher =
            registerForActivityResult(new OpenDocumentWithExtension("jar"), (data) -> {
                if (data != null) Tools.launchModInstaller(requireContext(), data);
            });

    public MainMenuFragment() {
        super(R.layout.fragment_launcher);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageButton editProfileButton = view.findViewById(R.id.edit_profile_button);
        ImageButton moreActionsButton = view.findViewById(R.id.more_actions_button);
        androidx.appcompat.widget.AppCompatButton playButton = view.findViewById(R.id.play_button);
        mVersionSpinner = view.findViewById(R.id.mc_version_spinner);
        mRecentInstances = view.findViewById(R.id.recent_instances_container);

        editProfileButton.setOnClickListener(v -> mVersionSpinner.openProfileEditor(requireActivity()));
        playButton.setOnClickListener(v -> ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true));
        moreActionsButton.setOnClickListener(this::showMoreActions);

        view.findViewById(R.id.versions_button).setOnClickListener(v -> mVersionSpinner.performClick());
        view.findViewById(R.id.mods_button).setOnClickListener(v ->
                Tools.swapFragment(requireActivity(), SearchModFragment.class, SearchModFragment.TAG, null));
        view.findViewById(R.id.resource_packs_button).setOnClickListener(v -> openSelectedFolder("resourcepacks"));
        view.findViewById(R.id.worlds_button).setOnClickListener(v -> openSelectedFolder("saves"));

        loadRecentInstances();
    }

    private void loadRecentInstances() {
        MojoApplication.sExecutorService.execute(() -> {
            try {
                Instances instances = Instances.loadDisplay();
                Tools.runOnUiThread(() -> showRecentInstances(instances));
            } catch (IOException e) {
                Tools.runOnUiThread(() -> {
                    if (!isAdded() || mRecentInstances == null) return;
                    mRecentInstances.removeAllViews();
                    TextView error = new TextView(requireContext());
                    error.setText(R.string.aerix_no_instances);
                    error.setTextColor(ContextCompat.getColor(requireContext(), R.color.secondary_text));
                    error.setGravity(Gravity.CENTER);
                    mRecentInstances.addView(error, new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
                });
            }
        });
    }

    private void showRecentInstances(Instances instances) {
        if (!isAdded() || mRecentInstances == null) return;
        mRecentInstances.removeAllViews();

        List<Integer> displayOrder = new ArrayList<>();
        if (instances.selectedIndex >= 0 && instances.selectedIndex < instances.list.size()) {
            displayOrder.add(instances.selectedIndex);
        }
        for (int i = 0; i < instances.list.size() && displayOrder.size() < 2; i++) {
            if (i != instances.selectedIndex) displayOrder.add(i);
        }

        if (displayOrder.isEmpty()) {
            TextView empty = new TextView(requireContext());
            empty.setText(R.string.aerix_no_instances);
            empty.setTextColor(ContextCompat.getColor(requireContext(), R.color.secondary_text));
            empty.setGravity(Gravity.CENTER_VERTICAL);
            mRecentInstances.addView(empty, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
            return;
        }

        int margin = dp(7);
        for (int index = 0; index < displayOrder.size(); index++) {
            final int instanceIndex = displayOrder.get(index);
            DisplayInstance instance = instances.list.get(instanceIndex);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
            if (index == 0) cardParams.rightMargin = margin;
            else cardParams.leftMargin = margin;
            mRecentInstances.addView(createInstanceCard(instance), cardParams);
        }
        if (displayOrder.size() < 2) {
            LinearLayout.LayoutParams addParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
            addParams.leftMargin = margin;
            mRecentInstances.addView(createAddInstanceCard(), addParams);
        }
    }

    private View createAddInstanceCard() {
        Context context = requireContext();
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        card.setBackground(ContextCompat.getDrawable(context, R.drawable.aerix_card_ripple));
        card.setClickable(true);
        card.setFocusable(true);

        ImageView icon = new ImageView(context);
        icon.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_add));
        icon.setColorFilter(ContextCompat.getColor(context, R.color.secondary_text));
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(44), dp(44));
        iconParams.setMarginEnd(dp(12));
        card.addView(icon, iconParams);

        LinearLayout labels = new LinearLayout(context);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(labels, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView name = new TextView(context);
        name.setText(R.string.create_instance);
        name.setTextColor(ContextCompat.getColor(context, R.color.primary_text));
        name.setTextSize(15);
        name.setTypeface(name.getTypeface(), android.graphics.Typeface.BOLD);
        labels.addView(name, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView subtitle = new TextView(context);
        subtitle.setText(R.string.aerix_new_instance_subtitle);
        subtitle.setTextColor(ContextCompat.getColor(context, R.color.secondary_text));
        subtitle.setTextSize(12);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = dp(4);
        labels.addView(subtitle, subtitleParams);

        card.setOnClickListener(v -> Tools.swapFragment(requireActivity(),
                ProfileTypeSelectFragment.class, ProfileTypeSelectFragment.TAG, null));
        return card;
    }

    private View createInstanceCard(DisplayInstance instance) {
        Context context = requireContext();
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        card.setBackground(ContextCompat.getDrawable(context, R.drawable.aerix_card_ripple));
        card.setClickable(true);
        card.setFocusable(true);
        card.setContentDescription(getString(R.string.aerix_select_instance, displayName(instance)));

        ImageView icon = new ImageView(context);
        Drawable drawable = InstanceIconProvider.fetchIcon(getResources(), instance);
        icon.setImageDrawable(drawable);
        icon.setScaleType(ImageView.ScaleType.CENTER_CROP);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(48), dp(48));
        iconParams.setMarginEnd(dp(12));
        card.addView(icon, iconParams);

        LinearLayout labels = new LinearLayout(context);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(labels, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView name = new TextView(context);
        name.setText(displayName(instance));
        name.setTextColor(ContextCompat.getColor(context, R.color.primary_text));
        name.setTextSize(15);
        name.setTypeface(name.getTypeface(), android.graphics.Typeface.BOLD);
        name.setMaxLines(1);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        labels.addView(name, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView version = new TextView(context);
        version.setText(Tools.validOrNullString(instance.versionId) == null
                ? getString(R.string.aerix_version_not_set) : instance.versionId);
        version.setTextColor(ContextCompat.getColor(context, R.color.secondary_text));
        version.setTextSize(12);
        version.setMaxLines(1);
        version.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams versionParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        versionParams.topMargin = dp(4);
        labels.addView(version, versionParams);

        card.setOnClickListener(v -> {
            Instances.setSelectedInstance(instance);
            mVersionSpinner.reloadProfiles();
        });
        return card;
    }

    private String displayName(DisplayInstance instance) {
        String name = Tools.validOrNullString(instance.name);
        if (name != null) return name;
        String version = Tools.validOrNullString(instance.versionId);
        return version != null ? version : getString(R.string.aerix_instance_default);
    }

    private void showMoreActions(View anchor) {
        PopupMenu menu = new PopupMenu(requireContext(), anchor);
        menu.getMenu().add(Menu.NONE, ACTION_INSTALL_JAR, Menu.NONE, R.string.main_install_jar_file);
        menu.getMenu().add(Menu.NONE, ACTION_CONTROLS, Menu.NONE, R.string.mcl_option_customcontrol);
        menu.getMenu().add(Menu.NONE, ACTION_OPEN_DIRECTORY, Menu.NONE, R.string.mcl_button_open_directory);
        menu.getMenu().add(Menu.NONE, ACTION_SHARE_LOGS, Menu.NONE, R.string.main_share_logs);
        menu.getMenu().add(Menu.NONE, ACTION_GAMEPAD, Menu.NONE, R.string.aerix_controller_mapping);
        menu.getMenu().add(Menu.NONE, ACTION_HELP, Menu.NONE, R.string.mcl_tab_wiki);
        menu.getMenu().add(Menu.NONE, ACTION_COMMUNITY, Menu.NONE, R.string.mcl_button_social_media);
        menu.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case ACTION_INSTALL_JAR:
                    runInstallerWithConfirmation();
                    return true;
                case ACTION_CONTROLS:
                    startActivity(new Intent(requireContext(), CustomControlsActivity.class));
                    return true;
                case ACTION_OPEN_DIRECTORY:
                    openGameDirectory(requireContext());
                    return true;
                case ACTION_SHARE_LOGS:
                    shareLog(requireContext());
                    return true;
                case ACTION_GAMEPAD:
                    Tools.swapFragment(requireActivity(), GamepadMapperFragment.class, GamepadMapperFragment.TAG, null);
                    return true;
                case ACTION_HELP:
                    Tools.openURL(requireActivity(), Tools.URL_HOME);
                    return true;
                case ACTION_COMMUNITY:
                    Tools.openURL(requireActivity(), getString(R.string.social_media_invite));
                    return true;
                default:
                    return false;
            }
        });
        menu.show();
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
        if (mVersionSpinner != null) mVersionSpinner.reloadProfiles();
        loadRecentInstances();
    }

    @Override
    public void onDestroyView() {
        mVersionSpinner = null;
        mRecentInstances = null;
        super.onDestroyView();
    }

    private void runInstallerWithConfirmation() {
        if (!ProgressLayout.ensureNoOngoingTasks(requireContext())) return;
        mModInstallerLauncher.launch(null);
    }
}
