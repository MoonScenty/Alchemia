package me.moonscenty.thaumicrekindled.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nullable;

import org.joml.Vector3f;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.BufferTubeBlock;
import me.moonscenty.thaumicrekindled.block.FilterTubeBlock;
import me.moonscenty.thaumicrekindled.block.OnewayTubeBlock;
import me.moonscenty.thaumicrekindled.block.RestrictTubeBlock;
import me.moonscenty.thaumicrekindled.block.TubeBlock;
import me.moonscenty.thaumicrekindled.block.ValveTubeBlock;
import me.moonscenty.thaumicrekindled.block.entity.TubeBlockEntity;
import me.moonscenty.thaumicrekindled.client.legacy.model.LegacyQuads;
import me.moonscenty.thaumicrekindled.essentia.EssentiaTransport;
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

// original BlockTubeRenderer: one thin box per joined axis and a joint box in the middle
public class LegacyTubeModel extends BakedModelWrapper<BakedModel> {
    private static final ModelProperty<Integer> LONG = new ModelProperty<>();
    private static final float W = 1.0F / 16.0F;
    private static final float NUDGE = 0.03125F;
    private static final int FILTER_TINT = 0;

    private static final Map<Integer, List<BakedQuad>> BAKED = new ConcurrentHashMap<>();
    private static volatile TextureAtlasSprite bakedWith;

    private final BlockState state;

    public LegacyTubeModel(BakedModel ours, BlockState state) {
        super(ours);
        this.state = state;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        int reach = 0;
        for (Direction side : Direction.values()) {
            if (level.getBlockEntity(pos.relative(side)) instanceof EssentiaTransport other && other.extendedTube()) {
                reach |= 1 << side.ordinal();
            }
        }
        return data.derive().with(LONG, reach).build();
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random,
            ModelData data, @Nullable RenderType renderType) {
        if (side != null) {
            return List.of();
        }
        BlockState drawn = state != null ? state : this.state;
        TextureAtlasSprite check = sprite("pipe_1");
        if (check != bakedWith) {
            BAKED.clear();
            bakedWith = check;
        }
        Kind kind = Kind.of(drawn);
        int joined = 0;
        boolean vessel = false;
        for (Direction way : Direction.values()) {
            TubeBlock.Link link = drawn.getValue(TubeBlock.SIDES.get(way));
            if (link != TubeBlock.Link.NONE) {
                joined |= 1 << way.ordinal();
                vessel |= link == TubeBlock.Link.BLOCK;
            }
        }
        Integer shut = data.get(TubeBlockEntity.SHUT);
        if (shut != null) {
            joined &= ~shut;
        }
        Integer reach = data.get(LONG);
        int far = reach == null ? 0 : reach & joined;
        int key = kind.ordinal() << 13 | (vessel ? 1 << 12 : 0) | far << 6 | joined;
        final int sides = joined;
        final boolean toVessel = vessel;
        return BAKED.computeIfAbsent(key, ignored -> bake(kind, sides, far, toVessel));
    }

    private static List<BakedQuad> bake(Kind kind, int sides, int far, boolean vessel) {
        List<BakedQuad> quads = new ArrayList<>();
        TextureAtlasSprite arm = sprite(kind.arm);
        float[] x = {7 * W, 9 * W};
        float[] y = {7 * W, 9 * W};
        float[] z = {7 * W, 9 * W};
        boolean drawX = false;
        boolean drawY = false;
        boolean drawZ = false;
        for (Direction way : Direction.values()) {
            if ((sides & 1 << way.ordinal()) == 0) {
                continue;
            }
            boolean reach = (far & 1 << way.ordinal()) != 0;
            float low = reach ? -6 * W : 0.0F;
            float high = reach ? 1.0F + 6 * W : 1.0F;
            switch (way) {
                case DOWN -> { y = new float[] {low, y[1]}; drawY = true; }
                case UP -> { y = new float[] {y[0], high}; drawY = true; }
                case NORTH -> { z = new float[] {low, z[1]}; drawZ = true; }
                case SOUTH -> { z = new float[] {z[0], high}; drawZ = true; }
                case WEST -> { x = new float[] {low, x[1]}; drawX = true; }
                case EAST -> { x = new float[] {x[0], high}; drawX = true; }
            }
        }
        int drawn = 0;
        if (drawX) {
            drawn++;
            box(quads, arm, -1, x[0], 7 * W, 7 * W, x[1], 9 * W, 9 * W);
        }
        if (drawY) {
            drawn++;
            box(quads, arm, -1, 7 * W, y[0], 7 * W, 9 * W, y[1], 9 * W);
        }
        if (drawZ) {
            drawn++;
            box(quads, arm, -1, 7 * W, 7 * W, z[0], 9 * W, 9 * W, z[1]);
        }
        if (kind == Kind.FILTER) {
            float a = 6 * W - NUDGE;
            float b = 10 * W + NUDGE;
            box(quads, sprite("pipe_filter"), -1, a, a, a, b, b, b);
            // drawn over the same box in the original; pushed out a hair so the two never fight
            box(quads, sprite("pipe_filter_core"), FILTER_TINT, a - 0.001F, a - 0.001F, a - 0.001F,
                    b + 0.001F, b + 0.001F, b + 0.001F);
        } else if (kind == Kind.BUFFER) {
            box(quads, arm, -1, 4 * W, 4 * W, 4 * W, 12 * W, 12 * W, 12 * W);
        } else if (drawn != 0 && !vessel && kind != Kind.VALVE) {
            float a = 7 * W - NUDGE;
            float b = 9 * W + NUDGE;
            box(quads, kind == Kind.RESTRICT ? arm : sprite("pipe_3"), -1, a, a, a, b, b, b);
        } else {
            box(quads, sprite("pipe_2"), -1, 6 * W, 6 * W, 6 * W, 10 * W, 10 * W, 10 * W);
        }
        return List.copyOf(quads);
    }

    private static TextureAtlasSprite sprite(String name) {
        return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(ThaumicRekindled.id("block/legacy/" + name));
    }

    static void box(List<BakedQuad> quads, TextureAtlasSprite sprite, int tint, float x1, float y1,
            float z1, float x2, float y2, float z2) {
        for (Direction face : Direction.values()) {
            face(quads, sprite, tint, face, x1, y1, z1, x2, y2, z2);
        }
    }

    // one side of the box, with the block-face uv of where it sits
    static void face(List<BakedQuad> quads, TextureAtlasSprite sprite, int tint, Direction face, float x1, float y1,
            float z1, float x2, float y2, float z2) {
        {
            float[][] corners = switch (face) {
                case DOWN -> new float[][] {{x1, y1, z2}, {x1, y1, z1}, {x2, y1, z1}, {x2, y1, z2}};
                case UP -> new float[][] {{x1, y2, z1}, {x1, y2, z2}, {x2, y2, z2}, {x2, y2, z1}};
                case NORTH -> new float[][] {{x2, y2, z1}, {x2, y1, z1}, {x1, y1, z1}, {x1, y2, z1}};
                case SOUTH -> new float[][] {{x1, y2, z2}, {x1, y1, z2}, {x2, y1, z2}, {x2, y2, z2}};
                case WEST -> new float[][] {{x1, y2, z1}, {x1, y1, z1}, {x1, y1, z2}, {x1, y2, z2}};
                case EAST -> new float[][] {{x2, y2, z2}, {x2, y1, z2}, {x2, y1, z1}, {x2, y2, z1}};
            };
            float[][] placed = new float[4][];
            for (int i = 0; i < 4; i++) {
                float[] c = corners[i];
                float cx = clamp(c[0]);
                float cy = clamp(c[1]);
                float cz = clamp(c[2]);
                // original RenderBlocks: bottom v runs with z, north and east take the box's own strip
                float[] uv = switch (face) {
                    case DOWN -> new float[] {cx, cz};
                    case UP -> new float[] {cx, cz};
                    case NORTH -> new float[] {clamp(x1) + clamp(x2) - cx, 1.0F - cy};
                    case SOUTH -> new float[] {cx, 1.0F - cy};
                    case WEST -> new float[] {cz, 1.0F - cy};
                    case EAST -> new float[] {clamp(z1) + clamp(z2) - cz, 1.0F - cy};
                };
                placed[i] = new float[] {c[0], c[1], c[2], uv[0], uv[1]};
            }
            Vector3f normal = new Vector3f(face.getStepX(), face.getStepY(), face.getStepZ());
            quads.add(LegacyQuads.bake(placed, sprite, tint, normal));
        }
    }

    private static float clamp(float at) {
        return Math.max(0.0F, Math.min(1.0F, at));
    }

    private enum Kind {
        PLAIN("pipe_1"),
        VALVE("pipe_1"),
        ONEWAY("pipe_1"),
        RESTRICT("pipe_restrict"),
        FILTER("pipe_1"),
        BUFFER("pipe_buffer");

        private final String arm;

        Kind(String arm) {
            this.arm = arm;
        }

        static Kind of(BlockState state) {
            var block = state.getBlock();
            if (block instanceof BufferTubeBlock) {
                return BUFFER;
            }
            if (block instanceof FilterTubeBlock) {
                return FILTER;
            }
            if (block instanceof RestrictTubeBlock) {
                return RESTRICT;
            }
            if (block instanceof ValveTubeBlock) {
                return VALVE;
            }
            if (block instanceof OnewayTubeBlock) {
                return ONEWAY;
            }
            return PLAIN;
        }
    }
}
