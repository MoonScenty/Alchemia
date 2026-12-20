package me.moonscenty.thaumicrekindled.aura.node;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.annotation.Nullable;

import com.mojang.serialization.Codec;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aspect.Aspects;
import me.moonscenty.thaumicrekindled.block.entity.SyncedBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

// TC4 TileNode: aspects may sit at zero and still regrow towards their base
public class AuraNodeBlockEntity extends SyncedBlockEntity {
    private static final Codec<Map<Holder<Aspect>, Integer>> AMOUNTS =
            Codec.unboundedMap(ModAspects.REGISTRY.holderByNameCodec(), Codec.INT);

    final Map<Holder<Aspect>, Integer> aspects = new LinkedHashMap<>();
    final Map<Holder<Aspect>, Integer> base = new LinkedHashMap<>();
    NodeType type = NodeType.NORMAL;
    @Nullable
    NodeModifier modifier;

    int count;
    int regeneration = -1;
    int wait;
    int lock;
    long lastActive;
    boolean catchUp;

    // original TileNode.id: made from where it first stood, and kept when jarred and moved
    @Nullable
    private String id;

    @Nullable
    UUID drainer;
    int drainColour = 0xFFFFFF;
    // client only: eased towards drainColour
    int colour = 0xFFFFFF;

    public AuraNodeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AURA_NODE.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, AuraNodeBlockEntity node) {
        NodeBehaviour.tick(level, pos, node);
    }

    public NodeType type() {
        return type;
    }

    public void setType(NodeType type) {
        this.type = type;
    }

    @Nullable
    public NodeModifier modifier() {
        return modifier;
    }

    public void setModifier(@Nullable NodeModifier modifier) {
        this.modifier = modifier;
    }

    public String id() {
        if (id == null) {
            id = (level == null ? "" : level.dimension().location().toString()) + ":" + worldPosition.asLong();
        }
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int lock() {
        return lock;
    }

    public AspectList aspects() {
        return listOf(aspects);
    }

    public AspectList base() {
        return listOf(base);
    }

    // zero amounts are kept in the node but not in an AspectList
    public List<Holder<Aspect>> aspectKeys() {
        return new ArrayList<>(aspects.keySet());
    }

    public java.util.Map<Holder<Aspect>, Integer> amounts() {
        return java.util.Collections.unmodifiableMap(aspects);
    }

    public int amount(Holder<Aspect> aspect) {
        return aspects.getOrDefault(aspect, 0);
    }

    public int baseOf(Holder<Aspect> aspect) {
        return base.getOrDefault(aspect, 0);
    }

    public int visSize() {
        return aspects.values().stream().mapToInt(Integer::intValue).sum();
    }

    public int baseVisSize() {
        return base.values().stream().mapToInt(Integer::intValue).sum();
    }

    public void setAspects(AspectList list) {
        aspects.clear();
        base.clear();
        list.asMap().forEach((aspect, amount) -> {
            aspects.put(aspect, amount);
            base.put(aspect, amount);
        });
    }

    // original addToContainer: fills up to the base, returns what did not fit
    public int addToContainer(Holder<Aspect> aspect, int amount) {
        int left = Math.max(0, amount + amount(aspect) - baseOf(aspect));
        aspects.merge(aspect, amount - left, Integer::sum);
        return left;
    }

    public boolean takeFromContainer(Holder<Aspect> aspect, int amount) {
        Integer have = aspects.get(aspect);
        if (have == null || have < amount) {
            return false;
        }
        aspects.put(aspect, have - amount);
        return true;
    }

    void setBase(Holder<Aspect> aspect, int value) {
        base.put(aspect, value);
    }

    // original setNodeVisBase: a base worn to nothing is dropped
    public void setVisBase(Holder<Aspect> aspect, int value) {
        if (value > 0) {
            base.put(aspect, value);
        } else {
            base.remove(aspect);
        }
    }

    public void nodeChange() {
        regeneration = -1;
        changed();
    }

    public void sync() {
        changed();
    }

    @Nullable
    public UUID drainer() {
        return drainer;
    }

    public void stopDraining() {
        drainer = null;
    }

    public int colour() {
        return colour;
    }

    // original getBlock() == blockAiry: a free node, not one in a knot or a totem
    public boolean inAir() {
        return getBlockState().is(ModBlocks.AURA_NODE.get());
    }

    public boolean inLog() {
        return getBlockState().is(ModBlocks.SILVERWOOD_KNOT.get());
    }

    private static AspectList listOf(Map<Holder<Aspect>, Integer> map) {
        AspectList list = AspectList.EMPTY;
        for (Map.Entry<Holder<Aspect>, Integer> entry : map.entrySet()) {
            list = list.add(entry.getKey(), entry.getValue());
        }
        return list;
    }

    static AspectList primalsOf(net.minecraft.world.entity.Entity entity) {
        return Aspects.of(entity).toPrimals();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        aspects.clear();
        base.clear();
        AMOUNTS.parse(ops, tag.get("aspects")).result().ifPresent(aspects::putAll);
        AMOUNTS.parse(ops, tag.get("base")).result().ifPresent(base::putAll);
        type = NodeType.byOrdinal(tag.getByte("type"));
        modifier = NodeModifier.byOrdinal(tag.contains("modifier") ? tag.getByte("modifier") : -1);
        lastActive = tag.getLong("lastActive");
        drainer = tag.hasUUID("drainer") ? tag.getUUID("drainer") : null;
        drainColour = tag.contains("drainColour") ? tag.getInt("drainColour") : 0xFFFFFF;
        id = tag.contains("node_id") ? tag.getString("node_id") : null;
        catchUp = lastActive > 0;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        AMOUNTS.encodeStart(ops, aspects).result().ifPresent(written -> tag.put("aspects", written));
        AMOUNTS.encodeStart(ops, base).result().ifPresent(written -> tag.put("base", written));
        tag.putByte("type", (byte) type.ordinal());
        if (modifier != null) {
            tag.putByte("modifier", (byte) modifier.ordinal());
        }
        tag.putLong("lastActive", lastActive);
        if (drainer != null) {
            tag.putUUID("drainer", drainer);
        }
        tag.putInt("drainColour", drainColour);
        if (level != null || id != null) {
            tag.putString("node_id", id());
        }
    }
}
