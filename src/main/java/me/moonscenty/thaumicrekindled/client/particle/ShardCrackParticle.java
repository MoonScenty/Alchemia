package me.moonscenty.thaumicrekindled.client.particle;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Blocks;

// original blockcrack of the frost shard picture, blockCustomOre 15
public class ShardCrackParticle extends TerrainParticle {
    public ShardCrackParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
        super(level, x, y, z, xd, yd, zd, Blocks.ICE.defaultBlockState());
        setSprite(Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(ThaumicRekindled.id("block/frost_shard")));
    }
}
