package me.moonscenty.thaumicrekindled.research;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

public final class NoteGeneration {
    private static final int BASE_RADIUS = 1;
    private static final int TEARS_PER_COMPLEXITY = 2;
    // original: every starting aspect keeps a way in
    private static final int MIN_WAYS_OUT = 1;

    private NoteGeneration() {
    }

    // original createNote
    public static ResearchNote draw(ResourceLocation research, ResearchEntry entry, RandomSource random) {
        int radius = BASE_RADIUS + Math.min(3, entry.complexity());
        // original: the research's own order decides which aspect takes which slot
        List<Holder<Aspect>> wanted = List.copyOf(entry.requirements().asMap().keySet());
        Map<HexGrid.Hex, ResearchNote.Cell> board = laidOut(radius, wanted);
        // original: the simplest notes are never torn
        tear(board, entry.complexity() > 1 ? entry.complexity() * TEARS_PER_COMPLEXITY : 0, random);
        return new ResearchNote(research, List.copyOf(board.values()), false, 0);
    }

    private static Map<HexGrid.Hex, ResearchNote.Cell> laidOut(int radius, List<Holder<Aspect>> wanted) {
        Map<HexGrid.Hex, ResearchNote.Cell> board = new LinkedHashMap<>();
        for (HexGrid.Hex hex : HexGrid.filled(radius)) {
            board.put(hex, ResearchNote.Cell.blank(hex));
        }
        List<HexGrid.Hex> ends = HexGrid.spaceAroundRing(radius, wanted.size());
        for (int index = 0; index < ends.size(); index++) {
            board.put(ends.get(index), ResearchNote.Cell.pinned(ends.get(index), wanted.get(index)));
        }
        return board;
    }

    // original: picks at random until enough are gone; a pick that would cut an end off is skipped
    private static void tear(Map<HexGrid.Hex, ResearchNote.Cell> board, int count, RandomSource random) {
        while (count > 0) {
            List<HexGrid.Hex> free = new ArrayList<>();
            for (ResearchNote.Cell cell : board.values()) {
                if (!cell.pinned() && !strandsAnEnd(board, cell.at())) {
                    free.add(cell.at());
                }
            }
            if (free.isEmpty()) {
                return;
            }
            board.remove(free.get(random.nextInt(free.size())));
            count--;
        }
    }

    private static boolean strandsAnEnd(Map<HexGrid.Hex, ResearchNote.Cell> board, HexGrid.Hex gone) {
        for (ResearchNote.Cell cell : board.values()) {
            if (!cell.pinned()) {
                continue;
            }
            long ways = cell.at().neighbours().stream().filter(next -> !next.equals(gone) && board.containsKey(next)).count();
            if (ways < MIN_WAYS_OUT) {
                return true;
            }
        }
        return false;
    }
}
