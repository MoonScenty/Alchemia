package me.moonscenty.thaumicrekindled.entity;

import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

// original EntityTaintSporeSwarmer: a crust grown into a sac that lets out taint swarms at passers-by
public class TaintSporeSwarmer extends TaintSpore {
    // original's values
    private static final int SWARMS_EVERY = 500;
    private static final double NOTICES = 16.0;
    private static final byte LETS_OUT = 6;

    private int spawnCounter = SWARMS_EVERY;

    public TaintSporeSwarmer(EntityType<? extends TaintSporeSwarmer> type, Level level) {
        super(type, level);
    }

    @Override
    protected int startingSize() {
        return 10;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 75.0)
                .add(Attributes.ATTACK_DAMAGE, 1.0);
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return EntityDimensions.scalable(1.0F, 1.0F);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide) {
            me.moonscenty.thaumicrekindled.client.TaintEffects.sploosh(this, 10);
        }
        return super.hurt(source, amount);
    }

    public int spawnCounter() {
        return spawnCounter;
    }

    @Override
    protected void sporeTick() {
        if (spawnCounter > 0) {
            spawnCounter--;
        }
        if (spawnCounter <= 0 && level().getNearestPlayer(this, NOTICES) != null) {
            spawnCounter = SWARMS_EVERY;
            letOut();
        }
        if (level().isClientSide) {
            me.moonscenty.thaumicrekindled.client.TaintEffects.buzz(this, (SWARMS_EVERY - spawnCounter) / 25, 0.1F, 10.0F,
                    0.0F);
        }
        if (deathTime == 1) {
            letOut();
        }
    }

    @Override
    public void playerTouch(Player player) {
    }

    private void letOut() {
        if (!(level() instanceof ServerLevel level)) {
            return;
        }
        playSound(ModSounds.GORE.get(), 1.0F, 0.9F + random.nextFloat() * 0.1F);
        TaintSwarm swarm = new TaintSwarm(level);
        swarm.moveTo(getX(), getY() + 0.5, getZ(), random.nextFloat() * 360.0F, 0.0F);
        level.addFreshEntity(swarm);
        level.broadcastEntityEvent(this, LETS_OUT);
    }

    @Override
    public void handleEntityEvent(byte event) {
        if (event == LETS_OUT) {
            spawnCounter = SWARMS_EVERY;
            me.moonscenty.thaumicrekindled.client.TaintEffects.sploosh(this, 25);
            me.moonscenty.thaumicrekindled.client.TaintEffects.scatter(this);
        } else {
            super.handleEntityEvent(event);
        }
    }

    @Override
    public float getLightLevelDependentMagicValue() {
        return level().getLightLevelDependentMagicValue(blockPosition());
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ROOTS.get();
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        spawnAtLocation(TaintedMob.gooOrTendril(random, 0.5F), getBbHeight() / 2.0F);
    }
}
