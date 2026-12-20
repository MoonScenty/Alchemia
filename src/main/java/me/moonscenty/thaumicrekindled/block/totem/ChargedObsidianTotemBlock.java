package me.moonscenty.thaumicrekindled.block.totem;

import me.moonscenty.thaumicrekindled.aura.node.AuraNodeBlock;
import me.moonscenty.thaumicrekindled.aura.node.AuraNodeBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

// original BlockCosmeticSolid 8: an obsidian totem with a node inside; broken, it bursts and lets out
// the node as wisp essence, leaving a tile
public class ChargedObsidianTotemBlock extends ObsidianTotemBlock implements EntityBlock {
    public ChargedObsidianTotemBlock(Properties properties) {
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
        if (level.isClientSide) {
            me.moonscenty.thaumicrekindled.client.NodeEffects.burst((net.minecraft.client.multiplayer.ClientLevel) level,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1.0F);
            level.playLocalSound(pos, ModSounds.CRAFT_FAIL.get(), SoundSource.BLOCKS, 1.0F, 1.0F, false);
        } else if (level.getBlockEntity(pos) instanceof AuraNodeBlockEntity node) {
            AuraNodeBlock.spill(level, pos, node);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}
