package me.moonscenty.thaumicrekindled.research;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aspect.Aspects;
import me.moonscenty.thaumicrekindled.aura.node.AuraNodeBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public sealed interface ScanTarget {
    AspectList aspects();

    Component displayName();

    // original ScanResult.equals: the same thing still under the crosshair
    default boolean sameAs(ScanTarget other) {
        if (this instanceof OfItem(ItemStack mine) && other instanceof OfItem(ItemStack theirs)) {
            return ItemStack.isSameItemSameComponents(mine, theirs);
        }
        if (this instanceof OfBlock(Level l, BlockPos at, BlockState state) && other instanceof OfBlock block) {
            return at.equals(block.pos()) && state.getBlock() == block.state().getBlock();
        }
        if (this instanceof OfEntity(Entity entity) && other instanceof OfEntity(Entity seen)) {
            return entity == seen;
        }
        if (this instanceof OfNode(AuraNodeBlockEntity node) && other instanceof OfNode(AuraNodeBlockEntity seen)) {
            return node == seen;
        }
        return false;
    }

    record OfItem(ItemStack stack) implements ScanTarget {
        @Override
        public AspectList aspects() {
            return Aspects.of(stack);
        }

        @Override
        public Component displayName() {
            return stack.getHoverName();
        }
    }

    record OfBlock(Level level, BlockPos pos, BlockState state) implements ScanTarget {
        @Override
        public AspectList aspects() {
            // read via the block's item, which is what aspects are keyed on
            if (state.getBlock() instanceof me.moonscenty.thaumicrekindled.block.taint.TaintFibreBlock) {
                return Aspects.of(me.moonscenty.thaumicrekindled.block.taint.TaintFibreBlock.grown(
                        state.getValue(me.moonscenty.thaumicrekindled.block.taint.TaintFibreBlock.GROWTH)));
            }
            // original blockTable 2: the table's own aspects and Mind 4; the two-part table has no item here
            if (state.getBlock() instanceof me.moonscenty.thaumicrekindled.block.ResearchTableBlock) {
                return Aspects.of(me.moonscenty.thaumicrekindled.registry.ModBlocks.WOODEN_TABLE.get().asItem())
                        .add(me.moonscenty.thaumicrekindled.registry.ModAspects.MIND, 4);
            }
            return Aspects.of(state.getBlock());
        }

        @Override
        public Component displayName() {
            return state.getBlock().getName();
        }
    }

    record OfEntity(Entity entity) implements ScanTarget {
        @Override
        public AspectList aspects() {
            return Aspects.of(entity);
        }

        @Override
        public Component displayName() {
            return entity.getDisplayName();
        }
    }

    // TC4 ScanManager: a tenth of each aspect (at least 4), plus a mark of the node's type
    record OfNode(AuraNodeBlockEntity node) implements ScanTarget {
        @Override
        public AspectList aspects() {
            AspectList tags = AspectList.EMPTY;
            for (Holder<Aspect> aspect : node.aspectKeys()) {
                tags = tags.mergeMax(aspect, Math.max(4, node.amount(aspect) / 10));
            }
            return switch (node.type()) {
                case UNSTABLE -> tags.mergeMax(ModAspects.ENTROPY, 4);
                case HUNGRY -> tags.mergeMax(ModAspects.HUNGER, 4);
                case TAINTED -> tags.mergeMax(ModAspects.TAINT, 4);
                case PURE -> tags.mergeMax(ModAspects.HEAL, 2).add(ModAspects.ORDER, 2);
                case DARK -> tags.mergeMax(ModAspects.DEATH, 2).add(ModAspects.DARKNESS, 2);
                case NORMAL -> tags;
            };
        }

        @Override
        public Component displayName() {
            Component type = node.type().displayName();
            return node.modifier() == null ? type
                    : Component.empty().append(type).append(", ").append(node.modifier().displayName());
        }
    }

    // a dropped item is read as its stack
    static ScanTarget of(Entity entity) {
        if (entity instanceof ItemEntity item) {
            return new OfItem(item.getItem());
        }
        return new OfEntity(entity);
    }
}
