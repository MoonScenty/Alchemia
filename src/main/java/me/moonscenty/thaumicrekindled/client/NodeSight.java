package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.item.FortressArmorItem;
import me.moonscenty.thaumicrekindled.item.HelmFitting;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModTags;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class NodeSight {
    private NodeSight() {
    }

    // original IRevealer: only the helm slot counts
    static boolean wearsLenses(Player player) {
        return reveals(player.getItemBySlot(EquipmentSlot.HEAD));
    }

    private static boolean reveals(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        // a tag can't cover the helm: it depends on what was worked into it
        return stack.is(ModTags.Items.REVEALS)
                || FortressArmorItem.fitting(stack).map(HelmFitting::reveals).orElse(false);
    }

    static boolean holdingThaumometer(Player player) {
        return player.getMainHandItem().is(ModItems.THAUMOMETER.get())
                || player.getOffhandItem().is(ModItems.THAUMOMETER.get());
    }

    // original UtilsFX.isVisibleTo; its fov setting ran 0..1 over 70..110 degrees
    static boolean visibleTo(float fov, Entity viewer, BlockPos pos) {
        double dx = pos.getX() + 0.5 - viewer.getX();
        double dy = pos.getY() + 0.5 - viewer.getEyeY();
        double dz = pos.getZ() + 0.5 - viewer.getZ();
        if (viewer.distanceToSqr(pos.getX(), pos.getY(), pos.getZ()) < 4.0) {
            return true;
        }
        Minecraft client = Minecraft.getInstance();
        double cone = fov + (client.options.fov().get() - 70) / 40.0F / 2.0F;
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double reach = Math.sqrt(viewer.distanceToSqr(pos.getX(), pos.getY(), pos.getZ()));
        if (reach >= 400.0) {
            return false;
        }
        if (!client.options.getCameraType().isFirstPerson()) {
            return true;
        }
        var look = viewer.getLookAngle();
        double dot = (dx * look.x + dy * look.y + dz * look.z) / length;
        return Math.acos(Mth.clamp(dot, -1.0, 1.0)) < cone;
    }
}
