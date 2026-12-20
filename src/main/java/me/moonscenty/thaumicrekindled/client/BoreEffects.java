package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.client.particle.BoreParticle;
import me.moonscenty.thaumicrekindled.client.particle.BoreSparkleParticle;
import me.moonscenty.thaumicrekindled.client.particle.ParticleBudget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

// original ClientProxy.boreDigFx
public final class BoreEffects {
    private static final int BITS = 10;

    private BoreEffects() {
    }

    public static void dug(BlockPos front, BlockPos at, int stateId) {
        if (!(Minecraft.getInstance().level instanceof ClientLevel level)) {
            return;
        }
        BlockState state = Block.stateById(stateId);
        SoundType sound = state.getSoundType();
        level.playLocalSound(at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, sound.getBreakSound(),
                SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F, false);
        for (int i = 0; i < ParticleBudget.scale(BITS); i++) {
            bit(level, at, front, state);
        }
    }

    public static void bit(net.minecraft.world.level.Level world, BlockPos at, BlockPos front, BlockState state) {
        if (!(world instanceof ClientLevel level)) {
            return;
        }
        RandomSource random = level.random;
        double x = at.getX() + random.nextFloat();
        double y = at.getY() + random.nextFloat();
        double z = at.getZ() + random.nextFloat();
        double tx = front.getX() + 0.5;
        double ty = front.getY() + 0.5;
        double tz = front.getZ() + 0.5;
        if (random.nextInt(10) == 0) {
            Minecraft.getInstance().particleEngine.add(new BoreSparkleParticle(level, x, y, z, tx, ty, tz,
                    0.2F, 0.6F + random.nextFloat() * 0.3F, 0.2F));
        } else {
            Minecraft.getInstance().particleEngine.add(new BoreParticle(level, x, y, z, tx, ty, tz, state, at));
        }
    }
}
