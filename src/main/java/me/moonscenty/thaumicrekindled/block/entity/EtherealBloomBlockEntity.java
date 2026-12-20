package me.moonscenty.thaumicrekindled.block.entity;

import me.moonscenty.thaumicrekindled.aura.BiomePaint;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import me.moonscenty.thaumicrekindled.worldgen.ModBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class EtherealBloomBlockEntity extends SyncedBlockEntity {
    public static final int GROWS = 100;
    // original TileEtherealBloom: one spot a second, up to seven out and nine away
    private static final int MENDS_EVERY = 20;
    private static final int OUT = 8;
    private static final int REACH_SQUARED = 81;

    public int counter;
    public int growthCounter = GROWS;

    public EtherealBloomBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ETHEREAL_BLOOM.get(), pos, state);
    }

    public void planted() {
        growthCounter = 0;
        changed(Block.UPDATE_ALL);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, EtherealBloomBlockEntity bloom) {
        if (bloom.counter == 0) {
            bloom.counter = level.random.nextInt(100);
        }
        bloom.counter++;
        if (level instanceof ServerLevel served && bloom.counter % MENDS_EVERY == 0) {
            int x = served.random.nextInt(OUT) - served.random.nextInt(OUT);
            int z = served.random.nextInt(OUT) - served.random.nextInt(OUT);
            if (x * x + z * z <= REACH_SQUARED) {
                BlockPos column = pos.offset(x, 0, z);
                mend(served, served.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column).below());
            }
        }
        if (level.isClientSide && bloom.growthCounter == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, ModSounds.ROOTS.get(),
                    SoundSource.BLOCKS, 1.0F, 0.6F, false);
        }
        bloom.growthCounter++;
    }

    // original: only tainted, eerie and magical land goes back to what it was made as; tainted land becomes plains
    public static boolean mend(ServerLevel level, BlockPos at) {
        if (!level.hasChunkAt(at)) {
            return false;
        }
        Holder<Biome> now = BiomePaint.at(level, at);
        if (!now.is(ModBiomes.TAINTED_LAND) && !now.is(ModBiomes.EERIE) && !now.is(ModBiomes.MAGICAL_FOREST)) {
            return false;
        }
        Holder<Biome> made = BiomePaint.generated(level, at);
        if (made.is(ModBiomes.TAINTED_LAND)) {
            made = BiomePaint.named(level, Biomes.PLAINS).orElse(made);
        }
        return BiomePaint.paint(level, at, made);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        growthCounter = tag.contains("growth") ? tag.getInt("growth") : GROWS;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("growth", Math.min(growthCounter, GROWS));
    }
}
