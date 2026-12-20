package git.artdeell.mojo.fragments;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import git.artdeell.mojo.R;

public abstract class WebViewCompletionFragment extends Fragment {
    private final String mTrackedUrl;
    private final String mAuthUrl;
    private WebView mWebview;
    private ProgressBar mProgressBar;
    private boolean mBlankClient = true;
    private boolean mIsCompleted = false;

    protected WebViewCompletionFragment(String mTrackedUrl, String mAuthUrl) {
        this.mTrackedUrl = mTrackedUrl;
        this.mAuthUrl = mAuthUrl;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_microsoft_login, container, false);
        mWebview = root.findViewById(R.id.oauth_webview);
        mProgressBar = root.findViewById(R.id.oauth_progress_bar);

        TextView titleView = root.findViewById(R.id.oauth_title_text);
        if (titleView != null) {
            titleView.setText(mAuthUrl.contains("ely.by") ? "ELY.BY ACCOUNT SIGN-IN" : "MICROSOFT ACCOUNT SIGN-IN");
        }
        View backButton = root.findViewById(R.id.oauth_back_button);
        if (backButton != null) {
            backButton.setOnClickListener(v -> {
                if (getActivity() != null) getActivity().onBackPressed();
            });
        }

        mWebview.requestFocus();
        mWebview.setOnFocusChangeListener((v, f) -> {
            if (!f) mWebview.requestFocus();
        });
        setWebViewSettings();
        if (savedInstanceState == null) startNewSession();
        else restoreWebViewState(savedInstanceState);
        return root;
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void setWebViewSettings() {
        WebSettings settings = mWebview.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        mWebview.setWebViewClient(new WebViewTrackClient());
        mBlankClient = false;
    }

    private void startNewSession() {
        CookieManager.getInstance().removeAllCookies((b) -> {
            mWebview.clearHistory();
            mWebview.clearCache(true);
            mWebview.clearFormData();
            mWebview.clearHistory();
            WebStorage.getInstance().deleteAllData();
            mWebview.loadUrl(mAuthUrl);
        });
    }

    private void restoreWebViewState(Bundle savedInstanceState) {
        Log.i("MSAuthFragment", "Restoring state...");
        if (mWebview.restoreState(savedInstanceState) == null) {
            Log.w("MSAuthFragment", "Failed to restore state, starting afresh");
            startNewSession();
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        if (mBlankClient) mWebview.setWebViewClient(new WebViewTrackClient());
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        mWebview.setWebViewClient(new WebViewClient());
        mBlankClient = true;
        super.onSaveInstanceState(outState);
        mWebview.saveState(outState);
    }

    public boolean canGoBack() {
        return mWebview != null && mWebview.canGoBack();
    }

    public void goBack() {
        if (mWebview != null) mWebview.goBack();
    }

    class WebViewTrackClient extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            if (url.startsWith(mTrackedUrl)) {
                internalSignalCompletion(url);
                return true;
            }
            return super.shouldOverrideUrlLoading(view, url);
        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            if (mProgressBar != null) mProgressBar.setVisibility(View.VISIBLE);
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            if (mProgressBar != null) mProgressBar.setVisibility(View.GONE);
            if (url.startsWith(mTrackedUrl)) {
                internalSignalCompletion(url);
            }
        }
    }

    private void internalSignalCompletion(String fullUrl) {
        if (mIsCompleted) return;
        mIsCompleted = true;
        signalCompletion(fullUrl);
    }

    protected abstract void signalCompletion(String fullUrl);
}
