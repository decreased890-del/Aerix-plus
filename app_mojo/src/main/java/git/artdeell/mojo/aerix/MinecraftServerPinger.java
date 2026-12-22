package git.artdeell.mojo.aerix;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Real TCP Minecraft Server List Ping (SLP 1.7+) client with favicon decoding,
 * rich JSON MOTD flattening, protocol version, and online player sample list.
 */
public final class MinecraftServerPinger {
    public static class PingResult {
        public boolean online;
        public int playersOnline;
        public int playersMax;
        public String versionName = "";
        public int protocol;
        public String motd = "";
        public int latencyMs;
        public Bitmap favicon;
        public List<String> playerSample = new ArrayList<>();
    }

    private MinecraftServerPinger() {}

    public static PingResult ping(String host, int port) {
        PingResult res = new PingResult();
        String cleanHost = host == null ? "" : host.trim();
        int effectivePort = (port > 0 && port <= 65535) ? port : 25565;
        if (cleanHost.contains(":") && !cleanHost.startsWith("[")) {
            int idx = cleanHost.lastIndexOf(':');
            try {
                effectivePort = Integer.parseInt(cleanHost.substring(idx + 1).trim());
                cleanHost = cleanHost.substring(0, idx).trim();
            } catch (Exception ignored) {}
        }
        if (cleanHost.isEmpty()) return res;

        long start = System.currentTimeMillis();
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(cleanHost, effectivePort), 4500);
            socket.setSoTimeout(4500);
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            DataInputStream in = new DataInputStream(socket.getInputStream());

            // Handshake packet (protocol 769 / 1.21.4)
            ByteArrayOutputStream hs = new ByteArrayOutputStream();
            DataOutputStream hso = new DataOutputStream(hs);
            writeVarInt(hso, 0x00);
            writeVarInt(hso, 769);
            writeString(hso, cleanHost);
            hso.writeShort(effectivePort);
            writeVarInt(hso, 1); // status state
            writeVarInt(out, hs.size());
            out.write(hs.toByteArray());

            // Status request packet
            out.writeByte(0x01);
            out.writeByte(0x00);
            out.flush();

            readVarInt(in); // packet length
            int packetId = readVarInt(in);
            if (packetId != 0x00) return res;
            int jsonLen = readVarInt(in);
            if (jsonLen <= 0 || jsonLen > 2 * 1024 * 1024) return res;
            byte[] buf = new byte[jsonLen];
            in.readFully(buf);
            res.latencyMs = (int) Math.max(1L, System.currentTimeMillis() - start);

            JSONObject json = new JSONObject(new String(buf, StandardCharsets.UTF_8));
            res.online = true;

            JSONObject ver = json.optJSONObject("version");
            if (ver != null) {
                res.versionName = ver.optString("name", "");
                res.protocol = ver.optInt("protocol", 0);
            }

            JSONObject players = json.optJSONObject("players");
            if (players != null) {
                res.playersOnline = players.optInt("online", 0);
                res.playersMax = players.optInt("max", 0);
                JSONArray sample = players.optJSONArray("sample");
                if (sample != null) {
                    for (int i = 0; i < Math.min(sample.length(), 16); i++) {
                        JSONObject pl = sample.optJSONObject(i);
                        if (pl != null) {
                            String name = pl.optString("name", "").replaceAll("§[0-9a-fk-orA-FK-OR]", "").trim();
                            if (!name.isEmpty()) res.playerSample.add(name);
                        }
                    }
                }
            }

            Object desc = json.opt("description");
            res.motd = extractText(desc).replaceAll("§[0-9a-fk-orA-FK-OR]", "").trim();

            String fav = json.optString("favicon", "");
            if (fav.startsWith("data:image")) {
                int comma = fav.indexOf(',');
                if (comma > 0) {
                    byte[] imgBytes = Base64.decode(fav.substring(comma + 1), Base64.DEFAULT);
                    res.favicon = BitmapFactory.decodeByteArray(imgBytes, 0, imgBytes.length);
                }
            }
        } catch (Exception ignored) {
            res.online = false;
        }
        return res;
    }

    private static String extractText(Object obj) {
        if (obj == null) return "";
        if (obj instanceof String) return (String) obj;
        if (obj instanceof JSONObject) {
            JSONObject j = (JSONObject) obj;
            StringBuilder sb = new StringBuilder();
            sb.append(j.optString("text", ""));
            JSONArray extra = j.optJSONArray("extra");
            if (extra != null) {
                for (int i = 0; i < extra.length(); i++) {
                    sb.append(extractText(extra.opt(i)));
                }
            }
            return sb.toString();
        }
        if (obj instanceof JSONArray) {
            JSONArray arr = (JSONArray) obj;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < arr.length(); i++) sb.append(extractText(arr.opt(i)));
            return sb.toString();
        }
        return obj.toString();
    }

    private static void writeVarInt(DataOutputStream out, int value) throws IOException {
        while ((value & ~0x7F) != 0) {
            out.writeByte((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        out.writeByte(value);
    }

    private static int readVarInt(DataInputStream in) throws IOException {
        int numRead = 0;
        int result = 0;
        byte read;
        do {
            read = in.readByte();
            int value = (read & 0x7F);
            result |= (value << (7 * numRead));
            numRead++;
            if (numRead > 5) throw new IOException("VarInt too big");
        } while ((read & 0x80) != 0);
        return result;
    }

    private static void writeString(DataOutputStream out, String s) throws IOException {
        byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
        writeVarInt(out, bytes.length);
        out.write(bytes);
    }
}
