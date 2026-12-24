package git.artdeell.mojo.aerix;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.compose.ui.platform.ComposeView;
import androidx.compose.ui.platform.ViewCompositionStrategy;
import androidx.fragment.app.Fragment;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import git.artdeell.mojo.Tools;
import git.artdeell.mojo.aerix.compose.AuroraProjectDetailBridge;
import git.artdeell.mojo.aerix.compose.AuroraProjectDetailState;

/**
 * Aurora Console Liquid Glass Project Detail screen powered by Jetpack Compose + Material 3.
 * Preserves Modrinth full description, gallery screenshots (tap for fullscreen), loaders, versions, and INSTALL.
 */
public class ProjectDetailFragment extends Fragment {
    public static final String TAG = "ProjectDetailFragment";
    public static final String ARG_ID = "project_id";
    public static final String ARG_TITLE = "project_title";
    public static final String ARG_DESC = "project_desc";
    public static final String ARG_ICON = "project_icon";
    public static final String ARG_SOURCE = "project_source"; // 1=Modrinth, 2=CurseForge
    public static final String ARG_CONTENT_TYPE = "content_type";

    private final ExecutorService mExec = Executors.newSingleThreadExecutor();
    private String mProjectId, mTitle, mDesc, mIconUrl, mContentType;
    private int mApiSource;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Bundle a = getArguments() != null ? getArguments() : new Bundle();
        mProjectId = a.getString(ARG_ID, "");
        mTitle = a.getString(ARG_TITLE, "Project");
        mDesc = a.getString(ARG_DESC, "");
        mIconUrl = a.getString(ARG_ICON, "");
        mApiSource = a.getInt(ARG_SOURCE, 1);
        mContentType = a.getString(ARG_CONTENT_TYPE, "mod");

        AuroraProjectDetailBridge.update(new AuroraProjectDetailState(
                mTitle,
                mApiSource == 1 ? "Modrinth" : "CurseForge",
                mDesc,
                "",
                mIconUrl,
                mApiSource == 1 && !mProjectId.isEmpty(),
                "",
                "",
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>()
        ));

        ComposeView cv = new ComposeView(requireContext());
        cv.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed.INSTANCE);
        AuroraProjectDetailBridge.bind(cv, this::openVersions, () -> requireActivity().onBackPressed());

        fetchFullDetails();
        return cv;
    }

    private void openVersions() {
        Bundle b = new Bundle();
        b.putString(ARG_ID, mProjectId);
        b.putString(ARG_TITLE, mTitle);
        b.putInt(ARG_SOURCE, mApiSource);
        b.putString(ARG_CONTENT_TYPE, mContentType);
        Tools.swapFragment(requireActivity(), ProjectVersionsFragment.class, ProjectVersionsFragment.TAG, b);
    }

    private void fetchFullDetails() {
        if (mApiSource != 1 || mProjectId.isEmpty()) return;
        mExec.execute(() -> {
            try {
                String raw = httpGet("https://api.modrinth.com/v2/project/" + mProjectId);
                JSONObject j = new JSONObject(raw);
                String fullBody = j.optString("body", mDesc);
                int downloads = j.optInt("downloads", 0);
                int followers = j.optInt("followers", 0);
                String pType = j.optString("project_type", mContentType);
                mContentType = pType;

                List<String> shots = new ArrayList<>();
                JSONArray gallery = j.optJSONArray("gallery");
                if (gallery != null) {
                    for (int i = 0; i < gallery.length(); i++) {
                        JSONObject g = gallery.optJSONObject(i);
                        if (g != null) {
                            String url = g.optString("url", "");
                            if (!url.isEmpty()) shots.add(url);
                        }
                    }
                }
                List<String> loaders = jsonStrings(j.optJSONArray("loaders"));
                List<String> cats = jsonStrings(j.optJSONArray("categories"));
                List<String> gVers = jsonStrings(j.optJSONArray("game_versions"));

                if (!isAdded()) return;
                requireActivity().runOnUiThread(() -> AuroraProjectDetailBridge.update(new AuroraProjectDetailState(
                        mTitle,
                        "Modrinth · " + (pType == null ? "mod" : pType),
                        mDesc,
                        fullBody,
                        mIconUrl,
                        false,
                        formatCount(downloads),
                        formatCount(followers),
                        shots,
                        loaders,
                        cats,
                        gVers
                )));
            } catch (Exception ignored) {
                if (!isAdded()) return;
                requireActivity().runOnUiThread(() -> AuroraProjectDetailBridge.update(new AuroraProjectDetailState(
                        mTitle,
                        mApiSource == 1 ? "Modrinth" : "CurseForge",
                        mDesc,
                        mDesc,
                        mIconUrl,
                        false,
                        "",
                        "",
                        new ArrayList<>(),
                        new ArrayList<>(),
                        new ArrayList<>(),
                        new ArrayList<>()
                )));
            }
        });
    }

    private static List<String> jsonStrings(JSONArray arr) {
        List<String> out = new ArrayList<>();
        if (arr == null) return out;
        for (int i = 0; i < arr.length(); i++) {
            String s = arr.optString(i, "");
            if (!s.isEmpty()) out.add(s);
        }
        return out;
    }

    private static String httpGet(String urlStr) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setRequestProperty("User-Agent", "AerixPlus-Android");
        conn.setConnectTimeout(6000);
        conn.setReadTimeout(6000);
        try (InputStream is = conn.getInputStream();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) != -1) baos.write(buf, 0, n);
            return new String(baos.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static String formatCount(int n) {
        if (n >= 1_000_000) return String.format(Locale.US, "%.1fM", n / 1_000_000f);
        if (n >= 1_000) return String.format(Locale.US, "%.1fK", n / 1_000f);
        return String.valueOf(n);
    }

    @Override
    public void onDestroy() {
        mExec.shutdownNow();
        super.onDestroy();
    }
}
