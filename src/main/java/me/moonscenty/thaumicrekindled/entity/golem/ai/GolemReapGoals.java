package me.moonscenty.thaumicrekindled.entity.golem.ai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import me.moonscenty.thaumicrekindled.block.manapod.ManaPodBlock;
import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import me.moonscenty.thaumicrekindled.item.tool.ElementalAxeItem;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/** Original AIHarvestCrops and AIHarvestLogs. */
public final class GolemReapGoals {
    private static final int[] AROUND_X = {0, 0, 1, 1, -1, 0, -1, -1, 1};
    private static final int[] AROUND_Z = {0, 1, 0, 1, 0, -1, -1, 1, -1};

    private GolemReapGoals() {
    }

    // original CropUtils.isGrownCrop with no crops added by other mods
    public static boolean grown(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) {
            return false;
        }
        Block block = state.getBlock();
        if (block instanceof BonemealableBlock growing && !(block instanceof StemBlock)
                && !(block instanceof AttachedStemBlock) && !state.is(BlockTags.DIRT) && !state.is(BlockTags.NYLIUM)
                && !growing.isValidBonemealTarget(level, pos, state)) {
            return true;
        }
        if (block instanceof CropBlock crop && crop.isMaxAge(state)) {
            return true;
        }
        if (block instanceof NetherWartBlock) {
            return state.getValue(NetherWartBlock.AGE) >= 3;
        }
        if (block instanceof CocoaBlock) {
            return state.getValue(CocoaBlock.AGE) >= 2;
        }
        if (block == Blocks.MELON || block == Blocks.PUMPKIN) {
            return true;
        }
        if (block instanceof ManaPodBlock) {
            return state.getValue(ManaPodBlock.AGE) == ManaPodBlock.RIPE;
        }
        return (block == Blocks.SUGAR_CANE || block == Blocks.CACTUS) && level.getBlockState(pos.below()).is(block);
    }

    public static boolean log(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(BlockTags.LOGS);
    }

    /** Walks to a block, chips at it for a while, then takes it. */
    abstract static class Reap extends GolemGoal {
        protected final float distance;
        private final int quickest;
        private final float perStrength;
        protected BlockPos target = BlockPos.ZERO;
        protected BlockState state = Blocks.AIR.defaultBlockState();
        protected int delay = -1;
        private int maxDelay = 1;
        private int mod = 1;
        protected int count;

        Reap(Golem golem, float divisor, int quickest, float perStrength) {
            super(golem);
            distance = Mth.ceil(golem.range() / divisor);
            this.quickest = quickest;
            this.perStrength = perStrength;
        }

        protected abstract BlockPos find();

        protected abstract boolean stillWorth();

        protected abstract void reap(ServerLevel level);

        protected abstract void next();

        protected boolean nearHome(int x, int y, int z) {
            BlockPos home = golem.home();
            return Math.abs(home.getX() - x) <= distance && Math.abs(home.getY() - y) <= distance
                    && Math.abs(home.getZ() - z) <= distance;
        }

        protected void aim(BlockPos at) {
            target = at;
            state = golem.level().getBlockState(at);
        }

        @Override
        public boolean canUse() {
            if (delay >= 0 || !golem.due() || !idle()) {
                return false;
            }
            BlockPos found = find();
            if (found == null) {
                return false;
            }
            aim(found);
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            // asked every other tick here, every tick in the original
            count -= 2;
            return golem.level().getBlockState(target) == state && count + 2 > 0 && (delay > 0 || stillWorth());
        }

        @Override
        public void start() {
            count = 200;
            golem.getNavigation().moveTo(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5, 1.0);
        }

        @Override
        public void stop() {
            golem.level().destroyBlockProgress(golem.getId(), target, -1);
            delay = -1;
            super.stop();
        }

        @Override
        public void tick() {
            Level level = golem.level();
            Vec3 centre = Vec3.atCenterOf(target);
            golem.getLookControl().setLookAt(centre.x, centre.y, centre.z, 30.0F, 30.0F);
            if (golem.distanceToSqr(centre) > 4.0) {
                return;
            }
            if (delay < 0) {
                float hardness = level.getBlockState(target).getDestroySpeed(level, target);
                delay = (int) Math.max(quickest, (20.0F - golem.strength() * perStrength) * hardness);
                maxDelay = delay;
                mod = delay / Math.round(delay / 6.0F);
            }
            if (delay <= 0) {
                return;
            }
            if (--delay > 0 && delay % mod == 0 && idle()) {
                golem.startAction();
                SoundType sound = state.getSoundType(level, target, golem);
                level.playSound(null, centre.x, centre.y, centre.z, sound.getBreakSound(), SoundSource.BLOCKS,
                        (sound.getVolume() + 0.7F) / 8.0F, sound.getPitch() * 0.5F);
                level.destroyBlockProgress(golem.getId(), target, (int) (9.0F * (1.0F - (float) delay / maxDelay)));
            }
            if (delay == 0 && level instanceof ServerLevel server) {
                count = 200;
                reap(server);
                golem.startAction();
                next();
            }
        }

        protected void restart(BlockPos at) {
            aim(at);
            delay = -1;
            start();
        }
    }

    public static class Harvest extends Reap {
        private final List<int[]> checklist = new ArrayList<>();

        public Harvest(Golem golem) {
            super(golem, 4.0F, 10, 2.0F);
        }

        @Override
        protected BlockPos find() {
            BlockPos home = golem.home();
            if (checklist.isEmpty()) {
                for (int a = (int) -distance; a <= distance; a++) {
                    for (int b = (int) -distance; b <= distance; b++) {
                        checklist.add(new int[] {home.getX() + a, home.getZ() + b});
                    }
                }
                Collections.shuffle(checklist, new java.util.Random(golem.getRandom().nextLong()));
            }
            int[] column = checklist.remove(0);
            for (int y = home.getY() - 3; y <= home.getY() + 3; y++) {
                BlockPos at = new BlockPos(column[0], y, column[1]);
                if (grown(golem.level(), at)) {
                    return at;
                }
            }
            return null;
        }

        @Override
        protected boolean stillWorth() {
            return !idle();
        }

        @Override
        protected void reap(ServerLevel level) {
            FakePlayer player = FakePlayerFactory.get(level, GolemUseGoal.PROFILE);
            player.setPos(golem.getX(), golem.getY(), golem.getZ());
            level.destroyBlock(target, true);
            if (golem.upgradeAmount(GolemParts.ORDER) > 0) {
                replant(level, player);
            }
        }

        private void replant(ServerLevel level, FakePlayer player) {
            AABB around = new AABB(golem.position(), golem.position()).inflate(6.0);
            for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, around)) {
                if (item.tickCount < 2) {
                    Vec3 away = item.position().subtract(golem.position()).normalize();
                    item.setDeltaMovement(-away.x / 4.0, 0.075, -away.z / 4.0);
                }
                boolean done = false;
                ItemStack stack = item.getItem().copy();
                if (stack.is(Items.COCOA_BEANS)) {
                    if (state.getBlock() instanceof CocoaBlock) {
                        Direction facing = state.getValue(CocoaBlock.FACING);
                        if (level.getBlockState(target.relative(facing)).is(BlockTags.JUNGLE_LOGS)) {
                            stack.shrink(1);
                            level.setBlock(target, Blocks.COCOA.defaultBlockState().setValue(CocoaBlock.FACING, facing),
                                    Block.UPDATE_ALL);
                        }
                    }
                    done = true;
                } else if (stack.is(ModItems.MANA_BEAN.get())) {
                    if (ManaPodBlock.canHang(level, target)) {
                        ItemStack bean = stack.copyWithCount(1);
                        stack.shrink(1);
                        BlockPos log = target.above();
                        if (!use(player, bean, log, Direction.DOWN)) {
                            level.setBlock(target, ModBlocks.MANA_POD.get().defaultBlockState(), Block.UPDATE_ALL);
                        }
                    }
                    done = true;
                } else {
                    for (int spot = 0; !stack.isEmpty() && spot < 9; spot++) {
                        BlockPos soil = target.offset(AROUND_X[spot], -1, AROUND_Z[spot]);
                        if (seed(stack) && use(player, stack.copyWithCount(1), soil, Direction.UP)) {
                            stack.shrink(1);
                        }
                    }
                }
                if (stack.isEmpty()) {
                    item.discard();
                } else {
                    item.setItem(stack);
                }
                if (done) {
                    break;
                }
            }
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }

        private static boolean seed(ItemStack stack) {
            return stack.getItem() instanceof BlockItem item && (item.getBlock() instanceof CropBlock
                    || item.getBlock() instanceof StemBlock || item.getBlock() instanceof NetherWartBlock);
        }

        private static boolean use(FakePlayer player, ItemStack stack, BlockPos on, Direction face) {
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            Vec3 hit = Vec3.atCenterOf(on).relative(face, 0.5);
            return stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                    new BlockHitResult(hit, face, on, false))).consumesAction();
        }

        @Override
        protected void next() {
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    for (int y = -1; y <= 1; y++) {
                        BlockPos at = target.offset(x, y, z);
                        if (nearHome(at.getX(), at.getY(), at.getZ()) && grown(golem.level(), at)) {
                            restart(at);
                            return;
                        }
                    }
                }
            }
        }
    }

    public static class Lumber extends Reap {
        public Lumber(Golem golem) {
            super(golem, 3.0F, 5, 3.0F);
        }

        @Override
        protected BlockPos find() {
            RandomSource random = golem.getRandom();
            BlockPos home = golem.home();
            Level level = golem.level();
            for (int tries = 0; tries < distance * 4.0F; tries++) {
                int x = (int) ((float) (home.getX() + random.nextInt((int) (1.0F + distance * 2.0F))) - distance);
                int y = (int) ((float) (home.getY() + random.nextInt((int) (1.0F + distance))) - distance / 2.0F);
                int z = (int) ((float) (home.getZ() + random.nextInt((int) (1.0F + distance * 2.0F))) - distance);
                BlockPos at = new BlockPos(x, y, z);
                if (log(level, at)) {
                    double closest = golem.distanceToSqr(Vec3.atCenterOf(at));
                    for (BlockPos lower = at.below(); log(level, lower)
                            && golem.distanceToSqr(Vec3.atCenterOf(lower)) < closest; lower = lower.below()) {
                        at = lower;
                        closest = golem.distanceToSqr(Vec3.atCenterOf(lower));
                    }
                    return at;
                }
            }
            return null;
        }

        @Override
        protected boolean stillWorth() {
            return log(golem.level(), target) || !idle();
        }

        @Override
        protected void reap(ServerLevel level) {
            level.levelEvent(2001, target, Block.getId(state));
            BlockPos furthest = ElementalAxeItem.furthest(level, target, state.getBlock());
            if (level.getBlockState(furthest).getDestroySpeed(level, furthest) >= 0.0F
                    && level.destroyBlock(furthest, true)) {
                me.moonscenty.thaumicrekindled.block.LeafFall.after(level, furthest);
            }
        }

        @Override
        protected void next() {
            if (log(golem.level(), target)) {
                restart(target);
                return;
            }
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    for (int y = -1; y <= 1; y++) {
                        BlockPos at = target.offset(x, y, z);
                        if (nearHome(at.getX(), at.getY(), at.getZ()) && log(golem.level(), at)) {
                            restart(at);
                            return;
                        }
                    }
                }
            }
        }
    }
}
