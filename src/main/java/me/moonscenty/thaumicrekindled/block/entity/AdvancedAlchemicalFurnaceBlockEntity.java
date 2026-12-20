package me.moonscenty.thaumicrekindled.block.entity;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aspect.Aspects;
import me.moonscenty.thaumicrekindled.aura.visnet.VisNet;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

// original TileAlchemyFurnaceAdvanced: fire vis heats it, entropy and water vis pay for each item melted
public class AdvancedAlchemicalFurnaceBlockEntity extends SyncedBlockEntity {
    public static final int MAX_VIS = 500;
    public static final int MAX_POWER = 500;
    public static final int GLOWS_ABOVE = 100;
    // vis in hundredths, as the network gives it
    private static final int DRAWS = 50;
    private static final int DRAWS_EVERY = 5;

    private AspectList aspects = AspectList.EMPTY;
    private int heat;
    private int entropy;
    private int water;
    private int processed;
    private int count;
    private boolean destroy;

    public AdvancedAlchemicalFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ADVANCED_ALCHEMICAL_FURNACE.get(), pos, state);
    }

    public AspectList aspects() {
        return aspects;
    }

    public int vis() {
        return aspects.total();
    }

    public int heat() {
        return heat;
    }

    public int light() {
        return heat > GLOWS_ABOVE ? (int) (heat / (float) MAX_POWER * 12.0F) : 0;
    }

    public void destroy() {
        destroy = true;
    }

    public boolean take(Holder<Aspect> aspect) {
        if (aspects.get(aspect) <= 0) {
            return false;
        }
        aspects = aspects.reduce(aspect, 1);
        changed();
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state,
            AdvancedAlchemicalFurnaceBlockEntity furnace) {
        furnace.count++;
        if (furnace.destroy) {
            level.setBlock(pos, ModBlocks.ALCHEMICAL_FURNACE.get().defaultBlockState(), Block.UPDATE_ALL);
            return;
        }
        if (furnace.processed > 0) {
            furnace.processed--;
        }
        if (furnace.count % DRAWS_EVERY != 0) {
            return;
        }
        int was = furnace.heat--;
        int light = furnace.light();
        if (furnace.heat <= MAX_POWER) {
            furnace.heat += VisNet.drainVis(level, pos, ModAspects.FIRE, DRAWS);
        }
        if (furnace.entropy <= MAX_POWER) {
            furnace.entropy += VisNet.drainVis(level, pos, ModAspects.ENTROPY, DRAWS);
        }
        if (furnace.water <= MAX_POWER) {
            furnace.water += VisNet.drainVis(level, pos, ModAspects.WATER, DRAWS);
        }
        furnace.setChanged();
        if (was / 50 != furnace.heat / 50) {
            furnace.changed();
        }
        if (light != furnace.light()) {
            level.getLightEngine().checkBlock(pos);
        }
    }

    public boolean process(ItemStack stack) {
        if (processed != 0 || stack.isEmpty()) {
            return false;
        }
        AspectList made = Aspects.of(stack);
        int size = made.total();
        if (made.isEmpty() || size + aspects.total() > MAX_VIS) {
            return false;
        }
        if (size * 2 > heat || size > entropy || size > water) {
            return false;
        }
        heat -= size * 2;
        entropy -= size;
        water -= size;
        processed += (int) (5.0F + Math.max(0.0F, (1.0F - heat / (float) MAX_POWER) * 100.0F));
        aspects = aspects.add(made);
        changed();
        return true;
    }

    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition.getX() - 1, worldPosition.getY(), worldPosition.getZ() - 1,
                worldPosition.getX() + 2, worldPosition.getY() + 2, worldPosition.getZ() + 2);
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet,
            HolderLookup.Provider registries) {
        super.onDataPacket(connection, packet, registries);
        if (level != null) {
            level.getLightEngine().checkBlock(worldPosition);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        AspectList.write(tag, "aspects", aspects, registries);
        tag.putInt("heat", heat);
        tag.putInt("entropy", entropy);
        tag.putInt("water", water);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        aspects = AspectList.read(tag, "aspects", registries);
        heat = tag.getInt("heat");
        entropy = tag.getInt("entropy");
        water = tag.getInt("water");
    }
}
