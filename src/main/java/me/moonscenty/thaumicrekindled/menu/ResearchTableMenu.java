package me.moonscenty.thaumicrekindled.menu;

import java.util.Optional;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.block.entity.ResearchTableBlockEntity;
import me.moonscenty.thaumicrekindled.item.ResearchNoteItem;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModMenus;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import me.moonscenty.thaumicrekindled.research.HexGrid;
import me.moonscenty.thaumicrekindled.research.NoteSolving;
import me.moonscenty.thaumicrekindled.research.ResearchNote;
import me.moonscenty.thaumicrekindled.research.ModResearch;
import me.moonscenty.thaumicrekindled.research.ResearchEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ResearchTableMenu extends ThaumicRekindledMenu {
    public static final int SLOT_TOOLS = ResearchTableBlockEntity.SLOT_TOOLS;
    public static final int SLOT_NOTES = ResearchTableBlockEntity.SLOT_NOTES;
    private static final int TABLE_SLOTS = 2;

    private static final int TOOLS_X = 14;
    private static final int NOTES_X = 70;
    private static final int TABLE_Y = 10;
    private static final int PACK_X = 48;
    private static final int PACK_Y = 175;

    // the button the original sent to copy a solved note
    public static final int COPY_BUTTON = 5;

    private final Container table;
    private final ContainerLevelAccess access;
    private final BlockPos pos;

    public ResearchTableMenu(int id, Inventory inventory, RegistryFriendlyByteBuf extra) {
        this(id, inventory, new SimpleContainer(TABLE_SLOTS), ContainerLevelAccess.NULL, extra.readBlockPos());
    }

    public ResearchTableMenu(int id, Inventory inventory, Container table, ContainerLevelAccess access, BlockPos pos) {
        super(ModMenus.RESEARCH_TABLE.get(), id);
        this.table = table;
        this.access = access;
        this.pos = pos;
        checkContainerSize(table, TABLE_SLOTS);

        addSlot(new Slot(table, SLOT_TOOLS, TOOLS_X, TABLE_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return table.canPlaceItem(SLOT_TOOLS, stack);
            }
        });
        addSlot(new Slot(table, SLOT_NOTES, NOTES_X, TABLE_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return table.canPlaceItem(SLOT_NOTES, stack);
            }
        });

        addPlayerInventory(inventory, PACK_X, PACK_Y);
    }

    public ItemStack noteStack() {
        return getSlot(SLOT_NOTES).getItem();
    }

    public ResearchNote note() {
        return ResearchNoteItem.noteOn(noteStack());
    }

    public ItemStack toolStack() {
        return getSlot(SLOT_TOOLS).getItem();
    }

    public boolean hasInk() {
        ItemStack tools = toolStack();
        return !tools.isEmpty() && tools.getDamageValue() < tools.getMaxDamage();
    }

    // the table itself, on either side; the client's copy is kept in step by block updates
    public ResearchTableBlockEntity desk(Level level) {
        return level.getBlockEntity(pos) instanceof ResearchTableBlockEntity desk ? desk : null;
    }

    public boolean hasBonus(Level level, Holder<Aspect> aspect) {
        ResearchTableBlockEntity desk = desk(level);
        return desk != null && desk.hasBonus(aspect);
    }

    public static final ResourceLocation RESEARCHER_1 = ThaumicRekindled.id("researcher1");
    public static final ResourceLocation RESEARCHER_2 = ThaumicRekindled.id("researcher2");
    public static final ResourceLocation RESEARCH_DUPE = ThaumicRekindled.id("research_dupe");

    public static boolean knows(Player player, ResourceLocation research) {
        return PlayerKnowledge.of(player).hasResearch(research);
    }

    public static boolean canSpend(Player player, ResearchTableMenu menu, Holder<Aspect> aspect) {
        return PlayerKnowledge.of(player).points(aspect) > 0 || menu.hasBonus(player.level(), aspect);
    }

    // original placeAspect: a point from the reader, else the table's own; rubbing out may give it back
    public void place(Player player, HexGrid.Hex at, Optional<Holder<Aspect>> aspect) {
        ResearchNote note = note();
        if (note == null || !hasInk() || !NoteSolving.check(note, at, aspect).allowed()) {
            return;
        }
        float luck = player.getRandom().nextFloat();
        if (aspect.isPresent()) {
            Holder<Aspect> laid = aspect.get();
            if (!PlayerKnowledge.of(player).knows(laid) || !canSpend(player, this, laid)) {
                return;
            }
            if (knows(player, RESEARCHER_2) && luck < 0.1F) {
                ding(player);
            } else {
                spend(player, laid);
            }
        } else {
            Optional<Holder<Aspect>> was = note.cellAt(at).flatMap(ResearchNote.Cell::aspect);
            if (was.isPresent() && (knows(player, RESEARCHER_1) && luck < 0.25F
                    || knows(player, RESEARCHER_2) && luck < 0.5F)) {
                ding(player);
                PlayerKnowledge.update(player, known -> known.withPoints(was.get(), 1));
            }
        }
        ResearchNote written = NoteSolving.place(note, at, aspect);
        PlayerKnowledge known = PlayerKnowledge.of(player);
        if (NoteSolving.isSolved(written, known::knows)) {
            written = NoteSolving.settle(written, known::knows);
            access.execute((level, where) -> level.playSound(null, where, ModSounds.LEARN.get(), SoundSource.BLOCKS,
                    1.0F, 1.0F));
        }
        write(written);
    }

    private void spend(Player player, Holder<Aspect> aspect) {
        if (PlayerKnowledge.of(player).points(aspect) > 0) {
            PlayerKnowledge.update(player, known -> known.withPoints(aspect, -1));
        } else {
            ResearchTableBlockEntity desk = desk(player.level());
            if (desk != null) {
                desk.useBonus(aspect);
            }
        }
    }

    private static void ding(Player player) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.2F,
                0.9F + player.getRandom().nextFloat() * 0.2F);
    }

    // original PacketAspectCombinationToServer: needs no note and no ink; a pair that makes nothing is still spent
    public void mix(Player player, Holder<Aspect> one, Holder<Aspect> other) {
        Optional<Holder<Aspect>> result = NoteSolving.mixOf(
                player.registryAccess().registryOrThrow(ModAspects.KEY), one, other);
        if (!canSpend(player, this, one) || !canSpend(player, this, other)) {
            return;
        }
        spend(player, one);
        spend(player, other);
        result.ifPresent(made -> me.moonscenty.thaumicrekindled.research.Scanning.gain(player, made, 1));
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button == COPY_BUTTON) {
            copy(player);
            return true;
        }
        return false;
    }

    // original duplicate: paper, an ink sac, and the note's aspects once more for every copy made
    public void copy(Player player) {
        ResearchNote note = note();
        if (note == null || !note.complete() || !knows(player, RESEARCH_DUPE)) {
            return;
        }
        ResearchEntry entry = player.registryAccess().registryOrThrow(ModResearch.ENTRY_KEY).get(note.research());
        Inventory inventory = player.getInventory();
        if (entry == null || !inventory.contains(new ItemStack(Items.PAPER))
                || !inventory.contains(new ItemStack(Items.INK_SAC))) {
            return;
        }
        AspectList cost = copyCost(entry, note);
        PlayerKnowledge known = PlayerKnowledge.of(player);
        for (Holder<Aspect> aspect : cost.sortedByName()) {
            if (known.points(aspect) < cost.get(aspect)) {
                return;
            }
        }
        PlayerKnowledge.update(player, knowledge -> {
            for (Holder<Aspect> aspect : cost.sortedByName()) {
                knowledge = knowledge.withPoints(aspect, -cost.get(aspect));
            }
            return knowledge;
        });
        takeOne(inventory, Items.PAPER);
        takeOne(inventory, Items.INK_SAC);
        ItemStack notes = noteStack();
        notes.set(ModDataComponents.RESEARCH_NOTE.get(),
                new ResearchNote(note.research(), note.cells(), true, note.copies() + 1));
        // original grows the stack in the table past its size of one; here the copy goes to the copier
        ItemStack copy = notes.copyWithCount(1);
        if (!player.getInventory().add(copy)) {
            player.drop(copy, false);
        }
        access.execute((level, where) -> level.playSound(null, where, ModSounds.LEARN.get(), SoundSource.BLOCKS,
                1.0F, 1.0F));
        table.setChanged();
        broadcastChanges();
    }

    public static AspectList copyCost(ResearchEntry entry, ResearchNote note) {
        AspectList cost = AspectList.EMPTY;
        for (Holder<Aspect> aspect : entry.requirements().sortedByName()) {
            cost = cost.add(aspect, entry.requirements().get(aspect) + note.copies());
        }
        return cost;
    }

    private static void takeOne(Inventory inventory, net.minecraft.world.item.Item item) {
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot).is(item)) {
                inventory.removeItem(slot, 1);
                return;
            }
        }
    }

    private void write(ResearchNote note) {
        noteStack().set(ModDataComponents.RESEARCH_NOTE.get(), note);
        // original: a finished note is an epic discovery
        if (note.complete()) {
            noteStack().set(net.minecraft.core.component.DataComponents.RARITY,
                    net.minecraft.world.item.Rarity.EPIC);
        }
        if (table instanceof ResearchTableBlockEntity desk) {
            desk.useInk();
        }
        table.setChanged();
        broadcastChanges();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return quickMoveBetween(index, TABLE_SLOTS);
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.RESEARCH_TABLE.get());
    }
}
