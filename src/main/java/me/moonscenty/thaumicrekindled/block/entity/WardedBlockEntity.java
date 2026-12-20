package me.moonscenty.thaumicrekindled.block.entity;

import java.util.UUID;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

// original TileWarded: the block that was there, its light, and whose wand put the ward on
public class WardedBlockEntity extends SyncedBlockEntity {
    public static final ModelProperty<BlockState> HELD = new ModelProperty<>();

    private BlockState held = Blocks.STONE.defaultBlockState();
    private int light;
    @Nullable
    private UUID owner;

    public WardedBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WARDED.get(), pos, state);
    }

    public BlockState held() {
        return held;
    }

    public int light() {
        return light;
    }

    public boolean ownedBy(Player player) {
        return player.getUUID().equals(owner);
    }

    public void hold(BlockState state, int light, Player owner) {
        this.held = state;
        this.light = light;
        this.owner = owner.getUUID();
        changed();
    }

    @Override
    public ModelData getModelData() {
        return ModelData.builder().with(HELD, held).build();
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet,
            HolderLookup.Provider registries) {
        super.onDataPacket(connection, packet, registries);
        refreshed();
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        super.handleUpdateTag(tag, registries);
        refreshed();
    }

    private void refreshed() {
        requestModelDataUpdate();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 8);
            level.getLightEngine().checkBlock(worldPosition);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("held", NbtUtils.writeBlockState(held));
        tag.putByte("light", (byte) light);
        if (owner != null) {
            tag.putUUID("owner", owner);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        held = NbtUtils.readBlockState(registries.lookupOrThrow(Registries.BLOCK), tag.getCompound("held"));
        if (held.isAir()) {
            held = Blocks.STONE.defaultBlockState();
        }
        light = tag.getByte("light");
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
    }
}
