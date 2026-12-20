package me.moonscenty.thaumicrekindled.entity;

import me.moonscenty.thaumicrekindled.registry.ModEntities;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.level.Level;

// Unlike the original, the hitbox grows exactly with the model: its size is its anger.
public class FuriousZombie extends AngryZombie {
    public static final float BODY = 1.2F;
    private static final float CALM = 1.0F;
    private static final float FURIOUS = 2.0F;
    private static final float PER_BLOW = 0.1F;
    private static final float COOLS = 0.002F;
    private static final double BITE = 7.0;
    private static final double BITE_PER_ANGER = 5.0;

    // not saved, as the original's: it comes back calm
    private float anger = CALM;

    public FuriousZombie(EntityType<? extends FuriousZombie> type, Level level) {
        super(type, level);
        xpReward = 15;
    }

    public FuriousZombie(Level level) {
        this(ModEntities.FURIOUS_ZOMBIE.get(), level);
    }

    public static AttributeSupplier.Builder attributes() {
        return AngryZombie.attributes()
                .add(Attributes.MAX_HEALTH, 60.0)
                .add(Attributes.ATTACK_DAMAGE, BITE);
    }

    @Override
    protected void addBehaviourGoals() {
        super.addBehaviourGoals();
        goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.4F));
    }

    public float anger() {
        return anger;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide) {
            anger = Math.min(FURIOUS, anger + PER_BLOW);
        }
        return super.hurt(source, amount);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            return;
        }
        if (anger > CALM) {
            anger = Math.max(CALM, anger - COOLS);
        }
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(BITE + (anger - CALM) * BITE_PER_ANGER);
        // original: the body is (1.2 + anger) times a zombie's, the drawing only anger times
        if (getAttribute(Attributes.SCALE).getBaseValue() != BODY + anger) {
            getAttribute(Attributes.SCALE).setBaseValue(BODY + anger);
        }
    }
}
