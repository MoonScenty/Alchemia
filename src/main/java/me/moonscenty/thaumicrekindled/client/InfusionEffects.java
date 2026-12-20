package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.block.entity.ArcanePedestalBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.InfusionMatrixBlockEntity;
import me.moonscenty.thaumicrekindled.client.particle.BoreParticle;
import me.moonscenty.thaumicrekindled.client.particle.BoreSparkleParticle;
import me.moonscenty.thaumicrekindled.client.particle.ParticleBudget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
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
            me.moonscenty.thaumicrekindled.client.particle.LightningBolt.nodeBolt(client, matrix.getX() + 0.5,
                    matrix.getY() + 0.5, matrix.getZ() + 0.5, x, y, z);
            client.playLocalSound(x, y, z, ModSounds.ZAP.get(), SoundSource.BLOCKS, 0.1F,
                    1.0F + random.nextFloat() * 0.2F, false);
        } else if (id == ArcanePedestalBlockEntity.DONE) {
            for (int i = 0; i < ParticleBudget.scale(10); i++) {
                BlockSparkles.around(client, stand.above(), BlockSparkles.ANY_COLOUR, 2);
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

    // original doEffects while crafting: runes rising off the central pedestal
    public static void runes(Level level, BlockPos matrix) {
        if (level instanceof ClientLevel client) {
            RandomSource random = client.random;
            EldritchEffects.rune(client, matrix.getX() + 0.5, matrix.getY() - 1.5, matrix.getZ() + 0.5,
                    0.5F + random.nextFloat() * 0.2F, 0.1F, 0.7F + random.nextFloat() * 0.3F, 25, -0.03F);
        }
    }

    // original drawInfusionParticles1-3: what the matrix is eating flies off the stand towards it
    public static void fromStand(Level level, BlockPos matrix, BlockPos stand) {
        if (!(level instanceof ClientLevel client)
                || !(client.getBlockEntity(stand) instanceof ArcanePedestalBlockEntity pedestal)
                || pedestal.held().isEmpty()) {
            return;
        }
        RandomSource random = client.random;
        double tx = matrix.getX() + 0.5;
        double ty = matrix.getY() - 0.5;
        double tz = matrix.getZ() + 0.5;
        ParticleEngine particles = Minecraft.getInstance().particleEngine;
        if (random.nextInt(3) == 0) {
            particles.add(new BoreSparkleParticle(client, stand.getX() + random.nextFloat(),
                    stand.getY() + random.nextFloat() + 1.0F, stand.getZ() + random.nextFloat(), tx, ty, tz,
                    0.4F + random.nextFloat() * 0.2F, 0.2F, 0.6F + random.nextFloat() * 0.3F));
            return;
        }
        ItemStack held = pedestal.held();
        for (int i = 0; i < ParticleBudget.scale(2); i++) {
            BoreParticle crumb;
            if (held.getItem() instanceof BlockItem block) {
                crumb = new BoreParticle(client, stand.getX() + random.nextFloat(),
                        stand.getY() + random.nextFloat() + 1.0F, stand.getZ() + random.nextFloat(), tx, ty, tz,
                        block.getBlock().defaultBlockState(), matrix);
            } else {
                crumb = new BoreParticle(client, stand.getX() + 0.4F + random.nextFloat() * 0.2F,
                        stand.getY() + 1.23F + random.nextFloat() * 0.2F,
                        stand.getZ() + 0.4F + random.nextFloat() * 0.2F, tx, ty, tz, held);
                crumb.setParticleSpeed(random.nextGaussian() * 0.03F, random.nextGaussian() * 0.03F,
                        random.nextGaussian() * 0.03F);
            }
            crumb.faint(0.3F);
            particles.add(crumb);
        }
    }

    // original drawInfusionParticles4: green sparks drawn out of a player paying levels
    public static void fromPlayer(Level level, BlockPos matrix, int entity) {
        if (!(level instanceof ClientLevel client) || client.getEntity(entity) == null) {
            return;
        }
        Entity giving = client.getEntity(entity);
        RandomSource random = client.random;
        for (int i = 0; i < ParticleBudget.scale(2); i++) {
            Minecraft.getInstance().particleEngine.add(new BoreSparkleParticle(client,
                    giving.getX() + (random.nextFloat() - random.nextFloat()) * giving.getBbWidth(),
                    giving.getY() + random.nextFloat() * giving.getBbHeight(),
                    giving.getZ() + (random.nextFloat() - random.nextFloat()) * giving.getBbWidth(),
                    matrix.getX() + 0.5, matrix.getY() - 0.5, matrix.getZ() + 0.5,
                    0.2F, 0.6F + random.nextFloat() * 0.3F, 0.3F));
        }
    }

    public static void crackle(Level level, BlockPos matrix, int instability) {
        RandomSource random = level.random;
        if (!(level instanceof ClientLevel client) || instability <= 0 || random.nextInt(200) > instability) {
            return;
        }
        // original TileInfusionMatrix: a node bolt into the air around it
        me.moonscenty.thaumicrekindled.client.particle.LightningBolt.nodeBolt(client, matrix.getX() + 0.5,
                matrix.getY() + 0.5, matrix.getZ() + 0.5,
                matrix.getX() + 0.5 + (random.nextFloat() - random.nextFloat()) * 2.0F,
                matrix.getY() + 0.5 + (random.nextFloat() - random.nextFloat()) * 2.0F,
                matrix.getZ() + 0.5 + (random.nextFloat() - random.nextFloat()) * 2.0F);
    }
}
