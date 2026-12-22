package git.artdeell.mojo.aerix;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Build;

import java.util.Locale;

import git.artdeell.mojo.instances.Instance;
import git.artdeell.mojo.instances.Instances;

/**
 * Built-in zero-key offline Minecraft & AERIX launcher assistant.
 * Ensures Aerix AI chat, diagnostics, and voice mode ALWAYS work immediately
 * even before a user configures an external API key or loses internet.
 */
public final class AerixLocalBrain {
    private AerixLocalBrain() {}

    public static String reply(Context ctx, String userText, AerixStore.AiSettings settings) {
        String raw = userText == null ? "" : userText.trim();
        String q = raw.toLowerCase(Locale.US);
        String lang = (settings != null && settings.languageCode != null) ? settings.languageCode : "en-US";

        // Greetings
        if (matchesAny(q, "hi", "hello", "hey", "namaste", "yo", "hola", "konnichiwa", "oi")) {
            return localize(lang,
                    "Hey! I'm Aerix AI. I'm running in Built-in Local Mode right now (no API key needed!). Ask me about FPS optimization, Java versions, renderers, RAM, mods, shaders, servers, or tap Latest Log to diagnose a crash.",
                    "नमस्ते! म Aerix AI हुँ। अहिले म Built-in Local Mode मा छु (API key चाहिँदैन!)। FPS, Java, renderer, RAM, mods, shaders वा crash समाधान बारे सोध्नुहोस्।",
                    "नमस्ते! मैं Aerix AI हूँ। अभी Built-in Local Mode चालू है (API key ज़रूरी नहीं)। FPS, Java, renderer, RAM, mods, shaders या crash के बारे में पूछें।",
                    "¡Hola! Soy Aerix AI en modo local integrado (sin API key). Pregúntame sobre FPS, Java, renderers, RAM, mods, shaders o pulsa Latest Log.",
                    "こんにちは！Aerix AI（ローカルモード・APIキー不要）です。FPS、Java、レンダラー、RAM、MOD、シェーダー、クラッシュ診断について何でも聞いてください。",
                    "Oi! Sou o Aerix AI no modo local integrado (sem API key). Pergunte sobre FPS, Java, renderers, RAM, mods, shaders ou toque em Latest Log.");
        }

        // Device / RAM / System status
        if (matchesAny(q, "ram", "memory", "spec", "device", "status", "health", "phone")) {
            return buildDiagnostics(ctx);
        }

        // FPS / Lag / Performance
        if (matchesAny(q, "fps", "lag", "slow", "stutter", "freeze", "optimiz", "boost", "performance")) {
            return "Tips to boost Minecraft FPS in AERIX:\n"
                    + "1. Video & Renderer: Try LTW or Zink for newer MC (1.17+), or GL4ES for older MC (1.8–1.16.5).\n"
                    + "2. Resolution scale: Lower to 70%–80% in Settings → Video and Renderer for a huge FPS jump.\n"
                    + "3. Mods: Open Downloads → MODS and install Sodium (Fabric) or Embeddium (Forge) + Lithium + FerriteCore.\n"
                    + "4. Video Settings in-game: Set Render Distance 6–8 chunks, Clouds Fast/Off, Entity Shadows Off.\n"
                    + "5. RAM: Leave at least 1.5–2 GB free for Android so the OS doesn't kill the game.";
        }

        // Java versions
        if (matchesAny(q, "java", "jre", "jdk", "runtime", "class version")) {
            return "Which Java version to pick in Edit Instance → Java Runtime:\n"
                    + "• Minecraft 1.8 – 1.16.5 → Java 8\n"
                    + "• Minecraft 1.17 – 1.20.4 → Java 17\n"
                    + "• Minecraft 1.20.5 – 1.21.x+ → Java 21\n"
                    + "If you get 'UnsupportedClassVersionError', switch to a newer Java runtime.";
        }

        // Renderers
        if (matchesAny(q, "renderer", "gl4es", "zink", "ltw", "vulkan", "angle", "mesa", "shader")) {
            return "Renderer & Shaders guide:\n"
                    + "• GL4ES: Best compatibility & speed for MC 1.8 – 1.21.4 (limited modern shaders).\n"
                    + "• LTW / Zink: Best for Iris/Oculus shaders and modern OpenGL 3.2–4.6 mods.\n"
                    + "• Shaders on mobile: Use lightweight packs like MakeUp Ultra Fast, Sildur's Enhanced Default, or BSL Low.\n"
                    + "Tap Library → Gear icon on your instance → '+' button → Shader to browse & download!";
        }

        // Mods / Modpacks / Fabric / Forge
        if (matchesAny(q, "mod", "fabric", "forge", "neoforge", "quilt", "install")) {
            return "Installing Mods & Modpacks in AERIX:\n"
                    + "1. Tap the Downloads icon on the left rail.\n"
                    + "2. Switch between MODS, SHADERS, WORLD, RESOURCE PACK, and MODPACK.\n"
                    + "3. Or open Edit Instance → tap the cream '+' button to pick what to download for that instance.\n"
                    + "Tip: Always match your mod's loader (Fabric/Forge/NeoForge) AND Minecraft version!";
        }

        // Servers / Ping / Multiplayer
        if (matchesAny(q, "server", "hypixel", "cubecraft", "ping", "port", "multiplayer", "join")) {
            return "Using AERIX Servers:\n"
                    + "• Port is optional — leave it blank for default 25565 (or type host:port directly).\n"
                    + "• Tap any server card to expand the full banner, logo, MOTD, version, and online players.\n"
                    + "• Toggle 'Auto' for auto-reconnect tracking.";
        }

        // Floating windows / Quick Apps
        if (matchesAny(q, "float", "overlay", "quick app", "window", "discord", "youtube", "split")) {
            return "Quick Apps & Floating Windows:\n"
                    + "• Websites (Discord, YouTube, Wiki, Spotify, etc.) open in a real draggable/resizable floating WebView window over the game!\n"
                    + "• Installed Android apps use native Freeform windows if enabled in Developer Options, or our Floating Web / Split-Screen launcher.\n"
                    + "• Need dev help? Join AERIX Discord: " + AerixStore.DISCORD_INVITE_URL;
        }

        // Crash / Error
        if (matchesAny(q, "crash", "error", "exit", "fail", "close", "black screen", "bug", "log")) {
            return "To diagnose a crash instantly:\n"
                    + "1. Tap 'Latest Log' below to scan your active instance's logs automatically.\n"
                    + "2. Or tap 'Upload Report' to attach any crash-report .txt file.\n"
                    + "3. Tokens/emails are automatically redacted before copying.\n"
                    + "Still stuck? Tap 'Discord' to ask the AERIX team at " + AerixStore.DISCORD_INVITE_URL;
        }

        // Image generation hint
        if (matchesAny(q, "image", "draw", "picture", "wallpaper", "logo", "skin", "generate")) {
            return "To generate an image: tap the 'IMAGE' toggle pill below the chat box, type your prompt (e.g. 'dark obsidian minecraft castle at sunset'), and press Send! Images auto-save to Pictures/AERIX AI/.";
        }

        // Smart default response
        return "Here's what I can help with right now (Built-in Local Mode):\n"
                + "• Say \"check RAM\" for live device & instance diagnostics\n"
                + "• Ask about \"FPS\", \"Java version\", \"shaders\", \"renderers\", \"mods\", or \"servers\"\n"
                + "• Tap \"Latest Log\" or paste a crash log for instant offline Crash Doctor fixes\n"
                + "• Toggle \"IMAGE\" to generate artwork (auto-saved to Pictures/AERIX AI/)\n"
                + "• Want full open-ended GPT chat? Add an OpenAI-compatible API key in AI Settings (gear icon).";
    }

    public static String buildDiagnostics(Context ctx) {
        StringBuilder sb = new StringBuilder();
        sb.append("AERIX Live Health Check:\n");
        ActivityManager am = (ActivityManager) ctx.getSystemService(Context.ACTIVITY_SERVICE);
        if (am != null) {
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(mi);
            long freeMb = mi.availMem / (1024L * 1024L);
            long totalMb = mi.totalMem / (1024L * 1024L);
            sb.append("• Memory: ").append(freeMb).append(" MB free / ").append(totalMb).append(" MB total\n");
            long rec = Math.min(4096L, Math.max(1024L, (totalMb / 3L / 256L) * 256L));
            sb.append("• Recommended MC RAM: ").append(rec).append(" MB\n");
        }
        sb.append("• Android: ").append(Build.VERSION.RELEASE).append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("• Device: ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL).append("\n");
        try {
            Instance inst = Instances.loadSelectedInstance();
            if (inst != null) {
                sb.append("• Active Instance: ").append(inst.name == null || inst.name.isEmpty() ? inst.versionId : inst.name)
                        .append(" (MC ").append(inst.versionId).append(")\n");
                sb.append("• Renderer: ").append(inst.renderer == null ? "Global default" : inst.renderer).append("\n");
                sb.append("• Java Runtime: ").append(inst.selectedRuntime == null ? "Default" : inst.selectedRuntime).append("\n");
            }
        } catch (Exception ignored) {}
        sb.append("• Status: Ready to launch! Tap Latest Log anytime after a crash.");
        return sb.toString();
    }

    private static boolean matchesAny(String q, String... terms) {
        for (String t : terms) {
            if (q.contains(t)) return true;
        }
        return false;
    }

    private static String localize(String lang, String en, String ne, String hi, String es, String ja, String pt) {
        if (lang.startsWith("ne")) return ne;
        if (lang.startsWith("hi")) return hi;
        if (lang.startsWith("es")) return es;
        if (lang.startsWith("ja")) return ja;
        if (lang.startsWith("pt")) return pt;
        return en;
    }
}
