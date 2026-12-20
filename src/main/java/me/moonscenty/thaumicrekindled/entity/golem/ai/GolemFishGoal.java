package me.moonscenty.thaumicrekindled.entity.golem.ai;

import java.util.List;
import java.util.Optional;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import me.moonscenty.thaumicrekindled.entity.golem.GolemBobber;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/** Original AIFish: casts a bobber at open water near home and now and then lands a catch. */
public class GolemFishGoal extends GolemGoal {
    // original LOOTCRAP, LOOTRARE and LOOTFISH
    private static final List<Haul> JUNK = List.of(
            new Haul(new ItemStack(Items.LEATHER_BOOTS), 10, 0.9F, false),
            new Haul(new ItemStack(Items.LEATHER), 10, 0.0F, false),
            new Haul(new ItemStack(Items.BONE), 10, 0.0F, false),
            new Haul(PotionContents.createItemStack(Items.POTION, Potions.WATER), 10, 0.0F, false),
            new Haul(new ItemStack(Items.STRING), 5, 0.0F, false),
            new Haul(new ItemStack(Items.FISHING_ROD), 2, 0.9F, false),
            new Haul(new ItemStack(Items.BOWL), 10, 0.0F, false),
            new Haul(new ItemStack(Items.STICK), 5, 0.0F, false),
            new Haul(new ItemStack(Items.INK_SAC, 10), 5, 0.0F, false),
            new Haul(new ItemStack(Blocks.TRIPWIRE_HOOK), 10, 0.0F, false),
            new Haul(new ItemStack(Items.ROTTEN_FLESH), 10, 0.0F, false));
    private static final List<Haul> TREASURE = List.of(
            new Haul(new ItemStack(Blocks.LILY_PAD), 1, 0.0F, false),
            new Haul(new ItemStack(Items.NAME_TAG), 1, 0.0F, false),
            new Haul(new ItemStack(Items.SADDLE), 1, 0.0F, false),
            new Haul(new ItemStack(Items.BOW), 1, 0.25F, true),
            new Haul(new ItemStack(Items.FISHING_ROD), 1, 0.25F, true),
            new Haul(new ItemStack(Items.BOOK), 1, 0.0F, true));
    private static final List<Haul> FISH = List.of(
            new Haul(new ItemStack(Items.COD), 60, 0.0F, false),
            new Haul(new ItemStack(Items.SALMON), 25, 0.0F, false),
            new Haul(new ItemStack(Items.TROPICAL_FISH), 2, 0.0F, false),
            new Haul(new ItemStack(Items.PUFFERFISH), 13, 0.0F, false));

    /** One line of a catch table: the item, its weight, how worn it may come up, and whether it is enchanted. */
    private record Haul(ItemStack stack, int weight, float worn, boolean enchanted) implements WeightedEntry {
        @Override
        public net.minecraft.util.random.Weight getWeight() {
            return net.minecraft.util.random.Weight.of(weight);
        }

        ItemStack roll(ServerLevel level, RandomSource random) {
            ItemStack out = stack.copy();
            if (worn > 0.0F) {
                int most = (int) (worn * stack.getMaxDamage());
                int damage = out.getMaxDamage() - random.nextInt(random.nextInt(most) + 1);
                out.setDamageValue(Mth.clamp(damage, 1, most));
            }
            if (enchanted) {
                out = EnchantmentHelper.enchantItem(random, out, 30, level.registryAccess(), Optional.empty());
            }
            return out;
        }
    }

    private final float distance;
    private float quality;
    private int count;
    @Nullable
    private BlockPos target;
    @Nullable
    private GolemBobber bobber;

    public GolemFishGoal(Golem golem) {
        super(golem);
        distance = Mth.ceil(golem.range() / 2.0F);
    }

    @Override
    public boolean canUse() {
        if (target != null || count > 0 || !golem.due() || !idle()) {
            return false;
        }
        if (bobber != null) {
            bobber.discard();
        }
        BlockPos water = findWater();
        if (water == null) {
            return false;
        }
        target = water;
        quality = 0.0F;
        Level level = golem.level();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos beside = water.relative(side);
            if (open(level, beside)) {
                quality += 3.0E-5F;
                if (level.canSeeSky(beside.above())) {
                    quality += 3.0E-5F;
                }
                for (int depth = 1; depth <= 3; depth++) {
                    if (level.getBlockState(beside.below(depth)).is(Blocks.WATER)) {
                        quality += 1.5E-5F;
                    }
                }
            }
        }
        golem.playSound(SoundEvents.ARROW_SHOOT, 0.5F, 0.4F / (level.random.nextFloat() * 0.4F + 0.8F));
        bobber = new GolemBobber(level, golem, water);
        return level.addFreshEntity(bobber);
    }

    private static boolean open(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(Blocks.WATER) && level.isEmptyBlock(pos.above());
    }

    @Override
    public boolean canContinueToUse() {
        // asked every other tick here, every tick in the original
        count -= 2;
        return bobber != null && bobber.isAlive() && target != null && count + 2 > 0;
    }

    @Override
    public void start() {
        count = 300 + golem.level().random.nextInt(200);
        golem.startRightArm();
    }

    @Override
    public void stop() {
        if (bobber != null) {
            bobber.discard();
        }
        target = null;
        count = -1;
        super.stop();
    }

    @Override
    public void tick() {
        if (target == null || !(golem.level() instanceof ServerLevel level)) {
            return;
        }
        golem.getLookControl().setLookAt(target.getX() + 0.5, target.getY() + 1.0, target.getZ() + 0.5, 30.0F, 30.0F);
        float chance = quality + golem.strength() * 1.5E-4F;
        if (level.random.nextFloat() >= chance) {
            return;
        }
        golem.startRightArm();
        int hauls = 1;
        int air = golem.upgradeAmount(GolemParts.AIR);
        if (air > 0 && level.random.nextInt(10) < air) {
            hauls++;
        }
        boolean fire = golem.upgradeAmount(GolemParts.FIRE) > 0;
        for (int haul = 0; haul < hauls; haul++) {
            ItemStack caught = roll(level);
            if (fire) {
                ItemStack cooked = level.getRecipeManager()
                        .getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(caught), level)
                        .map(recipe -> recipe.value().getResultItem(level.registryAccess()))
                        .orElse(ItemStack.EMPTY);
                if (!cooked.isEmpty()) {
                    caught = cooked.copy();
                }
            }
            ItemEntity item = new ItemEntity(level, target.getX() + 0.5, target.getY() + 1.0, target.getZ() + 0.5,
                    caught);
            if (fire) {
                item.igniteForSeconds(2.0F);
            }
            item.setPickUpDelay(20);
            double dx = golem.getX() + level.random.nextFloat() - level.random.nextFloat() - target.getX() + 0.5;
            double dy = golem.getY() - target.getY() + 1.0;
            double dz = golem.getZ() + level.random.nextFloat() - level.random.nextFloat() - target.getZ() + 0.5;
            double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
            item.setDeltaMovement(dx * 0.1, dy * 0.1 + Math.sqrt(length) * 0.08, dz * 0.1);
            level.addFreshEntity(item);
        }
        if (bobber != null) {
            bobber.playSound(SoundEvents.GENERIC_SPLASH, 0.15F,
                    1.0F + (level.random.nextFloat() - level.random.nextFloat()) * 0.4F);
            level.sendParticles(ParticleTypes.SPLASH, bobber.getX(), bobber.getY() + 0.5, bobber.getZ(),
                    20 + level.random.nextInt(20), 0.1, 0.0, 0.1, 0.0);
            bobber.discard();
        }
        target = null;
    }

    @Nullable
    private BlockPos findWater() {
        RandomSource random = golem.getRandom();
        BlockPos home = golem.home();
        for (int tries = 0; tries < distance * 2.0F; tries++) {
            int x = (int) ((float) (home.getX() + random.nextInt((int) (1.0F + distance * 2.0F))) - distance);
            int y = (int) ((float) (home.getY() + random.nextInt((int) (1.0F + distance))) - distance / 2.0F);
            int z = (int) ((float) (home.getZ() + random.nextInt((int) (1.0F + distance * 2.0F))) - distance);
            BlockPos at = new BlockPos(x, y, z);
            if (open(golem.level(), at)) {
                return at;
            }
        }
        return null;
    }

    private ItemStack roll(ServerLevel level) {
        RandomSource random = level.random;
        float roll = random.nextFloat();
        float junk = 0.1F - golem.upgradeAmount(GolemParts.ENTROPY) * 0.025F;
        float treasure = 0.05F + golem.upgradeAmount(GolemParts.ORDER) * 0.0125F;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos beside = target.relative(side);
            if (open(level, beside)) {
                junk -= 0.005F;
                treasure += 0.00125F;
                if (level.canSeeSky(beside.above())) {
                    junk -= 0.005F;
                    treasure += 0.00125F;
                }
                for (int depth = 1; depth <= 3; depth++) {
                    if (level.getBlockState(beside.below(depth)).is(Blocks.WATER)) {
                        treasure += 0.001F;
                    }
                }
            }
        }
        junk = Mth.clamp(junk, 0.0F, 1.0F);
        treasure = Mth.clamp(treasure, 0.0F, 1.0F);
        List<Haul> table;
        if (roll < junk) {
            table = JUNK;
        } else if (roll - junk < treasure) {
            table = TREASURE;
        } else {
            table = FISH;
        }
        return WeightedRandom.getRandomItem(random, table).orElseThrow().roll(level, random);
    }
}
