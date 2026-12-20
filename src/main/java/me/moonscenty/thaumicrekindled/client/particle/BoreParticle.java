package me.moonscenty.thaumicrekindled.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

// TC4 FXBoreParticles: a crumb of a block drawn towards a point
public class BoreParticle extends TextureSheetParticle {
    private final double targetX;
    private final double targetY;
    private final double targetZ;
    private final float uo;
    private final float vo;

    public BoreParticle(ClientLevel level, double x, double y, double z, double tx, double ty, double tz,
            BlockState state, BlockPos tintAt) {
        this(level, x, y, z, tx, ty, tz,
                Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getParticleIcon(state),
                state.is(Blocks.GRASS_BLOCK) ? -1 : Minecraft.getInstance().getBlockColors().getColor(state, level,
                        tintAt, 0));
    }

    // original's item form: a crumb of the item's own icon, tinted as the item is
    public BoreParticle(ClientLevel level, double x, double y, double z, double tx, double ty, double tz,
            ItemStack stack) {
        this(level, x, y, z, tx, ty, tz,
                Minecraft.getInstance().getItemRenderer().getModel(stack, level, null, 0).getParticleIcon(),
                Minecraft.getInstance().getItemColors().getColor(stack, 0));
    }

    private BoreParticle(ClientLevel level, double x, double y, double z, double tx, double ty, double tz,
            TextureAtlasSprite icon, int tint) {
        super(level, x, y, z, 0.0, 0.0, 0.0);
        if (ParticleBudget.outOfSight(x, y, z, 64)) {
            remove();
        }
        setSprite(icon);
        rCol = gCol = bCol = 0.6F;
        if (tint != -1) {
            rCol *= (tint >> 16 & 255) / 255.0F;
            gCol *= (tint >> 8 & 255) / 255.0F;
            bCol *= (tint & 255) / 255.0F;
        }
        quadSize = 0.1F * (random.nextFloat() * 0.3F + 0.4F);
        targetX = tx;
        targetY = ty;
        targetZ = tz;
        double dx = tx - x;
        double dy = ty - y;
        double dz = tz - z;
        int base = Math.max(1, (int) (Math.sqrt(dx * dx + dy * dy + dz * dz) * 3.0));
        lifetime = base / 2 + random.nextInt(base);
        xd = random.nextGaussian() * 0.01F;
        yd = random.nextGaussian() * 0.01F;
        zd = random.nextGaussian() * 0.01F;
        gravity = 0.0F;
        uo = random.nextFloat() * 3.0F;
        vo = random.nextFloat() * 3.0F;
        var viewer = Minecraft.getInstance().getCameraEntity();
        int seen = Minecraft.getInstance().options.graphicsMode().get().getId() > 0 ? 64 : 32;
        if (viewer != null && viewer.distanceToSqr(x, y, z) > seen * seen) {
            lifetime = 0;
        }
    }

    public BoreParticle faint(float alpha) {
        setAlpha(alpha);
        return this;
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (age++ >= lifetime || Mth.floor(x) == Mth.floor(targetX) && Mth.floor(y) == Mth.floor(targetY)
                && Mth.floor(z) == Mth.floor(targetZ)) {
            remove();
            return;
        }
        move(xd, yd, zd);
        xd *= 0.985;
        yd *= 0.985;
        zd *= 0.985;
        double dx = targetX - x;
        double dy = targetY - y;
        double dz = targetZ - z;
        double pull = 0.3;
        double far = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (far < 4.0) {
            quadSize *= 0.9F;
            pull = 0.6;
        }
        xd = Mth.clamp(xd + dx / far * pull, -0.35, 0.35);
        yd = Mth.clamp(yd + dy / far * pull, -0.35, 0.35);
        zd = Mth.clamp(zd + dz / far * pull, -0.35, 0.35);
    }

    @Override
    protected float getU0() {
        return sprite.getU(uo / 4.0F);
    }

    @Override
    protected float getU1() {
        return sprite.getU((uo + 1.0F) / 4.0F);
    }

    @Override
    protected float getV0() {
        return sprite.getV(vo / 4.0F);
    }

    @Override
    protected float getV1() {
        return sprite.getV((vo + 1.0F) / 4.0F);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.TERRAIN_SHEET;
    }
}
