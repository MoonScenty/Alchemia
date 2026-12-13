package me.moonscenty.alchemia.research;

import me.moonscenty.alchemia.aspect.Aspect;
import me.moonscenty.alchemia.aspect.AspectList;
import me.moonscenty.alchemia.aspect.Aspects;
import me.moonscenty.alchemia.aura.node.AuraNodeBlockEntity;
import me.moonscenty.alchemia.registry.ModAspects;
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
            return Aspects.of(state.getBlock().asItem());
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
