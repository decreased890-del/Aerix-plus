package git.artdeell.mojo.fragments;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;
import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.Instances;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/** In-launcher browser for the selected instance's saves and resource packs. */
public class GameFolderFragment extends Fragment {
    public static final String TAG = "GameFolderFragment";
    public static final String ARG_FOLDER = "folder";
    public static final String ARG_TITLE = "title";

    private File mRoot;
    private File mCurrent;
    private TextView mPath;
    private TextView mEmpty;
    private ListView mList;
    private final List<File> mEntries = new ArrayList<>();
    private EntryAdapter mAdapter;

    public GameFolderFragment() {
        super(R.layout.fragment_game_folder);
    }

    public static Bundle arguments(String folder, String title) {
        Bundle args = new Bundle();
        args.putString(ARG_FOLDER, folder);
        args.putString(ARG_TITLE, title);
        return args;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        String folder = requireArguments().getString(ARG_FOLDER, "saves");
        String title = requireArguments().getString(ARG_TITLE, "FILES");
        ((TextView) view.findViewById(R.id.game_folder_title)).setText(title);
        mPath = view.findViewById(R.id.game_folder_path);
        mEmpty = view.findViewById(R.id.game_folder_empty);
        mList = view.findViewById(R.id.game_folder_list);
        mAdapter = new EntryAdapter();
        mList.setAdapter(mAdapter);
        mList.setOnItemClickListener((parent, row, position, id) -> openEntry(position));

        Instance instance = Instances.loadSelectedInstance();
        if (instance == null) {
            Toast.makeText(requireContext(), R.string.no_instance, Toast.LENGTH_LONG).show();
            Tools.backToMainMenu(requireActivity());
            return;
        }
        mRoot = new File(instance.getGameDirectory(), folder);
        if (!mRoot.exists() && !mRoot.mkdirs()) {
            Toast.makeText(requireContext(), R.string.gamedir_open_failed, Toast.LENGTH_LONG).show();
            Tools.backToMainMenu(requireActivity());
            return;
        }
        mCurrent = mRoot;
        refresh();
    }

    private void refresh() {
        mPath.setText(mCurrent.equals(mRoot) ? ". / " + mRoot.getName() : ". / " + mRoot.getName() + " / " + mCurrent.getName());
        File[] visible = mCurrent.listFiles(file -> !file.isHidden());
        mEntries.clear();
        if (visible != null) {
            Arrays.sort(visible, Comparator.comparing(File::isFile).thenComparing(File::getName, String.CASE_INSENSITIVE_ORDER));
            if (!mCurrent.equals(mRoot)) mEntries.add(mCurrent.getParentFile());
            mEntries.addAll(Arrays.asList(visible));
        } else if (!mCurrent.equals(mRoot)) {
            mEntries.add(mCurrent.getParentFile());
        }
        mAdapter.notifyDataSetChanged();
        boolean empty = mEntries.isEmpty();
        mEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        mEmpty.setText("This folder is empty");
    }

    private void openEntry(int position) {
        File selected = mEntries.get(position);
        if (selected.equals(mCurrent.getParentFile())) {
            mCurrent = selected;
            refresh();
            return;
        }
        if (selected.isDirectory()) {
            mCurrent = selected;
            refresh();
        } else {
            try {
                Tools.openPath(requireContext(), selected, false);
            } catch (Exception e) {
                Toast.makeText(requireContext(), R.string.gamedir_open_failed, Toast.LENGTH_LONG).show();
            }
        }
    }

    private final class EntryAdapter extends BaseAdapter {
        @Override public int getCount() { return mEntries.size(); }
        @Override public Object getItem(int position) { return mEntries.get(position); }
        @Override public long getItemId(int position) { return mEntries.get(position).getAbsolutePath().hashCode(); }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            LinearLayout row;
            TextView icon;
            TextView name;
            TextView meta;
            if (convertView instanceof LinearLayout) {
                row = (LinearLayout) convertView;
                icon = (TextView) row.getChildAt(0);
                LinearLayout labels = (LinearLayout) row.getChildAt(1);
                name = (TextView) labels.getChildAt(0);
                meta = (TextView) labels.getChildAt(1);
            } else {
                row = new LinearLayout(requireContext());
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(dp(8), dp(4), dp(8), dp(4));
                icon = new TextView(requireContext());
                icon.setGravity(Gravity.CENTER);
                icon.setTextColor(getResources().getColor(R.color.primary_text));
                icon.setTextSize(15);
                row.addView(icon, new LinearLayout.LayoutParams(dp(34), dp(34)));
                LinearLayout labels = new LinearLayout(requireContext());
                labels.setOrientation(LinearLayout.VERTICAL);
                labels.setPadding(dp(8), 0, 0, 0);
                row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
                name = new TextView(requireContext());
                name.setTextColor(getResources().getColor(R.color.primary_text));
                name.setTextSize(12);
                labels.addView(name);
                meta = new TextView(requireContext());
                meta.setTextColor(getResources().getColor(R.color.secondary_text));
                meta.setTextSize(9);
                labels.addView(meta);
            }
            File file = mEntries.get(position);
            boolean parentEntry = file.equals(mCurrent.getParentFile());
            icon.setText(parentEntry ? "‹" : file.isDirectory() ? "▰" : "▱");
            name.setText(parentEntry ? "Parent folder" : file.getName());
            meta.setText(parentEntry ? "Go up one level" : file.isDirectory() ? "Folder" : readableSize(file.length()));
            return row;
        }
    }

    private String readableSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return (bytes / 1024) + " KB";
        return (bytes / (1024 * 1024)) + " MB";
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
