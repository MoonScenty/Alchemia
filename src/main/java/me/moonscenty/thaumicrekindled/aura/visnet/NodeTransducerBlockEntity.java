package me.moonscenty.thaumicrekindled.aura.visnet;

import java.util.List;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aura.node.AuraNodeBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.NodeStabilizerBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.SyncedBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

// TC4 TileNodeConverter: with a stabilizer below the node, a redstone signal charges a node into an energized one
public class NodeTransducerBlockEntity extends SyncedBlockEntity {
    public static final int CONVERTED = 10;
    public static final int FULL = 1000;
    public static final int SPARKS = 50;

    int count = -1;
    int status;

    public NodeTransducerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NODE_TRANSDUCER.get(), pos, state);
    }

    public int count() {
        return count;
    }

    public int status() {
        return status;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, NodeTransducerBlockEntity transducer) {
        transducer.tick(level, pos);
    }

    private void tick(Level level, BlockPos pos) {
        if (count == -1) {
            checkStatus();
        }
        BlockPos below = pos.below();
        if (status == 1 && !level.isClientSide && count >= FULL
                && level.getBlockEntity(below) instanceof AuraNodeBlockEntity node
                && level.getBlockState(below).is(ModBlocks.AURA_NODE.get())) {
            AspectList base = listOf(node);
            var type = node.type();
            var modifier = node.modifier();
            level.setBlock(below, ModBlocks.ENERGIZED_NODE.get().defaultBlockState(), Block.UPDATE_ALL);
            if (level.getBlockEntity(below) instanceof EnergizedNodeBlockEntity energized) {
                energized.setModifier(modifier);
                energized.setType(type);
                energized.setAspects(base);
                energized.setupNode();
            }
            checkStatus();
            level.blockEvent(pos, getBlockState().getBlock(), CONVERTED, CONVERTED);
            changed();
        }
        if (status == 2 && !level.isClientSide && count <= SPARKS
                && level.getBlockEntity(below) instanceof EnergizedNodeBlockEntity energized) {
            AspectList base = energized.auraBase();
            var type = energized.type();
            var modifier = energized.modifier();
            level.setBlock(below, ModBlocks.AURA_NODE.get().defaultBlockState(), Block.UPDATE_ALL);
            if (level.getBlockEntity(below) instanceof AuraNodeBlockEntity node) {
                node.setModifier(modifier);
                node.setType(type);
                node.setAspects(base);
                for (Holder<Aspect> aspect : List.copyOf(node.aspectKeys())) {
                    node.takeFromContainer(aspect, node.amount(aspect));
                }
                node.nodeChange();
            }
            level.blockEvent(pos, getBlockState().getBlock(), CONVERTED, CONVERTED);
            status = 0;
            changed();
        }

        if (status != 0 && level.hasNeighborSignal(pos)) {
            if (count < FULL) {
                count++;
                if (!level.isClientSide && level.getBlockEntity(below) instanceof AuraNodeBlockEntity node) {
                    List<Holder<Aspect>> held = node.aspectKeys().stream().filter(a -> node.amount(a) > 0).toList();
                    if (!held.isEmpty()) {
                        node.takeFromContainer(held.get(level.random.nextInt(held.size())), 1);
                        if (count % 5 == 0 || node.visSize() == 0) {
                            node.sync();
                        }
                    }
                }
                if (count > SPARKS && level.isClientSide) {
                    bolts(level, pos);
                }
            }
        } else if (count > 0) {
            count--;
            if (count > SPARKS && level.isClientSide) {
                bolts(level, pos);
            }
        }
        if (count > FULL) {
            count = FULL;
        }
    }

    private void bolts(Level level, BlockPos pos) {
        if (level.random.nextBoolean()) {
            bolt(level, pos.getX() + 0.25 + level.random.nextFloat() * 0.5, pos.getY() + 0.5,
                    pos.getZ() + 0.25 + level.random.nextFloat() * 0.5, pos);
        }
        if (level.random.nextBoolean() && hasStabilizer()) {
            bolt(level, pos.getX() + 0.25 + level.random.nextFloat() * 0.5, pos.getY() - 1.5,
                    pos.getZ() + 0.25 + level.random.nextFloat() * 0.5, pos);
        }
    }

    private static void bolt(Level level, double x, double y, double z, BlockPos pos) {
        me.moonscenty.thaumicrekindled.client.particle.LightningBolt.nodeBolt(
                (net.minecraft.client.multiplayer.ClientLevel) level, x, y, z, pos.getX() + 0.5, pos.getY() - 0.5,
                pos.getZ() + 0.5);
    }

    boolean hasStabilizer() {
        BlockPos at = worldPosition.below(2);
        return level != null && !level.hasNeighborSignal(at)
                && level.getBlockEntity(at) instanceof NodeStabilizerBlockEntity;
    }

    private boolean energizedBelow() {
        return level != null && level.getBlockState(worldPosition.below()).is(ModBlocks.ENERGIZED_NODE.get());
    }

    public void checkStatus() {
        if (level == null) {
            return;
        }
        if (count == -1) {
            count = 0;
        }
        if (status == 2 && count > SPARKS && !(hasStabilizer() && energizedBelow())) {
            EnergizedNodeBlock.explodify(level, worldPosition.below());
            status = 0;
            count = SPARKS;
            changed();
            return;
        }
        if (level.hasNeighborSignal(worldPosition) && level.getBlockState(worldPosition.below())
                .is(ModBlocks.AURA_NODE.get()) && hasStabilizer()) {
            status = 1;
            changed();
        } else if (energizedBelow()) {
            status = 2;
            count = FULL;
            changed();
        } else {
            status = 0;
        }
    }

    @Override
    public boolean triggerEvent(int id, int type) {
        if (id == CONVERTED && type == CONVERTED) {
            if (level != null && level.isClientSide) {
                me.moonscenty.thaumicrekindled.client.NodeEffects.burst((net.minecraft.client.multiplayer.ClientLevel) level,
                        worldPosition.getX() + 0.5, worldPosition.getY() - 0.5, worldPosition.getZ() + 0.5, 1.0F);
                level.playLocalSound(worldPosition.getX() + 0.5, worldPosition.getY() - 0.5,
                        worldPosition.getZ() + 0.5, me.moonscenty.thaumicrekindled.registry.ModSounds.CRAFT_FAIL.get(),
                        net.minecraft.sounds.SoundSource.BLOCKS, 0.5F, 1.0F, false);
            }
            return true;
        }
        return super.triggerEvent(id, type);
    }

    private static AspectList listOf(AuraNodeBlockEntity node) {
        return node.base();
    }

    public AABB renderBox() {
        return new AABB(worldPosition).expandTowards(0.0, 1.0, 0.0);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        status = tag.getInt("status");
        count = tag.getInt("count");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("status", status);
        tag.putInt("count", count);
    }
}
