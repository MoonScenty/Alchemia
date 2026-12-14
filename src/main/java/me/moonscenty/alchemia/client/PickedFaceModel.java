package me.moonscenty.alchemia.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.annotation.Nullable;

import me.moonscenty.alchemia.Alchemia;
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

// Each face takes one of four pictures by where the block stands, as the original's world icons did.
public class PickedFaceModel extends BakedModelWrapper<BakedModel> {
    public interface Picker {
        int pick(BlockPos pos, Direction side);
    }

    private static final ModelProperty<BlockPos> AT = new ModelProperty<>();
    private static final int VERTEX_INTS = 8;
    private static final int UV = 4;

    private final String[] pictures;
    private final Picker picker;

    public PickedFaceModel(BakedModel ours, Picker picker, String... pictures) {
        super(ours);
        this.picker = picker;
        this.pictures = pictures;
    }

    // original BlockCosmeticSolid / BlockEldritch: new Random(|("" + x + y + z).hashCode() * 100| + 1).nextInt(12345 + side) % 4
    public static Picker scattered(int sideOffset) {
        return (pos, side) -> {
            String at = pos.getX() + "" + pos.getY() + "" + pos.getZ();
            Random random = new Random((long) (Math.abs(at.hashCode() * 100) + 1));
            return random.nextInt(12345 + side.get3DDataValue() + sideOffset) % 4;
        };
    }

    // original BlockCosmeticSolid meta 12: a 2x2 picture laid over the blocks
    public static Picker tiled() {
        return (pos, side) -> switch (side.getAxis()) {
            case Y -> Math.abs(pos.getX() % 2) + Math.abs(pos.getZ() % 2) * 2;
            case Z -> Math.abs(pos.getX() % 2) + Math.abs(pos.getY() % 2) * 2;
            case X -> Math.abs(pos.getZ() % 2) + Math.abs(pos.getY() % 2) * 2;
        };
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        return data.derive().with(AT, pos.immutable()).build();
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random,
            ModelData data, @Nullable RenderType renderType) {
        List<BakedQuad> quads = super.getQuads(state, side, random, data, renderType);
        BlockPos at = data.get(AT);
        if (at == null) {
            return quads;
        }
        List<BakedQuad> picked = new ArrayList<>(quads.size());
        for (BakedQuad quad : quads) {
            Direction face = quad.getDirection();
            TextureAtlasSprite to = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                    .apply(Alchemia.id(pictures[picker.pick(at, face)]));
            picked.add(retexture(quad, to, face == Direction.DOWN));
        }
        return picked;
    }

    // the original laid the bottom face with v along +z, ours runs it the other way
    private static BakedQuad retexture(BakedQuad quad, TextureAtlasSprite to, boolean flipV) {
        TextureAtlasSprite from = quad.getSprite();
        int[] vertices = quad.getVertices().clone();
        for (int at = 0; at + VERTEX_INTS <= vertices.length; at += VERTEX_INTS) {
            float u = from.getUOffset(Float.intBitsToFloat(vertices[at + UV]));
            float v = from.getVOffset(Float.intBitsToFloat(vertices[at + UV + 1]));
            vertices[at + UV] = Float.floatToRawIntBits(to.getU(u));
            vertices[at + UV + 1] = Float.floatToRawIntBits(to.getV(flipV ? 1.0F - v : v));
        }
        return new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), to, quad.isShade(),
                quad.hasAmbientOcclusion());
    }
}
