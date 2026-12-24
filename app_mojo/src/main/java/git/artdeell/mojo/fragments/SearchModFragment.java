package git.artdeell.mojo.fragments;

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.compose.ui.platform.ComposeView;
import androidx.compose.ui.platform.ViewCompositionStrategy;
import androidx.fragment.app.Fragment;

import com.kdt.mcgui.ProgressLayout;

import org.apache.commons.io.IOUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import git.artdeell.mojo.MojoApplication;
import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.aerix.ProjectDetailFragment;
import git.artdeell.mojo.aerix.compose.AuroraDiscoverBridge;
import git.artdeell.mojo.aerix.compose.AuroraDiscoverItem;
import git.artdeell.mojo.aerix.compose.AuroraFilterState;
import git.artdeell.mojo.modding.modpacks.api.CommonApi;
import git.artdeell.mojo.modding.modpacks.api.ModpackApi;
import git.artdeell.mojo.modding.modpacks.models.ModItem;
import git.artdeell.mojo.modding.modpacks.models.SearchFilters;
import git.artdeell.mojo.modding.modpacks.models.SearchResult;

/**
 * Aurora Console Liquid Glass Discover screen powered by Jetpack Compose + Material 3.
 * Backed directly by Modrinth & CurseForge via CommonApi/ModpackApi.
 */
public class SearchModFragment extends Fragment {
    public static final String TAG = "SearchModFragment";
    public static final String ARG_CONTENT_TYPE = "aerix_content_type";

    private ModpackApi modpackApi;
    private final SearchFilters mSearchFilters = new SearchFilters();
    private SearchResult mLastResult;
    private final List<AuroraDiscoverItem> mAccumulated = new ArrayList<>();
    private int mSearchSeq = 0;

    private final ActivityResultLauncher<String> mImportLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri == null || getContext() == null) return;
                Context context = getContext();
                ContentResolver cr = context.getContentResolver();
                MojoApplication.sExecutorService.execute(() -> performLocalInstall(uri, context, cr));
            });

    public SearchModFragment() {
        mSearchFilters.contentType = SearchFilters.TYPE_MOD;
        mSearchFilters.isModpack = false;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        modpackApi = new CommonApi(context.getString(R.string.curseforge_api_key));
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        ComposeView cv = new ComposeView(requireContext());
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);

        String initialType = getArguments() != null ? getArguments().getString(ARG_CONTENT_TYPE) : null;
        String startType = (initialType != null && !initialType.isEmpty()) ? initialType : SearchFilters.TYPE_MOD;
        mSearchFilters.contentType = startType;
        mSearchFilters.isModpack = SearchFilters.TYPE_MODPACK.equals(startType);
        AuroraDiscoverBridge.setInitialType(startType);

        AuroraDiscoverBridge.bind(
                cv,
                (query, type, filter) -> {
                    applyFilters(query, type, filter);
                    runSearch(false);
                },
                () -> runSearch(true),
                item -> {
                    if (!isAdded()) return;
                    Bundle args = new Bundle();
                    args.putString(ProjectDetailFragment.ARG_ID, item.getId());
                    args.putString(ProjectDetailFragment.ARG_TITLE, item.getTitle());
                    args.putString(ProjectDetailFragment.ARG_DESC, item.getDescription());
                    args.putString(ProjectDetailFragment.ARG_ICON, item.getImageUrl());
                    args.putInt(ProjectDetailFragment.ARG_SOURCE, item.getApiSource());
                    args.putString(ProjectDetailFragment.ARG_CONTENT_TYPE, item.getContentType());
                    Tools.swapFragment(requireActivity(), ProjectDetailFragment.class, ProjectDetailFragment.TAG, args);
                },
                () -> mImportLauncher.launch("*/*")
        );

        runSearch(false);
        return cv;
    }

    private void applyFilters(String query, String type, AuroraFilterState filter) {
        mSearchFilters.name = query == null ? "" : query;
        mSearchFilters.contentType = type;
        mSearchFilters.isModpack = SearchFilters.TYPE_MODPACK.equals(type);
        mSearchFilters.sortBy = filter.getSortBy();
        mSearchFilters.loader = filter.getLoader().isEmpty() ? null : filter.getLoader();
        mSearchFilters.mcVersion = filter.getMcVersion().isEmpty() ? null : filter.getMcVersion();
        mSearchFilters.category = filter.getCategory().isEmpty() ? null : filter.getCategory();
    }

    private void runSearch(boolean loadMore) {
        final int seq = ++mSearchSeq;
        if (!loadMore) {
            mLastResult = null;
            mAccumulated.clear();
        }
        AuroraDiscoverBridge.setState(new ArrayList<>(mAccumulated), true, "", loadMore && mLastResult != null);

        final SearchResult prev = loadMore ? mLastResult : null;
        final String ct = mSearchFilters.contentType;

        MojoApplication.sExecutorService.execute(() -> {
            SearchResult res = null;
            try {
                res = modpackApi.searchMod(mSearchFilters, prev);
            } catch (Exception ignored) {}

            final SearchResult finalRes = res;
            Tools.runOnUiThread(() -> {
                if (!isAdded() || seq != mSearchSeq) return;
                if (finalRes == null || finalRes.results == null) {
                    if (mAccumulated.isEmpty()) {
                        AuroraDiscoverBridge.setState(new ArrayList<>(), false, getString(R.string.search_modpack_error), false);
                    } else {
                        AuroraDiscoverBridge.setState(new ArrayList<>(mAccumulated), false, "", false);
                    }
                    return;
                }
                mLastResult = finalRes;
                for (ModItem item : finalRes.results) {
                    if (item == null) continue;
                    mAccumulated.add(new AuroraDiscoverItem(
                            item.id == null ? "" : item.id,
                            item.title == null ? "Untitled" : item.title,
                            item.description == null ? "" : item.description,
                            item.imageUrl,
                            item.apiSource,
                            item.isModpack,
                            ct == null ? SearchFilters.TYPE_MOD : ct
                    ));
                }
                if (mAccumulated.isEmpty()) {
                    AuroraDiscoverBridge.setState(new ArrayList<>(), false, getString(R.string.search_modpack_no_result), false);
                } else {
                    boolean canMore = finalRes.results.length > 0 && mAccumulated.size() < finalRes.totalResultCount;
                    AuroraDiscoverBridge.setState(new ArrayList<>(mAccumulated), false, "", canMore);
                }
            });
        });
    }

    public void performLocalInstall(Uri uri, Context context, ContentResolver contentResolver) {
        String fileName = Tools.getFileName(context, uri);
        if (fileName == null) return;
        File outFile = new File(Tools.DIR_CACHE, fileName + ".cf");
        ProgressLayout.setProgress(ProgressLayout.INSTALL_MODPACK, R.string.multirt_progress_caching);
        try (InputStream inputStream = contentResolver.openInputStream(uri);
             OutputStream outputStream = new FileOutputStream(outFile)) {
            if (inputStream == null) return;
            IOUtils.copy(inputStream, outputStream);
            outputStream.flush();
        } catch (IOException e) {
            Tools.showErrorRemote("Error", e);
            ProgressLayout.clearProgress(ProgressLayout.INSTALL_MODPACK);
            return;
        }
        try {
            modpackApi.installLocalModpack(fileName, outFile, null);
        } catch (IOException e) {
            Tools.showErrorRemote("Error", e);
        } finally {
            outFile.delete();
            ProgressLayout.clearProgress(ProgressLayout.INSTALL_MODPACK);
        }
    }
}
