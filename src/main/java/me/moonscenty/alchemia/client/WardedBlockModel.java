package me.moonscenty.alchemia.client;

import java.util.List;

import javax.annotation.Nullable;

import me.moonscenty.alchemia.block.entity.WardedBlockEntity;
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
    public WardedBlockModel(BakedModel ours) {
        super(ours);
    }

    @Nullable
    private static BlockState held(ModelData data) {
        return data.get(WardedBlockEntity.HELD);
    }

    private static BakedModel modelOf(BlockState held) {
        return Minecraft.getInstance().getBlockRenderer().getBlockModel(held);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random,
            ModelData data, @Nullable RenderType type) {
        BlockState held = held(data);
        return held == null ? super.getQuads(state, side, random, data, type)
                : modelOf(held).getQuads(held, side, random, ModelData.EMPTY, type);
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
        BlockState held = held(data);
        return held == null ? super.getRenderTypes(state, random, data)
                : modelOf(held).getRenderTypes(held, random, ModelData.EMPTY);
    }

    @Override
    public net.neoforged.neoforge.common.util.TriState useAmbientOcclusion(BlockState state, ModelData data, RenderType type) {
        BlockState held = held(data);
        return held == null ? super.useAmbientOcclusion(state, data, type)
                : modelOf(held).useAmbientOcclusion(held, ModelData.EMPTY, type);
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data) {
        BlockState held = held(data);
        return held == null ? super.getParticleIcon(data) : modelOf(held).getParticleIcon(ModelData.EMPTY);
    }
}
