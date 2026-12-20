package git.artdeell.mojo.instances;

import java.io.File;

public class DisplayInstance {
    protected transient File mInstanceRoot;
    public String name;
    public String versionId;
    public String icon;

    protected void sanitize() {
        sanitizeIcon();
    }

    protected DisplayInstance() {
    }

    protected File getInstanceIconLocation() {
        return new File(mInstanceRoot, "icon.webp");
    }

    public boolean hasCustomIcon() {
        if (mInstanceRoot == null) return false;
        File iconFile = getInstanceIconLocation();
        return iconFile.isFile() && iconFile.canRead();
    }

    public long getLastActivityTimestamp() {
        if (mInstanceRoot == null) return 0L;
        long latest = 0L;
        File savesDir = new File(mInstanceRoot, "saves");
        if (savesDir.isDirectory()) {
            latest = Math.max(latest, savesDir.lastModified());
            File[] worlds = savesDir.listFiles();
            if (worlds != null) {
                for (File world : worlds) {
                    if (world.isDirectory()) {
                        latest = Math.max(latest, world.lastModified());
                    }
                }
            }
        }
        File meta = Instances.metadataLocation(mInstanceRoot);
        if (meta.isFile()) {
            latest = Math.max(latest, meta.lastModified());
        }
        return latest;
    }

    private void sanitizeIcon() {
        if(!InstanceIconProvider.hasStaticIcon(icon)) {
            icon = InstanceIconProvider.FALLBACK_ICON_NAME;
        }
    }
}
