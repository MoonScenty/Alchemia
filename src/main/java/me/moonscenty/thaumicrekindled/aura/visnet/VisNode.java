package me.moonscenty.thaumicrekindled.aura.visnet;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.block.entity.SyncedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

// TC4 TileVisNode
public abstract class VisNode extends SyncedBlockEntity {
    @Nullable
    WeakReference<VisNode> parent;
    List<WeakReference<VisNode>> children = new ArrayList<>();
    protected int nodeCounter;
    private boolean registered;
    public boolean nodeRefresh;

    protected VisNode(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public abstract int range();

    public abstract boolean isSource();

    public byte attunement() {
        return -1;
    }

    // vis is counted in hundredths, as a wand holds it
    public int consumeVis(Holder<Aspect> aspect, int amount) {
        VisNode up = VisNet.valid(parent);
        if (up == null) {
            return 0;
        }
        int out = up.consumeVis(aspect, amount);
        if (out > 0) {
            triggerConsumeEffect(aspect);
        }
        return out;
    }

    public void removeThisNode() {
        for (WeakReference<VisNode> child : children) {
            VisNode node = child.get();
            if (node != null) {
                node.removeThisNode();
            }
        }
        children = new ArrayList<>();
        VisNode up = VisNet.valid(parent);
        if (up != null) {
            up.nodeRefresh = true;
        }
        setParent(null);
        parentChanged();
        if (isSource() && level != null) {
            VisNet.removeSource(level, worldPosition);
        }
        registered = false;
        changed();
    }

    // also runs on chunk unload, so nothing here may touch the world; the others relink on their next pass
    @Override
    public void setRemoved() {
        if (level != null && !level.isClientSide) {
            for (WeakReference<VisNode> child : children) {
                VisNode node = child.get();
                if (node != null) {
                    node.nodeRefresh = true;
                }
            }
            VisNode up = VisNet.valid(parent);
            if (up != null) {
                up.nodeRefresh = true;
            }
            if (isSource()) {
                VisNet.removeSource(level, worldPosition);
            }
        }
        super.setRemoved();
    }

    protected void triggerConsumeEffect(Holder<Aspect> aspect) {
    }

    protected void parentChanged() {
    }

    @Nullable
    public WeakReference<VisNode> parent() {
        return parent;
    }

    public void setParent(@Nullable WeakReference<VisNode> parent) {
        this.parent = parent;
    }

    public List<WeakReference<VisNode>> children() {
        return children;
    }

    protected void tickNode(Level level) {
        if (level.isClientSide || nodeCounter++ % 40 != 0 && !nodeRefresh) {
            return;
        }
        if (!nodeRefresh && !children.isEmpty()) {
            for (WeakReference<VisNode> child : children) {
                VisNode node = child.get();
                if (node == null || !VisNet.canBeSeen(this, node)) {
                    nodeRefresh = true;
                    break;
                }
            }
        }
        if (nodeRefresh) {
            for (WeakReference<VisNode> child : children) {
                VisNode node = child.get();
                if (node != null) {
                    node.nodeRefresh = true;
                }
            }
            children.clear();
            parent = null;
        }
        if (isSource() && !registered) {
            VisNet.addSource(level, this);
            registered = true;
        } else if (!isSource() && VisNet.valid(parent) == null) {
            setParent(VisNet.addNode(level, this));
            nodeRefresh = true;
        }
        if (nodeRefresh) {
            changed();
            parentChanged();
        }
        nodeRefresh = false;
    }
}
