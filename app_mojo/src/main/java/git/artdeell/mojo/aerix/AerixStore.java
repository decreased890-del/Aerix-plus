package git.artdeell.mojo.aerix;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Shared cross-process JSON persistence for AERIX Quick Apps, Overlay, Crosshair,
 * Servers, Playtime Stats, Voice Macros, and Aerix AI (safe between :launcher and :game).
 */
public final class AerixStore {
    public static final String DISCORD_INVITE_URL = "https://discord.gg/cNhGmbjBzX";

    private AerixStore() {}

    public static File getBaseDir(Context ctx) {
        File dir = new File(ctx.getFilesDir(), "aerix");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    public static File getFaviconDir(Context ctx) {
        File dir = new File(getBaseDir(ctx), "favicons");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    public static File getAiImagesDir(Context ctx) {
        File dir = new File(getBaseDir(ctx), "ai_images");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    private static synchronized String readText(File file) {
        if (!file.exists()) return null;
        try (FileInputStream fis = new FileInputStream(file)) {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = fis.read(buf)) != -1) bos.write(buf, 0, n);
            return new String(bos.toByteArray(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
    }

    private static synchronized void writeText(File file, String content) {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        File tmp = new File(file.getParentFile(), file.getName() + ".tmp");
        try (FileOutputStream fos = new FileOutputStream(tmp)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
            fos.flush();
        } catch (Exception e) {
            return;
        }
        if (file.exists()) file.delete();
        tmp.renameTo(file);
    }

    private static JSONObject readObject(Context ctx, String name) {
        String s = readText(new File(getBaseDir(ctx), name));
        if (s == null) return new JSONObject();
        try {
            return new JSONObject(s);
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    private static void writeObject(Context ctx, String name, JSONObject obj) {
        writeText(new File(getBaseDir(ctx), name), obj.toString());
    }

    private static JSONArray readArray(Context ctx, String name) {
        String s = readText(new File(getBaseDir(ctx), name));
        if (s == null) return null;
        try {
            return new JSONArray(s);
        } catch (Exception e) {
            return null;
        }
    }

    private static void writeArray(Context ctx, String name, JSONArray arr) {
        writeText(new File(getBaseDir(ctx), name), arr.toString());
    }

    // ==================== MODELS ====================

    public static class QuickWebsite {
        public String id;
        public String name;
        public String url;
        public String size; // compact | medium | large
        public String openMode; // floating | bubble
        public boolean desktopSite;
        public boolean stayOpenOnBack;

        public QuickWebsite(String id, String name, String url, String size, String openMode,
                            boolean desktopSite, boolean stayOpenOnBack) {
            this.id = id;
            this.name = name;
            this.url = url;
            this.size = size;
            this.openMode = openMode;
            this.desktopSite = desktopSite;
            this.stayOpenOnBack = stayOpenOnBack;
        }

        public String getHost() {
            try {
                String u = url.startsWith("http") ? url : "https://" + url;
                String h = new URI(u).getHost();
                if (h == null) return url;
                return h.startsWith("www.") ? h.substring(4) : h;
            } catch (Exception e) {
                return url;
            }
        }
    }

    public static class QuickApp {
        public String packageName;
        public String label;
        public String launchMode; // freeform | split | normal

        public QuickApp(String packageName, String label, String launchMode) {
            this.packageName = packageName;
            this.label = label;
            this.launchMode = launchMode;
        }
    }

    public static class OverlaySettings {
        public boolean dockEnabled = true;
        public String barPosition = "right"; // left | right | top | bottom
        public String barStyle = "pill"; // pill | handle | grid
        public int opacityPercent = 92;
        public int defaultSizePercent = 60;
        public int cornerRadiusDp = 16;
        public boolean autoHideIdle = false;
        public boolean ignoreBack = true;
        public boolean rememberPosition = true;
        public boolean showRealLogos = true;
    }

    public static class CrosshairSettings {
        public boolean enabled = false;
        public String shape = "cross"; // cross | dot | circle | tshape
        public int sizePx = 14;
        public int thicknessPx = 2;
        public int gapPx = 4;
        public int opacityPercent = 90;
        public int color = 0xFFEDE8DF;
        public boolean outline = true;
        public boolean hideInMenus = false;
        public String preset = "PvP Classic";
    }

    public static class SavedServer {
        public String id;
        public String name;
        public String address;
        public int port;
        public boolean autoReconnect;

        public SavedServer(String id, String name, String address, int port, boolean autoReconnect) {
            this.id = id;
            this.name = name;
            this.address = address;
            this.port = port;
            this.autoReconnect = autoReconnect;
        }
    }

    public static class AiSettings {
        public String providerMode = "byok"; // byok | proxy
        public String baseUrl = "https://api.openai.com/v1";
        public String apiKey = "";
        public String chatModel = "gpt-4o-mini";
        public String imageModel = "gpt-image-1";
        public boolean offlineCrashDoctor = true;
        public boolean enableImageGen = true;
        public boolean autoSaveImages = true;
        public boolean redactTokens = true;
        public String languageCode = "en-US";
        public String languageLabel = "English (US)";
        public boolean autoDetectLang = true;
        public boolean translateFixes = true;
        public String voiceProfile = "Atlas"; // Atlas | Nova | Echo | Sage
        public boolean handsFree = true;
        public float voiceSpeed = 1.0f;
        public float voicePitch = 1.0f;
        public boolean showCaptions = true;
        public boolean bgVoice = true;
        public boolean autoMuteTyping = false;
    }

    public static class AiMessage {
        public boolean isUser;
        public String text;
        public long timestamp;
        public String attachmentName;
        public String imagePath;
        public String diagnosisCause;
        public String diagnosisConfidence;
        public String diagnosisAction;
        public String cleanReport;
        public boolean showDiscordFallback;
    }

    public static class AiThread {
        public String id;
        public String title;
        public long updatedAt;
        public List<AiMessage> messages = new ArrayList<>();
    }

    public static class VoiceMacro {
        public String id;
        public String phrase;
        public String actionType; // screenshot | open_url | ram | coords | open_app | mute
        public String target;
        public String subtitle;
        public boolean enabled;

        public VoiceMacro(String id, String phrase, String actionType, String target, String subtitle, boolean enabled) {
            this.id = id;
            this.phrase = phrase;
            this.actionType = actionType;
            this.target = target;
            this.subtitle = subtitle;
            this.enabled = enabled;
        }
    }

    public static class PlaySession {
        public String id;
        public String instanceName;
        public long startMs;
        public long durationSec;
        public String note;
    }

    // ==================== WEBSITES ====================

    public static List<QuickWebsite> loadWebsites(Context ctx) {
        JSONArray arr = readArray(ctx, "quick_websites.json");
        List<QuickWebsite> out = new ArrayList<>();
        if (arr == null) {
            out.add(new QuickWebsite("w1", "Discord", "https://discord.com/app", "medium", "floating", true, true));
            out.add(new QuickWebsite("w2", "YouTube", "https://www.youtube.com", "medium", "floating", false, true));
            out.add(new QuickWebsite("w3", "Spotify", "https://open.spotify.com", "compact", "floating", false, true));
            out.add(new QuickWebsite("w4", "Minecraft Wiki", "https://minecraft.wiki", "medium", "floating", false, true));
            out.add(new QuickWebsite("w5", "Chunkbase", "https://www.chunkbase.com/apps/seed-map", "large", "floating", true, true));
            out.add(new QuickWebsite("w6", "Modrinth", "https://modrinth.com", "medium", "floating", false, true));
            out.add(new QuickWebsite("w7", "Twitch", "https://www.twitch.tv", "medium", "floating", false, true));
            out.add(new QuickWebsite("w8", "Reddit", "https://www.reddit.com/r/Minecraft", "medium", "floating", false, true));
            saveWebsites(ctx, out);
            return out;
        }
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            out.add(new QuickWebsite(
                    o.optString("id", UUID.randomUUID().toString()),
                    o.optString("name", "Website"),
                    o.optString("url", "https://minecraft.wiki"),
                    o.optString("size", "medium"),
                    o.optString("openMode", "floating"),
                    o.optBoolean("desktopSite", false),
                    o.optBoolean("stayOpenOnBack", true)
            ));
        }
        return out;
    }

    public static void saveWebsites(Context ctx, List<QuickWebsite> list) {
        JSONArray arr = new JSONArray();
        for (QuickWebsite w : list) {
            try {
                JSONObject o = new JSONObject();
                o.put("id", w.id);
                o.put("name", w.name);
                o.put("url", w.url);
                o.put("size", w.size);
                o.put("openMode", w.openMode);
                o.put("desktopSite", w.desktopSite);
                o.put("stayOpenOnBack", w.stayOpenOnBack);
                arr.put(o);
            } catch (JSONException ignored) {}
        }
        writeArray(ctx, "quick_websites.json", arr);
    }

    // ==================== PINNED APPS ====================

    public static List<QuickApp> loadPinnedApps(Context ctx) {
        JSONArray arr = readArray(ctx, "quick_apps.json");
        List<QuickApp> out = new ArrayList<>();
        if (arr == null) return out;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            out.add(new QuickApp(
                    o.optString("packageName", ""),
                    o.optString("label", "App"),
                    o.optString("launchMode", "freeform")
            ));
        }
        return out;
    }

    public static void savePinnedApps(Context ctx, List<QuickApp> list) {
        JSONArray arr = new JSONArray();
        for (QuickApp a : list) {
            try {
                JSONObject o = new JSONObject();
                o.put("packageName", a.packageName);
                o.put("label", a.label);
                o.put("launchMode", a.launchMode);
                arr.put(o);
            } catch (JSONException ignored) {}
        }
        writeArray(ctx, "quick_apps.json", arr);
    }

    // ==================== OVERLAY SETTINGS ====================

    public static OverlaySettings loadOverlaySettings(Context ctx) {
        JSONObject o = readObject(ctx, "overlay_settings.json");
        OverlaySettings s = new OverlaySettings();
        s.dockEnabled = o.optBoolean("dockEnabled", s.dockEnabled);
        s.barPosition = o.optString("barPosition", s.barPosition);
        s.barStyle = o.optString("barStyle", s.barStyle);
        s.opacityPercent = o.optInt("opacityPercent", s.opacityPercent);
        s.defaultSizePercent = o.optInt("defaultSizePercent", s.defaultSizePercent);
        s.cornerRadiusDp = o.optInt("cornerRadiusDp", s.cornerRadiusDp);
        s.autoHideIdle = o.optBoolean("autoHideIdle", s.autoHideIdle);
        s.ignoreBack = o.optBoolean("ignoreBack", s.ignoreBack);
        s.rememberPosition = o.optBoolean("rememberPosition", s.rememberPosition);
        s.showRealLogos = o.optBoolean("showRealLogos", s.showRealLogos);
        return s;
    }

    public static void saveOverlaySettings(Context ctx, OverlaySettings s) {
        try {
            JSONObject o = new JSONObject();
            o.put("dockEnabled", s.dockEnabled);
            o.put("barPosition", s.barPosition);
            o.put("barStyle", s.barStyle);
            o.put("opacityPercent", s.opacityPercent);
            o.put("defaultSizePercent", s.defaultSizePercent);
            o.put("cornerRadiusDp", s.cornerRadiusDp);
            o.put("autoHideIdle", s.autoHideIdle);
            o.put("ignoreBack", s.ignoreBack);
            o.put("rememberPosition", s.rememberPosition);
            o.put("showRealLogos", s.showRealLogos);
            writeObject(ctx, "overlay_settings.json", o);
        } catch (JSONException ignored) {}
    }

    // ==================== CROSSHAIR ====================

    public static CrosshairSettings loadCrosshairSettings(Context ctx) {
        JSONObject o = readObject(ctx, "crosshair_settings.json");
        CrosshairSettings s = new CrosshairSettings();
        s.enabled = o.optBoolean("enabled", s.enabled);
        s.shape = o.optString("shape", s.shape);
        s.sizePx = o.optInt("sizePx", s.sizePx);
        s.thicknessPx = o.optInt("thicknessPx", s.thicknessPx);
        s.gapPx = o.optInt("gapPx", s.gapPx);
        s.opacityPercent = o.optInt("opacityPercent", s.opacityPercent);
        s.color = o.optInt("color", s.color);
        s.outline = o.optBoolean("outline", s.outline);
        s.hideInMenus = o.optBoolean("hideInMenus", s.hideInMenus);
        s.preset = o.optString("preset", s.preset);
        return s;
    }

    public static void saveCrosshairSettings(Context ctx, CrosshairSettings s) {
        try {
            JSONObject o = new JSONObject();
            o.put("enabled", s.enabled);
            o.put("shape", s.shape);
            o.put("sizePx", s.sizePx);
            o.put("thicknessPx", s.thicknessPx);
            o.put("gapPx", s.gapPx);
            o.put("opacityPercent", s.opacityPercent);
            o.put("color", s.color);
            o.put("outline", s.outline);
            o.put("hideInMenus", s.hideInMenus);
            o.put("preset", s.preset);
            writeObject(ctx, "crosshair_settings.json", o);
        } catch (JSONException ignored) {}
    }

    // ==================== SERVERS ====================

    public static List<SavedServer> loadServers(Context ctx) {
        JSONArray arr = readArray(ctx, "servers.json");
        List<SavedServer> out = new ArrayList<>();
        if (arr == null) {
            out.add(new SavedServer("s1", "Hypixel", "mc.hypixel.net", 25565, false));
            out.add(new SavedServer("s2", "CubeCraft", "play.cubecraft.net", 25565, false));
            saveServers(ctx, out);
            return out;
        }
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            out.add(new SavedServer(
                    o.optString("id", UUID.randomUUID().toString()),
                    o.optString("name", "Server"),
                    o.optString("address", "localhost"),
                    o.optInt("port", 25565),
                    o.optBoolean("autoReconnect", false)
            ));
        }
        return out;
    }

    public static void saveServers(Context ctx, List<SavedServer> list) {
        JSONArray arr = new JSONArray();
        for (SavedServer s : list) {
            try {
                JSONObject o = new JSONObject();
                o.put("id", s.id);
                o.put("name", s.name);
                o.put("address", s.address);
                o.put("port", s.port);
                o.put("autoReconnect", s.autoReconnect);
                arr.put(o);
            } catch (JSONException ignored) {}
        }
        writeArray(ctx, "servers.json", arr);
    }

    // ==================== AI SETTINGS ====================

    public static AiSettings loadAiSettings(Context ctx) {
        JSONObject o = readObject(ctx, "ai_settings.json");
        AiSettings s = new AiSettings();
        s.providerMode = o.optString("providerMode", s.providerMode);
        s.baseUrl = o.optString("baseUrl", s.baseUrl);
        s.apiKey = o.optString("apiKey", s.apiKey);
        s.chatModel = o.optString("chatModel", s.chatModel);
        s.imageModel = o.optString("imageModel", s.imageModel);
        s.offlineCrashDoctor = o.optBoolean("offlineCrashDoctor", s.offlineCrashDoctor);
        s.enableImageGen = o.optBoolean("enableImageGen", s.enableImageGen);
        s.autoSaveImages = o.optBoolean("autoSaveImages", s.autoSaveImages);
        s.redactTokens = o.optBoolean("redactTokens", s.redactTokens);
        s.languageCode = o.optString("languageCode", s.languageCode);
        s.languageLabel = o.optString("languageLabel", s.languageLabel);
        s.autoDetectLang = o.optBoolean("autoDetectLang", s.autoDetectLang);
        s.translateFixes = o.optBoolean("translateFixes", s.translateFixes);
        s.voiceProfile = o.optString("voiceProfile", s.voiceProfile);
        s.handsFree = o.optBoolean("handsFree", s.handsFree);
        s.voiceSpeed = (float) o.optDouble("voiceSpeed", s.voiceSpeed);
        s.voicePitch = (float) o.optDouble("voicePitch", s.voicePitch);
        s.showCaptions = o.optBoolean("showCaptions", s.showCaptions);
        s.bgVoice = o.optBoolean("bgVoice", s.bgVoice);
        s.autoMuteTyping = o.optBoolean("autoMuteTyping", s.autoMuteTyping);
        return s;
    }

    public static void saveAiSettings(Context ctx, AiSettings s) {
        try {
            JSONObject o = new JSONObject();
            o.put("providerMode", s.providerMode);
            o.put("baseUrl", s.baseUrl);
            o.put("apiKey", s.apiKey);
            o.put("chatModel", s.chatModel);
            o.put("imageModel", s.imageModel);
            o.put("offlineCrashDoctor", s.offlineCrashDoctor);
            o.put("enableImageGen", s.enableImageGen);
            o.put("autoSaveImages", s.autoSaveImages);
            o.put("redactTokens", s.redactTokens);
            o.put("languageCode", s.languageCode);
            o.put("languageLabel", s.languageLabel);
            o.put("autoDetectLang", s.autoDetectLang);
            o.put("translateFixes", s.translateFixes);
            o.put("voiceProfile", s.voiceProfile);
            o.put("handsFree", s.handsFree);
            o.put("voiceSpeed", s.voiceSpeed);
            o.put("voicePitch", s.voicePitch);
            o.put("showCaptions", s.showCaptions);
            o.put("bgVoice", s.bgVoice);
            o.put("autoMuteTyping", s.autoMuteTyping);
            writeObject(ctx, "ai_settings.json", o);
        } catch (JSONException ignored) {}
    }

    // ==================== AI CHATS ====================

    public static List<AiThread> loadAiThreads(Context ctx) {
        JSONArray arr = readArray(ctx, "ai_chats.json");
        List<AiThread> out = new ArrayList<>();
        if (arr == null) return out;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            AiThread t = new AiThread();
            t.id = o.optString("id", UUID.randomUUID().toString());
            t.title = o.optString("title", "New Chat");
            t.updatedAt = o.optLong("updatedAt", System.currentTimeMillis());
            JSONArray msgs = o.optJSONArray("messages");
            if (msgs != null) {
                for (int j = 0; j < msgs.length(); j++) {
                    JSONObject mo = msgs.optJSONObject(j);
                    if (mo == null) continue;
                    AiMessage m = new AiMessage();
                    m.isUser = mo.optBoolean("isUser", false);
                    m.text = mo.optString("text", "");
                    m.timestamp = mo.optLong("timestamp", System.currentTimeMillis());
                    m.attachmentName = mo.optString("attachmentName", null);
                    m.imagePath = mo.optString("imagePath", null);
                    m.diagnosisCause = mo.optString("diagnosisCause", null);
                    m.diagnosisConfidence = mo.optString("diagnosisConfidence", null);
                    m.diagnosisAction = mo.optString("diagnosisAction", null);
                    m.cleanReport = mo.optString("cleanReport", null);
                    m.showDiscordFallback = mo.optBoolean("showDiscordFallback", false);
                    t.messages.add(m);
                }
            }
            out.add(t);
        }
        return out;
    }

    public static void saveAiThreads(Context ctx, List<AiThread> list) {
        JSONArray arr = new JSONArray();
        for (AiThread t : list) {
            try {
                JSONObject o = new JSONObject();
                o.put("id", t.id);
                o.put("title", t.title);
                o.put("updatedAt", t.updatedAt);
                JSONArray msgs = new JSONArray();
                for (AiMessage m : t.messages) {
                    JSONObject mo = new JSONObject();
                    mo.put("isUser", m.isUser);
                    mo.put("text", m.text == null ? "" : m.text);
                    mo.put("timestamp", m.timestamp);
                    if (m.attachmentName != null) mo.put("attachmentName", m.attachmentName);
                    if (m.imagePath != null) mo.put("imagePath", m.imagePath);
                    if (m.diagnosisCause != null) mo.put("diagnosisCause", m.diagnosisCause);
                    if (m.diagnosisConfidence != null) mo.put("diagnosisConfidence", m.diagnosisConfidence);
                    if (m.diagnosisAction != null) mo.put("diagnosisAction", m.diagnosisAction);
                    if (m.cleanReport != null) mo.put("cleanReport", m.cleanReport);
                    mo.put("showDiscordFallback", m.showDiscordFallback);
                    msgs.put(mo);
                }
                o.put("messages", msgs);
                arr.put(o);
            } catch (JSONException ignored) {}
        }
        writeArray(ctx, "ai_chats.json", arr);
    }

    public static long getAiChatStorageBytes(Context ctx) {
        File f = new File(getBaseDir(ctx), "ai_chats.json");
        return f.exists() ? f.length() : 0L;
    }

    public static long getFolderSizeBytes(File dir) {
        if (dir == null || !dir.exists()) return 0L;
        if (dir.isFile()) return dir.length();
        long sum = 0L;
        File[] children = dir.listFiles();
        if (children != null) {
            for (File c : children) sum += getFolderSizeBytes(c);
        }
        return sum;
    }

    public static void clearAiChats(Context ctx) {
        File f = new File(getBaseDir(ctx), "ai_chats.json");
        if (f.exists()) f.delete();
    }

    // ==================== VOICE MACROS ====================

    public static List<VoiceMacro> loadVoiceMacros(Context ctx) {
        JSONArray arr = readArray(ctx, "voice_macros.json");
        List<VoiceMacro> out = new ArrayList<>();
        if (arr == null) {
            out.add(new VoiceMacro("m1", "take a screenshot", "screenshot", "", "Capture & save note", true));
            out.add(new VoiceMacro("m2", "open chunkbase", "open_url", "https://www.chunkbase.com/apps/seed-map", "Open Chunkbase seed map", true));
            out.add(new VoiceMacro("m3", "check my ram", "ram", "", "Speak free & total memory", true));
            out.add(new VoiceMacro("m4", "open wiki", "open_url", "https://minecraft.wiki", "Open Minecraft Wiki", true));
            out.add(new VoiceMacro("m5", "open discord", "open_url", DISCORD_INVITE_URL, "Open AERIX Discord server", true));
            out.add(new VoiceMacro("m6", "mute game audio", "mute", "", "Toggle media mute", false));
            saveVoiceMacros(ctx, out);
            return out;
        }
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            out.add(new VoiceMacro(
                    o.optString("id", UUID.randomUUID().toString()),
                    o.optString("phrase", ""),
                    o.optString("actionType", "open_url"),
                    o.optString("target", ""),
                    o.optString("subtitle", ""),
                    o.optBoolean("enabled", true)
            ));
        }
        return out;
    }

    public static void saveVoiceMacros(Context ctx, List<VoiceMacro> list) {
        JSONArray arr = new JSONArray();
        for (VoiceMacro m : list) {
            try {
                JSONObject o = new JSONObject();
                o.put("id", m.id);
                o.put("phrase", m.phrase);
                o.put("actionType", m.actionType);
                o.put("target", m.target);
                o.put("subtitle", m.subtitle);
                o.put("enabled", m.enabled);
                arr.put(o);
            } catch (JSONException ignored) {}
        }
        writeArray(ctx, "voice_macros.json", arr);
    }

    // ==================== PLAYTIME STATS ====================

    public static List<PlaySession> loadPlaySessions(Context ctx) {
        JSONArray arr = readArray(ctx, "playtime_stats.json");
        List<PlaySession> out = new ArrayList<>();
        if (arr == null) return out;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            PlaySession p = new PlaySession();
            p.id = o.optString("id", UUID.randomUUID().toString());
            p.instanceName = o.optString("instanceName", "Minecraft");
            p.startMs = o.optLong("startMs", System.currentTimeMillis());
            p.durationSec = o.optLong("durationSec", 0L);
            p.note = o.optString("note", "");
            out.add(p);
        }
        return out;
    }

    public static void recordPlaySession(Context ctx, String instanceName, long startMs, long endMs) {
        long sec = Math.max(0L, (endMs - startMs) / 1000L);
        if (sec < 10L) return;
        List<PlaySession> list = loadPlaySessions(ctx);
        PlaySession p = new PlaySession();
        p.id = UUID.randomUUID().toString();
        p.instanceName = instanceName == null || instanceName.isEmpty() ? "Minecraft" : instanceName;
        p.startMs = startMs;
        p.durationSec = sec;
        p.note = "";
        list.add(0, p);
        while (list.size() > 200) list.remove(list.size() - 1);
        savePlaySessions(ctx, list);
    }

    public static void savePlaySessions(Context ctx, List<PlaySession> list) {
        JSONArray arr = new JSONArray();
        for (PlaySession p : list) {
            try {
                JSONObject o = new JSONObject();
                o.put("id", p.id);
                o.put("instanceName", p.instanceName);
                o.put("startMs", p.startMs);
                o.put("durationSec", p.durationSec);
                o.put("note", p.note == null ? "" : p.note);
                arr.put(o);
            } catch (JSONException ignored) {}
        }
        writeArray(ctx, "playtime_stats.json", arr);
    }

    public static String formatDuration(long totalSec) {
        long hrs = totalSec / 3600L;
        long mins = (totalSec % 3600L) / 60L;
        if (hrs > 0) return hrs + "h " + mins + "m";
        if (mins > 0) return mins + "m";
        return totalSec + "s";
    }

    public static String formatSize(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.1f KB", bytes / 1024f);
        if (bytes < 1024L * 1024L * 1024L) return String.format(Locale.US, "%.1f MB", bytes / (1024f * 1024f));
        return String.format(Locale.US, "%.2f GB", bytes / (1024f * 1024f * 1024f));
    }

    public static int dayIndexMonFirst(long timeMs) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(timeMs);
        int dow = c.get(Calendar.DAY_OF_WEEK); // Sun=1 .. Sat=7
        return (dow + 5) % 7; // Mon=0 .. Sun=6
    }

    // ==================== FAVICON & MEDIA ====================

    private static String sha1Short(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] dig = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 8; i++) sb.append(String.format("%02x", dig[i]));
            return sb.toString();
        } catch (Exception e) {
            return String.valueOf(Math.abs(input.hashCode()));
        }
    }

    public static File getFaviconFile(Context ctx, String url) {
        return new File(getFaviconDir(ctx), sha1Short(url) + ".png");
    }

    public static Bitmap loadCachedFavicon(Context ctx, String url) {
        File f = getFaviconFile(ctx, url);
        if (!f.exists()) return null;
        return BitmapFactory.decodeFile(f.getAbsolutePath());
    }

    public static Bitmap fetchAndCacheFavicon(Context ctx, String url) {
        try {
            String host = new QuickWebsite("", "", url, "medium", "floating", false, true).getHost();
            String favUrl = "https://www.google.com/s2/favicons?domain=" + Uri.encode(host) + "&sz=128";
            HttpURLConnection conn = (HttpURLConnection) new URL(favUrl).openConnection();
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(6000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 AERIX");
            if (conn.getResponseCode() == 200) {
                try (InputStream is = conn.getInputStream()) {
                    Bitmap bmp = BitmapFactory.decodeStream(is);
                    if (bmp != null) {
                        File out = getFaviconFile(ctx, url);
                        try (FileOutputStream fos = new FileOutputStream(out)) {
                            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
                        }
                        return bmp;
                    }
                }
            }
        } catch (Exception ignored) {}
        return loadCachedFavicon(ctx, url);
    }

    public static Bitmap createMonogramBitmap(String label, int sizePx) {
        Bitmap bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        int hue = Math.abs((label == null ? "A" : label).hashCode()) % 360;
        bg.setColor(Color.HSVToColor(new float[]{hue, 0.35f, 0.32f}));
        c.drawRoundRect(new RectF(0, 0, sizePx, sizePx), sizePx * 0.24f, sizePx * 0.24f, bg);
        Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
        txt.setColor(0xFFEDE8DF);
        txt.setTextAlign(Paint.Align.CENTER);
        txt.setTextSize(sizePx * 0.46f);
        txt.setFakeBoldText(true);
        String ch = (label == null || label.trim().isEmpty()) ? "W" : label.trim().substring(0, 1).toUpperCase(Locale.US);
        Paint.FontMetrics fm = txt.getFontMetrics();
        float y = (sizePx - fm.top - fm.bottom) / 2f;
        c.drawText(ch, sizePx / 2f, y, txt);
        return bmp;
    }

    public static String saveBitmapToGallery(Context ctx, Bitmap bmp, String prefix) {
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        String filename = (prefix == null ? "aerix_ai_" : prefix) + stamp + ".png";
        // Always save an internal copy for recent saves list
        File local = new File(getAiImagesDir(ctx), filename);
        try (FileOutputStream fos = new FileOutputStream(local)) {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
        } catch (Exception ignored) {}

        // Also publish into Pictures/AERIX AI/ via MediaStore
        try {
            ContentResolver resolver = ctx.getContentResolver();
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Images.Media.DISPLAY_NAME, filename);
            cv.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/AERIX AI");
                cv.put(MediaStore.Images.Media.IS_PENDING, 1);
            }
            Uri uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            if (uri != null) {
                try (OutputStream os = resolver.openOutputStream(uri)) {
                    if (os != null) bmp.compress(Bitmap.CompressFormat.PNG, 100, os);
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cv.clear();
                    cv.put(MediaStore.Images.Media.IS_PENDING, 0);
                    resolver.update(uri, cv, null, null);
                }
            }
        } catch (Exception ignored) {}
        return local.getAbsolutePath();
    }

    // ---- Custom Dashboard Background & Skin Theme ----
    public static class ThemeSettings {
        public String bgPath = "";
        public boolean bgIsVideo = false;
        public boolean showSkinOnHome = false; // Default pure blank black per user request
        public String skinUsername = "";
        public String skinLocalPath = "";
        // Material 3 / Aerix Plus theme settings (Zalith-inspired tonal MD3)
        public String auroraPreset = "dynamic"; // dynamic | mistwave | embermire | velvet_rose | glacier | verdant | urban_ash
        public String themeMode = "system";     // system | light | dark
        public float glassOpacity = 0.28f;      // wallpaper scrim opacity (0.08 .. 0.65)
        public boolean parallaxCarousel = true;
    }

    public static File getBackgroundsDir(Context ctx) {
        File d = new File(getBaseDir(ctx), "backgrounds");
        if (!d.exists()) //noinspection ResultOfMethodCallIgnored
            d.mkdirs();
        return d;
    }

    public static File getSkinsDir(Context ctx) {
        File d = new File(getBaseDir(ctx), "skins");
        if (!d.exists()) //noinspection ResultOfMethodCallIgnored
            d.mkdirs();
        return d;
    }

    public static ThemeSettings loadTheme(Context ctx) {
        ThemeSettings t = new ThemeSettings();
        try {
            File f = new File(getBaseDir(ctx), "theme.json");
            if (!f.isFile()) return t;
            JSONObject j = new JSONObject(readText(f));
            t.bgPath = j.optString("bgPath", "");
            t.bgIsVideo = j.optBoolean("bgIsVideo", false);
            t.showSkinOnHome = j.optBoolean("showSkinOnHome", false);
            t.skinUsername = j.optString("skinUsername", "");
            t.skinLocalPath = j.optString("skinLocalPath", "");
            t.auroraPreset = j.optString("auroraPreset", "dynamic");
            t.themeMode = j.optString("themeMode", "system");
            t.glassOpacity = (float) j.optDouble("glassOpacity", 0.28);
            if (t.glassOpacity < 0.08f) t.glassOpacity = 0.08f;
            if (t.glassOpacity > 0.65f) t.glassOpacity = 0.65f;
            t.parallaxCarousel = j.optBoolean("parallaxCarousel", true);
        } catch (Exception ignored) {}
        return t;
    }

    public static void saveTheme(Context ctx, ThemeSettings t) {
        try {
            JSONObject j = new JSONObject();
            j.put("bgPath", t.bgPath == null ? "" : t.bgPath);
            j.put("bgIsVideo", t.bgIsVideo);
            j.put("showSkinOnHome", t.showSkinOnHome);
            j.put("skinUsername", t.skinUsername == null ? "" : t.skinUsername);
            j.put("skinLocalPath", t.skinLocalPath == null ? "" : t.skinLocalPath);
            j.put("auroraPreset", t.auroraPreset == null ? "dynamic" : t.auroraPreset);
            j.put("themeMode", t.themeMode == null ? "system" : t.themeMode);
            j.put("glassOpacity", t.glassOpacity);
            j.put("parallaxCarousel", t.parallaxCarousel);
            writeText(new File(getBaseDir(ctx), "theme.json"), j.toString());
        } catch (Exception ignored) {}
    }

    public static boolean hasCustomBackground(Context ctx) {
        ThemeSettings t = loadTheme(ctx);
        return t.bgPath != null && !t.bgPath.isEmpty() && new File(t.bgPath).isFile();
    }

    /** Inspects file magic bytes (and extension fallback). Returns "mp4", "webm", "jpg", "png", "webp", "gif", "html", or "". */
    public static String sniffMediaFormat(File file) {
        if (file == null || !file.isFile() || file.length() < 12) return "";
        byte[] h = new byte[32];
        try (java.io.FileInputStream fis = new java.io.FileInputStream(file)) {
            int n = fis.read(h);
            if (n >= 12) {
                // MP4 / MOV / M4V: "ftyp" at offset 4
                if (h[4] == 'f' && h[5] == 't' && h[6] == 'y' && h[7] == 'p') return "mp4";
                // WebM / Matroska EBML header
                if ((h[0] & 0xFF) == 0x1A && (h[1] & 0xFF) == 0x45 && (h[2] & 0xFF) == 0xDF && (h[3] & 0xFF) == 0xA3) return "webm";
                // JPEG
                if ((h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF) return "jpg";
                // PNG
                if ((h[0] & 0xFF) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G') return "png";
                // GIF
                if (h[0] == 'G' && h[1] == 'I' && h[2] == 'F') return "gif";
                // WebP: RIFF....WEBP
                if (h[0] == 'R' && h[1] == 'I' && h[2] == 'F' && h[3] == 'F'
                        && h[8] == 'W' && h[9] == 'E' && h[10] == 'B' && h[11] == 'P') return "webp";
                // Detect accidental HTML error / Cloudflare challenge pages
                String head = new String(h, 0, n, java.nio.charset.StandardCharsets.US_ASCII).toLowerCase(Locale.US).trim();
                if (head.startsWith("<!doctype") || head.startsWith("<html") || head.startsWith("<script") || head.startsWith("<?xml")) {
                    return "html";
                }
            }
        } catch (Exception ignored) {}
        String name = file.getName().toLowerCase(Locale.US);
        if (name.endsWith(".mp4") || name.endsWith(".m4v") || name.endsWith(".mov")) return "mp4";
        if (name.endsWith(".webm") || name.endsWith(".mkv")) return "webm";
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) return "jpg";
        if (name.endsWith(".png")) return "png";
        if (name.endsWith(".webp")) return "webp";
        return "";
    }

    public static boolean isVideoFile(File file) {
        String fmt = sniffMediaFormat(file);
        return "mp4".equals(fmt) || "webm".equals(fmt);
    }
}
