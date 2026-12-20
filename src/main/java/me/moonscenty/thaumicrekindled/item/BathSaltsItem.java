package me.moonscenty.thaumicrekindled.item;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent;

@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public class BathSaltsItem extends Item {
    // original's value
    private static final int LASTS = 200;

    public BathSaltsItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getEntityLifespan(ItemStack stack, Level level) {
        return LASTS;
    }

    @SubscribeEvent
    public static void onExpire(ItemExpireEvent event) {
        ItemEntity salts = event.getEntity();
        if (!salts.getItem().is(ModItems.BATH_SALTS.get())) {
            return;
        }
        Level level = salts.level();
        BlockPos at = salts.blockPosition();
        if (level.getBlockState(at).is(Blocks.WATER) && level.getFluidState(at).isSource()) {
            level.setBlock(at, ModBlocks.PURIFYING_FLUID.get().defaultBlockState(), Block.UPDATE_ALL);
        }
    }
}
