package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.client.particle.GenericParticle;
import me.moonscenty.thaumicrekindled.client.particle.LegacySheet;
import me.moonscenty.thaumicrekindled.entity.ChampionModifier;
import me.moonscenty.thaumicrekindled.entity.Champions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.Monster;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = ThaumicRekindled.MODID, value = Dist.CLIENT)
public final class ChampionEffects {
    private ChampionEffects() {
    }

    // original RenderEventHandler.livingTick and each ChampionMod*.showFX
    @SubscribeEvent
    public static void ticked(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Monster mob) || !(mob.level() instanceof ClientLevel level)
                || !mob.isAlive()) {
            return;
        }
        ChampionModifier modifier = Champions.modifier(mob);
        if (modifier == null) {
            return;
        }
        RandomSource random = mob.getRandom();
        switch (modifier) {
            case ARMORED -> {
                if (random.nextInt(4) == 0) {
                    puff(level, mob, 0.0, 0.9F, 0.9F, 0.9F + random.nextFloat() * 0.1F, 0.7F, false, 112, 9, 1,
                            5 + random.nextInt(4), 0.6F + random.nextFloat() * 0.2F);
                }
            }
            case BOLD -> {
                if (!random.nextBoolean()) {
                    var box = mob.getBoundingBox();
                    float w = random.nextFloat() * mob.getBbWidth();
                    float d = random.nextFloat() * mob.getBbWidth();
                    float h = random.nextFloat() * mob.getBbHeight() / 3.0F;
                    CrystalSparks.spark(level, box.minX + w, box.minY + h, box.minZ + d, 0.2F,
                            0.3F - random.nextFloat() * 0.1F, 0.0F, 0.8F + random.nextFloat() * 0.2F, 1.0F);
                }
            }
            case FIERY -> puff(level, mob, 0.03, 0.9F + random.nextFloat() * 0.1F, 1.0F, 1.0F, 0.7F, false, 160,
                    10, 1, 8 + random.nextInt(4), 0.7F + random.nextFloat() * 0.2F);
            case GRIM -> {
                if (!random.nextBoolean()) {
                    puff(level, mob, -0.02, random.nextFloat() * 0.2F, random.nextFloat() * 0.2F,
                            random.nextFloat() * 0.2F, 0.8F, false, 160, 10, 1, 8 + random.nextInt(4),
                            0.6F + random.nextFloat() * 0.4F);
                }
            }
            case INFESTED -> {
                if (random.nextBoolean()) {
                    slime(level, mob);
                }
            }
            case MIGHTY -> {
                if (random.nextFloat() <= 0.3F) {
                    puff(level, mob, 0.0, 0.8F + random.nextFloat() * 0.2F, 0.8F + random.nextFloat() * 0.2F,
                            0.8F + random.nextFloat() * 0.2F, 0.7F, false, 176 + random.nextInt(4) * 3, 3, 1,
                            4 + random.nextInt(3), 1.0F + random.nextFloat() * 0.3F);
                }
            }
            case VENOMOUS -> {
                if (!random.nextBoolean()) {
                    puff(level, mob, 0.02, 0.2F, 0.6F + random.nextFloat() * 0.1F, 0.2F + random.nextFloat() * 0.1F,
                            0.7F, false, 147, 4, 1, 8 + random.nextInt(4), 0.5F + random.nextFloat() * 0.2F);
                }
            }
            case SICKLY -> {
                if (!random.nextBoolean()) {
                    puff(level, mob, -0.02, 0.2F, 0.6F + random.nextFloat() * 0.1F,
                            0.2F + random.nextFloat() * 0.1F, 0.5F, false, 1, 4, 2, 5 + random.nextInt(4),
                            0.9F + random.nextFloat() * 0.3F);
                }
            }
            case SPINED -> {
                if (!random.nextBoolean()) {
                    puff(level, mob, 0.0, 0.5F + random.nextFloat() * 0.2F, 0.1F + random.nextFloat() * 0.2F,
                            0.1F + random.nextFloat() * 0.2F, 0.7F, false, 176 + random.nextInt(4) * 3, 3, 1, 3,
                            1.2F + random.nextFloat() * 0.3F);
                }
            }
            case UNDYING -> {
                if (!random.nextBoolean()) {
                    puff(level, mob, 0.03, 0.1F + random.nextFloat() * 0.1F, 0.8F + random.nextFloat() * 0.2F,
                            0.1F + random.nextFloat() * 0.1F, 0.9F, true, 21, 4, 1, 4 + random.nextInt(4),
                            0.5F + random.nextFloat() * 0.2F);
                }
            }
            case WARDED -> {
                if (!random.nextBoolean()) {
                    puff(level, mob, 0.0, 0.5F + random.nextFloat() * 0.1F, 0.5F + random.nextFloat() * 0.1F,
                            0.5F + random.nextFloat() * 0.1F, 0.6F, true, 21, 4, 1, 4 + random.nextInt(4),
                            0.8F + random.nextFloat() * 0.3F);
                }
            }
            case WARPED -> {
                if (!random.nextBoolean()) {
                    puff(level, mob, 0.0, 0.8F + random.nextFloat() * 0.2F, 0.0F, 0.9F + random.nextFloat() * 0.1F,
                            0.7F, true, 72, 8, 1, 10 + random.nextInt(4), 0.6F + random.nextFloat() * 0.4F);
                }
            }
            case VAMPIRIC -> {
                if (random.nextFloat() <= 0.2F) {
                    puff(level, mob, 0.0, 0.9F + random.nextFloat() * 0.1F, 0.0F, 0.0F, 0.9F, false, 147, 4, 1,
                            8 + random.nextInt(4), 0.5F + random.nextFloat() * 0.2F);
                }
            }
        }
    }

    // original ClientProxy.drawGenericParticles somewhere in the mob's box
    private static void puff(ClientLevel level, Monster mob, double rise, float r, float g, float b,
            float alpha, boolean loops, int start, int frames, int every, int lasts, float scale) {
        RandomSource random = mob.getRandom();
        var box = mob.getBoundingBox();
        float w = random.nextFloat() * mob.getBbWidth();
        float d = random.nextFloat() * mob.getBbWidth();
        float h = random.nextFloat() * mob.getBbHeight();
        // GRIM keeps ordinary blending: added on, its near-black smoke would not show
        GenericParticle puff = new GenericParticle(level, box.minX + w, box.minY + h, box.minZ + d, 0.0, rise, 0.0,
                Champions.modifier(mob) == ChampionModifier.GRIM ? LegacySheet.COVER : LegacySheet.GLOW, 16)
                .lasts(lasts)
                .colour(r, g, b)
                .opacity(alpha, alpha)
                .cells(start, frames, every)
                .size(scale, scale);
        if (loops) {
            puff.loops();
        }
        Minecraft.getInstance().particleEngine.add(puff);
    }

    // original ClientProxy.slimeJumpFX(e, 0): a purple slime crumb at the middle of the mob
    private static void slime(ClientLevel level, Monster mob) {
        RandomSource random = mob.getRandom();
        var box = mob.getBoundingBox();
        int lasts = (int) (66.0F / (random.nextFloat() * 0.9F + 0.1F));
        Minecraft.getInstance().particleEngine.add(new net.minecraft.client.particle.BreakingItemParticle(level,
                mob.getX(), (box.minY + box.maxY) / 2.0, mob.getZ(),
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SLIME_BALL)) {
            {
                setColor(0.7F, 0.0F, 1.0F);
                alpha = 0.4F;
                setLifetime(lasts);
            }
        });
    }
}
