package git.artdeell.mojo.aerix;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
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
 * OpenAI-compatible HTTP client for Aerix AI chat and image generation.
 * Includes a free zero-key image generation fallback (Pollinations AI) and
 * clean connection testing. No hardcoded private API keys.
 */
public final class AerixAiClient {
    private AerixAiClient() {}

    public static boolean isConfigured(AerixStore.AiSettings s) {
        if (s == null) return false;
        if ("proxy".equalsIgnoreCase(s.providerMode)) {
            return s.baseUrl != null && s.baseUrl.startsWith("http");
        }
        return s.apiKey != null && !s.apiKey.trim().isEmpty();
    }

    public static String testConnection(AerixStore.AiSettings s) throws Exception {
        if (!isConfigured(s)) {
            return "Built-in Local AI Mode active (no API key needed).";
        }
        String reply = chat(s, null, "Reply with the single word: OK");
        return "Connected! Server replied: " + reply;
    }

    public static String chat(AerixStore.AiSettings s, List<AerixStore.AiMessage> history, String userPrompt) throws Exception {
        String base = trimSlash(s.baseUrl == null || s.baseUrl.isEmpty() ? "https://api.openai.com/v1" : s.baseUrl);
        URL url = new URL(base + "/chat/completions");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(45000);
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json");
        if (s.apiKey != null && !s.apiKey.trim().isEmpty()) {
            conn.setRequestProperty("Authorization", "Bearer " + s.apiKey.trim());
        }

        JSONArray messages = new JSONArray();
        JSONObject sys = new JSONObject();
        sys.put("role", "system");
        sys.put("content", "You are Aerix AI, a helpful concise Minecraft & Android launcher assistant inside AERIX launcher. "
                + "Reply in " + s.languageLabel + " (" + s.languageCode + "). "
                + "If you cannot solve a crash, mention the AERIX Discord server: " + AerixStore.DISCORD_INVITE_URL + ".");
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
        body.put("model", s.chatModel == null || s.chatModel.trim().isEmpty() ? "gpt-4o-mini" : s.chatModel.trim());
        body.put("messages", messages);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.toString().getBytes(StandardCharsets.UTF_8));
        }

        int code = conn.getResponseCode();
        InputStream is = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
        String resp = readAll(is);
        if (code < 200 || code >= 300) {
            throw new Exception("API error " + code + ": " + shortMsg(resp));
        }
        JSONObject json = new JSONObject(resp);
        return json.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content").trim();
    }

    public static String generateAndSaveImage(Context ctx, AerixStore.AiSettings s, String prompt) throws Exception {
        String cleanPrompt = prompt.replaceFirst("(?i)^(/image|generate image)\\s*:?\\s*", "").trim();
        if (cleanPrompt.isEmpty()) cleanPrompt = "dark minimalist minecraft landscape at night";

        Bitmap bmp = null;

        // 1. User-configured OpenAI-compatible image API
        if (isConfigured(s)) {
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
            if (code >= 200 && code < 300) {
                JSONObject json = new JSONObject(resp);
                JSONObject item = json.getJSONArray("data").getJSONObject(0);
                if (item.has("b64_json")) {
                    byte[] bytes = Base64.decode(item.getString("b64_json"), Base64.DEFAULT);
                    bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                } else if (item.has("url")) {
                    HttpURLConnection imgConn = (HttpURLConnection) new URL(item.getString("url")).openConnection();
                    imgConn.setConnectTimeout(15000);
                    imgConn.setReadTimeout(30000);
                    try (InputStream imgIs = imgConn.getInputStream()) {
                        bmp = BitmapFactory.decodeStream(imgIs);
                    }
                }
            }
        }

        // 2. Zero-key free public image endpoint fallback (Pollinations AI)
        if (bmp == null) {
            try {
                String encoded = URLEncoder.encode(cleanPrompt, "UTF-8");
                String freeUrl = "https://image.pollinations.ai/prompt/" + encoded + "?width=768&height=768&nologo=true";
                HttpURLConnection imgConn = (HttpURLConnection) new URL(freeUrl).openConnection();
                imgConn.setConnectTimeout(15000);
                imgConn.setReadTimeout(45000);
                imgConn.setRequestProperty("User-Agent", "AERIX-Launcher");
                if (imgConn.getResponseCode() == 200) {
                    try (InputStream imgIs = imgConn.getInputStream()) {
                        bmp = BitmapFactory.decodeStream(imgIs);
                    }
                }
            } catch (Exception ignored) {}
        }

        // 3. Offline local fallback poster so feature never hard-fails
        if (bmp == null) {
            bmp = renderFallbackCard(cleanPrompt);
        }
        return AerixStore.saveBitmapToGallery(ctx, bmp, "aerix_ai_");
    }

    private static Bitmap renderFallbackCard(String prompt) {
        Bitmap b = Bitmap.createBitmap(768, 768, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0, 0, 768, 768,
                new int[]{0xFF151519, 0xFF28231B, 0xFF0E0E11}, null, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 768, 768, p);
        p.setShader(null);
        p.setColor(0xFFEDE8DF);
        p.setTextSize(34f);
        c.drawText("AERIX AI (OFFLINE)", 56, 110, p);
        p.setColor(0xFF9C978E);
        p.setTextSize(26f);
        String line = prompt.length() > 38 ? prompt.substring(0, 38) + "…" : prompt;
        c.drawText(line, 56, 380, p);
        p.setTextSize(20f);
        c.drawText("Connect to internet or add an API key in AI Settings", 56, 430, p);
        return b;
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
