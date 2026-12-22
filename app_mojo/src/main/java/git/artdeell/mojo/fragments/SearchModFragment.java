package git.artdeell.mojo.fragments;

import static git.artdeell.mojo.Tools.runOnUiThread;

import android.content.ContentResolver;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.math.MathUtils;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.kdt.mcgui.ProgressLayout;

import git.artdeell.mojo.R;

import git.artdeell.mojo.MojoApplication;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.modding.modpacks.ModItemAdapter;
import git.artdeell.mojo.modding.modpacks.api.CommonApi;
import git.artdeell.mojo.modding.modpacks.api.ModpackApi;
import git.artdeell.mojo.modding.modpacks.models.SearchFilters;
import git.artdeell.mojo.utils.profiles.VersionSelectorDialog;
import git.artdeell.mojo.progresskeeper.ProgressKeeper;
import git.artdeell.mojo.progresskeeper.TaskCountListener;

import org.apache.commons.io.IOUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;


public class SearchModFragment extends Fragment implements ModItemAdapter.SearchResultCallback {

    public static final String TAG = "SearchModFragment";
    public static final String ARG_CONTENT_TYPE = "aerix_content_type";

    private View mOverlay;
    private TextView mTabMods, mTabShaders, mTabWorld, mTabResourcePack, mTabModpack;

    private EditText mSearchEditText;
    private ImageButton mFilterButton;
    private RecyclerView mRecyclerview;
    private ModItemAdapter mModItemAdapter;
    private ProgressBar mSearchProgressBar;
    private TextView mStatusTextView;
    private ColorStateList mDefaultTextColor;
    private ModpackApi modpackApi;

    private final SearchFilters mSearchFilters;

    private Button mImportButton;
    private TaskCountListener mTaskCountListener;

    ActivityResultLauncher<String> mImportLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri == null) return;
                Context context = getContext();
                ContentResolver contentResolver = getContext().getContentResolver();
                MojoApplication.sExecutorService.execute(() -> {
                    performLocalInstall(uri, context, contentResolver);
                });
            });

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

    public SearchModFragment(){
        super(R.layout.fragment_mod_search);
        mSearchFilters = new SearchFilters();
        mSearchFilters.contentType = SearchFilters.TYPE_MOD;
        mSearchFilters.isModpack = false;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        modpackApi = new CommonApi(context.getString(R.string.curseforge_api_key));
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        // You can only access resources after attaching to current context
        mModItemAdapter = new ModItemAdapter(getResources(), modpackApi, this);
        ProgressKeeper.addTaskCountListener(mModItemAdapter);

        mOverlay = view.findViewById(R.id.search_mod_overlay);
        mSearchEditText = view.findViewById(R.id.search_mod_edittext);
        mSearchProgressBar = view.findViewById(R.id.search_mod_progressbar);
        mRecyclerview = view.findViewById(R.id.search_mod_list);
        mStatusTextView = view.findViewById(R.id.search_mod_status_text);
        mFilterButton = view.findViewById(R.id.search_mod_filter);

        mTabMods = view.findViewById(R.id.dl_tab_mods);
        mTabShaders = view.findViewById(R.id.dl_tab_shaders);
        mTabWorld = view.findViewById(R.id.dl_tab_world);
        mTabResourcePack = view.findViewById(R.id.dl_tab_resourcepack);
        mTabModpack = view.findViewById(R.id.dl_tab_modpack);

        mDefaultTextColor = mStatusTextView.getTextColors();

        mRecyclerview.setLayoutManager(new LinearLayoutManager(getContext()));
        mRecyclerview.setAdapter(mModItemAdapter);

        mSearchEditText.setOnEditorActionListener((v, actionId, event) -> {
            searchMods(mSearchEditText.getText().toString());
            mSearchEditText.clearFocus();
            return false;
        });

        mFilterButton.setOnClickListener(v -> displayFilterDialog());
        mImportButton = view.findViewById(R.id.mineButton_import_local_modpack);
        mImportButton.setOnClickListener(v -> mImportLauncher.launch("*/*"));
        mTaskCountListener = taskCount -> {
            runOnUiThread(() -> mImportButton.setEnabled(taskCount == 0));
            return false;
        };
        ProgressKeeper.addTaskCountListener(mTaskCountListener);

        mTabMods.setOnClickListener(v -> selectCategory(SearchFilters.TYPE_MOD));
        mTabShaders.setOnClickListener(v -> selectCategory(SearchFilters.TYPE_SHADER));
        mTabWorld.setOnClickListener(v -> selectCategory(SearchFilters.TYPE_WORLD));
        mTabResourcePack.setOnClickListener(v -> selectCategory(SearchFilters.TYPE_RESOURCE_PACK));
        mTabModpack.setOnClickListener(v -> selectCategory(SearchFilters.TYPE_MODPACK));

        String initialType = getArguments() != null ? getArguments().getString(ARG_CONTENT_TYPE) : null;
        selectCategory(initialType != null && !initialType.isEmpty() ? initialType : SearchFilters.TYPE_MOD);
    }

    private void selectCategory(@NonNull String type) {
        mSearchFilters.contentType = type;
        mSearchFilters.isModpack = SearchFilters.TYPE_MODPACK.equals(type);
        styleCatTab(mTabMods, SearchFilters.TYPE_MOD.equals(type));
        styleCatTab(mTabShaders, SearchFilters.TYPE_SHADER.equals(type));
        styleCatTab(mTabWorld, SearchFilters.TYPE_WORLD.equals(type));
        styleCatTab(mTabResourcePack, SearchFilters.TYPE_RESOURCE_PACK.equals(type));
        styleCatTab(mTabModpack, SearchFilters.TYPE_MODPACK.equals(type));
        if (mSearchEditText != null) {
            if (SearchFilters.TYPE_SHADER.equals(type)) mSearchEditText.setHint("Search shaders...");
            else if (SearchFilters.TYPE_WORLD.equals(type)) mSearchEditText.setHint("Search worlds & maps...");
            else if (SearchFilters.TYPE_RESOURCE_PACK.equals(type)) mSearchEditText.setHint("Search resource packs...");
            else if (SearchFilters.TYPE_MODPACK.equals(type)) mSearchEditText.setHint("Search modpacks...");
            else mSearchEditText.setHint("Search mods...");
        }
        searchMods(mSearchEditText != null ? mSearchEditText.getText().toString() : "");
    }

    private void styleCatTab(@Nullable TextView tv, boolean active) {
        if (tv == null) return;
        tv.setBackgroundResource(active ? R.drawable.aerix_btn_cream : R.drawable.aerix_btn_outline);
        tv.setTextColor(active ? Color.parseColor("#101012") : Color.parseColor("#9C978E"));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        ProgressKeeper.removeTaskCountListener(mModItemAdapter);
        if (mTaskCountListener != null) { ProgressKeeper.removeTaskCountListener(mTaskCountListener); }
    }

    @Override
    public void onSearchFinished() {
        mSearchProgressBar.setVisibility(View.GONE);
        mStatusTextView.setVisibility(View.GONE);
    }

    @Override
    public void onSearchError(int error) {
        mSearchProgressBar.setVisibility(View.GONE);
        mStatusTextView.setVisibility(View.VISIBLE);
        switch (error) {
            case ERROR_INTERNAL:
                mStatusTextView.setTextColor(Color.RED);
                mStatusTextView.setText(R.string.search_modpack_error);
                break;
            case ERROR_NO_RESULTS:
                mStatusTextView.setTextColor(mDefaultTextColor);
                mStatusTextView.setText(R.string.search_modpack_no_result);
                break;
        }
    }

    private void searchMods(String name) {
        mSearchProgressBar.setVisibility(View.VISIBLE);
        mSearchFilters.name = name == null ? "" : name;
        mModItemAdapter.performSearchQuery(mSearchFilters);
    }

    private void displayFilterDialog() {
        Context c = requireContext();
        android.widget.LinearLayout modal = new android.widget.LinearLayout(c);
        modal.setOrientation(android.widget.LinearLayout.VERTICAL);
        modal.setBackground(git.artdeell.mojo.aerix.AerixUi.roundRect(
                0xFF16161A, 0xFF2A2A2F,
                git.artdeell.mojo.aerix.AerixUi.dp(c, 18),
                git.artdeell.mojo.aerix.AerixUi.dp(c, 1)));
        int pad = git.artdeell.mojo.aerix.AerixUi.dp(c, 20);
        modal.setPadding(pad, pad, pad, pad);

        AlertDialog dialog = new AlertDialog.Builder(c).setView(modal).create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        }

        android.widget.LinearLayout hdr = new android.widget.LinearLayout(c);
        hdr.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        hdr.setGravity(android.view.Gravity.CENTER_VERTICAL);
        android.widget.LinearLayout tCol = new android.widget.LinearLayout(c);
        tCol.setOrientation(android.widget.LinearLayout.VERTICAL);
        TextView title = git.artdeell.mojo.aerix.AerixUi.title(c, "FILTER DOWNLOADS", 16f);
        title.setLetterSpacing(0.14f);
        tCol.addView(title);
        tCol.addView(git.artdeell.mojo.aerix.AerixUi.body(c, "Narrow results by sort, version, loader, or category.", 11.5f, git.artdeell.mojo.aerix.AerixUi.MUTED));
        hdr.addView(tCol, new android.widget.LinearLayout.LayoutParams(0, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageButton x = git.artdeell.mojo.aerix.AerixUi.iconButton(c, R.drawable.ic_aerix_close);
        x.setOnClickListener(v -> dialog.dismiss());
        hdr.addView(x);
        modal.addView(hdr);

        android.widget.ScrollView sv = new android.widget.ScrollView(c);
        android.widget.LinearLayout body = new android.widget.LinearLayout(c);
        body.setOrientation(android.widget.LinearLayout.VERTICAL);
        sv.addView(body);
        android.widget.LinearLayout.LayoutParams svlp = new android.widget.LinearLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT, git.artdeell.mojo.aerix.AerixUi.dp(c, 228));
        svlp.topMargin = git.artdeell.mojo.aerix.AerixUi.dp(c, 10);
        modal.addView(sv, svlp);

        // 1. SORT
        final String[] sortSel = {mSearchFilters.sortBy == null ? SearchFilters.SORT_RELEVANCE : mSearchFilters.sortBy};
        body.addView(git.artdeell.mojo.aerix.AerixUi.label(c, "1. SORT"));
        addChipGroup(c, body,
                new String[]{"Relevance", "Downloads", "Updated", "Newest"},
                new String[]{SearchFilters.SORT_RELEVANCE, SearchFilters.SORT_DOWNLOADS, SearchFilters.SORT_UPDATED, SearchFilters.SORT_NEWEST},
                sortSel);

        // 2. VERSION
        body.addView(git.artdeell.mojo.aerix.AerixUi.label(c, "2. MINECRAFT VERSION"));
        android.widget.LinearLayout verRow = new android.widget.LinearLayout(c);
        verRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        verRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
        TextView verTv = new TextView(c);
        verTv.setBackground(git.artdeell.mojo.aerix.AerixUi.roundRect(0xFF111114, 0xFF2A2A2F, git.artdeell.mojo.aerix.AerixUi.dp(c, 10), 1));
        verTv.setGravity(android.view.Gravity.CENTER_VERTICAL);
        verTv.setPadding(git.artdeell.mojo.aerix.AerixUi.dp(c, 12), 0, git.artdeell.mojo.aerix.AerixUi.dp(c, 12), 0);
        verTv.setTextColor(git.artdeell.mojo.aerix.AerixUi.TEXT);
        verTv.setHintTextColor(git.artdeell.mojo.aerix.AerixUi.SUBTLE);
        verTv.setHint("Any version");
        verTv.setText(mSearchFilters.mcVersion == null ? "" : mSearchFilters.mcVersion);
        verRow.addView(verTv, new android.widget.LinearLayout.LayoutParams(0, git.artdeell.mojo.aerix.AerixUi.dp(c, 40), 1f));
        verRow.addView(git.artdeell.mojo.aerix.AerixUi.spaceH(c, 8));
        Button selectVerBtn = git.artdeell.mojo.aerix.AerixUi.outlineButton(c, "Select");
        selectVerBtn.setOnClickListener(v -> VersionSelectorDialog.open(v.getContext(), true, (id, snapshot) -> verTv.setText(id)));
        verRow.addView(selectVerBtn);
        body.addView(verRow);

        // 3. LOADER
        final String[] loaderSel = {mSearchFilters.loader == null ? "" : mSearchFilters.loader};
        body.addView(git.artdeell.mojo.aerix.AerixUi.label(c, "3. LOADER"));
        addChipGroup(c, body,
                new String[]{"All", "Fabric", "Forge", "NeoForge", "Quilt"},
                new String[]{"", "fabric", "forge", "neoforge", "quilt"},
                loaderSel);

        // 4. CATEGORY
        final String[] catSel = {mSearchFilters.category == null ? "" : mSearchFilters.category};
        body.addView(git.artdeell.mojo.aerix.AerixUi.label(c, "4. CATEGORY"));
        addChipGroup(c, body,
                new String[]{"All", "Optimization", "Adventure", "Magic", "Tech", "Utility", "Worldgen"},
                new String[]{"", "optimization", "adventure", "magic", "technology", "utility", "worldgen"},
                catSel);

        // Footer: RESET + BRIGHT CREAM APPLY
        android.widget.LinearLayout foot = new android.widget.LinearLayout(c);
        foot.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        android.widget.LinearLayout.LayoutParams flp = new android.widget.LinearLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = git.artdeell.mojo.aerix.AerixUi.dp(c, 12);

        Button resetBtn = git.artdeell.mojo.aerix.AerixUi.outlineButton(c, "RESET");
        resetBtn.setOnClickListener(v -> {
            mSearchFilters.sortBy = SearchFilters.SORT_RELEVANCE;
            mSearchFilters.mcVersion = "";
            mSearchFilters.loader = "";
            mSearchFilters.category = "";
            searchMods(mSearchEditText.getText().toString());
            dialog.dismiss();
        });

        Button applyBtn = git.artdeell.mojo.aerix.AerixUi.primaryButton(c, "APPLY");
        applyBtn.setOnClickListener(v -> {
            mSearchFilters.sortBy = sortSel[0];
            mSearchFilters.mcVersion = verTv.getText().toString().trim();
            mSearchFilters.loader = loaderSel[0];
            mSearchFilters.category = catSel[0];
            searchMods(mSearchEditText.getText().toString());
            dialog.dismiss();
        });

        foot.addView(resetBtn, new android.widget.LinearLayout.LayoutParams(0, git.artdeell.mojo.aerix.AerixUi.dp(c, 42), 0.7f));
        foot.addView(git.artdeell.mojo.aerix.AerixUi.spaceH(c, 10));
        foot.addView(applyBtn, new android.widget.LinearLayout.LayoutParams(0, git.artdeell.mojo.aerix.AerixUi.dp(c, 42), 1.3f));
        modal.addView(foot, flp);

        dialog.show();
    }

    private void addChipGroup(Context c, android.widget.LinearLayout parent,
                              String[] labels, String[] values, String[] selectedHolder) {
        android.widget.HorizontalScrollView hsv = new android.widget.HorizontalScrollView(c);
        hsv.setHorizontalScrollBarEnabled(false);
        android.widget.LinearLayout row = new android.widget.LinearLayout(c);
        row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        row.setPadding(0, git.artdeell.mojo.aerix.AerixUi.dp(c, 4), 0, git.artdeell.mojo.aerix.AerixUi.dp(c, 8));
        Button[] btns = new Button[labels.length];
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            Button b = git.artdeell.mojo.aerix.AerixUi.outlineButton(c, labels[i]);
            b.setMinHeight(git.artdeell.mojo.aerix.AerixUi.dp(c, 34));
            b.setMinimumHeight(git.artdeell.mojo.aerix.AerixUi.dp(c, 34));
            b.setTextSize(11f);
            git.artdeell.mojo.aerix.AerixUi.stylePill(c, b, values[i].equals(selectedHolder[0]));
            b.setOnClickListener(v -> {
                selectedHolder[0] = values[idx];
                for (int j = 0; j < btns.length; j++) {
                    git.artdeell.mojo.aerix.AerixUi.stylePill(c, btns[j], j == idx);
                }
            });
            btns[i] = b;
            android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT, git.artdeell.mojo.aerix.AerixUi.dp(c, 34));
            lp.setMarginEnd(git.artdeell.mojo.aerix.AerixUi.dp(c, 6));
            row.addView(b, lp);
        }
        hsv.addView(row);
        parent.addView(hsv);
    }
}
