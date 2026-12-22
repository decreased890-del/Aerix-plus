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
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * OpenAI-compatible HTTP client for Aerix AI chat and image generation.
 * Uses only the user's configured API key or proxy URL (no hardcoded secrets).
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
        body.put("prompt", prompt);
        body.put("size", "1024x1024");
        body.put("n", 1);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.toString().getBytes(StandardCharsets.UTF_8));
        }

        int code = conn.getResponseCode();
        InputStream is = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
        String resp = readAll(is);
        if (code < 200 || code >= 300) {
            throw new Exception("Image API error " + code + ": " + shortMsg(resp));
        }
        JSONObject json = new JSONObject(resp);
        JSONObject item = json.getJSONArray("data").getJSONObject(0);
        Bitmap bmp = null;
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
        if (bmp == null) throw new Exception("No image data returned");
        return AerixStore.saveBitmapToGallery(ctx, bmp, "aerix_ai_");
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
