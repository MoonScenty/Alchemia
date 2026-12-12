package me.moonscenty.alchemia.client;

import me.moonscenty.alchemia.block.entity.ArcanePedestalBlockEntity;
import me.moonscenty.alchemia.block.entity.InfusionMatrixBlockEntity;
import me.moonscenty.alchemia.client.particle.ParticleBudget;
import me.moonscenty.alchemia.registry.ModSounds;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;

public final class InfusionEffects {
    // TilePedestal.receiveClientEvent, BlockStoneDevice.onBlockEventReceived
    private static final int BURST = 0xC000C0;
    private static final int PILLAR = 0xB680FF;

    private InfusionEffects() {
    }

    public static void stand(Level level, BlockPos stand, int id, int data) {
        if (!(level instanceof ClientLevel client)) {
            return;
        }
        double x = stand.getX() + 0.5;
        double y = stand.getY() + 1.5;
        double z = stand.getZ() + 0.5;
        if (id == ArcanePedestalBlockEntity.BURST) {
            for (int i = 0; i < ParticleBudget.scale(5); i++) {
                BlockSparkles.around(client, stand.above(), BURST, 2);
            }
            BlockPos matrix = stand.offset(ArcanePedestalBlockEntity.unpack(data));
            RandomSource random = client.random;
            EldritchEffects.arc(client, matrix.getX() + 0.5, matrix.getY() + 0.5, matrix.getZ() + 0.5, x, y, z,
                    0.3F - random.nextFloat() * 0.1F, 0.0F, 0.3F - random.nextFloat() * 0.1F);
            client.playLocalSound(x, y, z, ModSounds.ZAP.get(), SoundSource.BLOCKS, 0.1F,
                    1.0F + random.nextFloat() * 0.2F, false);
        } else if (id == ArcanePedestalBlockEntity.DONE) {
            for (int i = 0; i < ParticleBudget.scale(10); i++) {
                BlockSparkles.around(client, stand.above(), BlockSparkles.ANY_COLOUR, 2);
            }
        } else if (id == ArcanePedestalBlockEntity.POLLUTED) {
            for (int i = 0; i < Math.min(ParticleBudget.scale(20), data); i++) {
                TaintEffects.pollution(client, stand);
            }
        }
    }

    public static void formed(Level level, BlockPos matrix) {
        if (!(level instanceof ClientLevel client)) {
            return;
        }
        for (Vec3i corner : InfusionMatrixBlockEntity.CORNERS) {
            for (int up = 0; up <= 1; up++) {
                BlockPos at = matrix.offset(corner).above(up);
                BlockSparkles.around(client, at, PILLAR, 2);
                client.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, at,
                        Block.getId(Blocks.STONE_BRICKS.defaultBlockState()));
            }
        }
    }

    public static void crackle(Level level, BlockPos matrix, int instability) {
        RandomSource random = level.random;
        if (!(level instanceof ClientLevel client) || instability <= 0 || random.nextInt(200) > instability) {
            return;
        }
        double x = matrix.getX() + 0.5 + (random.nextFloat() - random.nextFloat()) * 4.0F;
        double z = matrix.getZ() + 0.5 + (random.nextFloat() - random.nextFloat()) * 4.0F;
        int y = matrix.getY() - 2;
        while (!client.isEmptyBlock(BlockPos.containing(x, y, z)) && y < matrix.getY() + 8) {
            y++;
        }
        EldritchEffects.arc(client, matrix.getX() + 0.5, matrix.getY() + 0.5, matrix.getZ() + 0.5, x, y, z,
                0.8F, 0.1F, 1.0F);
    }
}
