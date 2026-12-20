package me.moonscenty.thaumicrekindled.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import me.moonscenty.thaumicrekindled.registry.ModFeatures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

public class UndergrowthDecorator extends TreeDecorator {
    public static final MapCodec<UndergrowthDecorator> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BlockStateProvider.CODEC.fieldOf("plant").forGetter(decorator -> decorator.plant),
            TagKey.codec(Registries.BLOCK).fieldOf("can_grow_on").forGetter(decorator -> decorator.canGrowOn),
            Codec.intRange(1, 64).fieldOf("tries").forGetter(decorator -> decorator.tries),
            Codec.intRange(1, 16).fieldOf("radius").forGetter(decorator -> decorator.radius))
            .apply(instance, UndergrowthDecorator::new));

    private final BlockStateProvider plant;
    private final TagKey<Block> canGrowOn;
    private final int tries;
    private final int radius;

    public UndergrowthDecorator(BlockStateProvider plant, TagKey<Block> canGrowOn, int tries, int radius) {
        this.plant = plant;
        this.canGrowOn = canGrowOn;
        this.tries = tries;
        this.radius = radius;
    }

    @Override
    protected TreeDecoratorType<?> type() {
        return ModFeatures.UNDERGROWTH.get();
    }

    @Override
    public void place(TreeDecorator.Context context) {
        if (context.logs().isEmpty()) {
            return;
        }

        // logs come sorted by height
        BlockPos base = context.logs().getFirst();
        RandomSource random = context.random();
        for (int i = 0; i < tries; i++) {
            // original WorldGenCustomFlowers: a random height within four, kept only where it lands on the ground
            int x = random.nextInt(radius) - random.nextInt(radius);
            int y = random.nextInt(4) - random.nextInt(4);
            int z = random.nextInt(radius) - random.nextInt(radius);
            BlockPos pos = base.offset(x, y, z);
            if (context.isAir(pos) && context.level().isStateAtPosition(pos.below(), state -> state.is(canGrowOn))) {
                context.setBlock(pos, plant.getState(random, pos));
            }
        }
    }
}
