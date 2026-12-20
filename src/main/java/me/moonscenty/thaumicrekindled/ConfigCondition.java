package me.moonscenty.thaumicrekindled;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

// original Config.allowMirrors / Config.wardedStone: research and recipes left out when off
public record ConfigCondition(String option) implements ICondition {
    public static final String MIRRORS = "allow_mirrors";
    public static final String WARDED_STONE = "allow_warded_stone";

    public static final MapCodec<ConfigCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.fieldOf("option").forGetter(ConfigCondition::option)).apply(instance, ConfigCondition::new));
    public static final DeferredRegister<MapCodec<? extends ICondition>> CODECS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, ThaumicRekindled.MODID);

    static {
        CODECS.register("config", () -> CODEC);
    }

    @Override
    public boolean test(IContext context) {
        return switch (option) {
            case MIRRORS -> ThaumicRekindledConfig.ALLOW_MIRRORS.get();
            case WARDED_STONE -> ThaumicRekindledConfig.ALLOW_WARDED_STONE.get();
            default -> false;
        };
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
