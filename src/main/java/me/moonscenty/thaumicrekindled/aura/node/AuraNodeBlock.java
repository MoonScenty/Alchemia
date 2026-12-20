package me.moonscenty.thaumicrekindled.aura.node;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.item.WispyEssenceItem;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// TC4 BlockAiry, metadata 0
public class AuraNodeBlock extends BaseEntityBlock {
    public static final MapCodec<AuraNodeBlock> CODEC = simpleCodec(AuraNodeBlock::new);
    private static final VoxelShape SHAPE = Block.box(4.8, 4.8, 4.8, 11.2, 11.2, 11.2);

    public AuraNodeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<AuraNodeBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AuraNodeBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.AURA_NODE.get(), AuraNodeBlockEntity::tick);
    }

    // original: placing one by hand makes a fresh random node
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof Player) {
            NodeGeneration.createRandomNodeAt(level, pos, level.random, false, false, false);
        }
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && !player.isCreative() && level.getBlockEntity(pos) instanceof AuraNodeBlockEntity node) {
            spill(level, pos, node);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void initializeClient(
            java.util.function.Consumer<net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions> consumer) {
        consumer.accept(me.moonscenty.thaumicrekindled.client.NodeEffects.BLOCK);
    }

    // original onBlockHarvested: two essentia of an aspect for every ten the node held, if it held five
    public static void spill(Level level, BlockPos pos, AuraNodeBlockEntity node) {
        for (Holder<Aspect> aspect : node.aspectKeys()) {
            int amount = node.amount(aspect);
            for (int i = 0; i <= amount / 10; i++) {
                if (amount >= 5) {
                    Block.popResource(level, pos, WispyEssenceItem.of(aspect));
                }
            }
        }
    }
}
