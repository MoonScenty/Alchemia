package me.moonscenty.thaumicrekindled.aura.visnet;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

// TC4 TileVisRelay
public class VisRelayBlockEntity extends VisNode {
    public static final int[] COLOURS = {0xFFFF7E, 0xFF3C01, 0x0090FF, 0x00A000, 0xEECCFF, 0x555577};
    public static final int PULSE = 0;
    private static final Map<UUID, WeakReference<VisRelayBlockEntity>> NEARBY_PLAYERS = new HashMap<>();

    byte colour = -1;
    int pulse;
    // client only
    float red = 1.0F;
    float green = 1.0F;
    float blue = 1.0F;
    float opacity = 0.3F;
    private int px;
    private int py;
    private int pz;
    private boolean parentLoaded;

    public VisRelayBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.VIS_RELAY.get(), pos, state);
    }

    protected VisRelayBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public int range() {
        return 8;
    }

    @Override
    public boolean isSource() {
        return false;
    }

    @Override
    public byte attunement() {
        return colour;
    }

    public int colour() {
        return colour;
    }

    public Direction facing() {
        return getBlockState().hasProperty(VisRelayBlock.FACING) ? getBlockState().getValue(VisRelayBlock.FACING)
                : Direction.UP;
    }

    // original: a wand steps through the colours, a shard sets one, the same shard or a balanced one clears it
    public void attune(int to) {
        colour = (byte) to;
        removeThisNode();
        nodeRefresh = true;
        changed();
        if (level != null) {
            level.playSound(null, worldPosition, ModSounds.CRYSTAL.get(), SoundSource.BLOCKS, 0.2F, 1.0F);
        }
    }

    public void cycle() {
        attune(colour >= 5 ? -1 : colour + 1);
    }

    @Override
    protected void parentChanged() {
        if (level != null && !level.isClientSide && getBlockState().hasProperty(VisRelayBlock.LIT)) {
            boolean lit = VisNet.valid(parent) != null;
            if (getBlockState().getValue(VisRelayBlock.LIT) != lit) {
                level.setBlock(worldPosition, getBlockState().setValue(VisRelayBlock.LIT, lit), 3);
            }
        }
    }

    @Override
    protected void triggerConsumeEffect(Holder<Aspect> aspect) {
        int index = pulseIndex(aspect);
        if (index >= 0 && pulse == 0 && level != null) {
            pulse = 5;
            level.blockEvent(worldPosition, getBlockState().getBlock(), PULSE, index);
        }
    }

    // original addPulse's order, which COLOURS follows
    private static int pulseIndex(Holder<Aspect> aspect) {
        List<Holder<Aspect>> order = List.of(ModAspects.AIR, ModAspects.FIRE, ModAspects.WATER, ModAspects.EARTH,
                ModAspects.ORDER, ModAspects.ENTROPY);
        for (int i = 0; i < order.size(); i++) {
            if (order.get(i).value() == aspect.value()) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public boolean triggerEvent(int id, int type) {
        if (id != PULSE) {
            return super.triggerEvent(id, type);
        }
        if (level != null && level.isClientSide) {
            int c = COLOURS[Math.floorMod(type, COLOURS.length)];
            pulse = 5;
            red = (c >> 16 & 0xFF) / 255.0F;
            green = (c >> 8 & 0xFF) / 255.0F;
            blue = (c & 0xFF) / 255.0F;
            opacity = 0.8F;
            for (VisNode up = VisNet.valid(parent); up instanceof VisRelayBlockEntity relay && relay.pulse == 0;
                    up = VisNet.valid(relay.parent)) {
                relay.red = red;
                relay.green = green;
                relay.blue = blue;
                relay.pulse = 5;
                relay.opacity = 0.8F;
            }
        }
        return true;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, VisRelayBlockEntity relay) {
        relay.tickRelay(level);
    }

    protected void tickRelay(Level level) {
        if (level.isClientSide) {
            clientTick(level);
        }
        if (pulse > 0) {
            pulse--;
        }
        tickNode(level);
        if (!level.isClientSide && nodeCounter % 20 == 0) {
            for (Player player : level.getEntitiesOfClass(Player.class, new AABB(worldPosition).inflate(5.0))) {
                VisRelayBlockEntity known = nearest(player);
                if (known == null || known.distanceTo(player) >= distanceTo(player)) {
                    NEARBY_PLAYERS.put(player.getUUID(), new WeakReference<>(this));
                }
            }
        }
    }

    private void clientTick(Level level) {
        if (parentLoaded) {
            parent = null;
            if (px != 0 || py != 0 || pz != 0) {
                if (level.getBlockEntity(worldPosition.offset(-px, -py, -pz)) instanceof VisNode node) {
                    parent = new WeakReference<>(node);
                }
            }
            parentLoaded = false;
        }
        red = Math.min(1.0F, red + 0.025F);
        green = Math.min(1.0F, green + 0.025F);
        blue = Math.min(1.0F, blue + 0.025F);
        opacity = pulse > 0 ? 0.8F : Math.max(0.3F, opacity - 0.025F);
    }

    private double distanceTo(Player player) {
        return worldPosition.getCenter().distanceToSqr(player.position());
    }

    static void forget() {
        NEARBY_PLAYERS.clear();
    }

    public static void forget(Player player) {
        NEARBY_PLAYERS.remove(player.getUUID());
    }

    // original nearbyPlayers: the relay an amulet charges from
    @Nullable
    public static VisRelayBlockEntity nearest(Player player) {
        WeakReference<VisRelayBlockEntity> reference = NEARBY_PLAYERS.get(player.getUUID());
        VisRelayBlockEntity relay = reference == null ? null : reference.get();
        return relay == null || relay.isRemoved() || relay.level != player.level() ? null : relay;
    }

    @Nullable
    public VisNode parentNode() {
        return VisNet.valid(parent);
    }

    public float red() {
        return red;
    }

    public float green() {
        return green;
    }

    public float blue() {
        return blue;
    }

    public float opacity() {
        return opacity;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        colour = tag.getByte("color");
        px = tag.getByte("px");
        py = tag.getByte("py");
        pz = tag.getByte("pz");
        parentLoaded = true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putByte("color", colour);
        VisNode up = VisNet.valid(parent);
        BlockPos offset = up == null ? BlockPos.ZERO : worldPosition.subtract(up.getBlockPos());
        tag.putByte("px", (byte) offset.getX());
        tag.putByte("py", (byte) offset.getY());
        tag.putByte("pz", (byte) offset.getZ());
    }
}
