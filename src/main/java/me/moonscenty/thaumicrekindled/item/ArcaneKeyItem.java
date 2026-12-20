package me.moonscenty.thaumicrekindled.item;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import me.moonscenty.thaumicrekindled.block.ArcaneDoorBlock;
import me.moonscenty.thaumicrekindled.block.ArcanePressurePlateBlock;
import me.moonscenty.thaumicrekindled.block.Warding;
import me.moonscenty.thaumicrekindled.block.entity.OwnedBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ArcaneKeyItem extends Item {
    public record Lock(BlockPos pos, boolean plate) {
        public static final Codec<Lock> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(Lock::pos),
                Codec.BOOL.fieldOf("plate").forGetter(Lock::plate)).apply(instance, Lock::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Lock> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, Lock::pos, ByteBufCodecs.BOOL, Lock::plate, Lock::new);
    }

    private final boolean gold;

    public ArcaneKeyItem(boolean gold, Properties properties) {
        super(properties);
        this.gold = gold;
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockState state = level.getBlockState(context.getClickedPos());
        Block block = state.getBlock();
        if (player == null || !(block instanceof ArcaneDoorBlock || block instanceof ArcanePressurePlateBlock)) {
            return InteractionResult.PASS;
        }
        boolean plate = block instanceof ArcanePressurePlateBlock;
        BlockPos at = Warding.lock(state, context.getClickedPos());
        OwnedBlockEntity owned = Warding.owned(level, at);
        if (owned == null || level.isClientSide) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        Lock lock = stack.get(ModDataComponents.KEY_LOCK.get());
        if (lock == null) {
            if (owned.isOwner(player) || owned.canGrant(player) && !gold) {
                ItemStack cut = new ItemStack(this);
                cut.set(ModDataComponents.KEY_LOCK.get(), new Lock(at.immutable(), plate));
                stack.consume(1, player);
                if (!player.getInventory().add(cut)) {
                    player.drop(cut, false);
                }
                tell(player, plate ? "message.thaumicrekindled.key.cut_plate" : "message.thaumicrekindled.key.cut_door");
                level.playSound(null, context.getClickedPos(), ModSounds.KEY.get(), SoundSource.PLAYERS, 1.0F, 0.9F);
            }
        } else if (!owned.isOwner(player) && !(owned.listed(player.getUUID())
                && (owned.canGrant(player) || !gold)) && lock.pos().equals(at)) {
            owned.grant(player.getUUID(), gold);
            if (!plate && Warding.owned(level, at.above()) instanceof OwnedBlockEntity upper) {
                upper.grant(player.getUUID(), gold);
            }
            String said = plate ? "message.thaumicrekindled.key.used_plate" : "message.thaumicrekindled.key.used_door";
            player.sendSystemMessage(gold
                    ? Component.translatable(said).append(Component.translatable(said + ".gold")).withStyle(STYLE)
                    : Component.translatable(said).withStyle(STYLE));
            level.playSound(null, context.getClickedPos(), ModSounds.KEY.get(), SoundSource.PLAYERS, 1.0F, 1.1F);
            stack.consume(1, player);
        } else {
            tell(player, lock.pos().equals(at) ? "message.thaumicrekindled.key.already" : "message.thaumicrekindled.key.elsewhere");
        }
        return InteractionResult.CONSUME;
    }

    private static final ChatFormatting[] STYLE = {ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC};

    private static void tell(Player player, String key) {
        player.sendSystemMessage(Component.translatable(key).withStyle(STYLE));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.has(ModDataComponents.KEY_LOCK.get());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Lock lock = stack.get(ModDataComponents.KEY_LOCK.get());
        if (lock != null) {
            tooltip.add(Component.translatable("item.thaumicrekindled.arcane_key.grants").withStyle(STYLE));
            tooltip.add(Component.translatable(lock.plate() ? "item.thaumicrekindled.arcane_key.plate"
                    : "item.thaumicrekindled.arcane_key.door").withStyle(STYLE));
            tooltip.add(Component.translatable("item.thaumicrekindled.arcane_key.at", lock.pos().getX(), lock.pos().getZ(),
                    lock.pos().getY()).withStyle(STYLE));
        }
    }
}
