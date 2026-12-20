package me.moonscenty.thaumicrekindled.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.taint.TaintFibreBlock;
import me.moonscenty.thaumicrekindled.block.taint.TaintGroundBlock;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.client.model.pipeline.QuadBakingVertexConsumer;

// original BlockTaintFibreRenderer: a skin just off each held face, glowing flecks on bare fibres,
// and crossed squares for the grass and spore stalks
public class TaintFibreModel extends BakedModelWrapper<BakedModel> {
    private static final ModelProperty<Long> PICKED = new ModelProperty<>();
    private static final float SKIN = 0.005F;
    private static final float FLECKS = 0.02F;
    private static final float HALF = 0.45F;
    // original brightness 200 for the flecks
    private static final int FLECK_LIGHT = 200;
    private static final String[] GROWN = {null, "taintgrass1", "taintgrass2", "taint_spore_stalk_1",
            "taint_spore_stalk_2"};

    private static final Map<Long, List<BakedQuad>> BAKED = new ConcurrentHashMap<>();
    private static volatile TextureAtlasSprite bakedWith;

    private final BlockState state;

    public TaintFibreModel(BakedModel ours, BlockState state) {
        super(ours);
        this.state = state;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        long picked = 0;
        for (Direction side : Direction.values()) {
            if (level.getBlockState(pos.relative(side)).getBlock() instanceof TaintGroundBlock) {
                picked |= 1L << side.ordinal();
            }
            Random random = new Random((long) (side.ordinal() + y + x * z));
            int fleck = random.nextInt(100) < 95 ? 0 : random.nextInt(3) + 1;
            picked |= (long) fleck << (6 + side.ordinal() * 2);
        }
        // original tall-grass jitter
        long seed = (long) (x * 3129871) ^ (long) z * 116129781L ^ (long) y;
        seed = seed * seed * 42317861L + seed * 11L;
        picked |= (seed >> 16 & 15L) << 18 | (seed >> 24 & 15L) << 22;
        return data.derive().with(PICKED, picked).build();
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random,
            ModelData data, @Nullable RenderType renderType) {
        if (side != null) {
            return List.of();
        }
        BlockState drawn = state != null ? state : this.state;
        TextureAtlasSprite check = sprite("taint_fibres");
        if (check != bakedWith) {
            BAKED.clear();
            bakedWith = check;
        }
        Long picked = data.get(PICKED);
        long key = (picked == null ? 0L : picked) << 32 | Block.getId(drawn);
        return BAKED.computeIfAbsent(key, ignored -> bake(drawn, picked == null ? 0L : picked));
    }

    private static List<BakedQuad> bake(BlockState state, long picked) {
        List<BakedQuad> quads = new ArrayList<>();
        int growth = state.getValue(TaintFibreBlock.GROWTH);
        TextureAtlasSprite skin = sprite("taint_fibres");
        for (Direction held : Direction.values()) {
            if (!state.getValue(TaintFibreBlock.face(held)) || (picked & 1L << held.ordinal()) != 0) {
                continue;
            }
            face(quads, held, SKIN, skin, 0, 0);
            int fleck = (int) (picked >> (6 + held.ordinal() * 2) & 3L);
            if (growth == 0 && fleck != 0 && me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.GLOWING_TAINT.get()) {
                face(quads, held, FLECKS, sprite("taint_over_" + fleck), -1, FLECK_LIGHT);
            }
        }
        if (growth > 0) {
            float dx = 0.0F;
            float dz = 0.0F;
            // original: only the two grasses are jittered
            if (growth <= 2) {
                dx = ((picked >> 18 & 15L) / 15.0F - 0.5F) * 0.5F;
                dz = ((picked >> 22 & 15L) / 15.0F - 0.5F) * 0.5F;
            }
            crossed(quads, sprite(GROWN[growth]), dx, dz);
        }
        return List.copyOf(quads);
    }

    // a face lying `off` away from the held neighbour, looking into this block
    private static void face(List<BakedQuad> quads, Direction held, float off, TextureAtlasSprite sprite, int tint,
            int light) {
        float lo = off;
        float hi = 1.0F - off;
        float[][] corners = switch (held) {
            case DOWN -> new float[][] {{0, lo, 0}, {0, lo, 1}, {1, lo, 1}, {1, lo, 0}};
            case UP -> new float[][] {{0, hi, 1}, {0, hi, 0}, {1, hi, 0}, {1, hi, 1}};
            case NORTH -> new float[][] {{0, 1, lo}, {0, 0, lo}, {1, 0, lo}, {1, 1, lo}};
            case SOUTH -> new float[][] {{1, 1, hi}, {1, 0, hi}, {0, 0, hi}, {0, 1, hi}};
            case WEST -> new float[][] {{lo, 1, 1}, {lo, 0, 1}, {lo, 0, 0}, {lo, 1, 0}};
            case EAST -> new float[][] {{hi, 1, 0}, {hi, 0, 0}, {hi, 0, 1}, {hi, 1, 1}};
        };
        // original RenderBlocks: a bottom face's v runs with z
        float[][] uv = held == Direction.UP ? new float[][] {{0, 1}, {0, 0}, {1, 0}, {1, 1}}
                : new float[][] {{0, 0}, {0, 1}, {1, 1}, {1, 0}};
        quads.add(quad(corners, uv, held.getOpposite(), sprite, tint, light));
    }

    private static void crossed(List<BakedQuad> quads, TextureAtlasSprite sprite, float dx, float dz) {
        float a = 0.5F - HALF;
        float b = 0.5F + HALF;
        float[][][] planes = {
            {{a + dx, 1, a + dz}, {a + dx, 0, a + dz}, {b + dx, 0, b + dz}, {b + dx, 1, b + dz}},
            {{a + dx, 1, b + dz}, {a + dx, 0, b + dz}, {b + dx, 0, a + dz}, {b + dx, 1, a + dz}}};
        float[][] uv = {{0, 0}, {0, 1}, {1, 1}, {1, 0}};
        for (float[][] plane : planes) {
            quads.add(quad(plane, uv, Direction.UP, sprite, 0, -1));
            float[][] back = {plane[3], plane[2], plane[1], plane[0]};
            float[][] backUv = {uv[3], uv[2], uv[1], uv[0]};
            quads.add(quad(back, backUv, Direction.UP, sprite, 0, -1));
        }
    }

    private static BakedQuad quad(float[][] corners, float[][] uv, Direction facing, TextureAtlasSprite sprite,
            int tint, int light) {
        QuadBakingVertexConsumer quad = new QuadBakingVertexConsumer();
        quad.setSprite(sprite);
        quad.setTintIndex(tint);
        quad.setDirection(facing);
        // -1: crossed squares, unshaded as vanilla plants are
        quad.setShade(light == 0);
        quad.setHasAmbientOcclusion(light == 0);
        for (int i = 0; i < 4; i++) {
            quad.addVertex(corners[i][0], corners[i][1], corners[i][2])
                    .setColor(-1)
                    .setUv(sprite.getU(uv[i][0]), sprite.getV(uv[i][1]))
                    .setUv2(Math.max(light, 0), 0)
                    .setNormal(facing.getStepX(), facing.getStepY(), facing.getStepZ());
        }
        return quad.bakeQuad();
    }

    private static TextureAtlasSprite sprite(String name) {
        return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(ThaumicRekindled.id("block/legacy/" + name));
    }
}
