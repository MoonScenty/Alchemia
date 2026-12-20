package me.moonscenty.thaumicrekindled.aura.node;

import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

// TC4 BlockMagicalLog metadata 2: a silverwood log with a node inside
public class SilverwoodKnotBlock extends RotatedPillarBlock implements EntityBlock {
    public SilverwoodKnotBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AuraNodeBlockEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        return type == ModBlockEntities.AURA_NODE.get()
                ? (BlockEntityTicker<T>) (BlockEntityTicker<AuraNodeBlockEntity>) AuraNodeBlockEntity::tick
                : null;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && !player.isCreative() && level.getBlockEntity(pos) instanceof AuraNodeBlockEntity node) {
            AuraNodeBlock.spill(level, pos, node);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}
