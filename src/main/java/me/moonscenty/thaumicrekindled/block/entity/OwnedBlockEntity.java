package me.moonscenty.thaumicrekindled.block.entity;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

public class OwnedBlockEntity extends SyncedBlockEntity {
    @Nullable
    private UUID owner;
    // true for a gold key's holder, who may also pass access on
    private final Map<UUID, Boolean> access = new LinkedHashMap<>();

    public OwnedBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.OWNED.get(), pos, state);
    }

    @Nullable
    public UUID owner() {
        return owner;
    }

    public void own(UUID owner) {
        this.owner = owner;
        changed();
    }

    public boolean isOwner(Player player) {
        return player.getUUID().equals(owner);
    }

    public boolean listed(UUID player) {
        return access.containsKey(player);
    }

    public boolean canUse(Player player) {
        return isOwner(player) || listed(player.getUUID());
    }

    public boolean canGrant(Player player) {
        return isOwner(player) || access.getOrDefault(player.getUUID(), false);
    }

    public void grant(UUID player, boolean gold) {
        access.put(player, gold);
        changed();
    }

    public Iterable<UUID> users() {
        java.util.List<UUID> users = new java.util.ArrayList<>(access.keySet());
        if (owner != null) {
            users.add(0, owner);
        }
        return users;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (owner != null) {
            tag.putUUID("owner", owner);
        }
        ListTag list = new ListTag();
        access.forEach((player, gold) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("player", player);
            entry.putBoolean("gold", gold);
            list.add(entry);
        });
        tag.put("access", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
        access.clear();
        for (Tag entry : tag.getList("access", Tag.TAG_COMPOUND)) {
            CompoundTag read = (CompoundTag) entry;
            access.put(read.getUUID("player"), read.getBoolean("gold"));
        }
    }
}
