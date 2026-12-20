package me.moonscenty.thaumicrekindled.entity;

import me.moonscenty.thaumicrekindled.network.Mist;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

// Placement is the original's: offsets on all three axes, so a summons lands above or below as readily as beside.
public final class WarpSummons {
    private static final int MOST_GUARDIANS = 8;
    private static final int MOST_SPIDERS = 50;

    private WarpSummons() {
    }

    public static void mist(ServerPlayer player, int guardians) {
        PacketDistributor.sendToPlayer(player, Mist.WARP);
        for (int i = 0; i < Math.min(MOST_GUARDIANS, guardians); i++) {
            EldritchGuardian guardian = new EldritchGuardian(player.serverLevel());
            if (place(player.serverLevel(), player, guardian, 0.0, false)) {
                guardian.setTarget(player);
                player.serverLevel().addFreshEntity(guardian);
            }
        }
    }

    public static void spiders(ServerPlayer player, int warp, boolean real) {
        for (int i = 0; i < Math.min(MOST_SPIDERS, warp); i++) {
            MindSpider spider = new MindSpider(player.serverLevel());
            if (place(player.serverLevel(), player, spider, 0.0, false)) {
                spider.setTarget(player);
                if (!real) {
                    spider.setViewer(player.getGameProfile().getName());
                    spider.setHarmless(true);
                }
                player.serverLevel().addFreshEntity(spider);
            }
        }
    }

    static boolean place(ServerLevel level, Player player, Mob mob, double up, boolean centred) {
        BlockPos at = player.blockPosition();
        for (int tries = 0; tries < 50; tries++) {
            BlockPos spot = at.offset(off(level), off(level), off(level));
            BlockPos under = spot.below();
            if (!level.getBlockState(under).isFaceSturdy(level, under, Direction.UP)) {
                continue;
            }
            double half = centred ? 0.5 : 0.0;
            mob.moveTo(spot.getX() + half, spot.getY() + up, spot.getZ() + half, level.random.nextFloat() * 360.0F,
                    0.0F);
            if (level.noCollision(mob) && level.isUnobstructed(mob) && !level.containsAnyLiquid(mob.getBoundingBox())) {
                return true;
            }
        }
        return false;
    }

    private static int off(ServerLevel level) {
        return (7 + level.random.nextInt(18)) * (level.random.nextInt(3) - 1);
    }
}
