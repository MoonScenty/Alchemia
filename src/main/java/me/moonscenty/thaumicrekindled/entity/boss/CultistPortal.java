package me.moonscenty.thaumicrekindled.entity.boss;

import me.moonscenty.thaumicrekindled.block.BannerBlockEntity;
import me.moonscenty.thaumicrekindled.block.LootBlock;
import me.moonscenty.thaumicrekindled.entity.cult.Cultist;
import me.moonscenty.thaumicrekindled.entity.cult.CultistCleric;
import me.moonscenty.thaumicrekindled.entity.cult.CultistKnight;
import me.moonscenty.thaumicrekindled.network.BlockArc;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// original EntityCultistPortal
public class CultistPortal extends Monster {
    private static final double WAKES_WITHIN = 48.0;
    private static final int PRAETOR = 12;
    private static final byte PULSES = 16;

    private int stage;
    private int stageCounter = 200;
    // client-side, for rendering
    public int pulse;
    private final ServerBossEvent bar = new ServerBossEvent(net.minecraft.network.chat.Component.empty(),
            BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);

    public CultistPortal(EntityType<? extends CultistPortal> type, Level level) {
        super(type, level);
        xpReward = 30;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 500.0)
                .add(Attributes.ARMOR, 5.0)
                .add(Attributes.ATTACK_DAMAGE, 0.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (pulse > 0) {
            pulse--;
        }
        if (level() instanceof ServerLevel served) {
            think(served);
        }
    }

    private void think(ServerLevel level) {
        if (stageCounter > 0) {
            stageCounter--;
            if (stageCounter == 160 && stage == 0) {
                level.broadcastEntityEvent(this, PULSES);
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    BlockPos at = new BlockPos((int) getX() - side.getStepX() * 6, (int) getY(),
                            (int) getZ() + side.getStepZ() * 6);
                    level.setBlock(at, ModBlocks.BANNER.get().defaultBlockState(), Block.UPDATE_ALL);
                    if (level.getBlockEntity(at) instanceof BannerBlockEntity banner) {
                        banner.hang(switch (side) {
                            case NORTH -> 8;
                            case WEST -> 12;
                            case EAST -> 4;
                            default -> 0;
                        }, false);
                        BlockArc.send(level, at, this, 0.5F + random.nextFloat() * 0.2F, 0.0F, 0.0F);
                        playSound(ModSounds.WAND_FAIL.get(), 1.0F, 1.0F);
                    }
                }
            }
            if (stageCounter > 20 && stageCounter < 150 && stage == 0 && stageCounter % 13 == 0) {
                int i = (int) getX() + random.nextInt(5) - random.nextInt(5);
                int k = (int) getZ() + random.nextInt(5) - random.nextInt(5);
                BlockPos at = new BlockPos(i, (int) getY(), k);
                if (i != (int) getX() && k != (int) getZ() && level.isEmptyBlock(at)) {
                    level.broadcastEntityEvent(this, PULSES);
                    float roll = level.random.nextFloat();
                    int rarity = roll < 0.05F ? 2 : roll < 0.2F ? 1 : 0;
                    level.setBlock(at, ModBlocks.LOOT_CRATE.get().defaultBlockState()
                            .setValue(LootBlock.RARITY, rarity), Block.UPDATE_ALL);
                    BlockArc.send(level, at, this, 0.5F + random.nextFloat() * 0.2F, 0.0F, 0.0F);
                    playSound(ModSounds.WAND_FAIL.get(), 1.0F, 1.0F);
                }
            }
        } else if (level.getNearestPlayer(this, WAKES_WITHIN) != null) {
            level.broadcastEntityEvent(this, PULSES);
            if (stage < 5) {
                stageCounter = 15 + random.nextInt(10 - stage) - stage;
                letThrough(level);
            } else if (stage == PRAETOR) {
                stageCounter = 50 + timing() * 2 + random.nextInt(50);
                praetor(level);
            } else {
                int timing = timing();
                stageCounter = timing + random.nextInt(5 + timing / 3);
                letThrough(level);
            }
            stage++;
        } else {
            stageCounter = 30 + random.nextInt(30);
        }
        if (stage < PRAETOR) {
            heal(1.0F);
        }
        bar.setProgress(getHealth() / getMaxHealth());
    }

    private int timing() {
        return level().getEntitiesOfClass(Cultist.class, new AABB(blockPosition()).inflate(32.0)).size() * 20;
    }

    private void letThrough(ServerLevel level) {
        bringThrough(level, newCultist(level));
        if (stage > PRAETOR) {
            hurt(damageSources().fellOutOfWorld(), 5 + random.nextInt(5));
        }
    }

    private void praetor(ServerLevel level) {
        CultistLeader leader = ModEntities.CULTIST_LEADER.get().create(level);
        if (leader != null) {
            bringThrough(level, leader);
        }
    }


    // two knights to each cleric
    private Cultist newCultist(ServerLevel level) {
        return random.nextFloat() > 0.33F ? new CultistKnight(level) : new CultistCleric(level);
    }

    private void bringThrough(ServerLevel level, Mob arrival) {
        arrival.moveTo(getX() + random.nextFloat() - random.nextFloat(), getY() + 0.25,
                getZ() + random.nextFloat() - random.nextFloat(), random.nextFloat() * 360.0F, 0.0F);
        arrival.finalizeSpawn(level, level.getCurrentDifficultyAt(arrival.blockPosition()), MobSpawnType.MOB_SUMMONED,
                null);
        arrival.restrictTo(blockPosition(), 32);
        level.addFreshEntity(arrival);
        arrival.spawnAnim();
        arrival.playSound(ModSounds.WAND_FAIL.get(), 1.0F, 1.0F);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == PULSES) {
            pulse = 10;
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public void playerTouch(Player player) {
        if (distanceToSqr(player) < 3.0 && player.hurt(damageSources().indirectMagic(this, this), 8.0F)) {
            playSound(ModSounds.ZAP.get(), 1.0F, (random.nextFloat() - random.nextFloat()) * 0.1F + 1.0F);
        }
    }

    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide) {
            level().explode(this, getX(), getY(), getZ(), 2.0F, false, Level.ExplosionInteraction.NONE);
        }
        super.die(source);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        ThaumcraftBoss.dropPearl(this);
    }

    @Override
    public void move(MoverType type, Vec3 by) {
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return false;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void aiStep() {
    }

    @Override
    protected void doPush(Entity entity) {
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public float getLightLevelDependentMagicValue() {
        return 1.0F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.MONOLITH.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 540;
    }

    @Override
    protected float getSoundVolume() {
        return 0.75F;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ZAP.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SHOCK.get();
    }

    @Override
    public boolean checkSpawnRules(net.minecraft.world.level.LevelAccessor level, MobSpawnType reason) {
        return level.getDifficulty() != Difficulty.PEACEFUL;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bar.setName(getDisplayName());
        bar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bar.removePlayer(player);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("stage", stage);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        stage = tag.getInt("stage");
    }
}
