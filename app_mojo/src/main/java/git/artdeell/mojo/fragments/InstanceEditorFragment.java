package git.artdeell.mojo.fragments;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.compose.ui.platform.ComposeView;
import androidx.compose.ui.platform.ViewCompositionStrategy;
import androidx.fragment.app.Fragment;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.aerix.compose.AuroraBitmapUtils;
import git.artdeell.mojo.aerix.compose.AuroraInstanceEditorBridge;
import git.artdeell.mojo.aerix.compose.AuroraInstanceEditorState;
import git.artdeell.mojo.extra.ExtraConstants;
import git.artdeell.mojo.extra.ExtraCore;
import git.artdeell.mojo.game.renderer.RendererCache;
import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.InstanceIconProvider;
import git.artdeell.mojo.instances.Instances;
import git.artdeell.mojo.multirt.MultiRTUtils;
import git.artdeell.mojo.multirt.Runtime;
import git.artdeell.mojo.utils.CropperUtils;
import git.artdeell.mojo.utils.profiles.VersionSelectorDialog;

/**
 * Aurora Console Liquid Glass Instance Editor powered by Jetpack Compose + Material 3.
 */
public class InstanceEditorFragment extends Fragment implements CropperUtils.CropperReceiver {
    public static final String TAG = "InstanceEditorFragment";

    private Instance mInstance;
    private String mSelectedControlLayout;
    private List<String> mRenderNames = new ArrayList<>();
    private List<String> mRenderDisplay = new ArrayList<>();
    private int mRendererIndex = 0;
    private List<Runtime> mRuntimes = new ArrayList<>();
    private int mRuntimeIndex = 0;
    private final ActivityResultLauncher<?> mCropperLauncher = CropperUtils.registerCropper(this, this);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        String value = (String) ExtraCore.consumeValue(ExtraConstants.FILE_SELECTOR);
        if (value != null) mSelectedControlLayout = value;

        Context c = requireContext();
        Instance selectedInstance = Instances.loadSelectedInstance();
        if (selectedInstance == null) {
            Toast.makeText(c, R.string.no_instance, Toast.LENGTH_LONG).show();
            getParentFragmentManager().popBackStack();
            return new View(c);
        }
        mInstance = selectedInstance;

        RendererCache list = RendererCache.getCompatibleRenderers(c);
        mRenderNames = list.rendererIds;
        mRenderDisplay = new ArrayList<>(Arrays.asList(list.rendererDisplayNames));
        mRenderDisplay.add(c.getString(R.string.global_default));
        mRendererIndex = mRenderNames.indexOf(mInstance.getLaunchRenderer());
        if (mRendererIndex == -1) mRendererIndex = mRenderDisplay.size() - 1;

        mRuntimes = MultiRTUtils.getRuntimes();
        mRuntimeIndex = -1;
        if (mInstance.selectedRuntime != null) {
            mRuntimeIndex = mRuntimes.indexOf(new Runtime(mInstance.selectedRuntime));
        }
        if (mRuntimeIndex == -1) mRuntimeIndex = Math.max(0, mRuntimes.size() - 1);

        String rtLabel = mRuntimes.isEmpty() ? "<Default>" : mRuntimes.get(mRuntimeIndex).name;
        Bitmap iconBmp = AuroraBitmapUtils.drawableToBitmap(InstanceIconProvider.fetchIcon(getResources(), mInstance), 160);

        AuroraInstanceEditorBridge.update(new AuroraInstanceEditorState(
                nullToEmpty(mInstance.name),
                nullToEmpty(mInstance.versionId),
                mSelectedControlLayout == null ? nullToEmpty(mInstance.controlLayout) : mSelectedControlLayout,
                nullToEmpty(mInstance.jvmArgs),
                rtLabel,
                mRenderDisplay.get(mRendererIndex),
                mInstance.sharedData,
                iconBmp
        ));

        ComposeView cv = new ComposeView(c);
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);
        AuroraInstanceEditorBridge.bind(
                cv,
                () -> requireActivity().onBackPressed(),
                () -> CropperUtils.startCropper(mCropperLauncher),
                () -> VersionSelectorDialog.open(c, false, (id, snapshot) -> {
                    mInstance.versionId = id;
                    AuroraInstanceEditorBridge.setVersion(id);
                }),
                () -> {
                    Bundle bundle = new Bundle(3);
                    bundle.putBoolean(FileSelectorFragment.BUNDLE_SELECT_FOLDER, false);
                    bundle.putString(FileSelectorFragment.BUNDLE_ROOT_PATH, Tools.CTRLMAP_PATH);
                    Tools.swapFragment(requireActivity(), FileSelectorFragment.class, FileSelectorFragment.TAG, bundle);
                },
                () -> pickRuntime(c),
                () -> pickRenderer(c),
                contentType -> {
                    Bundle args = new Bundle();
                    args.putString(SearchModFragment.ARG_CONTENT_TYPE, contentType);
                    Tools.swapFragment(requireActivity(), SearchModFragment.class, SearchModFragment.TAG, args);
                },
                () -> {
                    DeleteConfirmDialogFragment dialogFragment = new DeleteConfirmDialogFragment();
                    dialogFragment.show(getChildFragmentManager(), "delete_dialog_confirm");
                },
                (name, versionId, controlLayout, jvmArgs, sharedData) -> {
                    InstanceIconProvider.dropIcon(mInstance);
                    mInstance.versionId = versionId;
                    mInstance.controlLayout = controlLayout.isEmpty() ? null : controlLayout;
                    mInstance.jvmArgs = jvmArgs.isEmpty() ? null : jvmArgs;
                    mInstance.sharedData = sharedData;
                    if (!mRuntimes.isEmpty() && mRuntimeIndex >= 0 && mRuntimeIndex < mRuntimes.size()) {
                        Runtime sel = mRuntimes.get(mRuntimeIndex);
                        mInstance.selectedRuntime = (sel.name.equals("<Default>") || sel.versionString == null) ? null : sel.name;
                    }
                    if (mRendererIndex >= mRenderNames.size()) mInstance.renderer = null;
                    else mInstance.renderer = mRenderNames.get(mRendererIndex);
                    try {
                        if (!name.isEmpty() && !name.equals(mInstance.name)) {
                            Instances.renameInstanceDirectory(mInstance, name);
                        }
                        mInstance.name = name;
                        mInstance.write();
                    } catch (Exception e) {
                        Tools.showErrorRemote(e);
                    }
                    Tools.backToMainMenu(requireActivity());
                }
        );
        return cv;
    }

    private void pickRuntime(Context c) {
        if (mRuntimes.isEmpty()) return;
        String[] labels = new String[mRuntimes.size()];
        for (int i = 0; i < mRuntimes.size(); i++) labels[i] = mRuntimes.get(i).name;
        new AlertDialog.Builder(c).setTitle("Java Runtime").setSingleChoiceItems(labels, mRuntimeIndex, (d, idx) -> {
            mRuntimeIndex = idx;
            AuroraInstanceEditorBridge.setRuntimeLabel(labels[idx]);
            d.dismiss();
        }).show();
    }

    private void pickRenderer(Context c) {
        String[] labels = mRenderDisplay.toArray(new String[0]);
        new AlertDialog.Builder(c).setTitle("Renderer").setSingleChoiceItems(labels, mRendererIndex, (d, idx) -> {
            mRendererIndex = idx;
            AuroraInstanceEditorBridge.setRendererLabel(labels[idx]);
            d.dismiss();
        }).show();
    }

    private static String nullToEmpty(String in) {
        return in == null ? "" : in;
    }

    @Override
    public float getAspectRatio() {
        return 1f;
    }

    @Override
    public int getTargetMaxSide() {
        return 256;
    }

    @Override
    public void onCropped(Bitmap contentBitmap) {
        AuroraInstanceEditorBridge.setIcon(contentBitmap);
        try {
            mInstance.encodeNewIcon(contentBitmap);
        } catch (IOException e) {
            Tools.showErrorRemote(e);
        }
    }

    @Override
    public void onFailed(Exception exception) {
        Tools.showErrorRemote(exception);
    }
}
