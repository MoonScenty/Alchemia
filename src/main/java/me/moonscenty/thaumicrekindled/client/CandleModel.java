package me.moonscenty.thaumicrekindled.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

// original BlockCandleRenderer: one to five drips down the body, the same for a spot every time
public class CandleModel extends BakedModelWrapper<BakedModel> {
    private static final ModelProperty<Integer> SEED = new ModelProperty<>();
    private static final float W = 1.0F / 16.0F;

    public CandleModel(BakedModel ours) {
        super(ours);
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        // original seeds with int x + y * z before widening
        return data.derive().with(SEED, pos.getX() + pos.getY() * pos.getZ()).build();
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random,
            ModelData data, @Nullable RenderType renderType) {
        List<BakedQuad> base = super.getQuads(state, side, random, data, renderType);
        Integer seed = data.get(SEED);
        if (side != null || seed == null || renderType != null && renderType != RenderType.cutout()) {
            return base;
        }
        List<BakedQuad> quads = new ArrayList<>(base);
        var sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(ThaumicRekindled.id("block/legacy/candle"));
        Random drips = new Random((long) seed);
        int count = 1 + drips.nextInt(5);
        for (int a = 0; a < count; a++) {
            boolean near = drips.nextBoolean();
            int loc = 2 + drips.nextInt(2);
            int high = 1 + drips.nextInt(3);
            float across = near ? 5 : 10;
            if (a % 2 == 0) {
                LegacyTubeModel.box(quads, sprite, 0, (5 + loc) * W, 0, across * W, (6 + loc) * W, high * W,
                        (across + 1) * W);
            } else {
                LegacyTubeModel.box(quads, sprite, 0, across * W, 0, (5 + loc) * W, (across + 1) * W, high * W,
                        (6 + loc) * W);
            }
        }
        return quads;
    }
}
