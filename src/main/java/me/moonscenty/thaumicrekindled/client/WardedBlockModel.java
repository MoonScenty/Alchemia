package me.moonscenty.thaumicrekindled.client;

import java.util.List;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.block.entity.WardedBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;

// original BlockWardedRenderer: draws whatever block the ward wears
public class WardedBlockModel extends BakedModelWrapper<BakedModel> {
    private static final net.neoforged.neoforge.client.model.data.ModelProperty<ModelData> INNER =
            new net.neoforged.neoforge.client.model.data.ModelProperty<>();

    public WardedBlockModel(BakedModel ours) {
        super(ours);
    }

    // original BlockWarded.getBlock: stone when nothing is held
    private static BlockState held(ModelData data) {
        BlockState held = data.get(WardedBlockEntity.HELD);
        return held == null ? net.minecraft.world.level.block.Blocks.STONE.defaultBlockState() : held;
    }

    private static ModelData inner(ModelData data) {
        ModelData inner = data.get(INNER);
        return inner == null ? ModelData.EMPTY : inner;
    }

    @Override
    public ModelData getModelData(net.minecraft.world.level.BlockAndTintGetter level, net.minecraft.core.BlockPos pos,
            BlockState state, ModelData data) {
        BlockState held = held(data);
        return data.derive().with(INNER, modelOf(held).getModelData(level, pos, held, ModelData.EMPTY)).build();
    }

    private static BakedModel modelOf(BlockState held) {
        return Minecraft.getInstance().getBlockRenderer().getBlockModel(held);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random,
            ModelData data, @Nullable RenderType type) {
        BlockState held = held(data);
        return modelOf(held).getQuads(held, side, random, inner(data), type);
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
        BlockState held = held(data);
        return modelOf(held).getRenderTypes(held, random, inner(data));
    }

    @Override
    public net.neoforged.neoforge.common.util.TriState useAmbientOcclusion(BlockState state, ModelData data, RenderType type) {
        BlockState held = held(data);
        return modelOf(held).useAmbientOcclusion(held, inner(data), type);
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data) {
        BlockState held = held(data);
        return modelOf(held).getParticleIcon(inner(data));
    }
}
