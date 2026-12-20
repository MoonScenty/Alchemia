package me.moonscenty.thaumicrekindled.entity;

import me.moonscenty.thaumicrekindled.registry.ModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

// original EntityTaintSpider: a small spider that hunts players in any light
public class TaintCrawler extends Spider implements TaintedMob {
    // original's values
    private static final double LIVES = 5.0;
    private static final double BITES = 2.0;
    private static final double HUNTS = 12.0;

    public TaintCrawler(EntityType<? extends TaintCrawler> type, Level level) {
        super(type, level);
        xpReward = 2;
    }

    public TaintCrawler(Level level) {
        this(ModEntities.TAINT_CRAWLER.get(), level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Spider.createAttributes()
                .add(Attributes.MAX_HEALTH, LIVES)
                .add(Attributes.ATTACK_DAMAGE, BITES)
                .add(Attributes.FOLLOW_RANGE, HUNTS);
    }

    // the spider's own goals, but its quarry is any player near, dark or not
    @Override
    protected void registerGoals() {
        super.registerGoals();
        targetSelector.removeAllGoals(goal -> true);
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return !TaintedMob.allied(target) && super.canAttack(target);
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        return TaintedMob.allied(other) || super.isAlliedTo(other);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (random.nextInt(6) == 0) {
            spawnAtLocation(TaintedMob.gooOrTendril(random, 0.5F), getBbHeight() / 2.0F);
        }
    }

    @Override
    public float getVoicePitch() {
        return 0.7F;
    }

    public static boolean spawnAt(ServerLevel level, double x, double y, double z) {
        TaintCrawler crawler = new TaintCrawler(level);
        crawler.moveTo(x, y, z, level.random.nextInt(360), 0.0F);
        return level.addFreshEntity(crawler);
    }
}
