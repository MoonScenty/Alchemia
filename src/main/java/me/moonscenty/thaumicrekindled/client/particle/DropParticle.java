package me.moonscenty.thaumicrekindled.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

// TC4 FXDrop: hangs forty ticks, falls, splashes; lit as if by a torch
public class DropParticle extends TextureSheetParticle {
    private static final ResourceLocation HANG = ResourceLocation.withDefaultNamespace("drip_hang");
    private static final ResourceLocation FALL = ResourceLocation.withDefaultNamespace("drip_fall");
    private static final ResourceLocation LAND = ResourceLocation.withDefaultNamespace("drip_land");
    private static final double WEIGHT = 0.06;
    // original getLiquidHeightPercent of a block with no metadata
    private static final double SOLID_TOP = 8.0 / 9.0;

    private int hangs = 40;

    public DropParticle(ClientLevel level, double x, double y, double z, float r, float g, float b) {
        super(level, x, y, z);
        xd = yd = zd = 0.0;
        rCol = r;
        gCol = g;
        bCol = b;
        lifetime = (int) (64.0 / (Math.random() * 0.8 + 0.2));
        setSize(0.01F, 0.01F);
        look(HANG);
    }

    private void look(ResourceLocation sprite) {
        if (Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES)
                instanceof TextureAtlas atlas) {
            TextureAtlasSprite found = atlas.getSprite(sprite);
            setSprite(found);
        }
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        yd -= WEIGHT;
        if (hangs-- > 0) {
            xd *= 0.02;
            yd *= 0.02;
            zd *= 0.02;
            look(HANG);
        } else {
            look(FALL);
        }
        move(xd, yd, zd);
        xd *= 0.98F;
        yd *= 0.98F;
        zd *= 0.98F;
        if (lifetime-- <= 0) {
            remove();
        }
        if (onGround) {
            look(LAND);
            xd *= 0.7F;
            zd *= 0.7F;
        }
        BlockPos at = BlockPos.containing(x, y, z);
        BlockState state = level.getBlockState(at);
        FluidState fluid = state.getFluidState();
        if (!fluid.isEmpty() && y < at.getY() + fluid.getHeight(level, at)
                || fluid.isEmpty() && state.isSolid()
                && !state.is(net.neoforged.neoforge.common.Tags.Blocks.GLASS_BLOCKS) && y < at.getY() + SOLID_TOP) {
            remove();
        }
    }

    @Override
    protected int getLightColor(float partialTick) {
        return LightTexture.pack(15, 0);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }
}
