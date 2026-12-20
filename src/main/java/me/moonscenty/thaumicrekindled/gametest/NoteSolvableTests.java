package me.moonscenty.thaumicrekindled.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.research.ModResearch;
import me.moonscenty.thaumicrekindled.research.NoteGeneration;
import me.moonscenty.thaumicrekindled.research.NoteSolving;
import me.moonscenty.thaumicrekindled.research.ResearchEntry;
import me.moonscenty.thaumicrekindled.research.ResearchNote;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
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
public class NoteSolvableTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final int ROUNDS = 40;

    @GameTest(template = TEMPLATE)
    public static void everyNoteCanBeWorkedOut(GameTestHelper helper) {
        Registry<Aspect> aspects = ModAspects.REGISTRY;
        var research = helper.getLevel().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
        List<String> beaten = new ArrayList<>();

        for (var holder : research.holders().toList()) {
            ResourceLocation id = holder.key().location();
            ResearchEntry entry = holder.value();
            if (entry.requirements().isEmpty()) {
                continue;
            }
            for (int round = 0; round < ROUNDS; round++) {
                RandomSource random = RandomSource.create(id.hashCode() * 31L + round);
                ResearchNote note = NoteGeneration.draw(id, entry, random);
                if (solve(aspects, note).isEmpty()) {
                    beaten.add(id + " #" + round + " (pinned " + note.pinnedCells().stream()
                            .map(c -> c.aspect().map(a -> a.value().tag()).orElse("?") + "@" + c.at())
                            .toList() + ")");
                }
            }
        }

        helper.assertTrue(beaten.isEmpty(), beaten.size() + " notes could not be worked out at all: " + beaten);
        helper.succeed();
    }

    private static Optional<ResearchNote> solve(Registry<Aspect> aspects, ResearchNote note) {
        List<NoteSolving.Placement> answer = NoteSolving.solve(aspects, note).orElse(null);
        if (answer == null) {
            return Optional.empty();
        }
        ResearchNote playing = note;
        for (NoteSolving.Placement step : answer) {
            if (!NoteSolving.check(playing, step.at(), Optional.of(step.aspect())).allowed()) {
                return Optional.empty();
            }
            playing = NoteSolving.place(playing, step.at(), Optional.of(step.aspect()));
        }
        return NoteSolving.isSolved(playing) ? Optional.of(playing) : Optional.empty();
    }
}
