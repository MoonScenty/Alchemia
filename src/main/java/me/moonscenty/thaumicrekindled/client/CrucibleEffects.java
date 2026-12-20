package me.moonscenty.thaumicrekindled.client;

import java.util.List;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.block.entity.CrucibleBlockEntity;
import me.moonscenty.thaumicrekindled.client.particle.BubbleParticle;
import me.moonscenty.thaumicrekindled.client.particle.ParticleBudget;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class CrucibleEffects {
    private static final int BUBBLE_ODDS = 6;
    private static final int WHITE = 0xFFFFFF;
    private static final int FROTH = 0x7F7FB2;

    private CrucibleEffects() {
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CrucibleBlockEntity crucible) {
        if (!(level instanceof ClientLevel client) || crucible.water() <= 0) {
            return;
        }
        RandomSource random = level.random;
        double top = pos.getY() + crucible.surface();
        if (crucible.working()) {
            add(new BubbleParticle(client, pos.getX() + 0.2 + random.nextFloat() * 0.6, top,
                    pos.getZ() + 0.2 + random.nextFloat() * 0.6, FROTH, -4, 0.0, BubbleParticle.Kind.FROTH));
            // original drawEffects: spills once past the brim, not at it
            if (crucible.dissolved().total() > CrucibleBlockEntity.CAPACITY) {
                for (int i = 0; i < 2; i++) {
                    rimFroth(client, pos.getX(), pos.getZ() + random.nextFloat(), pos.getY() + 1);
                    rimFroth(client, pos.getX() + 1, pos.getZ() + random.nextFloat(), pos.getY() + 1);
                    rimFroth(client, pos.getX() + random.nextFloat(), pos.getZ(), pos.getY() + 1);
                    rimFroth(client, pos.getX() + random.nextFloat(), pos.getZ() + 1, pos.getY() + 1);
                }
            }
        }
        List<Holder<Aspect>> held = crucible.dissolved().sortedByAmount();
        if (random.nextInt(BUBBLE_ODDS) == 0 && !held.isEmpty()) {
            int colour = held.get(random.nextInt(held.size())).value().color();
            int across = 5 + random.nextInt(22);
            int down = 5 + random.nextInt(22);
            add(new BubbleParticle(client, pos.getX() + across / 32.0 + 1 / 64.0, top + 0.05,
                    pos.getZ() + down / 32.0 + 1 / 64.0, colour, 1, 0.002, BubbleParticle.Kind.BUBBLE));
        }
    }

    private static void rimFroth(ClientLevel level, double x, double z, double y) {
        add(new BubbleParticle(level, x, y, z, FROTH, -4, 0.0, BubbleParticle.Kind.FROTH_DOWN));
    }

    public static void boil(Level level, BlockPos pos, CrucibleBlockEntity crucible, int strength) {
        if (!(level instanceof ClientLevel client)) {
            return;
        }
        RandomSource random = level.random;
        client.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, ModSounds.SPILL.get(),
                SoundSource.BLOCKS, 0.2F, 1.0F, false);
        List<Holder<Aspect>> held = crucible.dissolved().sortedByAmount();
        double top = pos.getY() + 0.1 + crucible.surface();
        for (int call = 0; call < 10; call++) {
            for (int i = 0; i < ParticleBudget.scale(1); i++) {
                int colour = held.isEmpty() ? WHITE : held.get(random.nextInt(held.size())).value().color();
                add(new BubbleParticle(client, pos.getX() + 0.2 + random.nextFloat() * 0.6, top,
                        pos.getZ() + 0.2 + random.nextFloat() * 0.6, colour, 3, 0.003 * strength,
                        BubbleParticle.Kind.BUBBLE));
            }
        }
    }

    public static void formed(Level level, BlockPos pos) {
        if (level instanceof ClientLevel client) {
            BlockSparkles.around(client, pos, BlockSparkles.ANY_COLOUR, 5);
        }
    }

    private static void add(Particle particle) {
        Minecraft.getInstance().particleEngine.add(particle);
    }
}
