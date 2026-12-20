package me.moonscenty.thaumicrekindled.datagen;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonWriter;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.util.GsonHelper;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

// original RenderBlocks: a bottom face's v runs with z, and north and east faces take the strip at the
// box's own place; 1.21 mirrors both, so models are written with the 1.7.10 strips spelled out
final class LegacyUv {
    private static final String COPIES = "block/tc4/";

    private LegacyUv() {
    }

    static CachedOutput wrap(CachedOutput out, ExistingFileHelper files) {
        Map<String, Optional<String>> copied = new HashMap<>();
        return new CachedOutput() {
            @Override
            public void writeIfNeeded(Path path, byte[] bytes, HashCode hash) throws IOException {
                String name = path.toString().replace('\\', '/');
                int models = name.indexOf("/assets/" + ThaumicRekindled.MODID + "/models/");
                if (models < 0 || !name.endsWith(".json")) {
                    out.writeIfNeeded(path, bytes, hash);
                    return;
                }
                Path root = Path.of(name.substring(0, models + ("/assets/" + ThaumicRekindled.MODID + "/models/").length()));
                JsonObject model = JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
                convert(model, root, out, files, copied);
                byte[] written = write(model);
                out.writeIfNeeded(path, written, Hashing.sha1().hashBytes(written));
            }
        };
    }

    private static void convert(JsonObject model, Path root, CachedOutput out, ExistingFileHelper files,
            Map<String, Optional<String>> copied) throws IOException {
        if (model.has("elements")) {
            for (JsonElement element : model.getAsJsonArray("elements")) {
                element(element.getAsJsonObject());
            }
        }
        if (model.has("parent")) {
            String parent = model.get("parent").getAsString();
            Optional<String> ours = copy(parent, root, out, files, copied);
            ours.ifPresent(name -> model.addProperty("parent", name));
        }
    }

    // a vanilla parent that draws boxes gets a copy laid out the original's way
    private static Optional<String> copy(String parent, Path root, CachedOutput out, ExistingFileHelper files,
            Map<String, Optional<String>> copied) throws IOException {
        ResourceLocation id = ResourceLocation.parse(parent.contains(":") ? parent : "minecraft:" + parent);
        // 1.7.10 doors drew flipped icons, not plain boxes
        if (!id.getNamespace().equals("minecraft") || !id.getPath().startsWith("block/")
                || id.getPath().startsWith("block/door_")) {
            return Optional.empty();
        }
        synchronized (copied) {
            if (copied.containsKey(id.getPath())) {
                return copied.get(id.getPath());
            }
        }
        JsonObject vanilla;
        try (Reader reader = new InputStreamReader(files.getResource(id, PackType.CLIENT_RESOURCES, ".json", "models")
                .open(), StandardCharsets.UTF_8)) {
            vanilla = JsonParser.parseReader(reader).getAsJsonObject();
        }
        boolean boxes = vanilla.has("elements");
        if (vanilla.has("parent")) {
            Optional<String> above = copy(vanilla.get("parent").getAsString(), root, out, files, copied);
            if (above.isPresent()) {
                vanilla.addProperty("parent", above.get());
                boxes = true;
            }
        }
        Optional<String> made = Optional.empty();
        if (boxes) {
            String name = COPIES + id.getPath().substring("block/".length());
            convert(vanilla, root, out, files, copied);
            byte[] written = write(vanilla);
            out.writeIfNeeded(root.resolve(name + ".json"), written, Hashing.sha1().hashBytes(written));
            made = Optional.of(ThaumicRekindled.MODID + ":" + name);
        }
        synchronized (copied) {
            copied.put(id.getPath(), made);
        }
        return made;
    }

    private static void element(JsonObject element) {
        float[] from = vector(element.getAsJsonArray("from"));
        float[] to = vector(element.getAsJsonArray("to"));
        JsonObject faces = element.getAsJsonObject("faces");
        if (faces == null) {
            return;
        }
        for (String side : new String[] {"down", "north", "east"}) {
            JsonObject face = faces.getAsJsonObject(side);
            if (face == null || face.has("rotation")) {
                continue;
            }
            float[] modern = modern(side, from, to);
            if (face.has("uv") && !same(vector(face.getAsJsonArray("uv")), modern)) {
                continue;
            }
            JsonArray uv = new JsonArray();
            for (float value : original(side, from, to)) {
                if (value == Math.rint(value)) {
                    uv.add((int) value);
                } else {
                    uv.add(value);
                }
            }
            face.add("uv", uv);
        }
    }

    private static float[] modern(String side, float[] from, float[] to) {
        return switch (side) {
            case "down" -> new float[] {from[0], 16 - to[2], to[0], 16 - from[2]};
            case "north" -> new float[] {16 - to[0], 16 - to[1], 16 - from[0], 16 - from[1]};
            default -> new float[] {16 - to[2], 16 - to[1], 16 - from[2], 16 - from[1]};
        };
    }

    private static float[] original(String side, float[] from, float[] to) {
        return switch (side) {
            case "down" -> new float[] {from[0], to[2], to[0], from[2]};
            case "north" -> new float[] {from[0], 16 - to[1], to[0], 16 - from[1]};
            default -> new float[] {from[2], 16 - to[1], to[2], 16 - from[1]};
        };
    }

    private static boolean same(float[] a, float[] b) {
        for (int i = 0; i < 4; i++) {
            if (Math.abs(a[i] - b[i]) > 1.0E-4F) {
                return false;
            }
        }
        return true;
    }

    private static float[] vector(JsonArray array) {
        float[] values = new float[array.size()];
        for (int i = 0; i < values.length; i++) {
            values[i] = array.get(i).getAsFloat();
        }
        return values;
    }

    private static byte[] write(JsonObject model) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (JsonWriter writer = new JsonWriter(new OutputStreamWriter(bytes, StandardCharsets.UTF_8))) {
            writer.setSerializeNulls(false);
            writer.setIndent("  ");
            GsonHelper.writeValue(writer, model, DataProvider.KEY_COMPARATOR);
        }
        return bytes.toByteArray();
    }
}
