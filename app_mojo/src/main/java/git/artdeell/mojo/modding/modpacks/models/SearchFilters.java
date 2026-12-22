package git.artdeell.mojo.modding.modpacks.models;

import org.jetbrains.annotations.Nullable;

/**
 * Search filters, passed to APIs
 */
public class SearchFilters {
    public static final String TYPE_MOD = "mod";
    public static final String TYPE_SHADER = "shader";
    public static final String TYPE_RESOURCE_PACK = "resourcepack";
    public static final String TYPE_WORLD = "world";
    public static final String TYPE_MODPACK = "modpack";

    public static final String SORT_RELEVANCE = "relevance";
    public static final String SORT_DOWNLOADS = "downloads";
    public static final String SORT_UPDATED = "updated";
    public static final String SORT_NEWEST = "newest";

    public boolean isModpack;
    public String contentType = TYPE_MODPACK;
    public String sortBy = SORT_RELEVANCE;
    @Nullable public String loader;
    @Nullable public String category;
    public String name;
    @Nullable public String mcVersion;
}
