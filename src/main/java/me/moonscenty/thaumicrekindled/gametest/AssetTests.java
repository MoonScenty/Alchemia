package me.moonscenty.thaumicrekindled.gametest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAsset;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class AssetTests {
    private static final String TEMPLATE = "empty_32x40x32";

    @GameTest(template = TEMPLATE)
    public static void everyModelTextureHasAPicture(GameTestHelper helper) throws IOException {
        var file = ModList.get().getModFileById(ThaumicRekindled.MODID).getFile();
        Set<String> made = new HashSet<>();
        for (LegacyAsset asset : LegacyAssets.ALL) {
            made.add(asset.target());
        }
        Set<String> missing = new TreeSet<>();
        int checked = 0;
        Path models = file.findResource("assets", ThaumicRekindled.MODID, "models");
        try (Stream<Path> walk = Files.walk(models)) {
            for (Path json : walk.filter(path -> path.toString().endsWith(".json")).toList()) {
                JsonElement root = JsonParser.parseString(Files.readString(json));
                JsonObject textures = root.isJsonObject() ? root.getAsJsonObject().getAsJsonObject("textures") : null;
                if (textures == null) {
                    continue;
                }
                for (var entry : textures.entrySet()) {
                    String value = entry.getValue().getAsString();
                    if (!value.startsWith(ThaumicRekindled.MODID + ":")) {
                        continue;
                    }
                    checked++;
                    String texture = "textures/" + value.substring(ThaumicRekindled.MODID.length() + 1) + ".png";
                    if (!made.contains(texture)
                            && !Files.exists(file.findResource("assets", ThaumicRekindled.MODID, texture))) {
                        missing.add(texture + " (" + models.relativize(json) + ")");
                    }
                }
            }
        }
        helper.assertTrue(checked > 300, "read the models, " + checked + " pictures");
        helper.assertTrue(missing.isEmpty(), "pictures nothing provides: " + missing);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void everySubtitleHasWords(GameTestHelper helper) throws IOException {
        var file = ModList.get().getModFileById(ThaumicRekindled.MODID).getFile();
        JsonObject sounds = JsonParser.parseString(Files.readString(
                file.findResource("assets", ThaumicRekindled.MODID, "sounds.json"))).getAsJsonObject();
        JsonObject words = JsonParser.parseString(Files.readString(
                file.findResource("assets", ThaumicRekindled.MODID, "lang", "en_us.json"))).getAsJsonObject();
        Set<String> missing = new TreeSet<>();
        for (var entry : sounds.entrySet()) {
            JsonElement subtitle = entry.getValue().getAsJsonObject().get("subtitle");
            if (subtitle != null && !words.has(subtitle.getAsString())) {
                missing.add(entry.getKey());
            }
        }
        helper.assertTrue(sounds.size() > 50, "read the sounds, " + sounds.size());
        helper.assertTrue(missing.isEmpty(), "sounds with no subtitle words: " + missing);
        helper.succeed();
    }
}
