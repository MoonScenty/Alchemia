package me.moonscenty.thaumicrekindled.block.entity;

import me.moonscenty.thaumicrekindled.block.ArcanePillarBlock;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.crafting.InfusionInput;
import me.moonscenty.thaumicrekindled.crafting.InfusionRecipe;
import me.moonscenty.thaumicrekindled.crafting.ModRecipes;
import me.moonscenty.thaumicrekindled.essentia.EssentiaReach;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import me.moonscenty.thaumicrekindled.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class InfusionMatrixBlockEntity extends SyncedBlockEntity implements me.moonscenty.thaumicrekindled.aspect.ShownAspects {
    // ticks per cycle with no altar upgrades; one step is half a cycle
    public static final int CYCLE = 20;
    // costs are percentages of the recipe price
    public static final int FULL_COST = 100;

    // original's values
    // original's values
    private static final int RING = 8;
    private static final int DEEP = 10;
    private static final int DRY_FOR = 100;
    private static final int FORMED = 1;
    // original PacketFXInfusionSource: a stand being eaten, or a player paying levels
    private static final int FROM_STAND = 2;
    private static final int FROM_PLAYER = 3;
    private static final int STAND_SHOWS = 60;
    private static final int PLAYER_SHOWS = 15;
    private long dryUntil;
    private static final int STEADIED = 12;
    private static final int STEADIED_UP = 5;
    private static final int JARS = 12;
    private static final int UNDER = 2;
    // original's value
    private static final int EATS_FOR = 5;
    private static final double XP_REACH = 10.0;
    private static final int XP_PAUSE = 20;
    // mishap chance per step: instability in MISHAP
    private static final int MISHAP = 500;
    // instability cap
    public static final int WORST = 25;
    private static final int HUMS_EVERY = 65;

    // corner stones are not neighbours, so nothing notifies the matrix when one breaks; poll
    private static final int LOOKS_ROUND = 20;

    private boolean awake;
    private ResourceLocation working;
    // receives the warp; not saved
    private java.util.UUID worker;
    private AspectList owed = AspectList.EMPTY;
    private List<BlockPos> ring = List.of();
    private int instability;
    private ItemStack central = ItemStack.EMPTY;
    private int recipeShake;
    // original recipeIngredients: what is still to be drawn from the ring, in the recipe's order
    private List<Ingredient> remaining = List.of();
    private int eating;
    private int experience;
    private List<ResourceLocation> asked = List.of();
    private int cycle = CYCLE;
    private int cost = FULL_COST;
    private int counter;
    // a timestamp, not a counter, so the client can animate without per-tick sync
    // original startUp and craftCount: client side, for drawing only
    private float startUp;
    private int craftCount;
    private int watch;
    private int humming = -1;
    private final java.util.Map<BlockPos, Integer> standsShown = new java.util.HashMap<>();
    private final java.util.Map<Integer, Integer> playersShown = new java.util.HashMap<>();

    public InfusionMatrixBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INFUSION_MATRIX.get(), pos, state);
    }

    public boolean busy() {
        return working != null;
    }

    public boolean awake() {
        return awake;
    }

    public int instability() {
        return instability;
    }

    public int cycle() {
        return cycle;
    }

    public int cost() {
        return cost;
    }

    public float startUp() {
        return startUp;
    }

    public int craftCount() {
        return craftCount;
    }

    public AspectList owed() {
        return owed;
    }

    public static final List<Vec3i> CORNERS = List.of(
            new Vec3i(1, -2, -1),
            new Vec3i(1, -2, 1),
            new Vec3i(-1, -2, 1),
            new Vec3i(-1, -2, -1));

    // original fitInfusionAltar: bricks below, arcane stone above, at all four corners
    private boolean built(Level level) {
        return standing(level, ModBlocks.ARCANE_STONE_BRICKS.block().get(), ModBlocks.ARCANE_STONE.get());
    }

    // original validLocation: the pedestal and four pillars
    public boolean formed(Level level) {
        return standing(level, ModBlocks.ARCANE_PILLAR.get(), ModBlocks.ARCANE_PILLAR.get());
    }

    // original: the cells between the corners are empty, bar the pedestal, and so is the ring round the matrix
    private boolean clear(Level level) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                for (int down = 0; down <= UNDER; down++) {
                    if (down == 0 && x == 0 && z == 0) {
                        continue;
                    }
                    boolean corner = down > 0 && x != 0 && z != 0;
                    boolean pedestal = x == 0 && z == 0 && down == UNDER;
                    if (!corner && !pedestal && !level.isEmptyBlock(worldPosition.offset(x, -down, z))) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private boolean standing(Level level, Block foot, Block head) {
        if (!(level.getBlockEntity(worldPosition.below(UNDER)) instanceof ArcanePedestalBlockEntity)) {
            return false;
        }
        for (Vec3i corner : CORNERS) {
            BlockPos at = worldPosition.offset(corner);
            if (!level.getBlockState(at).is(foot) || !level.getBlockState(at.above()).is(head)) {
                return false;
            }
        }
        return true;
    }

    // each pedestal adds instability; an identical pedestal mirrored across the matrix cancels it
    public int symmetry(Level level) {
        int against = 0;
        for (BlockPos at : around(level, worldPosition)) {
            ArcanePedestalBlockEntity stand = stand(level, at);
            if (stand == null) {
                continue;
            }
            boolean holding = !stand.held().isEmpty();
            against += holding ? 3 : 2;

            ArcanePedestalBlockEntity opposite = stand(level, mirror(at));
            if (opposite != null && level.getBlockState(mirror(at)).is(level.getBlockState(at).getBlock())) {
                against -= 2;
                if (holding && !opposite.held().isEmpty()) {
                    against -= 1;
                }
            }
        }
        // original: the stabilisers' tenths join the whole points before truncating
        return (10 * against + steadying(level)) / 10;
    }

    // read once when a working starts; rebuilding mid-work does not change its terms
    private void reckon(Level level) {
        cycle = CYCLE;
        cost = FULL_COST;
    }

    // discounts round down; an aspect discounted to zero is dropped
    private AspectList priced(AspectList asked) {
        if (cost == FULL_COST) {
            return asked;
        }
        AspectList paying = AspectList.EMPTY;
        for (Holder<Aspect> aspect : asked.asMap().keySet()) {
            int points = asked.get(aspect) * cost / FULL_COST;
            if (points > 0) {
                paying = paying.add(aspect, points);
            }
        }
        return paying;
    }

    private BlockPos mirror(BlockPos at) {
        return new BlockPos(2 * worldPosition.getX() - at.getX(), at.getY(),
                2 * worldPosition.getZ() - at.getZ());
    }

    // in tenths: mirrored pairs steady, unpaired ones destabilise
    private int steadying(Level level) {
        int tenths = 0;
        for (int east = -STEADIED; east <= STEADIED; east++) {
            for (int south = -STEADIED; south <= STEADIED; south++) {
                if (east == 0 && south == 0) {
                    continue;
                }
                for (int up = -DEEP; up <= STEADIED_UP; up++) {
                    BlockPos at = worldPosition.offset(east, up, south);
                    if (!level.getBlockState(at).is(ModTags.Blocks.STABILISES_INFUSION)) {
                        continue;
                    }
                    tenths += level.getBlockState(mirror(at)).is(ModTags.Blocks.STABILISES_INFUSION) ? -1 : 1;
                }
            }
        }
        return tenths;
    }

    private void raise(Level level) {
        BlockState pillar = ModBlocks.ARCANE_PILLAR.get().defaultBlockState();
        for (int i = 0; i < CORNERS.size(); i++) {
            BlockPos foot = worldPosition.offset(CORNERS.get(i));
            BlockState turned = pillar.setValue(ArcanePillarBlock.TURN, 3 - i);
            level.setBlock(foot, turned.setValue(ArcanePillarBlock.TOP, false), Block.UPDATE_ALL);
            level.setBlock(foot.above(), turned.setValue(ArcanePillarBlock.TOP, true), Block.UPDATE_ALL);
        }
    }

    // original WandManager.createInfusionAltar: 25 of each primal
    public static AspectList formingCost() {
        return AspectList.eachPrimal(25);
    }

    public Woken wake(Player player, ItemStack wand) {
        if (level == null || level.isClientSide) {
            return Woken.NOTHING;
        }
        // original: a formed altar that fell asleep wakes again for nothing
        if (!awake && formed(level)) {
            awake = true;
            watch = 0;
            changed();
            return Woken.WOKEN;
        }
        if (!awake) {
            if (!built(level) || !clear(level)) {
                return Woken.UNBUILT;
            }
            if (!PlayerKnowledge.of(player).hasResearch(me.moonscenty.thaumicrekindled.ThaumicRekindled.id("infusion"))
                    || !me.moonscenty.thaumicrekindled.item.VisHolder.pay(wand, formingCost(), player,
                            me.moonscenty.thaumicrekindled.item.VisHolder.Spending.CRAFTING)) {
                return Woken.UNPAID;
            }
            raise(level);
            level.blockEvent(worldPosition, getBlockState().getBlock(), FORMED, 0);
            awake = true;
            watch = 0;
            changed();
            return Woken.WOKEN;
        }
        if (busy()) {
            return Woken.BUSY;
        }
        return start(player) ? Woken.STARTED : Woken.NOTHING;
    }

    public enum Woken {
        UNBUILT,
        UNPAID,
        WOKEN,
        STARTED,
        BUSY,
        NOTHING
    }

    public boolean start(Player player) {
        if (level == null || level.isClientSide || busy() || !awake) {
            return false;
        }
        ArcanePedestalBlockEntity under = stand(level, worldPosition.below(UNDER));
        if (under == null || under.held().isEmpty()) {
            return false;
        }

        List<BlockPos> stands = around(level, worldPosition);
        List<ItemStack> standing = new ArrayList<>();
        List<BlockPos> holding = new ArrayList<>();
        for (BlockPos at : stands) {
            ArcanePedestalBlockEntity stand = stand(level, at);
            if (stand != null && !stand.held().isEmpty()) {
                standing.add(stand.held());
                holding.add(at);
            }
        }

        InfusionInput laid = new InfusionInput(under.held(), standing);
        // original: recipes the worker has not learned are passed over, not refused
        Optional<RecipeHolder<InfusionRecipe>> found = level.getRecipeManager()
                .getRecipesFor(ModRecipes.INFUSION.get(), laid, level).stream()
                .filter(holder -> me.moonscenty.thaumicrekindled.research.RecipeGates.known(player, holder.id(),
                        holder.value().research()))
                .findFirst();
        if (found.isEmpty()) {
            return false;
        }

        InfusionRecipe recipe = found.get().value();
        working = found.get().id();
        worker = player != null ? player.getUUID() : null;
        reckon(level);
        owed = priced(recipe.essentiaFor(under.held()));
        asked = owed.sortedByName().stream().map(aspect -> aspect.value().id()).toList();
        ring = List.copyOf(holding);
        central = under.held().copy();
        remaining = List.copyOf(recipe.components(under.held()));
        eating = 0;
        experience = recipe.experienceFor(under.held(), level.registryAccess());
        // not capped at WORST here; only shake() caps it (original)
        recipeShake = recipe.instabilityFor(under.held());
        instability = recipeShake + symmetry(level);
        counter = 0;
        level.playSound(null, worldPosition, ModSounds.CRAFT_START.get(), SoundSource.BLOCKS, 0.5F, 1.0F);
        changed();
        return true;
    }


    public static void tick(Level level, BlockPos pos, BlockState state, InfusionMatrixBlockEntity matrix) {
        if (!matrix.awake) {
            return;
        }
        if (++matrix.watch % (matrix.busy() ? matrix.cycle : LOOKS_ROUND) == 0 && !matrix.formed(level)) {
            matrix.sleep(level);
            return;
        }
        if (!matrix.busy()) {
            return;
        }
        if (++matrix.counter < Math.max(1, matrix.cycle / 2)) {
            return;
        }
        matrix.counter = 0;
        matrix.turn((ServerLevel) level, pos);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, InfusionMatrixBlockEntity matrix) {
        matrix.windUp();
        matrix.showSources(level, pos);
        if (!matrix.busy() || !matrix.awake) {
            matrix.humming = -1;
            return;
        }
        me.moonscenty.thaumicrekindled.client.InfusionEffects.runes(level, pos);
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.5;
        double z = pos.getZ() + 0.5;
        me.moonscenty.thaumicrekindled.client.InfusionEffects.crackle(level, pos, matrix.instability);
        if (++matrix.humming == 0) {
            level.playLocalSound(x, y, z, ModSounds.INFUSER_START.get(), SoundSource.BLOCKS, 0.5F, 1.0F, false);
        } else if (matrix.humming % HUMS_EVERY == 0) {
            level.playLocalSound(x, y, z, ModSounds.INFUSER.get(), SoundSource.BLOCKS, 0.5F, 1.0F, false);
        }
    }

    private void showSources(Level level, BlockPos pos) {
        standsShown.replaceAll((stand, left) -> left - 1);
        standsShown.values().removeIf(left -> left < 0);
        standsShown.keySet().forEach(stand -> me.moonscenty.thaumicrekindled.client.InfusionEffects.fromStand(level, pos,
                stand));
        playersShown.replaceAll((entity, left) -> left - 1);
        playersShown.values().removeIf(left -> left < 0);
        playersShown.keySet().forEach(entity -> me.moonscenty.thaumicrekindled.client.InfusionEffects.fromPlayer(level,
                pos, entity));
    }

    // original doEffects: craftCount runs free while crafting, then falls back from 50
    private void windUp() {
        if (busy() && awake) {
            craftCount++;
        } else if (craftCount > 0) {
            craftCount = Math.min(50, Math.max(0, craftCount - 2));
        }
        if (awake && startUp < 1.0F) {
            startUp += Math.max(startUp / 10.0F, 0.001F);
            if (startUp > 0.999F) {
                startUp = 1.0F;
            }
        } else if (!awake && startUp > 0.0F) {
            startUp -= startUp / 10.0F;
            if (startUp < 0.001F) {
                startUp = 0.0F;
            }
        }
    }

    private void turn(ServerLevel level, BlockPos pos) {
        ArcanePedestalBlockEntity under = stand(level, pos.below(UNDER));
        InfusionRecipe recipe = recipe(level);
        boolean valid = recipe != null && under != null && !under.held().isEmpty()
                && ItemStack.isSameItemSameComponents(under.held(), central);
        if (!valid || instability > 0 && level.random.nextInt(MISHAP) <= instability) {
            InfusionMishaps.strike(level, pos);
            // a mishap uses up the whole step
            if (valid) {
                return;
            }
        }
        if (!valid) {
            fail(level, pos);
            return;
        }

        if (experience > 0) {
            spend(level, pos);
            return;
        }
        if (!owed.isEmpty()) {
            drink(level, pos);
            return;
        }
        if (remaining.isEmpty()) {
            finish(level, pos, under, recipe);
            return;
        }
        eat(level);
    }

    // original: a level from whoever stands near, a second apart; with none to give, the essentia owed creeps up
    private void spend(ServerLevel level, BlockPos pos) {
        List<Player> near = level.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(pos)
                .inflate(XP_REACH));
        if (near.isEmpty()) {
            return;
        }
        for (Player giving : near) {
            if (giving.experienceLevel > 0) {
                giving.giveExperienceLevels(-1);
                experience--;
                giving.hurt(level.damageSources().magic(), level.random.nextInt(2));
                level.blockEvent(pos, getBlockState().getBlock(), FROM_PLAYER, giving.getId());
                level.playSound(null, giving.getX(), giving.getY(), giving.getZ(), SoundEvents.FIRE_EXTINGUISH,
                        SoundSource.PLAYERS, 1.0F, 2.0F + level.random.nextFloat() * 0.4F);
                counter = Math.max(1, cycle / 2) - XP_PAUSE;
                changed();
                return;
            }
        }
        if (!asked.isEmpty() && level.random.nextInt(3) == 0) {
            ResourceLocation more = asked.get(level.random.nextInt(asked.size()));
            me.moonscenty.thaumicrekindled.registry.ModAspects.REGISTRY.getHolder(more)
                    .ifPresent(aspect -> owed = owed.add(aspect, 1));
            if (level.random.nextInt(Math.max(1, 50 - recipeShake * 2)) == 0) {
                shake();
            }
            changed();
        }
    }

    // original: recipe order, and one aspect not found leaves the jars unsought for ten seconds
    private void drink(ServerLevel level, BlockPos pos) {
        for (Holder<Aspect> aspect : List.copyOf(owed.asMap().keySet())) {
            BlockPos from = level.getGameTime() < dryUntil ? null
                    : EssentiaReach.drainForInfusion(level, pos, aspect, JARS);
            if (from == null && level.getGameTime() >= dryUntil) {
                dryUntil = level.getGameTime() + DRY_FOR;
            }
            if (from != null) {
                owed = owed.reduce(aspect, 1);
                EssentiaReach.thread(level, from, pos.below(), aspect.value().color());
                changed();
                return;
            }
            if (level.random.nextInt(Math.max(1, 100 - recipeShake * 3)) == 0) {
                shake();
            }
        }
        changed();
    }

    // a missing ring item stalls the work: it asks for extra essentia and may shake (original)
    private void eat(ServerLevel level) {
        List<BlockPos> stands = around(level, worldPosition);
        for (int index = 0; index < remaining.size(); index++) {
            Ingredient wanted = remaining.get(index);
            for (BlockPos at : stands) {
                ArcanePedestalBlockEntity stand = stand(level, at);
                if (stand == null || stand.held().isEmpty() || !wanted.test(stand.held())) {
                    continue;
                }
                if (eating == 0) {
                    eating = EATS_FOR;
                    level.blockEvent(worldPosition, getBlockState().getBlock(), FROM_STAND,
                            ArcanePedestalBlockEntity.pack(at.subtract(worldPosition)));
                } else if (eating-- <= 1) {
                    ItemStack left = stand.held().getCraftingRemainingItem();
                    stand.hold(left.isEmpty() ? ItemStack.EMPTY : left.copy());
                    List<Ingredient> rest = new ArrayList<>(remaining);
                    rest.remove(index);
                    remaining = List.copyOf(rest);
                }
                changed();
                return;
            }
            if (!asked.isEmpty() && level.random.nextInt(1 + index) == 0) {
                ResourceLocation more = asked.get(level.random.nextInt(asked.size()));
                me.moonscenty.thaumicrekindled.registry.ModAspects.REGISTRY.getHolder(more)
                        .ifPresent(aspect -> owed = owed.add(aspect, 1));
                if (level.random.nextInt(Math.max(1, 50 - recipeShake * 2)) == 0) {
                    shake();
                }
                changed();
            }
        }
    }

    private void shake() {
        instability = Math.min(WORST, instability + 1);
    }

    private void finish(ServerLevel level, BlockPos pos, ArcanePedestalBlockEntity under, InfusionRecipe recipe) {
        // assembled rather than read off the recipe: enchanting recipes return the input itself
        ItemStack before = under.held();
        ItemStack made = recipe.assemble(new InfusionInput(before, List.of()), level.registryAccess());
        under.hold(made);
        level.blockEvent(under.getBlockPos(), under.getBlockState().getBlock(), ArcanePedestalBlockEntity.DONE, 0);
        if (worker != null) {
            me.moonscenty.thaumicrekindled.player.CraftWarp.made(level.getPlayerByUUID(worker), made);
        }
        stop();
    }

    private void fail(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, ModSounds.CRAFT_FAIL.get(), SoundSource.BLOCKS, 1.0F, 0.6F);
        stop();
    }

    private void stop() {
        working = null;
        owed = AspectList.EMPTY;
        ring = List.of();
        central = ItemStack.EMPTY;
        remaining = List.of();
        asked = List.of();
        eating = 0;
        experience = 0;
        recipeShake = 0;
        instability = 0;
        counter = 0;
        cycle = CYCLE;
        cost = FULL_COST;
        changed();
    }

    // original: a broken altar only halts the working, which goes on once the altar is formed again
    public void sleep(Level level) {
        awake = false;
        watch = 0;
        changed();
    }

    @Override
    public boolean triggerEvent(int id, int data) {
        if (id == FORMED) {
            if (level != null && level.isClientSide) {
                me.moonscenty.thaumicrekindled.client.InfusionEffects.formed(level, worldPosition);
            }
            return true;
        }
        if (id == FROM_STAND || id == FROM_PLAYER) {
            if (level != null && level.isClientSide) {
                if (id == FROM_STAND) {
                    standsShown.put(worldPosition.offset(ArcanePedestalBlockEntity.unpack(data)), STAND_SHOWS);
                } else {
                    playersShown.put(data, PLAYER_SHOWS);
                }
            }
            return true;
        }
        return super.triggerEvent(id, data);
    }

    public void collapse(Level level) {
        // original breakBlock: broken mid-working, it blows up
        if (busy()) {
            level.explode(null, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                    2.0F, Level.ExplosionInteraction.BLOCK);
        }
        sleep(level);
    }

    public void steady() {
        instability = 0;
        changed();
    }

    private InfusionRecipe recipe(Level level) {
        if (working == null) {
            return null;
        }
        return level.getRecipeManager().byKey(working)
                .map(RecipeHolder::value)
                .filter(InfusionRecipe.class::isInstance)
                .map(InfusionRecipe.class::cast)
                .orElse(null);
    }

    private static ArcanePedestalBlockEntity stand(Level level, BlockPos at) {
        return level.getBlockEntity(at) instanceof ArcanePedestalBlockEntity stand ? stand : null;
    }

    // only the topmost pedestal in each column counts
    public static List<BlockPos> around(Level level, BlockPos pos) {
        List<BlockPos> found = new ArrayList<>();
        for (int east = -RING; east <= RING; east++) {
            for (int south = -RING; south <= RING; south++) {
                if (east == 0 && south == 0) {
                    continue;
                }
                for (int down = 1; down <= DEEP; down++) {
                    BlockPos at = pos.offset(east, -down, south);
                    if (level.getBlockEntity(at) instanceof ArcanePedestalBlockEntity) {
                        found.add(at);
                        break;
                    }
                }
            }
        }
        return found;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        awake = tag.getBoolean("awake");
        working = tag.contains("working") ? ResourceLocation.parse(tag.getString("working")) : null;
        owed = AspectList.read(tag, "owed", registries);
        instability = tag.getInt("instability");
        recipeShake = tag.getInt("recipe_shake");
        eating = tag.getInt("eating");
        experience = tag.getInt("experience");
        var context = registries.createSerializationContext(NbtOps.INSTANCE);
        central = tag.contains("central")
                ? ItemStack.CODEC.parse(context, tag.get("central")).result().orElse(ItemStack.EMPTY)
                : ItemStack.EMPTY;
        remaining = tag.contains("remaining")
                ? Ingredient.CODEC_NONEMPTY.listOf().parse(context, tag.get("remaining")).result().map(List::copyOf)
                        .orElse(List.of())
                : List.of();
        List<ResourceLocation> wanted = new ArrayList<>();
        for (var name : tag.getList("asked", net.minecraft.nbt.Tag.TAG_STRING)) {
            wanted.add(ResourceLocation.parse(name.getAsString()));
        }
        asked = List.copyOf(wanted);
        cycle = tag.contains("cycle") ? tag.getInt("cycle") : CYCLE;
        cost = tag.contains("cost") ? tag.getInt("cost") : FULL_COST;
        List<BlockPos> stands = new ArrayList<>();
        for (long packed : tag.getLongArray("ring")) {
            stands.add(BlockPos.of(packed));
        }
        ring = List.copyOf(stands);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (awake) {
            tag.putBoolean("awake", true);
        }
        if (working != null) {
            tag.putString("working", working.toString());
        }
        AspectList.write(tag, "owed", owed, registries);
        tag.putInt("instability", instability);
        tag.putInt("recipe_shake", recipeShake);
        tag.putInt("eating", eating);
        tag.putInt("experience", experience);
        var context = registries.createSerializationContext(NbtOps.INSTANCE);
        if (!central.isEmpty()) {
            ItemStack.CODEC.encodeStart(context, central).result().ifPresent(written -> tag.put("central", written));
        }
        if (!remaining.isEmpty()) {
            Ingredient.CODEC_NONEMPTY.listOf().encodeStart(context, remaining).result()
                    .ifPresent(written -> tag.put("remaining", written));
        }
        net.minecraft.nbt.ListTag names = new net.minecraft.nbt.ListTag();
        asked.forEach(name -> names.add(net.minecraft.nbt.StringTag.valueOf(name.toString())));
        tag.put("asked", names);
        tag.putInt("cycle", cycle);
        tag.putInt("cost", cost);
        tag.putLongArray("ring", ring.stream().mapToLong(BlockPos::asLong).toArray());
    }

    @Override
    public java.util.Map<net.minecraft.core.Holder<me.moonscenty.thaumicrekindled.aspect.Aspect>, Integer> shownAspects() {
        return owed.asMap();
    }
}
