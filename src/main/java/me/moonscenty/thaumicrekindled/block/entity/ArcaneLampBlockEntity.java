package me.moonscenty.thaumicrekindled.block.entity;

import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

public class ArcaneLampBlockEntity extends BlockEntity {
    // original TileArcaneLamp: one try a tick, always on, where the light is under 9
    private static final int REACHES = 15;
    private static final int DARKER_THAN = 9;
    private static final int ABOVE_GROUND = 4;
    private static final int OFF_THE_BOTTOM = 5;

    public ArcaneLampBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ARCANE_LAMP.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ArcaneLampBlockEntity lamp) {
        if (level.isClientSide) {
            return;
        }
        BlockPos spot = pos.offset(spread(level), spread(level), spread(level));
        int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, spot.getX(), spot.getZ());
        if (spot.getY() > ground + ABOVE_GROUND) {
            spot = new BlockPos(spot.getX(), ground + ABOVE_GROUND, spot.getZ());
        }
        if (spot.getY() < level.getMinBuildHeight() + OFF_THE_BOTTOM) {
            spot = new BlockPos(spot.getX(), level.getMinBuildHeight() + OFF_THE_BOTTOM, spot.getZ());
        }
        light(level, spot);
    }

    public static void light(Level level, BlockPos spot) {
        if (level.isEmptyBlock(spot) && !level.getBlockState(spot).is(ModBlocks.LAMP_LIGHT.get())
                && level.getMaxLocalRawBrightness(spot) < DARKER_THAN) {
            level.setBlock(spot, ModBlocks.LAMP_LIGHT.get().defaultBlockState(), 3);
        }
    }

    // difference of two rolls, biased toward the lamp (original)
    private static int spread(Level level) {
        return level.random.nextInt(16) - level.random.nextInt(16);
    }

    public void takeBackLights() {
        if (level == null || level.isClientSide) {
            return;
        }
        for (BlockPos at : BlockPos.betweenClosed(worldPosition.offset(-REACHES, -REACHES, -REACHES),
                worldPosition.offset(REACHES, REACHES, REACHES))) {
            if (level.getBlockState(at).is(ModBlocks.LAMP_LIGHT.get())) {
                level.removeBlock(at, false);
            }
        }
    }
}
