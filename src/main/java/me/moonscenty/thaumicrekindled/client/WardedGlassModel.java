package me.moonscenty.thaumicrekindled.client;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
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

// original: each face picks one of 47 pieces from the eight warded glass blocks around it
public class WardedGlassModel extends BakedModelWrapper<BakedModel> {
    private static final ModelProperty<int[]> PIECES = new ModelProperty<>();
    static final int[] PIECE_BY_NEIGHBOURS = {
        0, 0, 6, 6, 0, 0, 6, 6, 3, 3, 19, 15, 3, 3, 19, 15, 1, 1, 18, 18, 1, 1, 13, 13, 2, 2, 23, 31, 2, 2, 27, 14,
        0, 0, 6, 6, 0, 0, 6, 6, 3, 3, 19, 15, 3, 3, 19, 15, 1, 1, 18, 18, 1, 1, 13, 13, 2, 2, 23, 31, 2, 2, 27, 14,
        4, 4, 5, 5, 4, 4, 5, 5, 17, 17, 22, 26, 17, 17, 22, 26, 16, 16, 20, 20, 16, 16, 28, 28, 21, 21, 46, 42, 21,
        21, 43, 38, 4, 4, 5, 5, 4, 4, 5, 5, 9, 9, 30, 12, 9, 9, 30, 12, 16, 16, 20, 20, 16, 16, 28, 28, 25, 25, 45,
        37, 25, 25, 40, 32, 0, 0, 6, 6, 0, 0, 6, 6, 3, 3, 19, 15, 3, 3, 19, 15, 1, 1, 18, 18, 1, 1, 13, 13, 2, 2,
        23, 31, 2, 2, 27, 14, 0, 0, 6, 6, 0, 0, 6, 6, 3, 3, 19, 15, 3, 3, 19, 15, 1, 1, 18, 18, 1, 1, 13, 13, 2, 2,
        23, 31, 2, 2, 27, 14, 4, 4, 5, 5, 4, 4, 5, 5, 17, 17, 22, 26, 17, 17, 22, 26, 7, 7, 24, 24, 7, 7, 10, 10,
        29, 29, 44, 41, 29, 29, 39, 33, 4, 4, 5, 5, 4, 4, 5, 5, 9, 9, 30, 12, 9, 9, 30, 12, 7, 7, 24, 24, 7, 7, 10,
        10, 8, 8, 36, 35, 8, 8, 34, 11};
    private static final int VERTEX_INTS = 8;
    private static final int UV = 4;

    public WardedGlassModel(BakedModel ours) {
        super(ours);
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        int[] pieces = new int[6];
        for (Direction side : Direction.values()) {
            int[][] around = around(side);
            int mask = 0;
            for (int bit = 0; bit < 8; bit++) {
                if (level.getBlockState(pos.offset(around[bit][0], around[bit][1], around[bit][2])).is(state.getBlock())) {
                    mask |= 1 << bit;
                }
            }
            pieces[side.get3DDataValue()] = PIECE_BY_NEIGHBOURS[mask];
        }
        return data.derive().with(PIECES, pieces).build();
    }

    // the original's neighbour order for each face, top-left to bottom-right
    static int[][] around(Direction side) {
        return switch (side) {
            case DOWN, UP -> new int[][] {{-1, 0, -1}, {0, 0, -1}, {1, 0, -1}, {-1, 0, 0}, {1, 0, 0}, {-1, 0, 1},
                {0, 0, 1}, {1, 0, 1}};
            case NORTH, SOUTH -> {
                int a = side == Direction.NORTH ? 1 : -1;
                int b = side == Direction.SOUTH ? 1 : -1;
                yield new int[][] {{a, 1, 0}, {0, 1, 0}, {b, 1, 0}, {a, 0, 0}, {b, 0, 0}, {a, -1, 0}, {0, -1, 0},
                    {b, -1, 0}};
            }
            case WEST, EAST -> {
                int a = side == Direction.EAST ? 1 : -1;
                int b = side == Direction.WEST ? 1 : -1;
                yield new int[][] {{0, 1, a}, {0, 1, 0}, {0, 1, b}, {0, 0, a}, {0, 0, b}, {0, -1, a}, {0, -1, 0},
                    {0, -1, b}};
            }
        };
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random,
            ModelData data, @Nullable RenderType renderType) {
        List<BakedQuad> quads = super.getQuads(state, side, random, data, renderType);
        int[] pieces = data.get(PIECES);
        if (pieces == null) {
            return quads;
        }
        List<BakedQuad> pieced = new ArrayList<>(quads.size());
        for (BakedQuad quad : quads) {
            TextureAtlasSprite piece = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                    .apply(ThaumicRekindled.id("block/warded_glass_" + (pieces[quad.getDirection().get3DDataValue()] + 1)));
            pieced.add(retexture(quad, piece));
        }
        return pieced;
    }

    private static BakedQuad retexture(BakedQuad quad, TextureAtlasSprite to) {
        TextureAtlasSprite from = quad.getSprite();
        int[] vertices = quad.getVertices().clone();
        for (int at = 0; at + VERTEX_INTS <= vertices.length; at += VERTEX_INTS) {
            float u = from.getUOffset(Float.intBitsToFloat(vertices[at + UV]));
            float v = from.getVOffset(Float.intBitsToFloat(vertices[at + UV + 1]));
            vertices[at + UV] = Float.floatToRawIntBits(to.getU(u));
            vertices[at + UV + 1] = Float.floatToRawIntBits(to.getV(v));
        }
        return new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), to, quad.isShade(),
                quad.hasAmbientOcclusion());
    }
}
