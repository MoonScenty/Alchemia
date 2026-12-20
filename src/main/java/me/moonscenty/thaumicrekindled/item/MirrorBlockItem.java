package me.moonscenty.thaumicrekindled.item;

import java.util.List;

import me.moonscenty.thaumicrekindled.block.MirrorBlock;
import me.moonscenty.thaumicrekindled.block.entity.MirrorBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class MirrorBlockItem extends BlockItem {
    public MirrorBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!(level.getBlockState(pos).getBlock() instanceof MirrorBlock)) {
            return super.useOn(context);
        }
        Player player = context.getPlayer();
        if (level.isClientSide || player == null) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!(level.getBlockEntity(pos) instanceof MirrorBlockEntity mirror)
                || level.getBlockState(pos).getBlock() != getBlock()) {
            return InteractionResult.PASS;
        }
        if (mirror.paired()) {
            player.displayClientMessage(Component.translatable("block.thaumicrekindled.mirror.already_linked")
                    .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC), false);
            return InteractionResult.CONSUME;
        }
        ItemStack linked = context.getItemInHand().copyWithCount(1);
        linked.set(ModDataComponents.MIRROR_LINK.get(), GlobalPos.of(level.dimension(), pos));
        level.playSound(null, pos, ModSounds.JAR.get(), SoundSource.BLOCKS, 1.0F, 2.0F);
        if (!player.getInventory().add(linked)) {
            player.drop(linked, false);
        }
        if (!player.getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, Player player, ItemStack stack,
            BlockState state) {
        boolean changed = super.updateCustomBlockEntityTag(pos, level, player, stack, state);
        GlobalPos link = stack.get(ModDataComponents.MIRROR_LINK.get());
        if (!level.isClientSide && link != null && level.getBlockEntity(pos) instanceof MirrorBlockEntity mirror) {
            mirror.remember(link);
        }
        return changed;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        GlobalPos link = stack.get(ModDataComponents.MIRROR_LINK.get());
        if (link != null) {
            lines.add(Component.translatable("block.thaumicrekindled.mirror.linked_to", link.pos().getX(), link.pos().getY(),
                    link.pos().getZ(), HandMirrorItem.where(link.dimension())).withStyle(ChatFormatting.GRAY));
        }
    }
}
