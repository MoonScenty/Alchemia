package me.moonscenty.thaumicrekindled.gametest;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.research.HexGrid;
import me.moonscenty.thaumicrekindled.research.ModResearch;
import me.moonscenty.thaumicrekindled.research.NoteGeneration;
import me.moonscenty.thaumicrekindled.research.NoteSolving;
import me.moonscenty.thaumicrekindled.research.ResearchEntry;
import me.moonscenty.thaumicrekindled.research.ResearchNote;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class NoteTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final int SEEDS = 200;

    @GameTest(template = TEMPLATE)
    public static void aRingIsAsLongAsItsRadius(GameTestHelper helper) {
        for (int radius = 1; radius <= 4; radius++) {
            List<HexGrid.Hex> ring = HexGrid.ring(radius);
            helper.assertTrue(ring.size() == HexGrid.SIDES * radius,
                    "ring " + radius + " should hold " + (HexGrid.SIDES * radius) + " cells, held " + ring.size());
            for (HexGrid.Hex hex : ring) {
                helper.assertTrue(hex.distanceTo(HexGrid.CENTRE) == radius,
                        hex + " sits " + hex.distanceTo(HexGrid.CENTRE) + " out, not " + radius);
            }
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aFilledBoardIsTheCentredHexNumber(GameTestHelper helper) {
        for (int radius = 0; radius <= 4; radius++) {
            int expected = 1 + 3 * radius * (radius + 1);
            Set<HexGrid.Hex> cells = HexGrid.filled(radius);
            helper.assertTrue(cells.size() == expected,
                    "a board of radius " + radius + " should hold " + expected + " cells, held " + cells.size());
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void endpointsNeverShareACell(GameTestHelper helper) {
        RandomSource random = RandomSource.create(1234L);
        for (int seed = 0; seed < SEEDS; seed++) {
            for (int count = 2; count <= 6; count++) {
                List<HexGrid.Hex> ends = HexGrid.spaceAroundRing(3, count);
                helper.assertTrue(ends.size() == count, "asked for " + count + " ends, got " + ends.size());
                helper.assertTrue(Set.copyOf(ends).size() == count,
                        "two ends landed on the same cell: " + ends);
            }
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void noDrawnNoteStrandsItsEndpoints(GameTestHelper helper) {
        Registry<ResearchEntry> entries = helper.getLevel().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
        RandomSource random = RandomSource.create(4321L);

        for (ResourceLocation id : entries.keySet()) {
            ResearchEntry entry = entries.get(id);
            if (entry.requirements().isEmpty()) {
                continue;
            }
            for (int seed = 0; seed < SEEDS; seed++) {
                ResearchNote note = NoteGeneration.draw(id, entry, random);
                helper.assertTrue(note.pinnedCells().size() == entry.requirements().size(),
                        id + " pinned " + note.pinnedCells().size() + " aspects, wanted " + entry.requirements().size());
                for (ResearchNote.Cell pinned : note.pinnedCells()) {
                    long ways = pinned.at().neighbours().stream().filter(note::holds).count();
                    helper.assertTrue(ways >= 1, id + " stranded " + pinned.at() + " with " + ways + " ways out");
                }
            }
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void everyNoteComesUnsolved(GameTestHelper helper) {
        Registry<ResearchEntry> entries = helper.getLevel().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
        RandomSource random = RandomSource.create(99L);

        for (ResourceLocation id : entries.keySet()) {
            ResearchEntry entry = entries.get(id);
            if (entry.requirements().isEmpty()) {
                continue;
            }
            ResearchNote note = NoteGeneration.draw(id, entry, random);
            helper.assertTrue(!note.complete(), id + " was drawn already solved");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aspectsHoldOnlyToWhatTheyAreMadeOf(GameTestHelper helper) {
        helper.assertTrue(NoteSolving.linked(ModAspects.METAL, ModAspects.EARTH),
                "metal is made of earth, so the two should hold");
        helper.assertTrue(NoteSolving.linked(ModAspects.EARTH, ModAspects.METAL),
                "which way round they lie should not matter");
        helper.assertTrue(!NoteSolving.linked(ModAspects.EARTH, ModAspects.AIR),
                "two primals are made of nothing, so nothing holds them together");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aChainHasToReachEveryPinnedAspect(GameTestHelper helper) {
        HexGrid.Hex left = new HexGrid.Hex(-1, 0);
        HexGrid.Hex right = new HexGrid.Hex(1, 0);
        List<ResearchNote.Cell> cells = List.of(
                ResearchNote.Cell.pinned(left, ModAspects.EARTH),
                ResearchNote.Cell.blank(HexGrid.CENTRE),
                ResearchNote.Cell.pinned(right, ModAspects.EARTH));
        ResearchNote open = new ResearchNote(ResourceLocation.parse("thaumicrekindled:test"), cells, false, 0);
        helper.assertTrue(!NoteSolving.isSolved(open), "the two ends are not joined yet");

        ResearchNote joined = NoteSolving.place(open, HexGrid.CENTRE, Optional.of(ModAspects.METAL));
        helper.assertTrue(NoteSolving.isSolved(joined), "earth-metal-earth should join the two ends");
        helper.assertTrue(!NoteSolving.isSolved(joined, aspect -> aspect.value() != ModAspects.METAL.value()),
                "a link the reader has not discovered does not hold");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void anUnrelatedAspectJoinsNothing(GameTestHelper helper) {
        List<ResearchNote.Cell> cells = List.of(
                ResearchNote.Cell.pinned(new HexGrid.Hex(-1, 0), ModAspects.EARTH),
                ResearchNote.Cell.blank(HexGrid.CENTRE),
                ResearchNote.Cell.pinned(new HexGrid.Hex(1, 0), ModAspects.EARTH));
        ResearchNote note = new ResearchNote(ResourceLocation.parse("thaumicrekindled:test"), cells, false, 0);

        ResearchNote laid = NoteSolving.place(note, HexGrid.CENTRE, Optional.of(ModAspects.AIR));
        helper.assertTrue(!NoteSolving.isSolved(laid), "air holds to neither earth, so nothing is joined");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theBoardRefusesWhatItShould(GameTestHelper helper) {
        HexGrid.Hex pinned = new HexGrid.Hex(-1, 0);
        List<ResearchNote.Cell> cells = List.of(
                ResearchNote.Cell.pinned(pinned, ModAspects.EARTH),
                ResearchNote.Cell.blank(HexGrid.CENTRE));
        ResearchNote note = new ResearchNote(ResourceLocation.parse("thaumicrekindled:test"), cells, false, 0);
        helper.assertTrue(NoteSolving.check(note, HexGrid.CENTRE, Optional.of(ModAspects.METAL))
                == NoteSolving.Refusal.OK, "an empty space should take an aspect");
        helper.assertTrue(NoteSolving.check(note, pinned, Optional.of(ModAspects.METAL))
                == NoteSolving.Refusal.PINNED, "the subject's own aspects are not the reader's to move");
        helper.assertTrue(NoteSolving.check(note, new HexGrid.Hex(9, 9), Optional.of(ModAspects.METAL))
                == NoteSolving.Refusal.NO_SPACE, "there is no such space on the sheet");
        ResearchNote written = NoteSolving.place(note, HexGrid.CENTRE, Optional.of(ModAspects.METAL));
        helper.assertTrue(NoteSolving.check(written, HexGrid.CENTRE, Optional.of(ModAspects.AIR))
                == NoteSolving.Refusal.TAKEN, "a written space has to be rubbed out first");
        helper.assertTrue(NoteSolving.check(note, HexGrid.CENTRE, Optional.empty())
                == NoteSolving.Refusal.BLANK, "there is nothing there to rub out");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void settlingKeepsTheChainAndRubsOffTheRest(GameTestHelper helper) {
        HexGrid.Hex stray = new HexGrid.Hex(0, -1);
        List<ResearchNote.Cell> cells = List.of(
                ResearchNote.Cell.pinned(new HexGrid.Hex(-1, 0), ModAspects.EARTH),
                new ResearchNote.Cell(HexGrid.CENTRE, Optional.of(ModAspects.METAL), false),
                ResearchNote.Cell.pinned(new HexGrid.Hex(1, 0), ModAspects.EARTH),
                new ResearchNote.Cell(stray, Optional.of(ModAspects.AIR), false));
        ResearchNote note = new ResearchNote(ResourceLocation.parse("thaumicrekindled:test"), cells, false, 0);
        helper.assertTrue(NoteSolving.isSolved(note), "the chain is already in place");

        ResearchNote settled = NoteSolving.settle(note, aspect -> true);
        helper.assertTrue(settled.complete(), "a settled note is worked out");
        helper.assertTrue(settled.cellAt(HexGrid.CENTRE).orElseThrow().aspect().isPresent(),
                "the aspect the chain runs through should stay");
        helper.assertTrue(settled.cellAt(stray).isEmpty(),
                "a cell no chain runs through should be dropped from the note");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void everyAspectCanBeMixedUpFromThePrimals(GameTestHelper helper) {
        Registry<Aspect> aspects = ModAspects.REGISTRY;
        Set<Aspect> reachable = new HashSet<>();
        ModAspects.primals().forEach(primal -> reachable.add(primal.value()));

        boolean grew = true;
        while (grew) {
            grew = false;
            for (Aspect aspect : aspects) {
                if (reachable.contains(aspect)) {
                    continue;
                }
                boolean fromReachable = aspect.components()
                        .map(parts -> parts.stream().allMatch(part -> reachable.contains(part.value())))
                        .orElse(false);
                if (fromReachable) {
                    reachable.add(aspect);
                    grew = true;
                }
            }
        }

        List<String> stranded = new ArrayList<>();
        for (Aspect aspect : aspects) {
            if (!reachable.contains(aspect)) {
                stranded.add(aspect.tag());
            }
        }
        helper.assertTrue(stranded.isEmpty(), "these cannot be mixed up from the primals: " + stranded);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void everyPinnedAspectHasSomethingThatHoldsToIt(GameTestHelper helper) {
        Registry<ResearchEntry> entries = helper.getLevel().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
        List<String> stranded = new ArrayList<>();

        for (ResourceLocation id : entries.keySet()) {
            for (Holder<Aspect> pinned : entries.get(id).requirements().sortedByName()) {
                boolean anyHolds = ModAspects.REGISTRY.holders()
                        .anyMatch(other -> NoteSolving.linked(pinned, (Holder<Aspect>) other));
                if (!anyHolds) {
                    stranded.add(id + " -> " + pinned.value().tag());
                }
            }
        }
        helper.assertTrue(stranded.isEmpty(), "nothing holds to these pinned aspects: " + stranded);
        helper.succeed();
    }
}
