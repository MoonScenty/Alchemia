package me.moonscenty.thaumicrekindled.worldgen;

import java.util.function.Supplier;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.ThaumicRekindledConfig;
import me.moonscenty.thaumicrekindled.registry.ModFeatures;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

// original Config World_Generation: each kind of generation can be turned off
public class WorldgenSwitch extends PlacementFilter {
    public enum Setting implements StringRepresentable {
        AURA_NODES("aura_nodes", () -> ThaumicRekindledConfig.GENERATE_AURA_NODES.get(),
                () -> ThaumicRekindledConfig.REGEN_AURA_NODES.get()),
        STRUCTURES("structures", () -> ThaumicRekindledConfig.GENERATE_STRUCTURES.get(),
                () -> ThaumicRekindledConfig.REGEN_STRUCTURES.get()),
        CINNABAR_ORE("cinnabar_ore", () -> ThaumicRekindledConfig.GENERATE_CINNABAR_ORE.get(),
                () -> ThaumicRekindledConfig.REGEN_CINNABAR_ORE.get()),
        AMBER_ORE("amber_ore", () -> ThaumicRekindledConfig.GENERATE_AMBER_ORE.get(),
                () -> ThaumicRekindledConfig.REGEN_AMBER_ORE.get()),
        INFUSED_STONE("infused_stone", () -> ThaumicRekindledConfig.GENERATE_INFUSED_STONE.get(),
                () -> ThaumicRekindledConfig.REGEN_INFUSED_STONE.get()),
        TREES("trees", () -> ThaumicRekindledConfig.GENERATE_TREES.get(), () -> ThaumicRekindledConfig.REGEN_TREES.get());

        private final String name;
        private final Supplier<Boolean> value;
        private final Supplier<Boolean> regen;

        Setting(String name, Supplier<Boolean> value, Supplier<Boolean> regen) {
            this.name = name;
            this.value = value;
            this.regen = regen;
        }

        // original: genX && (newGen || regenX)
        public boolean on() {
            return value.get() && (!regenerating() || regen.get());
        }

        public boolean regen() {
            return regen.get();
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public static final MapCodec<WorldgenSwitch> CODEC = StringRepresentable.fromEnum(Setting::values)
            .fieldOf("setting").xmap(WorldgenSwitch::new, filter -> filter.setting);

    private static final ThreadLocal<Boolean> REGENERATING = ThreadLocal.withInitial(() -> false);

    private final Setting setting;

    // true while old land is gone over again, on the thread doing it
    public static boolean regenerating() {
        return REGENERATING.get();
    }

    static void regenerating(boolean on) {
        REGENERATING.set(on);
    }

    public WorldgenSwitch(Setting setting) {
        this.setting = setting;
    }

    @Override
    protected boolean shouldPlace(PlacementContext context, RandomSource random, net.minecraft.core.BlockPos pos) {
        return setting.on();
    }

    @Override
    public PlacementModifierType<?> type() {
        return ModFeatures.WORLDGEN_SWITCH.get();
    }
}
