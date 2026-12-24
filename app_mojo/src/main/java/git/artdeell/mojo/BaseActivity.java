package git.artdeell.mojo;

import android.content.*;
import android.content.res.Configuration;
import android.os.*;

import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.*;
import androidx.lifecycle.ViewTreeLifecycleOwner;
import androidx.lifecycle.ViewTreeViewModelStoreOwner;
import androidx.savedstate.ViewTreeSavedStateRegistryOwner;
import git.artdeell.mojo.utils.*;

import static git.artdeell.mojo.prefs.LauncherPreferences.PREF_IGNORE_NOTCH;

import git.artdeell.mojo.utils.LocaleUtils;

public abstract class BaseActivity extends AppCompatActivity {

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleUtils.setLocale(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ensureViewTreeOwners();
        LocaleUtils.setLocale(this);
        Tools.setInsetsMode(this, setFullscreen(), shouldIgnoreNotch());
        Tools.getDisplayMetrics(this);
    }

    @Override
    public void setContentView(int layoutResID) {
        ensureViewTreeOwners();
        super.setContentView(layoutResID);
        ensureViewTreeOwners();
    }

    @Override
    public void setContentView(View view) {
        ensureViewTreeOwners();
        super.setContentView(view);
        ensureViewTreeOwners();
    }

    @Override
    public void setContentView(View view, ViewGroup.LayoutParams params) {
        ensureViewTreeOwners();
        super.setContentView(view, params);
        ensureViewTreeOwners();
    }

    /**
     * Guarantees ViewTreeLifecycleOwner, ViewTreeViewModelStoreOwner, and
     * ViewTreeSavedStateRegistryOwner are attached on DecorView, content frame,
     * and the root layout child before any ComposeView attaches (fixes OEM/legacy
     * AppCompat crashes such as "ViewTreeLifecycleOwner not found from ConstraintLayout").
     */
    protected final void ensureViewTreeOwners() {
        try {
            View decor = getWindow() != null ? getWindow().getDecorView() : null;
            if (decor != null) {
                attachOwners(decor);
                View content = decor.findViewById(android.R.id.content);
                if (content != null) {
                    attachOwners(content);
                    if (content instanceof ViewGroup) {
                        ViewGroup vg = (ViewGroup) content;
                        for (int i = 0; i < vg.getChildCount(); i++) {
                            attachOwners(vg.getChildAt(i));
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    private void attachOwners(View v) {
        if (v == null) return;
        if (ViewTreeLifecycleOwner.get(v) == null) {
            ViewTreeLifecycleOwner.set(v, this);
        }
        if (ViewTreeViewModelStoreOwner.get(v) == null) {
            ViewTreeViewModelStoreOwner.set(v, this);
        }
        if (ViewTreeSavedStateRegistryOwner.get(v) == null) {
            ViewTreeSavedStateRegistryOwner.set(v, this);
        }
    }

    /** @return Whether the activity should be set as a fullscreen one */
    public boolean setFullscreen(){
        return true;
    }


    @Override
    public void startActivity(Intent i) {
        super.startActivity(i);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Tools.checkStorageInteractive(this);
    }

    @Override
    protected void onPostResume() {
        super.onPostResume();
        Tools.setInsetsMode(this, setFullscreen(), shouldIgnoreNotch());
        Tools.getDisplayMetrics(this);
    }

    @Override
    public void onMultiWindowModeChanged(boolean isInMultiWindowMode) {
        super.onMultiWindowModeChanged(isInMultiWindowMode);
        onMultiWindowModeChangedInner();
    }

    @Override
    public void onMultiWindowModeChanged(boolean isInMultiWindowMode, @NonNull Configuration newConfig) {
        super.onMultiWindowModeChanged(isInMultiWindowMode, newConfig);
        onMultiWindowModeChangedInner();
    }

    private void onMultiWindowModeChangedInner() {
        boolean wantsFullscreen = setFullscreen();
        if(wantsFullscreen) {
            Tools.setInsetsMode(this, true, shouldIgnoreNotch());
        }
    }

    /** @return Whether or not the notch should be ignored */
    protected boolean shouldIgnoreNotch(){
        return PREF_IGNORE_NOTCH;
    }
}
