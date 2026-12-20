package me.moonscenty.thaumicrekindled.block;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.entity.OwnedBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public final class Warding {
    private static final int PEARL_REACH = 5;
    // the client takes the server's word; until then its own setting
    private static Boolean told;

    private Warding() {
    }

    public static boolean wards() {
        return told != null ? told : me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.ALLOW_WARDED_STONE.get();
    }

    public static void told(boolean wards) {
        told = wards;
    }

    // original getBlockHardness: unbreakable while warding is on, otherwise the given hardness
    public static float destroyProgress(BlockState state, Player player, BlockPos pos, float hardness) {
        if (wards()) {
            return 0.0F;
        }
        return player.getDigSpeed(state, pos) / hardness / (player.hasCorrectToolForDrops(state) ? 30.0F : 100.0F);
    }

    public static float hardness(float unwarded) {
        return me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.ALLOW_WARDED_STONE.get() ? -1.0F : unwarded;
    }

    public static java.util.List<ItemStack> drops(Block block) {
        return wards() ? java.util.List.of() : java.util.List.of(new ItemStack(block));
    }

    @Nullable
    public static OwnedBlockEntity owned(BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof OwnedBlockEntity owned ? owned : null;
    }

    public static void claim(Level level, BlockPos pos, @Nullable LivingEntity placer) {
        OwnedBlockEntity owned = owned(level, pos);
        if (owned != null && placer instanceof Player player) {
            owned.own(player.getUUID());
        }
    }

    // a door answers for both halves from its lower one
    public static BlockPos lock(BlockState state, BlockPos pos) {
        return state.getBlock() instanceof ArcaneDoorBlock && state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER
                ? pos.below() : pos;
    }

    // original: a wand in the owner's hand lifts a warded thing back out whole
    public static boolean unward(Level level, BlockPos pos, Player player) {
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();
        if (!(block instanceof ArcaneDoorBlock || block instanceof ArcanePressurePlateBlock
                || block instanceof WardedGlassBlock)) {
            return false;
        }
        OwnedBlockEntity owned = owned(level, pos);
        if (owned == null || wards() && !owned.isOwner(player)) {
            return false;
        }
        if (!level.isClientSide) {
            ItemStack drop = new ItemStack(block.asItem());
            level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop));
            level.levelEvent(2001, pos, Block.getId(state));
            level.removeBlock(pos, false);
        }
        return true;
    }

    @SubscribeEvent
    public static void tell(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                    new me.moonscenty.thaumicrekindled.network.WardingSync(
                            me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.ALLOW_WARDED_STONE.get()));
        }
    }

    @SubscribeEvent
    public static void pearls(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof ThrownEnderpearl pearl)) {
            return;
        }
        BlockPos at = pearl.blockPosition();
        for (BlockPos near : BlockPos.betweenClosed(at.offset(-PEARL_REACH, -PEARL_REACH, -PEARL_REACH),
                at.offset(PEARL_REACH, PEARL_REACH, PEARL_REACH))) {
            if (event.getLevel().isLoaded(near) && owned(event.getLevel(), near) != null) {
                if (pearl.getOwner() instanceof Player thrower) {
                    thrower.sendSystemMessage(Component.translatable("message.thaumicrekindled.warded_pearl")
                            .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));
                }
                event.setCanceled(true);
                return;
            }
        }
    }
}
