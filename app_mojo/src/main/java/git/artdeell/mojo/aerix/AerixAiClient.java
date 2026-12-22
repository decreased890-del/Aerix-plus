package git.artdeell.mojo.aerix;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Real AI client for Aerix AI chat & image generation.
 * Priority 1: User-configured OpenAI-compatible API / proxy.
 * Priority 2: Free no-key real LLM & Flux image endpoints (Pollinations AI) — answers ANY topic.
 * Priority 3: Built-in local brain ONLY when genuinely offline (explicitly marked [Offline]).
 * Never returns fake text-box placeholder images.
 */
public final class AerixAiClient {
    private static final String SYSTEM_PROMPT =
            "You are Aerix AI, a smart, helpful, concise general-purpose AI assistant inside AERIX Minecraft Launcher. "
                    + "Answer ANY topic the user asks about accurately and naturally (general knowledge, coding, math, science, "
                    + "writing, everyday questions, gaming, and Minecraft). ";

    private AerixAiClient() {}

    public static boolean isConfigured(AerixStore.AiSettings s) {
        if (s == null) return false;
        if ("proxy".equalsIgnoreCase(s.providerMode)) {
            return s.baseUrl != null && s.baseUrl.startsWith("http");
        }
        return s.apiKey != null && !s.apiKey.trim().isEmpty();
    }

    public static String testConnection(AerixStore.AiSettings s) throws Exception {
        if (isConfigured(s)) {
            String reply = chat(s, null, "Reply with the single word: OK");
            return "Connected to configured API! Reply: " + reply;
        }
        String reply = freeChat(s, null, "Reply with the single word: OK");
        return "Connected to free live AI! Reply: " + reply;
    }

    /** Smart chat router: Configured API -> Free live LLM -> Offline local brain. */
    public static String smartChat(Context ctx, AerixStore.AiSettings s,
                                   List<AerixStore.AiMessage> history, String userPrompt) {
        // 1. User-configured API
        if (isConfigured(s)) {
            try {
                return chat(s, history, userPrompt);
            } catch (Exception ignored) {}
        }
        // 2. Real free no-key LLM (answers anything)
        try {
            String reply = freeChat(s, history, userPrompt);
            if (reply != null && !reply.trim().isEmpty()) return reply.trim();
        } catch (Exception ignored) {}
        // 3. Offline fallback
        return "[Offline] " + AerixLocalBrain.reply(ctx, userPrompt, s);
    }

    public static String chat(AerixStore.AiSettings s, List<AerixStore.AiMessage> history, String userPrompt) throws Exception {
        String base = trimSlash(s.baseUrl == null || s.baseUrl.isEmpty() ? "https://api.openai.com/v1" : s.baseUrl);
        return postOpenAiChat(base + "/chat/completions", s.apiKey,
                s.chatModel == null || s.chatModel.trim().isEmpty() ? "gpt-4o-mini" : s.chatModel.trim(),
                s, history, userPrompt);
    }

    public static String freeChat(AerixStore.AiSettings s, List<AerixStore.AiMessage> history, String userPrompt) throws Exception {
        // Priority 2a: OpenAI-compatible POST endpoint on Pollinations
        try {
            String r = postOpenAiChat("https://text.pollinations.ai/openai", null, "openai", s, history, userPrompt);
            if (r != null && !r.trim().isEmpty()) return r;
        } catch (Exception ignored) {}

        // Priority 2b: Simple GET endpoint fallback
        String encoded = URLEncoder.encode(userPrompt, "UTF-8");
        HttpURLConnection conn = (HttpURLConnection) new URL("https://text.pollinations.ai/" + encoded + "?model=openai").openConnection();
        conn.setConnectTimeout(12000);
        conn.setReadTimeout(35000);
        conn.setRequestProperty("User-Agent", "AERIX-Launcher/1.0");
        int code = conn.getResponseCode();
        if (code < 200 || code >= 300) {
            throw new Exception("Free AI HTTP " + code);
        }
        String resp = readAll(conn.getInputStream()).trim();
        conn.disconnect();
        if (resp.isEmpty()) throw new Exception("Empty reply from free AI");
        return resp;
    }

    private static String postOpenAiChat(String endpoint, String apiKey, String model,
                                         AerixStore.AiSettings s, List<AerixStore.AiMessage> history,
                                         String userPrompt) throws Exception {
        URL url = new URL(endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(45000);
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("User-Agent", "AERIX-Launcher/1.0");
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            conn.setRequestProperty("Authorization", "Bearer " + apiKey.trim());
        }

        JSONArray messages = new JSONArray();
        JSONObject sys = new JSONObject();
        sys.put("role", "system");
        String lang = (s != null && s.languageLabel != null) ? s.languageLabel : "English";
        sys.put("content", SYSTEM_PROMPT + "Reply in " + lang + ".");
        messages.put(sys);

        if (history != null) {
            int start = Math.max(0, history.size() - 10);
            for (int i = start; i < history.size(); i++) {
                AerixStore.AiMessage m = history.get(i);
                if (m.text == null || m.text.isEmpty()) continue;
                JSONObject obj = new JSONObject();
                obj.put("role", m.isUser ? "user" : "assistant");
                obj.put("content", m.text);
                messages.put(obj);
            }
        }
        JSONObject u = new JSONObject();
        u.put("role", "user");
        u.put("content", userPrompt);
        messages.put(u);

        JSONObject body = new JSONObject();
        body.put("model", model);
        body.put("messages", messages);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.toString().getBytes(StandardCharsets.UTF_8));
        }

        int code = conn.getResponseCode();
        InputStream is = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
        String resp = readAll(is);
        conn.disconnect();
        if (code < 200 || code >= 300) {
            throw new Exception("API error " + code + ": " + shortMsg(resp));
        }
        JSONObject json = new JSONObject(resp);
        return json.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content").trim();
    }

    /** Generates a real AI image and saves it to Pictures/AERIX AI/. Throws if unreachable. */
    public static String generateAndSaveImage(Context ctx, AerixStore.AiSettings s, String prompt) throws Exception {
        String cleanPrompt = prompt.replaceFirst("(?i)^(/image|/img|generate image|draw|create an? image of)\\s*:?\\s*", "").trim();
        if (cleanPrompt.isEmpty()) cleanPrompt = "cinematic minecraft sunset over floating islands";

        Bitmap bmp = null;
        String lastError = null;

        // 1. User-configured OpenAI-compatible image API
        if (isConfigured(s)) {
            try {
                String base = trimSlash(s.baseUrl == null || s.baseUrl.isEmpty() ? "https://api.openai.com/v1" : s.baseUrl);
                URL url = new URL(base + "/images/generations");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(20000);
                conn.setReadTimeout(60000);
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");
                if (s.apiKey != null && !s.apiKey.trim().isEmpty()) {
                    conn.setRequestProperty("Authorization", "Bearer " + s.apiKey.trim());
                }

                JSONObject body = new JSONObject();
                body.put("model", s.imageModel == null || s.imageModel.trim().isEmpty() ? "gpt-image-1" : s.imageModel.trim());
                body.put("prompt", cleanPrompt);
                body.put("size", "1024x1024");
                body.put("n", 1);

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body.toString().getBytes(StandardCharsets.UTF_8));
                }

                int code = conn.getResponseCode();
                InputStream is = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
                String resp = readAll(is);
                conn.disconnect();
                if (code >= 200 && code < 300) {
                    JSONObject json = new JSONObject(resp);
                    JSONObject item = json.getJSONArray("data").getJSONObject(0);
                    if (item.has("b64_json")) {
                        byte[] bytes = Base64.decode(item.getString("b64_json"), Base64.DEFAULT);
                        bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                    } else if (item.has("url")) {
                        bmp = downloadBitmap(item.getString("url"));
                    }
                } else {
                    lastError = "API HTTP " + code;
                }
            } catch (Exception e) {
                lastError = e.getMessage();
            }
        }

        // 2. Real free AI image generation (Pollinations Flux, then standard retry)
        if (bmp == null) {
            String encoded = URLEncoder.encode(cleanPrompt, "UTF-8");
            int seed = (int) (Math.abs(System.currentTimeMillis()) % 999999);
            String[] urls = {
                    "https://image.pollinations.ai/prompt/" + encoded + "?width=768&height=768&model=flux&nologo=true&seed=" + seed,
                    "https://image.pollinations.ai/prompt/" + encoded + "?width=768&height=768&nologo=true&seed=" + (seed + 7)
            };
            for (String u : urls) {
                try {
                    Bitmap b = downloadBitmap(u);
                    if (b != null && b.getWidth() >= 128 && b.getHeight() >= 128) {
                        bmp = b;
                        break;
                    }
                } catch (Exception e) {
                    lastError = e.getMessage();
                }
            }
        }

        if (bmp == null) {
            throw new Exception("Real image generation failed (" + (lastError != null ? lastError : "network error")
                    + "). Check internet or configure an image API key in AI Settings.");
        }
        return AerixStore.saveBitmapToGallery(ctx, bmp, "aerix_ai_");
    }

    private static Bitmap downloadBitmap(String url) throws Exception {
        HttpURLConnection imgConn = (HttpURLConnection) new URL(url).openConnection();
        imgConn.setConnectTimeout(18000);
        imgConn.setReadTimeout(60000);
        imgConn.setInstanceFollowRedirects(true);
        imgConn.setRequestProperty("User-Agent", "Mozilla/5.0 AERIX-Launcher/1.0");
        imgConn.setRequestProperty("Accept", "image/*");
        try {
            int code = imgConn.getResponseCode();
            if (code != 200) throw new Exception("Image HTTP " + code);
            try (InputStream imgIs = imgConn.getInputStream()) {
                return BitmapFactory.decodeStream(imgIs);
            }
        } finally {
            imgConn.disconnect();
        }
    }

    private static String trimSlash(String s) {
        return s.endsWith("/") ? s.substring(0, s.length() - 1) : s;
    }

    private static String readAll(InputStream is) throws Exception {
        if (is == null) return "";
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = is.read(buf)) != -1) bos.write(buf, 0, n);
        return new String(bos.toByteArray(), StandardCharsets.UTF_8);
    }

    private static String shortMsg(String s) {
        if (s == null) return "";
        return s.length() > 160 ? s.substring(0, 160) : s;
    }
}
