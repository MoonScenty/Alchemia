package me.moonscenty.thaumicrekindled.block.eldritch;

import me.moonscenty.thaumicrekindled.network.NodeZap;
import me.moonscenty.thaumicrekindled.player.WarpData;
import me.moonscenty.thaumicrekindled.player.WarpHandler;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// original TileEldritchTrap
public class RunedStoneBlockEntity extends BlockEntity {
    private int count = 20;

    public RunedStoneBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RUNED_STONE.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, RunedStoneBlockEntity trap) {
        if (!(level instanceof ServerLevel served) || trap.count-- > 0) {
            return;
        }
        trap.count = 10 + level.random.nextInt(25);
        Vec3 centre = Vec3.atCenterOf(pos);
        Player player = level.getNearestPlayer(centre.x, centre.y, centre.z, 3.0, EntitySelector.NO_SPECTATORS);
        if (player == null) {
            return;
        }
        player.hurt(level.damageSources().magic(), 2.0F);
        if (level.random.nextBoolean()) {
            WarpHandler.add(player, WarpData.Kind.TEMPORARY, 1 + level.random.nextInt(2));
        }
        NodeZap.send(served, centre, new Vec3(player.getX(), player.getY() + player.getEyeHeight(), player.getZ()));
    }
}
