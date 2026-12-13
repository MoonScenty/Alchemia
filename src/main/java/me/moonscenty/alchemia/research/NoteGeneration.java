package me.moonscenty.alchemia.research;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import me.moonscenty.alchemia.aspect.Aspect;
import me.moonscenty.alchemia.registry.ModAspects;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

public final class NoteGeneration {
    private static final int BASE_RADIUS = 1;
    private static final int TEARS_PER_COMPLEXITY = 2;
    // original: every starting aspect keeps a way in
    private static final int MIN_WAYS_OUT = 1;
    // a torn sheet no chain can cross is torn again from scratch, then left whole
    private static final int ATTEMPTS = 8;

    private NoteGeneration() {
    }

    // original createNote
    public static ResearchNote draw(ResourceLocation research, ResearchEntry entry, RandomSource random) {
        int radius = BASE_RADIUS + Math.min(3, entry.complexity());
        List<Holder<Aspect>> wanted = entry.requirements().sortedByName();

        Map<HexGrid.Hex, ResearchNote.Cell> whole = null;
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            whole = laidOut(radius, wanted, random);
            Map<HexGrid.Hex, ResearchNote.Cell> board = new LinkedHashMap<>(whole);
            // original: the simplest notes are never torn
            tear(board, entry.complexity() > 1 ? entry.complexity() * TEARS_PER_COMPLEXITY : 0, random);
            ResearchNote note = new ResearchNote(research, List.copyOf(board.values()), false, 0);
            if (NoteSolving.solve(ModAspects.REGISTRY, note).isPresent()) {
                return note;
            }
        }
        return new ResearchNote(research, List.copyOf(whole.values()), false, 0);
    }

    private static Map<HexGrid.Hex, ResearchNote.Cell> laidOut(int radius, List<Holder<Aspect>> wanted,
            RandomSource random) {
        Map<HexGrid.Hex, ResearchNote.Cell> board = new LinkedHashMap<>();
        for (HexGrid.Hex hex : HexGrid.filled(radius)) {
            board.put(hex, ResearchNote.Cell.blank(hex));
        }
        List<HexGrid.Hex> ends = HexGrid.spaceAroundRing(radius, wanted.size(), random);
        for (int index = 0; index < ends.size(); index++) {
            board.put(ends.get(index), ResearchNote.Cell.pinned(ends.get(index), wanted.get(index)));
        }
        return board;
    }

    // gives up after a while: a small crowded board may have nothing safe left to tear
    private static void tear(Map<HexGrid.Hex, ResearchNote.Cell> board, int count, RandomSource random) {
        List<HexGrid.Hex> candidates = new ArrayList<>(board.keySet());
        int attempts = candidates.size() * 4;

        while (count > 0 && attempts-- > 0 && !candidates.isEmpty()) {
            HexGrid.Hex hex = candidates.get(random.nextInt(candidates.size()));
            ResearchNote.Cell cell = board.get(hex);
            if (cell == null || cell.pinned()) {
                continue;
            }

            board.remove(hex);
            if (strandsAnEnd(board)) {
                board.put(hex, cell);
                continue;
            }
            candidates.remove(hex);
            count--;
        }
    }

    private static boolean strandsAnEnd(Map<HexGrid.Hex, ResearchNote.Cell> board) {
        for (ResearchNote.Cell cell : board.values()) {
            if (!cell.pinned()) {
                continue;
            }
            long ways = cell.at().neighbours().stream().filter(board::containsKey).count();
            if (ways < MIN_WAYS_OUT) {
                return true;
            }
        }
        return false;
    }
}
