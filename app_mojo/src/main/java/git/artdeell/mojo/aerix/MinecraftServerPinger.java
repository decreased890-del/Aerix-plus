package git.artdeell.mojo.aerix;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Real TCP Minecraft Server List Ping (SLP 1.7+) client.
 */
public final class MinecraftServerPinger {
    public static class PingResult {
        public boolean online;
        public int playersOnline;
        public int playersMax;
        public String versionName = "";
        public String motd = "";
        public int latencyMs;
    }

    private MinecraftServerPinger() {}

    public static PingResult ping(String host, int port) {
        PingResult res = new PingResult();
        long start = System.currentTimeMillis();
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 4000);
            socket.setSoTimeout(4000);
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            DataInputStream in = new DataInputStream(socket.getInputStream());

            // Handshake packet (protocol 769 / 1.21.4)
            ByteArrayOutputStream hs = new ByteArrayOutputStream();
            DataOutputStream hso = new DataOutputStream(hs);
            writeVarInt(hso, 0x00);
            writeVarInt(hso, 769);
            writeString(hso, host);
            hso.writeShort(port);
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
            if (jsonLen <= 0 || jsonLen > 1024 * 1024) return res;
            byte[] buf = new byte[jsonLen];
            in.readFully(buf);
            res.latencyMs = (int) Math.max(1L, System.currentTimeMillis() - start);

            JSONObject json = new JSONObject(new String(buf, StandardCharsets.UTF_8));
            res.online = true;
            JSONObject ver = json.optJSONObject("version");
            if (ver != null) res.versionName = ver.optString("name", "");
            JSONObject players = json.optJSONObject("players");
            if (players != null) {
                res.playersOnline = players.optInt("online", 0);
                res.playersMax = players.optInt("max", 0);
            }
            Object desc = json.opt("description");
            if (desc instanceof JSONObject) {
                res.motd = ((JSONObject) desc).optString("text", "");
            } else if (desc != null) {
                res.motd = desc.toString();
            }
            res.motd = res.motd.replaceAll("§[0-9a-fk-orA-FK-OR]", "").trim();
        } catch (Exception ignored) {
            res.online = false;
        }
        return res;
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
