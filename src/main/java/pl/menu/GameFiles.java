package pl.menu;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.zip.GZIPInputStream;

/** Reads worlds, servers and statistics from the game folder. */
final class GameFiles {
    /* ---------- minimal NBT reader ---------- */
    private static Object tag(DataInputStream in, int type, int depth) throws IOException {
        if (depth > 64) throw new IOException("NBT too deep");
        switch (type) {
            case 1: return in.readByte();
            case 2: return in.readShort();
            case 3: return in.readInt();
            case 4: return in.readLong();
            case 5: return in.readFloat();
            case 6: return in.readDouble();
            case 7: in.skipNBytes(in.readInt()); return null;
            case 8: return in.readUTF();
            case 9: {
                int t = in.readByte(), n = in.readInt();
                List<Object> list = new ArrayList<>();
                for (int i = 0; i < n; i++) list.add(tag(in, t, depth + 1));
                return list;
            }
            case 10: {
                Map<String, Object> map = new LinkedHashMap<>();
                for (int t = in.readByte(); t != 0; t = in.readByte()) {
                    String key = in.readUTF();
                    map.put(key, tag(in, t, depth + 1));
                }
                return map;
            }
            case 11: in.skipNBytes(4L * in.readInt()); return null;
            case 12: in.skipNBytes(8L * in.readInt()); return null;
            default: throw new IOException("bad NBT tag " + type);
        }
    }
    private static Map<?, ?> nbt(Path file, boolean gzip) throws IOException {
        try (InputStream raw = Files.newInputStream(file);
             DataInputStream in = new DataInputStream(new BufferedInputStream(gzip ? new GZIPInputStream(raw) : raw))) {
            int type = in.readByte();
            in.readUTF();
            return (Map<?, ?>) tag(in, type, 0);
        }
    }

    /** Newest first. A broken world is skipped. */
    static List<Ui.World> worlds(Path saves) {
        record Found(long played, Ui.World world) { }
        List<Found> found = new ArrayList<>();
        try (DirectoryStream<Path> dirs = Files.newDirectoryStream(saves)) {
            for (Path dir : dirs) {
                try {
                    Map<?, ?> data = (Map<?, ?>) nbt(dir.resolve("level.dat"), true).get("Data");
                    long played = data.get("LastPlayed") instanceof Long l ? l : 0;
                    int type = data.get("GameType") instanceof Integer i ? i : 0;
                    String name = data.get("LevelName") instanceof String s ? s : dir.getFileName().toString();
                    String date = DateTimeFormatter.ofPattern("dd.MM.yyyy").withZone(ZoneId.systemDefault()).format(Instant.ofEpochMilli(played));
                    String mode = type == 1 ? "Creative" : type == 2 ? "Adventure" : type == 3 ? "Spectator" : "Survival";
                    found.add(new Found(played, new Ui.World(dir.getFileName().toString(), name, date, mode)));
                } catch (IOException | RuntimeException ignored) { }
            }
        } catch (IOException ignored) { }
        found.sort(Comparator.comparingLong(Found::played).reversed());
        return found.stream().map(Found::world).toList();
    }

    static List<Ui.Server> servers(Path file) {
        List<Ui.Server> out = new ArrayList<>();
        try {
            for (Object o : (List<?>) nbt(file, false).get("servers")) {
                Map<?, ?> s = (Map<?, ?>) o;
                if (s.get("hidden") instanceof Byte b && b != 0) continue;
                out.add(new Ui.Server(String.valueOf(s.get("name")), String.valueOf(s.get("ip"))));
            }
        } catch (IOException | RuntimeException ignored) { }
        return out;
    }

    /** Totals over all worlds: play ticks, blocks mined, mob kills, centimetres travelled. */
    static long[] stats(Path saves, UUID player) {
        long[] total = new long[4];
        try (DirectoryStream<Path> dirs = Files.newDirectoryStream(saves)) {
            for (Path dir : dirs) {
                Path file = dir.resolve("players").resolve("stats").resolve(player + ".json");   // 26.1+
                if (!Files.exists(file)) file = dir.resolve("stats").resolve(player + ".json");
                if (!Files.exists(file)) continue;
                try {
                    JsonObject stats = JsonParser.parseString(Files.readString(file)).getAsJsonObject().getAsJsonObject("stats");
                    JsonObject custom = stats.getAsJsonObject("minecraft:custom"), mined = stats.getAsJsonObject("minecraft:mined");
                    if (custom != null) for (String key : custom.keySet()) {
                        long v = custom.get(key).getAsLong();
                        if (key.equals("minecraft:play_time")) total[0] += v;
                        else if (key.equals("minecraft:mob_kills")) total[2] += v;
                        else if (key.endsWith("_one_cm") && !key.equals("minecraft:fall_one_cm")) total[3] += v;
                    }
                    if (mined != null) for (String key : mined.keySet()) total[1] += mined.get(key).getAsLong();
                } catch (IOException | RuntimeException ignored) { }
            }
        } catch (IOException ignored) { }
        return total;
    }
}
