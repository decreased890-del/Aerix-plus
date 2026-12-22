package git.artdeell.mojo.aerix;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Offline rule-based crash report analyzer for Aerix AI Crash Doctor.
 * Strips sensitive tokens and emails before displaying or copying reports for Discord.
 */
public final class CrashDoctor {
    public static class Diagnosis {
        public String cause;
        public String confidence; // HIGH | MEDIUM | UNKNOWN
        public String summary;
        public List<String> steps = new ArrayList<>();
        public String actionType; // JAVA | RENDERER | MODS | MEMORY | NONE
        public String actionLabel;
        public String cleanReport;
        public boolean needsDiscord;
    }

    private static final Pattern P_TOKEN = Pattern.compile("(?i)(accessToken|sessionToken|auth_token|bearer\\s+)[=:\"\\s]+[A-Za-z0-9._\\-]{12,}");
    private static final Pattern P_EMAIL = Pattern.compile("[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}");
    private static final Pattern P_UUID = Pattern.compile("(?i)(--uuid\\s+|\"uuid\"\\s*:\\s*\")[0-9a-f\\-]{16,}");

    private CrashDoctor() {}

    public static String redact(String raw) {
        if (raw == null) return "";
        String s = P_TOKEN.matcher(raw).replaceAll("$1 [REDACTED]");
        s = P_EMAIL.matcher(s).replaceAll("[EMAIL_REDACTED]");
        s = P_UUID.matcher(s).replaceAll("$1[UUID_REDACTED]");
        return s;
    }

    public static Diagnosis analyze(String rawLog, boolean redactTokens) {
        String safe = redactTokens ? redact(rawLog) : (rawLog == null ? "" : rawLog);
        String lower = safe.toLowerCase(Locale.US);
        Diagnosis d = new Diagnosis();
        d.cleanReport = buildCleanExcerpt(safe);

        if (lower.contains("unsupportedclassversionerror") || lower.contains("class file version 65")
                || lower.contains("class file version 61") || lower.contains("requires java 21")
                || lower.contains("requires java 17")) {
            d.cause = "Incompatible Java Runtime";
            d.confidence = "HIGH";
            d.summary = "This Minecraft or mod version requires a newer Java runtime than the one currently selected for your instance.";
            d.steps.add("Open Edit Instance → Java Runtime.");
            d.steps.add("Select Java 21 for MC 1.20.5+ (or Java 17 for 1.18–1.20.4).");
            d.steps.add("Save and launch again.");
            d.actionType = "JAVA";
            d.actionLabel = "OPEN INSTANCE EDITOR";
            d.needsDiscord = false;
            return d;
        }

        if (lower.contains("outofmemoryerror") || lower.contains("java heap space")
                || lower.contains("gc overhead limit") || lower.contains("sigkill")
                || lower.contains("exit code: 137") || lower.contains("exit code 137")) {
            d.cause = "Out of Memory (RAM Limit)";
            d.confidence = "HIGH";
            d.summary = "Minecraft ran out of RAM or Android killed the game process because too much memory was allocated.";
            d.steps.add("Open Settings → Java & Memory.");
            d.steps.add("Try 2048–3072 MB on 6–8 GB phones (never allocate more than 50% of free RAM).");
            d.steps.add("Close background apps and lower render distance slightly.");
            d.actionType = "MEMORY";
            d.actionLabel = "OPEN JAVA SETTINGS";
            d.needsDiscord = false;
            return d;
        }

        if (lower.contains("modresolutionexception") || lower.contains("requires version")
                || lower.contains("unmet dependencies") || lower.contains("missing or unsupported mandatory dependencies")
                || (lower.contains("fabric-api") && lower.contains("missing"))) {
            d.cause = "Missing or Incompatible Mod Dependency";
            d.confidence = "HIGH";
            d.summary = "One or more mods are missing a required dependency (such as Fabric API) or target a different Minecraft version.";
            d.steps.add("Check the error lines in the clean report for the exact mod ID.");
            d.steps.add("Install the missing dependency or matching version from Mod Browser.");
            d.steps.add("Remove any mod built for a different loader or MC version.");
            d.actionType = "MODS";
            d.actionLabel = "OPEN MOD BROWSER";
            d.needsDiscord = false;
            return d;
        }

        if (lower.contains("duplicate") && lower.contains("mod")) {
            d.cause = "Duplicate Mod Installed";
            d.confidence = "HIGH";
            d.summary = "Your instance's mods folder contains two copies of the same mod.";
            d.steps.add("Open your instance mods folder.");
            d.steps.add("Keep only the newest version matching your Minecraft version.");
            d.steps.add("Delete the older duplicate .jar and relaunch.");
            d.actionType = "MODS";
            d.actionLabel = "CHECK MOD UPDATES";
            d.needsDiscord = false;
            return d;
        }

        if (lower.contains("mixinapplyerror") || lower.contains("invalidmixinexception")
                || lower.contains("critical injection failure")) {
            d.cause = "Mod Mixin Conflict";
            d.confidence = "MEDIUM";
            d.summary = "Two mods are trying to modify the same game code (often Sodium/Iris/OptiFine or outdated optimization mods).";
            d.steps.add("Temporarily disable recently added mods one by one.");
            d.steps.add("Make sure Sodium, Iris, and Fabric API versions match each other.");
            d.steps.add("Avoid mixing OptiFine with Sodium/Embeddium.");
            d.actionType = "MODS";
            d.actionLabel = "CHECK MOD UPDATES";
            d.needsDiscord = true;
            return d;
        }

        if (lower.contains("egl_bad") || lower.contains("glfw error") || lower.contains("opengl")
                || lower.contains("vulkan") || lower.contains("zink") || lower.contains("shader")
                || lower.contains("gl_invalid")) {
            d.cause = "Renderer / Graphics Driver Crash";
            d.confidence = "MEDIUM";
            d.summary = "The selected graphics renderer or a shaderpack failed to initialize on your device GPU.";
            d.steps.add("Switch renderer in Edit Instance (try Holy GL4ES, LTW, or Zink).");
            d.steps.add("Disable shaderpacks temporarily if the crash happens loading a world.");
            d.steps.add("Relaunch and test with default video settings.");
            d.actionType = "RENDERER";
            d.actionLabel = "OPEN VIDEO SETTINGS";
            d.needsDiscord = true;
            return d;
        }

        if (lower.contains("invalid session") || lower.contains("failed to login")
                || lower.contains("unauthorized") || lower.contains("401")) {
            d.cause = "Authentication / Session Expired";
            d.confidence = "HIGH";
            d.summary = "Your Minecraft login token expired or failed to verify.";
            d.steps.add("Tap your account chip at the top right.");
            d.steps.add("Sign in again with your Microsoft or Ely.by account.");
            d.steps.add("Retry launching the instance.");
            d.actionType = "NONE";
            d.actionLabel = null;
            d.needsDiscord = false;
            return d;
        }

        d.cause = "Unknown Crash — Ask the Devs";
        d.confidence = "UNKNOWN";
        d.summary = "Aerix AI's offline rules couldn't pinpoint the exact cause from this log alone. Share the cleaned report with the AERIX devs on Discord or configure an AI API key for deeper analysis.";
        d.steps.add("Tap 'Copy Clean Report' below (tokens & emails are stripped).");
        d.steps.add("Join the AERIX Discord server and paste it in the support channel.");
        d.actionType = "NONE";
        d.actionLabel = null;
        d.needsDiscord = true;
        return d;
    }

    private static String buildCleanExcerpt(String safe) {
        if (safe == null || safe.trim().isEmpty()) return "(empty log)";
        String[] lines = safe.split("\n");
        StringBuilder sb = new StringBuilder();
        sb.append("=== AERIX CLEAN CRASH REPORT ===\n");
        int count = 0;
        for (String line : lines) {
            String l = line.toLowerCase(Locale.US);
            if (l.contains("exception") || l.contains("error") || l.contains("caused by")
                    || l.contains("fatal") || l.contains("minecraft version")
                    || l.contains("java version") || l.contains("fabric") || l.contains("forge")
                    || l.contains("renderer")) {
                sb.append(line.length() > 220 ? line.substring(0, 220) : line).append('\n');
                count++;
                if (count >= 25) break;
            }
        }
        if (count == 0) {
            int start = Math.max(0, lines.length - 20);
            for (int i = start; i < lines.length; i++) {
                String line = lines[i];
                sb.append(line.length() > 220 ? line.substring(0, 220) : line).append('\n');
            }
        }
        return sb.toString().trim();
    }
}
