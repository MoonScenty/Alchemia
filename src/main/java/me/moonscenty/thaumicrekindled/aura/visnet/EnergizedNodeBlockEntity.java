package me.moonscenty.thaumicrekindled.aura.visnet;

import java.util.List;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aura.node.NodeModifier;
import me.moonscenty.thaumicrekindled.aura.node.NodeType;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

// TC4 TileNodeEnergized: a source that refills every tick
public class EnergizedNodeBlockEntity extends VisNode implements me.moonscenty.thaumicrekindled.aspect.ShownAspects {
    private AspectList auraBase = AspectList.eachPrimal(20);
    private AspectList visBase = AspectList.EMPTY;
    private AspectList vis = AspectList.EMPTY;
    private NodeType type = NodeType.NORMAL;
    private NodeModifier modifier;

    public EnergizedNodeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ENERGIZED_NODE.get(), pos, state);
    }

    @Override
    public int range() {
        return 8;
    }

    @Override
    public boolean isSource() {
        return true;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, EnergizedNodeBlockEntity node) {
        node.tickNode(level);
        if (level.isClientSide) {
            return;
        }
        if (node.type == NodeType.UNSTABLE && level.random.nextInt(500) == 1) {
            node.visBase = AspectList.EMPTY;
        }
        if (node.visBase.isEmpty() && !node.auraBase.isEmpty()) {
            node.setupNode();
        }
        node.vis = node.visBase;
    }

    // original: the square root of each primal the node was made of
    public void setupNode() {
        AspectList made = AspectList.EMPTY;
        AspectList primals = reduceToPrimals(auraBase);
        for (Holder<Aspect> aspect : primals.sortedByName()) {
            int amount = primals.get(aspect);
            if (modifier == NodeModifier.BRIGHT) {
                amount = (int) (amount * 1.2F);
            } else if (modifier == NodeModifier.PALE) {
                amount = (int) (amount * 0.8F);
            } else if (modifier == NodeModifier.FADING) {
                amount = (int) (amount * 0.5F);
            }
            amount = Mth.floor(Math.sqrt(amount));
            if (type == NodeType.UNSTABLE && level != null) {
                amount += level.random.nextInt(5) - 2;
            }
            if (amount >= 1) {
                made = made.mergeMax(aspect, amount);
            }
        }
        visBase = made;
        changed();
    }

    // original reduceToPrimals(list, true): repeated primals keep the largest share, not the sum
    static AspectList reduceToPrimals(AspectList list) {
        AspectList out = AspectList.EMPTY;
        for (Holder<Aspect> aspect : list.sortedByName()) {
            int amount = list.get(aspect);
            List<Holder<Aspect>> parts = aspect.value().components().orElse(List.of());
            if (parts.isEmpty()) {
                out = out.mergeMax(aspect, amount);
                continue;
            }
            AspectList split = AspectList.EMPTY;
            for (Holder<Aspect> part : parts) {
                split = split.add(part, amount);
            }
            AspectList reduced = reduceToPrimals(split);
            for (Holder<Aspect> primal : reduced.sortedByName()) {
                out = out.mergeMax(primal, reduced.get(primal));
            }
        }
        return out;
    }

    @Override
    public int consumeVis(Holder<Aspect> aspect, int amount) {
        int drain = Math.min(vis.get(aspect), amount);
        if (drain > 0) {
            vis = vis.reduce(aspect, drain);
        }
        return drain;
    }

    public AspectList auraBase() {
        return auraBase;
    }

    public AspectList visBase() {
        return visBase;
    }

    public void setAspects(AspectList aspects) {
        auraBase = aspects;
    }

    public NodeType type() {
        return type;
    }

    public void setType(NodeType type) {
        this.type = type;
    }

    public NodeModifier modifier() {
        return modifier;
    }

    public void setModifier(NodeModifier modifier) {
        this.modifier = modifier;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        type = NodeType.byOrdinal(tag.getByte("type"));
        modifier = NodeModifier.byOrdinal(tag.contains("modifier") ? tag.getByte("modifier") : -1);
        visBase = AspectList.read(tag, "visBase", registries);
        auraBase = AspectList.read(tag, "auraBase", registries);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putByte("type", (byte) type.ordinal());
        if (modifier != null) {
            tag.putByte("modifier", (byte) modifier.ordinal());
        }
        AspectList.write(tag, "visBase", visBase, registries);
        AspectList.write(tag, "auraBase", auraBase, registries);
    }

    @Override
    public java.util.Map<net.minecraft.core.Holder<me.moonscenty.thaumicrekindled.aspect.Aspect>, Integer> shownAspects() {
        return visBase.asMap();
    }
}
