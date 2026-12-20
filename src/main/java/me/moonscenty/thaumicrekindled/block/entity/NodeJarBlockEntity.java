package me.moonscenty.thaumicrekindled.block.entity;

import java.util.Optional;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.aura.node.JarredNode;
import me.moonscenty.thaumicrekindled.client.BlockSparkles;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.block.state.BlockState;

// original TileJarNode: keeps the node but never ticks it, so it neither regrows nor gives vis
public class NodeJarBlockEntity extends SyncedBlockEntity implements me.moonscenty.thaumicrekindled.aspect.ShownAspects {
    public static final int CAUGHT = 9;

    @Nullable
    private JarredNode node;
    // client only: when the jar finishes shrinking around the node

    public NodeJarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NODE_JAR.get(), pos, state);
    }

    public Optional<JarredNode> node() {
        return Optional.ofNullable(node);
    }

    public void hold(JarredNode node) {
        this.node = node;
        changed();
    }

    @Override
    public boolean triggerEvent(int id, int type) {
        if (id != CAUGHT) {
            return super.triggerEvent(id, type);
        }
        if (level != null && level.isClientSide) {
            for (BlockPos around : BlockPos.betweenClosed(worldPosition.offset(-1, -1, -1), worldPosition.offset(1, 2, 1))) {
                BlockSparkles.at(level, around, BlockSparkles.ANY_COLOUR, 5);
            }
        }
        return true;
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        node = input.get(ModDataComponents.JARRED_NODE.get());
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (node != null) {
            components.set(ModDataComponents.JARRED_NODE.get(), node);
        }
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        tag.remove("node");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (node != null) {
            JarredNode.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), node).result()
                    .ifPresent(written -> tag.put("node", written));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        node = tag.contains("node") ? JarredNode.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE),
                tag.get("node")).result().orElse(null) : null;
    }

    @Override
    public java.util.Map<net.minecraft.core.Holder<me.moonscenty.thaumicrekindled.aspect.Aspect>, Integer> shownAspects() {
        return node().map(held -> held.aspects().asMap()).orElse(java.util.Map.of());
    }
}
