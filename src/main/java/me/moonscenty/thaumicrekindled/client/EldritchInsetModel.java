package me.moonscenty.thaumicrekindled.client;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.client.model.pipeline.QuadBakingVertexConsumer;

// original BlockEldritchRenderer 4 and 5: each side 2px in where the neighbour isn't solid, drawn unshaded
public class EldritchInsetModel extends BakedModelWrapper<BakedModel> {
    private static final ModelProperty<Integer> AROUND = new ModelProperty<>();
    private static final float IN = 2.0F / 16.0F;

    public EldritchInsetModel(BakedModel ours) {
        super(ours);
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        int around = 0;
        for (Direction side : Direction.values()) {
            BlockPos next = pos.relative(side);
            BlockState neighbour = level.getBlockState(next);
            if (neighbour.isSolid()) {
                around |= 1 << side.ordinal();
            }
            if (neighbour.isSolidRender(level, next)) {
                around |= 1 << (6 + side.ordinal());
            }
        }
        return data.derive().with(AROUND, around).build();
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random,
            ModelData data, @Nullable RenderType type) {
        Integer around = data.get(AROUND);
        if (around == null) {
            return super.getQuads(state, side, random, data, type);
        }
        if (side != null) {
            return List.of();
        }
        float[] lo = {0, 0, 0};
        float[] hi = {1, 1, 1};
        for (Direction face : Direction.values()) {
            if ((around & 1 << face.ordinal()) == 0) {
                int axis = face.getAxis().ordinal();
                if (face.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
                    hi[axis] -= IN;
                } else {
                    lo[axis] += IN;
                }
            }
        }
        TextureAtlasSprite sprite = getParticleIcon(data);
        List<BakedQuad> quads = new ArrayList<>(6);
        for (Direction face : Direction.values()) {
            // original shouldSideBeRendered: a side at the edge hides behind an opaque cube
            boolean atEdge = (around & 1 << face.ordinal()) != 0;
            if (atEdge && (around & 1 << (6 + face.ordinal())) != 0) {
                continue;
            }
            quads.add(face(face, lo, hi, sprite));
        }
        return quads;
    }

    private static BakedQuad face(Direction face, float[] lo, float[] hi, TextureAtlasSprite sprite) {
        float x0 = lo[0];
        float y0 = lo[1];
        float z0 = lo[2];
        float x1 = hi[0];
        float y1 = hi[1];
        float z1 = hi[2];
        float[][] corners = switch (face) {
            case DOWN -> new float[][] {{x0, y0, z1}, {x0, y0, z0}, {x1, y0, z0}, {x1, y0, z1}};
            case UP -> new float[][] {{x0, y1, z0}, {x0, y1, z1}, {x1, y1, z1}, {x1, y1, z0}};
            case NORTH -> new float[][] {{x1, y1, z0}, {x1, y0, z0}, {x0, y0, z0}, {x0, y1, z0}};
            case SOUTH -> new float[][] {{x0, y1, z1}, {x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}};
            case WEST -> new float[][] {{x0, y1, z0}, {x0, y0, z0}, {x0, y0, z1}, {x0, y1, z1}};
            case EAST -> new float[][] {{x1, y1, z1}, {x1, y0, z1}, {x1, y0, z0}, {x1, y1, z0}};
        };
        QuadBakingVertexConsumer quad = new QuadBakingVertexConsumer();
        quad.setSprite(sprite);
        quad.setTintIndex(-1);
        quad.setDirection(face);
        quad.setShade(false);
        quad.setHasAmbientOcclusion(false);
        for (float[] corner : corners) {
            // original RenderBlocks with field_152631_f: north and east read the picture as 1.21 does
            float u = switch (face) {
                case DOWN, UP, SOUTH -> corner[0];
                case NORTH -> 1.0F - corner[0];
                case WEST -> corner[2];
                case EAST -> 1.0F - corner[2];
            };
            float v = face.getAxis() == Direction.Axis.Y ? corner[2] : 1.0F - corner[1];
            quad.addVertex(corner[0], corner[1], corner[2])
                    .setColor(-1)
                    .setUv(sprite.getU(u), sprite.getV(v))
                    .setNormal(face.getStepX(), face.getStepY(), face.getStepZ());
        }
        return quad.bakeQuad();
    }
}
