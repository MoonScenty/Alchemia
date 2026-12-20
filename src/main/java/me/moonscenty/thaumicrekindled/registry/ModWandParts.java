package me.moonscenty.thaumicrekindled.registry;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.wand.WandCap;
import me.moonscenty.thaumicrekindled.wand.WandRod;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModWandParts {
    public static final ResourceKey<Registry<WandRod>> RODS_KEY = ResourceKey.createRegistryKey(ThaumicRekindled.id("wand_rod"));
    public static final ResourceKey<Registry<WandCap>> CAPS_KEY = ResourceKey.createRegistryKey(ThaumicRekindled.id("wand_cap"));

    public static final DeferredRegister<WandRod> ROD_ENTRIES = DeferredRegister.create(RODS_KEY, ThaumicRekindled.MODID);
    public static final DeferredRegister<WandCap> CAP_ENTRIES = DeferredRegister.create(CAPS_KEY, ThaumicRekindled.MODID);

    public static final Registry<WandRod> RODS = ROD_ENTRIES.makeRegistry(builder -> builder.sync(true));
    public static final Registry<WandCap> CAPS = CAP_ENTRIES.makeRegistry(builder -> builder.sync(true));

    // --- rods --- original capacities, in whole vis

    public static final DeferredHolder<WandRod, WandRod> WOOD =
            ROD_ENTRIES.register("wood", () -> WandRod.plain(25, 1));
    public static final DeferredHolder<WandRod, WandRod> GREATWOOD =
            ROD_ENTRIES.register("greatwood", () -> WandRod.plain(50, 3));
    public static final DeferredHolder<WandRod, WandRod> SILVERWOOD =
            ROD_ENTRIES.register("silverwood", () -> WandRod.plain(100, 9));

    public static final DeferredHolder<WandRod, WandRod> REED =
            ROD_ENTRIES.register("reed", () -> WandRod.trickling(75, 6, ModAspects.AIR));
    public static final DeferredHolder<WandRod, WandRod> OBSIDIAN =
            ROD_ENTRIES.register("obsidian", () -> WandRod.trickling(75, 6, ModAspects.EARTH));
    public static final DeferredHolder<WandRod, WandRod> BLAZE =
            ROD_ENTRIES.register("blaze", () -> WandRod.trickling(75, 6, ModAspects.FIRE));
    public static final DeferredHolder<WandRod, WandRod> ICE =
            ROD_ENTRIES.register("ice", () -> WandRod.trickling(75, 6, ModAspects.WATER));
    public static final DeferredHolder<WandRod, WandRod> QUARTZ =
            ROD_ENTRIES.register("quartz", () -> WandRod.trickling(75, 6, ModAspects.ORDER));
    public static final DeferredHolder<WandRod, WandRod> BONE =
            ROD_ENTRIES.register("bone", () -> WandRod.trickling(75, 6, ModAspects.ENTROPY));

    public static final DeferredHolder<WandRod, WandRod> GREATWOOD_STAFF =
            ROD_ENTRIES.register("greatwood_staff", () -> WandRod.staff("greatwood", 125, 8));
    public static final DeferredHolder<WandRod, WandRod> SILVERWOOD_STAFF =
            ROD_ENTRIES.register("silverwood_staff", () -> WandRod.staff("silverwood", 250, 24));
    public static final DeferredHolder<WandRod, WandRod> REED_STAFF = ROD_ENTRIES.register("reed_staff",
            () -> WandRod.tricklingStaff("reed", 175, 14, ModAspects.AIR));
    public static final DeferredHolder<WandRod, WandRod> OBSIDIAN_STAFF = ROD_ENTRIES.register("obsidian_staff",
            () -> WandRod.tricklingStaff("obsidian", 175, 14, ModAspects.EARTH));
    public static final DeferredHolder<WandRod, WandRod> BLAZE_STAFF = ROD_ENTRIES.register("blaze_staff",
            () -> WandRod.tricklingStaff("blaze", 175, 14, ModAspects.FIRE));
    public static final DeferredHolder<WandRod, WandRod> ICE_STAFF = ROD_ENTRIES.register("ice_staff",
            () -> WandRod.tricklingStaff("ice", 175, 14, ModAspects.WATER));
    public static final DeferredHolder<WandRod, WandRod> QUARTZ_STAFF = ROD_ENTRIES.register("quartz_staff",
            () -> WandRod.tricklingStaff("quartz", 175, 14, ModAspects.ORDER));
    public static final DeferredHolder<WandRod, WandRod> BONE_STAFF = ROD_ENTRIES.register("bone_staff",
            () -> WandRod.tricklingStaff("bone", 175, 14, ModAspects.ENTROPY));
    public static final DeferredHolder<WandRod, WandRod> PRIMAL_STAFF =
            ROD_ENTRIES.register("primal_staff", () -> WandRod.primalStaff(250, 32));

    // --- caps ---

    public static final DeferredHolder<WandCap, WandCap> IRON =
            CAP_ENTRIES.register("iron", () -> new WandCap(1.1F, 1));
    // original: Order and Entropy at full price
    public static final DeferredHolder<WandCap, WandCap> COPPER =
            CAP_ENTRIES.register("copper", () -> new WandCap(1.1F, 2,
                    java.util.List.of(ModAspects.ORDER.getKey(), ModAspects.ENTROPY.getKey()), 1.0F));
    public static final DeferredHolder<WandCap, WandCap> GOLD =
            CAP_ENTRIES.register("gold", () -> new WandCap(1.0F, 3));
    // original: the four elements at 0.95, Order and Entropy at full price
    public static final DeferredHolder<WandCap, WandCap> SILVER =
            CAP_ENTRIES.register("silver", () -> new WandCap(1.0F, 4,
                    java.util.List.of(ModAspects.AIR.getKey(), ModAspects.EARTH.getKey(), ModAspects.FIRE.getKey(),
                            ModAspects.WATER.getKey()), 0.95F));
    public static final DeferredHolder<WandCap, WandCap> THAUMIUM =
            CAP_ENTRIES.register("thaumium", () -> new WandCap(0.9F, 6));
    public static final DeferredHolder<WandCap, WandCap> VOID =
            CAP_ENTRIES.register("void", () -> new WandCap(0.8F, 9));

    private ModWandParts() {
    }
}
