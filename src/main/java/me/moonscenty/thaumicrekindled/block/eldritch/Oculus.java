package me.moonscenty.thaumicrekindled.block.eldritch;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import me.moonscenty.thaumicrekindled.item.VisHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class Oculus {
    public static final ResourceLocation RESEARCH = ThaumicRekindled.id("oculus");
    // original WandManager.createOculus
    private static final int EACH = 100;

    private Oculus() {
    }

    public static boolean open(Level level, BlockPos pos, Player player, ItemStack wand) {
        if (!(level.getBlockEntity(pos) instanceof EldritchAltarBlockEntity altar)
                || altar.eyes() < EldritchAltarBlockEntity.MOST_EYES || altar.isOpen()
                || !PlayerKnowledge.of(player).hasResearch(RESEARCH)
                || !(level.getBlockEntity(pos.above()) instanceof me.moonscenty.thaumicrekindled.aura.node.AuraNodeBlockEntity node)
                || node.type() != me.moonscenty.thaumicrekindled.aura.node.NodeType.DARK) {
            return false;
        }
        if (!VisHolder.pay(wand, AspectList.eachPrimal(EACH), player, VisHolder.Spending.CRAFTING)) {
            return false;
        }
        if (!level.isClientSide) {
            altar.setOpen(true);
            // the sinister node over the altar gives way to the portal
            level.setBlockAndUpdate(pos.above(), ModBlocks.ELDRITCH_PORTAL.get().defaultBlockState());
            if (level.getBlockEntity(pos.above()) instanceof EldritchPortalBlockEntity portal) {
                portal.open();
            }
            level.playSound(null, pos, ModSounds.WAND.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return true;
    }
}
