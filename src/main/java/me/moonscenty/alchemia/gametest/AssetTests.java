package me.moonscenty.alchemia.gametest;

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

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.client.legacy.LegacyAsset;
import me.moonscenty.alchemia.client.legacy.LegacyAssets;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Alchemia.MODID)
@PrefixGameTestTemplate(false)
public class AssetTests {
    private static final String TEMPLATE = "empty_32x40x32";

    @GameTest(template = TEMPLATE)
    public static void everyModelTextureHasAPicture(GameTestHelper helper) throws IOException {
        var file = ModList.get().getModFileById(Alchemia.MODID).getFile();
        Set<String> made = new HashSet<>();
        for (LegacyAsset asset : LegacyAssets.ALL) {
            made.add(asset.target());
        }
        Set<String> missing = new TreeSet<>();
        int checked = 0;
        Path models = file.findResource("assets", Alchemia.MODID, "models");
        try (Stream<Path> walk = Files.walk(models)) {
            for (Path json : walk.filter(path -> path.toString().endsWith(".json")).toList()) {
                JsonElement root = JsonParser.parseString(Files.readString(json));
                JsonObject textures = root.isJsonObject() ? root.getAsJsonObject().getAsJsonObject("textures") : null;
                if (textures == null) {
                    continue;
                }
                for (var entry : textures.entrySet()) {
                    String value = entry.getValue().getAsString();
                    if (!value.startsWith(Alchemia.MODID + ":")) {
                        continue;
                    }
                    checked++;
                    String texture = "textures/" + value.substring(Alchemia.MODID.length() + 1) + ".png";
                    if (!made.contains(texture)
                            && !Files.exists(file.findResource("assets", Alchemia.MODID, texture))) {
                        missing.add(texture + " (" + models.relativize(json) + ")");
                    }
                }
            }
        }
        helper.assertTrue(checked > 300, "read the models, " + checked + " pictures");
        helper.assertTrue(missing.isEmpty(), "pictures nothing provides: " + missing);
        helper.succeed();
    }
}
