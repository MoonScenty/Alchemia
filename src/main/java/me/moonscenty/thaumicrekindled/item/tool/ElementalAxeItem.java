package me.moonscenty.thaumicrekindled.item.tool;

import me.moonscenty.thaumicrekindled.entity.FollowingItem;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ElementalAxeItem extends AxeItem {
    // original's values
    private static final double REACHES = 10.0;
    private static final double PULLS = 0.3;
    private static final double AT_MOST = 0.35;
    private static final int BUBBLES = 0x5454FF;
    // how far each step of the walk up a trunk looks, and how far the walk may stray
    private static final int LOOKS = 2;
    private static final int STRAYS_ACROSS = 24;
    private static final int STRAYS_UP = 48;

    public ElementalAxeItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity holder) {
        return ElementalTools.HELD_FOREVER;
    }

    @Override
    public void onUseTick(Level level, LivingEntity holder, ItemStack stack, int left) {
        Vec3 middle = holder.position().add(0.0, holder.getBbHeight() / 2.0, 0.0);
        for (ItemEntity loose : level.getEntitiesOfClass(ItemEntity.class,
                new AABB(holder.position(), holder.position()).inflate(REACHES), ItemEntity::isAlive)) {
            if (loose instanceof FollowingItem) {
                continue;
            }
            Vec3 away = loose.position().subtract(middle);
            double far = away.length();
            if (far < 1.0E-4) {
                continue;
            }
            Vec3 now = loose.getDeltaMovement().subtract(away.scale(PULLS / far));
            loose.setDeltaMovement(Mth.clamp(now.x, -AT_MOST, AT_MOST), Mth.clamp(now.y, -AT_MOST, AT_MOST),
                    Mth.clamp(now.z, -AT_MOST, AT_MOST));
            if (level.isClientSide) {
                me.moonscenty.thaumicrekindled.client.BlockBubbles.bubble(level,
                        loose.getX() + (level.random.nextFloat() - level.random.nextFloat()) * 0.125F,
                        loose.getY() + (level.random.nextFloat() - level.random.nextFloat()) * 0.125F,
                        loose.getZ() + (level.random.nextFloat() - level.random.nextFloat()) * 0.125F, BUBBLES);
            }
        }
    }

    // original: a trunk is felled from its far end, and the struck log stays; the client is told not to guess
    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos at, Player player) {
        return !(level.isClientSide && fells(player, state));
    }

    private static boolean fells(Player player, BlockState state) {
        return !player.isShiftKeyDown() && state.is(BlockTags.LOGS);
    }

    @net.neoforged.fml.common.EventBusSubscriber(modid = me.moonscenty.thaumicrekindled.ThaumicRekindled.MODID)
    public static final class Felling {
        private Felling() {
        }

        @net.neoforged.bus.api.SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOW)
        public static void onBreak(net.neoforged.neoforge.event.level.BlockEvent.BreakEvent event) {
            Player player = event.getPlayer();
            ItemStack stack = player.getMainHandItem();
            if (!(stack.getItem() instanceof ElementalAxeItem) || !fells(player, event.getState())
                    || !(event.getLevel() instanceof ServerLevel server)) {
                return;
            }
            event.setCanceled(true);
            BlockPos at = event.getPos();
            BlockPos felled = furthest(server, at, event.getState().getBlock());
            if (ElementalTools.harvest(server, player, felled, stack, FollowingItem.BUBBLES)) {
                me.moonscenty.thaumicrekindled.block.LeafFall.after(server, felled);
            }
            me.moonscenty.thaumicrekindled.network.BlockBubble.send(server, at, BUBBLES);
            server.playSound(null, at, ModSounds.BUBBLE.get(), SoundSource.BLOCKS, 0.15F, 1.0F);
            stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
        }
    }

    // walks to the first further log it finds, again and again
    public static BlockPos furthest(Level level, BlockPos from, Block kind) {
        BlockPos at = from;
        double furthest = 0.0;
        search:
        while (true) {
            for (int east = -LOOKS; east <= LOOKS; east++) {
                for (int up = LOOKS; up >= -LOOKS; up--) {
                    for (int south = -LOOKS; south <= LOOKS; south++) {
                        BlockPos next = at.offset(east, up, south);
                        if (Math.abs(next.getX() - from.getX()) > STRAYS_ACROSS
                                || Math.abs(next.getY() - from.getY()) > STRAYS_UP
                                || Math.abs(next.getZ() - from.getZ()) > STRAYS_ACROSS) {
                            return at;
                        }
                        BlockState there = level.getBlockState(next);
                        double away = next.distSqr(from);
                        if (there.is(kind) && there.is(BlockTags.LOGS) && there.getDestroySpeed(level, next) >= 0.0F
                                && away > furthest) {
                            furthest = away;
                            at = next;
                            continue search;
                        }
                    }
                }
            }
            return at;
        }
    }
}
