package me.moonscenty.thaumicrekindled.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import me.moonscenty.thaumicrekindled.client.particle.CrumbParticle;
import me.moonscenty.thaumicrekindled.client.particle.SwarmParticle;
import me.moonscenty.thaumicrekindled.entity.TaintSwarm;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class TaintEffects {
    private static final int FLIES = 25;
    private static final Map<Entity, List<SwarmParticle>> SWARMS = new WeakHashMap<>();

    private TaintEffects() {
    }

    public static void swarm(TaintSwarm swarm) {
        buzz(swarm, FLIES, 0.22F, 15.0F, 0.08F);
    }

    // original swarmParticleFX: one more fly while there are fewer than wanted
    public static void buzz(Entity around, int wanted, float speed, float turns, float lifts) {
        if (!(around.level() instanceof ClientLevel level)) {
            return;
        }
        List<SwarmParticle> flies = SWARMS.computeIfAbsent(around, key -> new ArrayList<>());
        flies.removeIf(fly -> !fly.isAlive());
        if (flies.size() < wanted) {
            RandomSource random = around.getRandom();
            SwarmParticle fly = new SwarmParticle(level,
                    around.getX() + (random.nextFloat() - random.nextFloat()) * 2.0F,
                    around.getY() + (random.nextFloat() - random.nextFloat()) * 2.0F,
                    around.getZ() + (random.nextFloat() - random.nextFloat()) * 2.0F, around,
                    0.8F + random.nextFloat() * 0.2F, random.nextFloat() * 0.4F, 1.0F - random.nextFloat() * 0.2F,
                    speed, turns, lifts);
            Minecraft.getInstance().particleEngine.add(fly);
            flies.add(fly);
        }
    }

    public static void scatter(Entity around) {
        List<SwarmParticle> flies = SWARMS.remove(around);
        if (flies != null) {
            flies.forEach(SwarmParticle::remove);
        }
    }

    // original taintLandFX, ten at a time
    public static void landing(net.minecraft.world.level.Level world, double x, double y, double z) {
        if (!(world instanceof ClientLevel level)) {
            return;
        }
        RandomSource random = level.random;
        for (int i = 0; i < 10; i++) {
            float angle = random.nextFloat() * Mth.TWO_PI;
            float out = random.nextFloat() * 0.5F + 0.5F;
            Minecraft.getInstance().particleEngine.add(new CrumbParticle(level, x + Mth.sin(angle) * out, y,
                    z + Mth.cos(angle) * out, new ItemStack(Items.SLIME_BALL), 0.1F, 0.0F, 0.1F, 0.4F,
                    (int) (66.0F / (random.nextFloat() * 0.9F + 0.1F))));
        }
    }

    // original dropletFX(0.3, 0.1, 0.8)
    public static void drip(ClientLevel level, BlockPos pos) {
        Minecraft.getInstance().particleEngine.add(new me.moonscenty.thaumicrekindled.client.particle.DropParticle(level,
                pos.getX() + 0.1F + level.random.nextFloat() * 0.8F, pos.getY(),
                pos.getZ() + 0.1F + level.random.nextFloat() * 0.8F, 0.3F, 0.1F, 0.8F));
    }

    public static void sploosh(Entity creature) {
        sploosh(creature, 10);
    }

    public static void sploosh(Entity creature, int gobbets) {
        if (!(creature.level() instanceof ClientLevel level)) {
            return;
        }
        RandomSource random = creature.getRandom();
        for (int gobbet = 0; gobbet < gobbets; gobbet++) {
            float angle = random.nextFloat() * Mth.TWO_PI;
            float out = random.nextFloat() * 0.5F + 0.5F;
            boolean dark = random.nextBoolean();
            Minecraft.getInstance().particleEngine.add(new CrumbParticle(level,
                    creature.getX() + Mth.sin(angle) * out,
                    creature.getY() + random.nextFloat() * creature.getBbHeight(),
                    creature.getZ() + Mth.cos(angle) * out, new ItemStack(Items.SLIME_BALL), dark ? 0.3F : 0.6F, 0.0F,
                    0.3F, dark ? 0.6F : 0.4F, (int) (66.0F / (random.nextFloat() * 0.9F + 0.1F))));
        }
    }

    public static void taintsplosion(Entity creeper) {
        if (!(creeper.level() instanceof ClientLevel level)) {
            return;
        }
        RandomSource random = creeper.getRandom();
        for (int gobbet = 0; gobbet < me.moonscenty.thaumicrekindled.client.particle.ParticleBudget.scale(100); gobbet++) {
            double x = random.nextDouble() * 2.0 - 1.0;
            double y = random.nextDouble() * 2.0 - 1.0;
            double z = random.nextDouble() * 2.0 - 1.0;
            double length = Math.sqrt(x * x + y * y + z * z);
            double speed = (random.nextDouble() + random.nextDouble() + 1.0) * 0.15 * 0.964;
            boolean dark = random.nextBoolean();
            Minecraft.getInstance().particleEngine.add(new CrumbParticle(level, creeper.getX(),
                    creeper.getY() + random.nextFloat() * creeper.getBbHeight(), creeper.getZ(),
                    new ItemStack(Items.SLIME_BALL), dark ? 0.3F : 0.6F, 0.0F, 0.3F, dark ? 0.6F : 0.4F,
                    (int) (66.0F / (random.nextFloat() * 0.9F + 0.1F)))
                    .moving(x / length * speed, y / length * speed + 0.1, z / length * speed));
        }
    }

    public static void slimeSplash(Entity slime, int size, int count) {
        if (!(slime.level() instanceof ClientLevel level)) {
            return;
        }
        RandomSource random = slime.getRandom();
        for (int drop = 0; drop < count; drop++) {
            float angle = random.nextFloat() * Mth.TWO_PI;
            float out = random.nextFloat() * 0.5F + 0.5F;
            Minecraft.getInstance().particleEngine.add(new CrumbParticle(level,
                    slime.getX() + Mth.sin(angle) * size * 0.5F * out,
                    (slime.getBoundingBox().minY + slime.getBoundingBox().maxY) / 2.0,
                    slime.getZ() + Mth.cos(angle) * size * 0.5F * out, new ItemStack(Items.SLIME_BALL), 0.7F, 0.0F,
                    1.0F, 0.4F, (int) (66.0F / (random.nextFloat() * 0.9F + 0.1F))));
        }
    }

    public static void arise(Entity tentacle) {
        if (!(tentacle.level() instanceof ClientLevel level)) {
            return;
        }
        RandomSource random = tentacle.getRandom();
        float height = tentacle.getBbHeight();
        BlockPos under = tentacle.blockPosition().below();
        var ground = level.getBlockState(under);
        for (int bit = 0; bit < 2.0F * height; bit++) {
            float angle = random.nextFloat() * Mth.PI * height;
            float out = random.nextFloat() * 0.5F + 0.5F;
            Minecraft.getInstance().particleEngine.add(new CrumbParticle(level,
                    tentacle.getX() + Mth.sin(angle) * height * 0.25F * out, tentacle.getY(),
                    tentacle.getZ() + Mth.cos(angle) * height * 0.25F * out, new ItemStack(Items.SLIME_BALL),
                    0.4F, 0.0F, 0.4F, 0.5F, (int) (66.0F / (random.nextFloat() * 0.9F + 0.1F))));
            if (!ground.isAir()) {
                angle = random.nextFloat() * Mth.PI * height;
                out = random.nextFloat() * 0.5F + 0.5F;
                level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, ground),
                        tentacle.getX() + Mth.sin(angle) * height * 0.25F * out, tentacle.getY(),
                        tentacle.getZ() + Mth.cos(angle) * height * 0.25F * out, 0.0, 0.0, 0.0);
            }
        }
    }
}
