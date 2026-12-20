package me.moonscenty.thaumicrekindled.block;

import java.util.Optional;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aura.node.AuraNodeBlockEntity;
import me.moonscenty.thaumicrekindled.aura.node.JarredNode;
import me.moonscenty.thaumicrekindled.aura.node.NodeModifier;
import me.moonscenty.thaumicrekindled.block.entity.NodeJarBlockEntity;
import me.moonscenty.thaumicrekindled.item.VisHolder;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class NodeJarBlock extends BaseEntityBlock {
    public static final MapCodec<NodeJarBlock> CODEC = simpleCodec(NodeJarBlock::new);
    private static final VoxelShape SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 12.0, 13.0);
    // original: every primal, 70 each
    public static final java.util.function.Supplier<AspectList> COSTS = () -> AspectList.eachPrimal(70);
    private static final float DAMAGE_CHANCE = 0.75F;

    public NodeJarBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<NodeJarBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new NodeJarBlockEntity(pos, state);
    }

    // original WandManager.createNodeJar: a glass box with a wooden lid around a node, finished with a wand
    public static boolean form(Level level, BlockPos clicked, Player player, ItemStack wand) {
        if (!level.getBlockState(clicked).is(Blocks.GLASS)
                || !PlayerKnowledge.of(player).hasResearch(ThaumicRekindled.id("node_jar"))) {
            return false;
        }
        for (int x = clicked.getX() - 2; x <= clicked.getX(); x++) {
            for (int y = clicked.getY() - 3; y <= clicked.getY(); y++) {
                for (int z = clicked.getZ() - 2; z <= clicked.getZ(); z++) {
                    BlockPos corner = new BlockPos(x, y, z);
                    if (fits(level, corner)) {
                        if (!VisHolder.pay(wand, COSTS.get(), player, VisHolder.Spending.CRAFTING)) {
                            return false;
                        }
                        if (!level.isClientSide) {
                            replace(level, corner);
                        }
                        return true;
                    }
                }
            }
        }
        return false;
    }

    // corner is the lid's low corner, less two: the lid sits two up, the node one block into the middle layer
    private static int part(int layer, int x, int z) {
        if (layer == 0) {
            return 1;
        }
        return layer == 2 && x == 1 && z == 1 ? 3 : 2;
    }

    private static BlockPos at(BlockPos corner, int layer, int x, int z) {
        return corner.offset(x, 2 - layer, z);
    }

    public static boolean fits(Level level, BlockPos corner) {
        for (int layer = 0; layer < 4; layer++) {
            for (int x = 0; x < 3; x++) {
                for (int z = 0; z < 3; z++) {
                    BlockPos pos = at(corner, layer, x, z);
                    boolean ok = switch (part(layer, x, z)) {
                        case 1 -> level.getBlockState(pos).is(BlockTags.WOODEN_SLABS);
                        case 2 -> level.getBlockState(pos).is(Blocks.GLASS);
                        default -> level.getBlockEntity(pos) instanceof AuraNodeBlockEntity;
                    };
                    if (!ok) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static void replace(Level level, BlockPos corner) {
        for (int layer = 0; layer < 4; layer++) {
            for (int x = 0; x < 3; x++) {
                for (int z = 0; z < 3; z++) {
                    BlockPos pos = at(corner, layer, x, z);
                    if (part(layer, x, z) == 3 && level.getBlockEntity(pos) instanceof AuraNodeBlockEntity node) {
                        JarredNode caught = new JarredNode(node.aspects(), node.type(),
                                Optional.ofNullable(damaged(level, node.modifier())), Optional.of(node.id()));
                        level.setBlock(pos, ModBlocks.NODE_JAR.get().defaultBlockState(), Block.UPDATE_ALL);
                        if (level.getBlockEntity(pos) instanceof NodeJarBlockEntity jar) {
                            jar.hold(caught);
                        }
                        level.blockEvent(pos, ModBlocks.NODE_JAR.get(), NodeJarBlockEntity.CAUGHT, 0);
                    } else {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                    }
                }
            }
        }
        BlockPos centre = corner.offset(1, 0, 1);
        level.playSound(null, centre, ModSounds.WAND.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    // original: three times in four the catch hurts the node by a step
    private static NodeModifier damaged(Level level, NodeModifier was) {
        if (level.random.nextFloat() >= DAMAGE_CHANCE) {
            return was;
        }
        if (was == null) {
            return NodeModifier.PALE;
        }
        return switch (was) {
            case BRIGHT -> null;
            case PALE -> NodeModifier.FADING;
            default -> was;
        };
    }

    // original onWandRightClick: the jar breaks and the node is set free where it stood
    public static boolean release(Level level, BlockPos pos, Player player) {
        if (!(level.getBlockEntity(pos) instanceof NodeJarBlockEntity jar)) {
            return false;
        }
        if (!level.isClientSide) {
            Optional<JarredNode> held = jar.node();
            BlockState was = level.getBlockState(pos);
            level.setBlock(pos, ModBlocks.AURA_NODE.get().defaultBlockState(), Block.UPDATE_ALL);
            if (held.isPresent() && level.getBlockEntity(pos) instanceof AuraNodeBlockEntity node) {
                node.setAspects(held.get().aspects());
                node.setType(held.get().type());
                node.setModifier(held.get().modifier().orElse(null));
                held.get().id().ifPresent(node::setId);
                node.sync();
            }
            level.levelEvent(2001, pos, Block.getId(was));
            level.playSound(null, pos, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 1.0F,
                    0.9F + level.random.nextFloat() * 0.2F);
        }
        return true;
    }
}
