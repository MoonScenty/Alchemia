package me.moonscenty.alchemia.block.taint;

import java.util.List;

import me.moonscenty.alchemia.registry.ModBlocks;
import me.moonscenty.alchemia.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class TaintGroundBlock extends Block implements Tainted, Fallable {
    public enum Kind implements StringRepresentable {
        SOIL("soil"), CRUST("crust");

        private final String name;

        Kind(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    private static final int SLUMP_FROM = 3;

    private final Kind kind;

    public TaintGroundBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    public Kind kind() {
        return kind;
    }

    // original's values
    public static final int POISONS_ONE_IN = 750;
    public static final int POISONS_FOR = 200;

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, net.minecraft.world.entity.Entity entity) {
        if (!level.isClientSide && entity instanceof net.minecraft.world.entity.LivingEntity living
                && !living.isInvertedHealAndHarm() && level.random.nextInt(POISONS_ONE_IN) == 0) {
            poison(living);
        }
        super.stepOn(level, pos, state, entity);
    }

    public static void poison(net.minecraft.world.entity.LivingEntity living) {
        living.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                me.moonscenty.alchemia.player.effect.ModEffects.TAINT_POISON, POISONS_FOR, 0, false, true));
    }

    @Override
    public void die(ServerLevel level, BlockPos pos, BlockState state) {
        // BlockTaint.updateTick
        level.setBlock(pos, kind == Kind.CRUST
                ? FluxGooBlock.of(me.moonscenty.alchemia.registry.ModBlocks.FLUX_GOO.get(), FluxGooBlock.FULL)
                : net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), Block.UPDATE_ALL);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (TaintSpread.starved(level, pos)) {
            // TC4: crust turns to goo one time in twenty, soil to dirt one in ten
            if (random.nextInt(kind == Kind.CRUST ? 20 : 10) == 0) {
                die(level, pos, state);
            }
            return;
        }
        TaintSpread.spread(level, pos, random);
        if (kind == Kind.CRUST && !fall(level, pos, pos, state)) {
            slump(level, pos, state, random);
        }
    }

    // only silk touch keeps it
    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        ItemStack tool = params.getOptionalParameter(LootContextParams.TOOL);
        boolean silky = tool != null && !tool.isEmpty() && EnchantmentHelper.getItemEnchantmentLevel(params.getLevel()
                .registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.SILK_TOUCH),
                tool) > 0;
        return silky ? List.of(new ItemStack(this)) : List.of();
    }

    @Override
    public void onLand(Level level, BlockPos pos, BlockState state, BlockState replaced, FallingBlockEntity falling) {
        level.playSound(null, pos, ModSounds.GORE.get(), SoundSource.BLOCKS, 0.5F,
                ((level.random.nextFloat() - level.random.nextFloat()) * 0.2F + 1.0F) * 0.8F);
    }

    // anything but taint holding it up keeps it in place
    private boolean fall(ServerLevel level, BlockPos pos, BlockPos over, BlockState state) {
        if (!TaintSpread.onlyBesideTaint(level, pos) || !canFallInto(level, over.below())
                || over.getY() < level.getMinBuildHeight() || !over.equals(pos) && !level.isEmptyBlock(over)) {
            return false;
        }
        if (!over.equals(pos)) {
            level.removeBlock(pos, false);
        }
        FallingBlockEntity.fall(level, over, state).dropItem = false;
        return true;
    }

    public static boolean canFallInto(LevelReader level, BlockPos pos) {
        if (besideWood(level, pos)) {
            return false;
        }
        BlockState there = level.getBlockState(pos);
        if (there.is(ModBlocks.FLUX_GOO.get())) {
            return false;
        }
        return there.isAir() || there.is(Blocks.FIRE) || there.is(ModBlocks.TAINT_FIBRE.get()) || there.canBeReplaced()
                || !there.getFluidState().isEmpty();
    }

    // the original's crust hangs on anywhere within a block of a log
    private static boolean besideWood(LevelReader level, BlockPos pos) {
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
            if (level.getBlockState(near).is(net.minecraft.tags.BlockTags.LOGS)) {
                return true;
            }
        }
        return false;
    }

    private void slump(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (!level.isEmptyBlock(pos.above())) {
            return;
        }
        Direction way = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        for (int down = 1; down < SLUMP_FROM + 1; down++) {
            if (!level.isEmptyBlock(pos.relative(way).below(down))
                    || !(level.getBlockState(pos.below(down)).getBlock() instanceof TaintGroundBlock)) {
                return;
            }
        }
        fall(level, pos, pos.relative(way), state);
    }
}
