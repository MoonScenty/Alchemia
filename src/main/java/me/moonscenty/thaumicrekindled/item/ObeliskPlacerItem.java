package me.moonscenty.thaumicrekindled.item;

import java.util.List;
import me.moonscenty.thaumicrekindled.outer.OuterBlocks;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

// original ItemEldritchObject 4: raises an altar and obelisk on the top face it is used on
public class ObeliskPlacerItem extends Item {
    private static final int TALL = 6;

    public ObeliskPlacerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getClickedFace() != Direction.UP) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockPos base = context.getClickedPos();
        for (int up = 1; up <= TALL; up++) {
            if (!level.isEmptyBlock(base.above(up))) {
                return InteractionResult.FAIL;
            }
        }
        if (!level.isClientSide) {
            level.setBlock(base.above(), ModBlocks.ELDRITCH_ALTAR.get().defaultBlockState(), Block.UPDATE_ALL);
            OuterBlocks.obelisk(base.above(3), (at, state) -> level.setBlock(at, state, Block.UPDATE_ALL));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.thaumicrekindled.obelisk_placer.tooltip").withStyle(ChatFormatting.ITALIC));
    }
}
