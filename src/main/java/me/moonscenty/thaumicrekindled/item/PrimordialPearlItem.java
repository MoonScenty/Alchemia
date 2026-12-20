package me.moonscenty.thaumicrekindled.item;

import java.util.List;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aura.node.AuraNodeBlockEntity;
import me.moonscenty.thaumicrekindled.aura.node.NodeModifier;
import me.moonscenty.thaumicrekindled.block.taint.FluxGasBlock;
import me.moonscenty.thaumicrekindled.block.taint.FluxGooBlock;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

// original ItemEldritchObject meta 3: pressed into a node, the pearl reshapes it, violently
public class PrimordialPearlItem extends Item {
    public static final String RESEARCH = "prim_node";

    public PrimordialPearlItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!(level.getBlockEntity(pos) instanceof AuraNodeBlockEntity node) || context.getPlayer() == null) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            stack.consume(1, context.getPlayer());
            reshape(level, pos, node, context.getPlayer());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static void reshape(Level level, BlockPos pos, AuraNodeBlockEntity node, Player player) {
        RandomSource random = level.random;
        boolean research = PlayerKnowledge.of(player).hasResearch(ThaumicRekindled.id(RESEARCH));
        for (Holder<Aspect> aspect : List.copyOf(node.aspectKeys())) {
            int base = node.baseOf(aspect);
            if (!aspect.value().isPrimal()) {
                if (random.nextBoolean()) {
                    node.setVisBase(aspect, base - 1);
                }
            } else {
                node.setVisBase(aspect, base - 2 + random.nextInt(research ? 9 : 6));
            }
        }
        for (Holder<Aspect> primal : ModAspects.primals()) {
            int roll = random.nextInt(research ? 4 : 3);
            if (roll > 0 && roll > node.baseOf(primal)) {
                node.setVisBase(primal, roll);
                node.addToContainer(primal, 1);
            }
        }
        NodeModifier was = node.modifier();
        if (was == NodeModifier.FADING && random.nextBoolean()) {
            node.setModifier(NodeModifier.PALE);
        } else if (was == NodeModifier.PALE && random.nextBoolean()) {
            node.setModifier(null);
        } else if (was == null && random.nextInt(5) == 0) {
            node.setModifier(NodeModifier.BRIGHT);
        }
        node.nodeChange();
        level.explode(null, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5,
                3.0F + random.nextFloat() * (research ? 3 : 5), Level.ExplosionInteraction.TNT);
        for (int i = 0; i < 33; i++) {
            BlockPos at = pos.offset(random.nextInt(6) - random.nextInt(6), random.nextInt(6) - random.nextInt(6),
                    random.nextInt(6) - random.nextInt(6));
            if (level.isEmptyBlock(at)) {
                level.setBlock(at, at.getY() < pos.getY()
                        ? FluxGooBlock.of(ModBlocks.FLUX_GOO.get(), FluxGooBlock.FULL)
                        : FluxGasBlock.of(ModBlocks.FLUX_GAS.get(), FluxGasBlock.FULL), Block.UPDATE_ALL);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<net.minecraft.network.chat.Component> lines,
            net.minecraft.world.item.TooltipFlag flag) {
        lines.add(net.minecraft.network.chat.Component.translatable("item.thaumicrekindled.primordial_pearl.text.0")
                .withStyle(net.minecraft.ChatFormatting.DARK_PURPLE));
        lines.add(net.minecraft.network.chat.Component.translatable("item.thaumicrekindled.primordial_pearl.text.1")
                .withStyle(net.minecraft.ChatFormatting.DARK_PURPLE));
    }
}
