package me.moonscenty.alchemia.client;

import me.moonscenty.alchemia.aura.node.AuraNodeBlockEntity;
import me.moonscenty.alchemia.aura.node.NodeBehaviour;
import me.moonscenty.alchemia.aura.node.NodeType;
import me.moonscenty.alchemia.client.particle.BoreParticle;
import me.moonscenty.alchemia.client.particle.GenericParticle;
import me.moonscenty.alchemia.client.particle.LegacySheet;
import me.moonscenty.alchemia.client.particle.ParticleBudget;
import me.moonscenty.alchemia.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;

public final class NodeEffects {
    // original BlockAiry addDestroyEffects / addHitEffects
    public static final IClientBlockExtensions BLOCK = new IClientBlockExtensions() {
        @Override
        public boolean addDestroyEffects(BlockState state, Level level, BlockPos pos, ParticleEngine manager) {
            if (level instanceof ClientLevel client) {
                burst(client, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1.0F);
                client.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        ModSounds.CRAFT_FAIL.get(), SoundSource.BLOCKS, 1.0F, 1.0F, false);
            }
            return true;
        }

        @Override
        public boolean addHitEffects(BlockState state, Level level, HitResult target, ParticleEngine manager) {
            if (level instanceof ClientLevel client && target instanceof BlockHitResult hit
                    && level.random.nextBoolean()) {
                sparkle(client, hit.getBlockPos());
            }
            return true;
        }
    };

    private NodeEffects() {
    }

    // original handleHungryNodeFirst, client half
    public static void tick(Level level, BlockPos pos, AuraNodeBlockEntity node) {
        if (node.type() != NodeType.HUNGRY || !(level instanceof ClientLevel client)) {
            return;
        }
        for (int i = 0; i < ParticleBudget.scale(1); i++) {
            BlockPos hit = NodeBehaviour.hungryTarget(level, pos, level.random);
            if (hit == null) {
                continue;
            }
            BlockState state = level.getBlockState(hit);
            if (!state.isAir()) {
                RandomSource random = level.random;
                Minecraft.getInstance().particleEngine.add(new BoreParticle(client,
                        hit.getX() + random.nextFloat(), hit.getY() + random.nextFloat(),
                        hit.getZ() + random.nextFloat(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        state, hit));
            }
        }
    }

    // original PacketFXBlockZap
    public static void zap(BlockPos from, BlockPos to) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        me.moonscenty.alchemia.client.particle.LightningBolt.nodeBolt(level, from.getX() + 0.5, from.getY() + 0.5,
                from.getZ() + 0.5, to.getX() + 0.5, to.getY() + 0.5, to.getZ() + 0.5);
        level.playLocalSound(from.getX() + 0.5, from.getY() + 0.5, from.getZ() + 0.5, ModSounds.ZAP.get(),
                SoundSource.BLOCKS, 0.1F, 1.0F + level.random.nextFloat() * 0.2F, false);
    }

    // original FXBurst: the last strip of nodes.png, played once
    public static void burst(ClientLevel level, double x, double y, double z, float size) {
        float scale = (level.random.nextFloat() * 0.5F + 0.5F) * 2.0F * size * 10.0F;
        Minecraft.getInstance().particleEngine.add(new GenericParticle(level, x, y, z, 0.0, 0.0, 0.0,
                LegacySheet.NODES, 32)
                .lasts(31)
                .cells(31 * 32, 32, 1)
                .loops()
                .size(scale, scale));
    }

    // original UtilsFX.infusedStoneSparkle with metadata 0: FXSparkle colour type 0
    private static void sparkle(ClientLevel level, BlockPos pos) {
        RandomSource random = level.random;
        for (int i = 0; i < ParticleBudget.scale(3); i++) {
            int every = 3 + random.nextInt(3);
            float scale = (random.nextFloat() * 0.5F + 0.5F) * 2.0F * 1.75F;
            Minecraft.getInstance().particleEngine.add(new GenericParticle(level, pos.getX() + random.nextFloat(),
                    pos.getY() + random.nextFloat(), pos.getZ() + random.nextFloat(), 0.0, 0.0, 0.0,
                    LegacySheet.GLOW, 16)
                    .lasts(3 * every)
                    .colour(0.75F + random.nextFloat() * 0.25F, 0.25F + random.nextFloat() * 0.25F,
                            0.75F + random.nextFloat() * 0.25F)
                    .cells(64, 4, every)
                    .loops()
                    .slows(0.908)
                    .falls(0.1F)
                    .size(scale, scale / (3 * every)));
        }
    }
}
