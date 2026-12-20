package me.moonscenty.thaumicrekindled.registry;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.menu.ArcaneWorkbenchMenu;
import me.moonscenty.thaumicrekindled.menu.AlchemicalFurnaceMenu;
import me.moonscenty.thaumicrekindled.menu.FocusPouchMenu;
import me.moonscenty.thaumicrekindled.menu.ResearchTableMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, ThaumicRekindled.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<ResearchTableMenu>> RESEARCH_TABLE =
            MENUS.register("research_table",
                    () -> IMenuTypeExtension.create(ResearchTableMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<me.moonscenty.thaumicrekindled.menu.DeconstructionTableMenu>>
            DECONSTRUCTION_TABLE = MENUS.register("deconstruction_table",
                    () -> IMenuTypeExtension.create(me.moonscenty.thaumicrekindled.menu.DeconstructionTableMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<ArcaneWorkbenchMenu>> ARCANE_WORKBENCH =
            MENUS.register("arcane_workbench",
                    () -> new MenuType<>(ArcaneWorkbenchMenu::new, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<me.moonscenty.thaumicrekindled.menu.PechMenu>> PECH =
            MENUS.register("pech", () -> IMenuTypeExtension.create(me.moonscenty.thaumicrekindled.menu.PechMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<me.moonscenty.thaumicrekindled.menu.GolemMenu>> GOLEM =
            MENUS.register("golem", () -> IMenuTypeExtension.create(me.moonscenty.thaumicrekindled.menu.GolemMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<me.moonscenty.thaumicrekindled.menu.TravelingTrunkMenu>>
            TRAVELING_TRUNK = MENUS.register("traveling_trunk",
                    () -> IMenuTypeExtension.create(me.moonscenty.thaumicrekindled.menu.TravelingTrunkMenu::new));


    public static final DeferredHolder<MenuType<?>, MenuType<me.moonscenty.thaumicrekindled.menu.SpaMenu>> SPA =
            MENUS.register("spa", () -> new MenuType<>(me.moonscenty.thaumicrekindled.menu.SpaMenu::new,
                    FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<me.moonscenty.thaumicrekindled.menu.ThaumatoriumMenu>>
            THAUMATORIUM = MENUS.register("thaumatorium",
                    () -> IMenuTypeExtension.create(me.moonscenty.thaumicrekindled.menu.ThaumatoriumMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<me.moonscenty.thaumicrekindled.menu.ArcaneBoreMenu>>
            ARCANE_BORE = MENUS.register("arcane_bore",
                    () -> IMenuTypeExtension.create(me.moonscenty.thaumicrekindled.menu.ArcaneBoreMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<me.moonscenty.thaumicrekindled.menu.HandMirrorMenu>>
            HAND_MIRROR = MENUS.register("hand_mirror",
                    () -> IMenuTypeExtension.create(me.moonscenty.thaumicrekindled.menu.HandMirrorMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<me.moonscenty.thaumicrekindled.menu.HarnessMenu>>
            HARNESS = MENUS.register("hover_harness",
                    () -> IMenuTypeExtension.create(me.moonscenty.thaumicrekindled.menu.HarnessMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<AlchemicalFurnaceMenu>> ALCHEMICAL_FURNACE =
            MENUS.register("alchemical_furnace",
                    () -> IMenuTypeExtension.create(AlchemicalFurnaceMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<FocusPouchMenu>> FOCUS_POUCH =
            MENUS.register("focus_pouch",
                    () -> IMenuTypeExtension.create(FocusPouchMenu::new));



    public static final DeferredHolder<MenuType<?>, MenuType<me.moonscenty.thaumicrekindled.menu.FocalManipulatorMenu>>
            FOCAL_MANIPULATOR = MENUS.register("focal_manipulator",
                    () -> IMenuTypeExtension.create(me.moonscenty.thaumicrekindled.menu.FocalManipulatorMenu::new));



    private ModMenus() {
    }
}
