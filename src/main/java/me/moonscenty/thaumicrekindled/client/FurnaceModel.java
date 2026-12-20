package me.moonscenty.thaumicrekindled.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nullable;

import org.joml.Vector3f;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.FurnaceShellBlock;
import me.moonscenty.thaumicrekindled.client.legacy.model.LegacyQuads;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

// original BlockArcaneFurnace.calculateTexture and BlockArcaneFurnaceRenderer
public class FurnaceModel extends BakedModelWrapper<BakedModel> {
    private static final ModelProperty<Long> FACES = new ModelProperty<>();
    private static final Map<Long, List<BakedQuad>> BAKED = new ConcurrentHashMap<>();
    private static volatile TextureAtlasSprite bakedWith;

    public FurnaceModel(BakedModel ours) {
        super(ours);
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        int cell = state.getValue(FurnaceShellBlock.CELL);
        long key;
        if (cell == FurnaceShellBlock.BARS) {
            key = 1L << 40 | FurnaceShellBlock.heartSide(level, pos).ordinal();
        } else {
            key = 0;
            for (Direction side : Direction.values()) {
                key |= (long) texture(level, pos, cell, side) << side.ordinal() * 5;
            }
        }
        return data.derive().with(FACES, key).build();
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random,
            ModelData data, @Nullable RenderType renderType) {
        Long key = data.get(FACES);
        if (side != null || key == null) {
            return List.of();
        }
        TextureAtlasSprite check = sprite(ThaumicRekindled.id("block/legacy/furnace7"));
        if (check != bakedWith) {
            BAKED.clear();
            bakedWith = check;
        }
        return BAKED.computeIfAbsent(key, FurnaceModel::bake);
    }

    private static List<BakedQuad> bake(long key) {
        List<BakedQuad> quads = new ArrayList<>();
        if ((key & 1L << 40) != 0) {
            Direction heart = Direction.values()[(int) (key & 7)];
            Direction out = heart.getOpposite();
            plane(quads, sprite(furnace(13)), out, heart, 0.625F, 1.0F);
            plane(quads, sprite(furnace(15)), out, heart, 0.8F, 1.0F);
            plane(quads, sprite(ResourceLocation.withDefaultNamespace("block/fire_0")), out, heart, 0.9F, 1.5F);
            return List.copyOf(quads);
        }
        for (Direction face : Direction.values()) {
            int icon = (int) (key >> face.ordinal() * 5 & 31);
            LegacyTubeModel.face(quads, sprite(furnace(icon)), -1, face, 0, 0, 0, 1, 1, 1);
        }
        return List.copyOf(quads);
    }

    // a face looking out of the cell, pushed back toward the heart from the far side
    private static void plane(List<BakedQuad> quads, TextureAtlasSprite sprite, Direction out, Direction heart,
            float back, float height) {
        float at = out.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1.0F - back : back;
        float[][] corners = switch (out) {
            case EAST -> new float[][] {{at, height, 1, 0, 0}, {at, 0, 1, 0, 1}, {at, 0, 0, 1, 1}, {at, height, 0, 1, 0}};
            case WEST -> new float[][] {{at, height, 0, 0, 0}, {at, 0, 0, 0, 1}, {at, 0, 1, 1, 1}, {at, height, 1, 1, 0}};
            case SOUTH -> new float[][] {{0, height, at, 0, 0}, {0, 0, at, 0, 1}, {1, 0, at, 1, 1}, {1, height, at, 1, 0}};
            default -> new float[][] {{1, height, at, 0, 0}, {1, 0, at, 0, 1}, {0, 0, at, 1, 1}, {0, height, at, 1, 0}};
        };
        quads.add(LegacyQuads.bake(corners, sprite, -1,
                new Vector3f(out.getStepX(), out.getStepY(), out.getStepZ())));
    }

    private static ResourceLocation furnace(int icon) {
        return ThaumicRekindled.id("block/legacy/furnace" + icon);
    }

    private static TextureAtlasSprite sprite(ResourceLocation name) {
        return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(name);
    }

    // original calculateLevel: 0 top layer, 9 middle, 18 bottom
    private static int layer(BlockGetter level, BlockPos pos, int cell) {
        int above = FurnaceShellBlock.cellAt(level, pos.above());
        int below = FurnaceShellBlock.cellAt(level, pos.below());
        boolean up = above >= 0 && (above == cell || above == 0 || above == FurnaceShellBlock.BARS);
        boolean down = below >= 0 && (below == cell || below == 0 || below == FurnaceShellBlock.BARS);
        if (up && down) {
            return 9;
        }
        return up ? 18 : 0;
    }

    // original BlockUtils.isBlockTouchingOnSide with the bars cell
    private static boolean nearBars(BlockGetter level, BlockPos pos, Direction side) {
        if (side.getAxis() == Direction.Axis.Y) {
            return bars(level, pos.relative(side));
        }
        Direction.Axis across = side.getAxis() == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
        for (int dy = -1; dy <= 1; dy++) {
            for (int step = -1; step <= 1; step++) {
                if (dy == 0 && step == 0) {
                    continue;
                }
                BlockPos at = pos.offset(across == Direction.Axis.X ? step : 0, dy, across == Direction.Axis.Z ? step : 0);
                if (bars(level, at)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean bars(BlockGetter level, BlockPos pos) {
        return FurnaceShellBlock.cellAt(level, pos) == FurnaceShellBlock.BARS;
    }

    private static int texture(BlockGetter level, BlockPos pos, int cell, Direction side) {
        int layer = layer(level, pos, cell);
        int add = nearBars(level, pos, side) ? 3 : 0;
        if (side.getAxis() == Direction.Axis.Y) {
            if (side == Direction.UP && layer == 18) {
                switch (cell) {
                    case 2:
                        return 16;
                    case 4:
                        return 17;
                    case 6:
                        return 26;
                    case 8:
                        return 25;
                    default:
                        break;
                }
            }
            if (add != 3) {
                return cell == 5 ? 10 : (cell - 1) % 3 + (cell - 1) / 3 * 9;
            }
            return 6;
        }
        int column = switch (side) {
            case NORTH -> cell == 1 ? 2 : cell == 2 ? 1 : cell == 3 ? 0 : -1;
            case SOUTH -> cell == 7 ? 0 : cell == 8 ? 1 : cell == 9 ? 2 : -1;
            case WEST -> cell == 1 ? 0 : cell == 4 ? 1 : cell == 7 ? 2 : -1;
            default -> cell == 3 ? 2 : cell == 6 ? 1 : cell == 9 ? 0 : -1;
        };
        if (column < 0) {
            return layer == 9 ? 6 : 7;
        }
        return column + layer + add;
    }
}
