package git.artdeell.mojo.fragments;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import git.artdeell.mojo.MojoApplication;
import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.extra.ExtraConstants;
import git.artdeell.mojo.extra.ExtraCore;
import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.InstanceIconProvider;
import git.artdeell.mojo.instances.Instances;

public class LibraryFragment extends Fragment {
    public static final String TAG = "AERIX_LIBRARY_FRAGMENT";

    private static final int TAB_VERSIONS = 0;
    private static final int TAB_MODPACKS = 1;
    private static final int TAB_PACKS = 2;
    private static final int TAB_WORLDS = 3;

    private static final int[] WORLD_FALLBACK_RES = {
            R.drawable.aerix_world_oak,
            R.drawable.aerix_world_desert,
            R.drawable.aerix_world_cave
    };

    private TextView mTabVersions;
    private TextView mTabModpacks;
    private TextView mTabPacks;
    private TextView mTabWorlds;
    private TextView mCountBadge;
    private EditText mSearchInput;
    private RecyclerView mRecycler;
    private View mEmptyState;
    private TextView mEmptyTitle;
    private TextView mEmptySubtitle;
    private Button mEmptyActionBtn;

    private int mActiveTab = TAB_VERSIONS;
    private String mQuery = "";
    private final List<LibraryEntry> mAllEntries = new ArrayList<>();
    private final LibraryAdapter mAdapter = new LibraryAdapter();

    public LibraryFragment() {
        super(R.layout.fragment_library);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mTabVersions = view.findViewById(R.id.library_tab_versions);
        mTabModpacks = view.findViewById(R.id.library_tab_modpacks);
        mTabPacks = view.findViewById(R.id.library_tab_packs);
        mTabWorlds = view.findViewById(R.id.library_tab_worlds);
        mCountBadge = view.findViewById(R.id.library_count_badge);
        mSearchInput = view.findViewById(R.id.library_search_input);
        mRecycler = view.findViewById(R.id.library_recycler);
        mEmptyState = view.findViewById(R.id.library_empty_state);
        mEmptyTitle = view.findViewById(R.id.library_empty_title);
        mEmptySubtitle = view.findViewById(R.id.library_empty_subtitle);
        mEmptyActionBtn = view.findViewById(R.id.library_empty_action_btn);

        mRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        mRecycler.setAdapter(mAdapter);

        view.findViewById(R.id.library_new_button).setOnClickListener(v ->
                Tools.swapFragment(requireActivity(), ProfileTypeSelectFragment.class,
                        ProfileTypeSelectFragment.TAG, null));

        mSearchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                mQuery = s == null ? "" : s.toString().trim().toLowerCase(Locale.ROOT);
                applyFilter();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        mTabVersions.setOnClickListener(v -> switchTab(TAB_VERSIONS));
        mTabModpacks.setOnClickListener(v -> switchTab(TAB_MODPACKS));
        mTabPacks.setOnClickListener(v -> switchTab(TAB_PACKS));
        mTabWorlds.setOnClickListener(v -> switchTab(TAB_WORLDS));

        switchTab(mActiveTab);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mRecycler != null) loadActiveTab();
    }

    private void switchTab(int tab) {
        mActiveTab = tab;
        styleTab(mTabVersions, tab == TAB_VERSIONS);
        styleTab(mTabModpacks, tab == TAB_MODPACKS);
        styleTab(mTabPacks, tab == TAB_PACKS);
        styleTab(mTabWorlds, tab == TAB_WORLDS);
        if (mSearchInput != null) {
            if (tab == TAB_VERSIONS) mSearchInput.setHint("Search versions...");
            else if (tab == TAB_MODPACKS) mSearchInput.setHint("Search modpacks...");
            else if (tab == TAB_PACKS) mSearchInput.setHint("Search resource packs...");
            else mSearchInput.setHint("Search worlds...");
        }
        loadActiveTab();
    }

    private void styleTab(@NonNull TextView tv, boolean active) {
        if (active) {
            tv.setBackgroundResource(R.drawable.aerix_btn_cream);
            tv.setTextColor(Color.parseColor("#101012"));
        } else {
            tv.setBackground(null);
            tv.setTextColor(Color.parseColor("#9C978E"));
        }
    }

    private void loadActiveTab() {
        final int requestedTab = mActiveTab;
        MojoApplication.sExecutorService.execute(() -> {
            List<LibraryEntry> entries = new ArrayList<>();
            if (requestedTab == TAB_VERSIONS) {
                loadVersions(entries, false);
            } else if (requestedTab == TAB_MODPACKS) {
                loadVersions(entries, true);
            } else if (requestedTab == TAB_WORLDS) {
                loadWorlds(entries);
            } else {
                loadResourcePacks(entries);
            }
            Tools.runOnUiThread(() -> {
                if (!isAdded() || requestedTab != mActiveTab) return;
                mAllEntries.clear();
                mAllEntries.addAll(entries);
                applyFilter();
            });
        });
    }

    private void applyFilter() {
        List<LibraryEntry> filtered = new ArrayList<>();
        for (LibraryEntry e : mAllEntries) {
            if (mQuery.isEmpty()
                    || (e.title != null && e.title.toLowerCase(Locale.ROOT).contains(mQuery))
                    || (e.meta != null && e.meta.toLowerCase(Locale.ROOT).contains(mQuery))) {
                filtered.add(e);
            }
        }
        mCountBadge.setText(String.valueOf(filtered.size()));
        mAdapter.setEntries(filtered);

        boolean empty = filtered.isEmpty();
        mEmptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        mRecycler.setVisibility(empty ? View.GONE : View.VISIBLE);
        if (empty) {
            mEmptyActionBtn.setVisibility(View.GONE);
            if (!mQuery.isEmpty()) {
                mEmptyTitle.setText("No matching items");
                mEmptySubtitle.setText("Try clearing your search filter.");
            } else if (mActiveTab == TAB_MODPACKS) {
                mEmptyTitle.setText("No modpacks installed");
                mEmptySubtitle.setText("Browse Modrinth or CurseForge to install a modpack into its own isolated profile.");
                mEmptyActionBtn.setText("Browse Modpacks");
                mEmptyActionBtn.setVisibility(View.VISIBLE);
                mEmptyActionBtn.setOnClickListener(v ->
                        Tools.swapFragment(requireActivity(), SearchModFragment.class, SearchModFragment.TAG, null));
            } else if (mActiveTab == TAB_WORLDS) {
                mEmptyTitle.setText("No worlds found");
                mEmptySubtitle.setText("Launch Minecraft and create a world to manage it here.");
            } else if (mActiveTab == TAB_PACKS) {
                mEmptyTitle.setText("No resource packs found");
                mEmptySubtitle.setText("Drop .zip packs into the resourcepacks folder of your active instance.");
            } else {
                mEmptyTitle.setText("No instances yet");
                mEmptySubtitle.setText("Tap + NEW INSTANCE to install Minecraft or a modloader profile.");
            }
        }
    }

    private void loadVersions(@NonNull List<LibraryEntry> out, boolean modpacksOnly) {
        try {
            Instance selected = Instances.loadSelectedInstance();
            List<Instance> all = Instances.loadAllInstances();
            String selectedKey = selected != null ? selected.getGameDirectory().getAbsolutePath() + "|" + selected.name + "|" + selected.versionId : null;
            for (Instance inst : all) {
                boolean isIsolated = !inst.sharedData;
                if (modpacksOnly && !isIsolated) continue;

                String title = Tools.isValidString(inst.name) ? inst.name : inst.versionId;
                if (!Tools.isValidString(title)) title = "Instance";
                String ver = Tools.isValidString(inst.versionId) ? inst.versionId : "No version";
                String dirNote = inst.sharedData ? "Shared game dir" : "Isolated modpack dir";
                String key = inst.getGameDirectory().getAbsolutePath() + "|" + inst.name + "|" + inst.versionId;
                boolean isSelected = selectedKey != null && selectedKey.equals(key);
                long ts = inst.getLastActivityTimestamp();
                String meta = "Minecraft " + ver + " · " + dirNote;
                if (ts > 0L) {
                    CharSequence rel = DateUtils.getRelativeTimeSpanString(ts,
                            System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS,
                            DateUtils.FORMAT_ABBREV_RELATIVE);
                    meta = meta + " · " + rel;
                }

                LibraryEntry entry = new LibraryEntry();
                entry.title = title;
                entry.meta = meta;
                entry.badge = isSelected ? "ACTIVE" : (inst.installer != null ? "INSTALLING" : null);
                entry.instance = inst;
                entry.isSelected = isSelected;
                entry.fallbackDrawable = InstanceIconProvider.fetchIcon(getResources(), inst);
                out.add(entry);
            }
        } catch (IOException ignored) {
        }
    }

    private void loadWorlds(@NonNull List<LibraryEntry> out) {
        File savesDir = getActiveGameSubdir("saves");
        if (savesDir == null || !savesDir.isDirectory()) return;
        File[] folders = savesDir.listFiles(File::isDirectory);
        if (folders == null) return;
        Arrays.sort(folders, Comparator.comparingLong(File::lastModified).reversed());
        int idx = 0;
        for (File world : folders) {
            LibraryEntry entry = new LibraryEntry();
            entry.title = world.getName();
            long size = dirSizeLimited(world, 300);
            CharSequence rel = DateUtils.getRelativeTimeSpanString(world.lastModified(),
                    System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS,
                    DateUtils.FORMAT_ABBREV_RELATIVE);
            entry.meta = formatBytes(size) + " · " + rel;
            entry.file = world;
            entry.fallbackResId = WORLD_FALLBACK_RES[idx % WORLD_FALLBACK_RES.length];
            File icon = new File(world, "icon.png");
            if (icon.isFile()) {
                entry.bitmap = BitmapFactory.decodeFile(icon.getAbsolutePath());
            }
            out.add(entry);
            idx++;
        }
    }

    private void loadResourcePacks(@NonNull List<LibraryEntry> out) {
        File packsDir = getActiveGameSubdir("resourcepacks");
        if (packsDir == null || !packsDir.isDirectory()) return;
        File[] files = packsDir.listFiles();
        if (files == null) return;
        Arrays.sort(files, Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER));
        for (File pack : files) {
            if (!pack.isDirectory() && !pack.getName().toLowerCase(Locale.ROOT).endsWith(".zip")) {
                continue;
            }
            LibraryEntry entry = new LibraryEntry();
            entry.title = pack.getName().replaceAll("(?i)\\.zip$", "");
            long size = pack.isDirectory() ? dirSizeLimited(pack, 200) : pack.length();
            entry.meta = (pack.isDirectory() ? "Folder pack" : "ZIP archive") + " · " + formatBytes(size);
            entry.file = pack;
            entry.fallbackResId = R.drawable.ic_aerix_cube_filled;
            entry.bitmap = extractPackIcon(pack);
            out.add(entry);
        }
    }

    private void confirmDeleteFile(@NonNull File target, @NonNull String label) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete " + label + "?")
                .setMessage("This will permanently remove \"" + label + "\" from this device.")
                .setNegativeButton(R.string.global_no, null)
                .setPositiveButton(R.string.global_delete, (d, w) -> {
                    MojoApplication.sExecutorService.execute(() -> {
                        boolean ok = false;
                        try {
                            if (target.isDirectory()) {
                                FileUtils.deleteDirectory(target);
                                ok = true;
                            } else {
                                ok = target.delete();
                            }
                        } catch (IOException ignored) {
                        }
                        boolean finalOk = ok;
                        Tools.runOnUiThread(() -> {
                            if (!isAdded()) return;
                            Toast.makeText(requireContext(),
                                    finalOk ? "Deleted " + label : "Failed to delete " + label,
                                    Toast.LENGTH_SHORT).show();
                            loadActiveTab();
                        });
                    });
                })
                .show();
    }

    @Nullable
    private File getActiveGameSubdir(@NonNull String name) {
        Instance selected = Instances.loadSelectedInstance();
        File root = selected != null ? selected.getGameDirectory() : Instances.SHARED_DATA_DIRECTORY;
        return new File(root, name);
    }

    @Nullable
    private Bitmap extractPackIcon(@NonNull File pack) {
        if (pack.isDirectory()) {
            File icon = new File(pack, "pack.png");
            return icon.isFile() ? BitmapFactory.decodeFile(icon.getAbsolutePath()) : null;
        }
        try (ZipFile zip = new ZipFile(pack)) {
            ZipEntry entry = zip.getEntry("pack.png");
            if (entry != null) {
                return BitmapFactory.decodeStream(zip.getInputStream(entry));
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    private static long dirSizeLimited(@NonNull File dir, int maxFiles) {
        int[] count = new int[]{0};
        return walkSize(dir, maxFiles, count, 0L);
    }

    private static long walkSize(@NonNull File dir, int maxFiles, int[] count, long acc) {
        File[] list = dir.listFiles();
        if (list == null) return acc;
        for (File f : list) {
            if (count[0] >= maxFiles) return acc;
            if (f.isFile()) {
                acc += f.length();
                count[0]++;
            } else if (f.isDirectory()) {
                acc = walkSize(f, maxFiles, count, acc);
            }
        }
        return acc;
    }

    private static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024) return String.format(Locale.US, "%.0f KB", kb);
        double mb = kb / 1024.0;
        if (mb < 1024) return String.format(Locale.US, "%.1f MB", mb);
        return String.format(Locale.US, "%.2f GB", mb / 1024.0);
    }

    private static class LibraryEntry {
        String title;
        String meta;
        String badge;
        Instance instance;
        File file;
        boolean isSelected;
        Drawable fallbackDrawable;
        int fallbackResId;
        Bitmap bitmap;
    }

    private class LibraryAdapter extends RecyclerView.Adapter<LibraryAdapter.VH> {
        private final List<LibraryEntry> mEntries = new ArrayList<>();

        void setEntries(@NonNull List<LibraryEntry> next) {
            mEntries.clear();
            mEntries.addAll(next);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_aerix_library_card, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            LibraryEntry e = mEntries.get(position);
            h.title.setText(e.title);
            h.meta.setText(e.meta);
            if (e.badge != null) {
                h.badge.setText(e.badge);
                h.badge.setVisibility(View.VISIBLE);
            } else {
                h.badge.setVisibility(View.GONE);
            }

            if (e.bitmap != null) {
                h.thumb.setImageBitmap(e.bitmap);
            } else if (e.fallbackDrawable != null) {
                h.thumb.setImageDrawable(e.fallbackDrawable);
            } else if (e.fallbackResId != 0) {
                h.thumb.setImageResource(e.fallbackResId);
            }

            if (e.instance != null) {
                h.primaryBtn.setVisibility(View.VISIBLE);
                h.primaryBtn.setText("PLAY");
                h.primaryBtn.setOnClickListener(v -> {
                    Instances.setSelectedInstance(e.instance);
                    ExtraCore.setValue(ExtraConstants.LAUNCH_GAME, true);
                });
                h.moreBtn.setVisibility(View.VISIBLE);
                h.moreBtn.setOnClickListener(v -> {
                    PopupMenu menu = new PopupMenu(requireContext(), v);
                    menu.getMenu().add(0, 1, 0, "Set Active");
                    menu.getMenu().add(0, 2, 1, "Edit Instance");
                    menu.getMenu().add(0, 3, 2, "Browse Mods");
                    menu.getMenu().add(0, 4, 3, "Delete");
                    menu.setOnMenuItemClickListener(item -> {
                        Instances.setSelectedInstance(e.instance);
                        int id = item.getItemId();
                        if (id == 1) {
                            Toast.makeText(requireContext(), "Selected " + e.title, Toast.LENGTH_SHORT).show();
                            loadActiveTab();
                        } else if (id == 2) {
                            Tools.swapFragment(requireActivity(), InstanceEditorFragment.class,
                                    InstanceEditorFragment.TAG, null);
                        } else if (id == 3) {
                            Tools.swapFragment(requireActivity(), SearchModFragment.class,
                                    SearchModFragment.TAG, null);
                        } else if (id == 4) {
                            DeleteConfirmDialogFragment dialog = new DeleteConfirmDialogFragment();
                            dialog.setOnDeletedListener(LibraryFragment.this::loadActiveTab);
                            dialog.show(getParentFragmentManager(), DeleteConfirmDialogFragment.TAG);
                        }
                        return true;
                    });
                    menu.show();
                });
                h.itemView.setOnClickListener(v -> {
                    Instances.setSelectedInstance(e.instance);
                    Tools.backToMainMenu(requireActivity());
                });
            } else if (e.file != null) {
                h.primaryBtn.setVisibility(View.GONE);
                h.moreBtn.setVisibility(View.VISIBLE);
                h.moreBtn.setOnClickListener(v -> {
                    PopupMenu menu = new PopupMenu(requireContext(), v);
                    menu.getMenu().add(0, 1, 0, "Delete");
                    menu.setOnMenuItemClickListener(item -> {
                        if (item.getItemId() == 1) confirmDeleteFile(e.file, e.title);
                        return true;
                    });
                    menu.show();
                });
                h.itemView.setOnClickListener(null);
            } else {
                h.primaryBtn.setVisibility(View.GONE);
                h.moreBtn.setVisibility(View.GONE);
                h.itemView.setOnClickListener(null);
            }
        }

        @Override
        public int getItemCount() {
            return mEntries.size();
        }

        class VH extends RecyclerView.ViewHolder {
            final ImageView thumb;
            final TextView title;
            final TextView badge;
            final TextView meta;
            final Button primaryBtn;
            final ImageButton moreBtn;

            VH(@NonNull View itemView) {
                super(itemView);
                thumb = itemView.findViewById(R.id.library_item_thumb);
                title = itemView.findViewById(R.id.library_item_title);
                badge = itemView.findViewById(R.id.library_item_badge);
                meta = itemView.findViewById(R.id.library_item_meta);
                primaryBtn = itemView.findViewById(R.id.library_item_primary_btn);
                moreBtn = itemView.findViewById(R.id.library_item_more_btn);
            }
        }
    }
}
