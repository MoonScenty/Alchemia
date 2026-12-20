package me.moonscenty.thaumicrekindled.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;

// numbers are the original's
public class GlowWispParticle extends LegacyParticle {
    private static final float ALPHA = 0.5F;
    private static final double DRAG = 0.98;

    private final float full;
    private final boolean dwindles;
    private final float sinks;

    public GlowWispParticle(ClientLevel level, double x, double y, double z, float size, float r, float g, float b,
            boolean dwindles, float sinks) {
        this(level, x, y, z, size, r, g, b, dwindles, sinks, LegacySheet.GLOW);
    }

    private GlowWispParticle(ClientLevel level, double x, double y, double z, float size, float r, float g, float b,
            boolean dwindles, float sinks, LegacySheet sheet) {
        super(level, x, y, z, sheet);
        if (ParticleBudget.outOfSight(x, y, z, 50)) {
            remove();
        }
        this.rCol = r == 0.0F ? 1.0F : r;
        this.gCol = g;
        this.bCol = b;
        this.alpha = ALPHA;
        this.xd = 0.0;
        this.yd = 0.0;
        this.zd = 0.0;
        this.full = (random.nextFloat() * 0.5F + 0.5F) * 2.0F * size;
        this.dwindles = dwindles;
        this.sinks = sinks;
        this.lifetime = (int) (36.0 / (Math.random() * 0.3 + 0.7));
        this.hasPhysics = true;
        setSize(0.1F, 0.1F);
        area(0.0F, 0.875F, 0.125F, 1.0F);
        this.quadSize = 0.0F;
    }

    // original FXWisp's colour types; the fifth is a dark smoke drawn over rather than added
    public static GlowWispParticle ofType(ClientLevel level, double x, double y, double z, float size, int type,
            boolean dwindles, float sinks) {
        net.minecraft.util.RandomSource random = level.random;
        float[] rgb = switch (type) {
            case 0 -> new float[] {0.75F + random.nextFloat() * 0.25F, 0.25F + random.nextFloat() * 0.25F,
                0.75F + random.nextFloat() * 0.25F};
            case 1 -> new float[] {0.5F + random.nextFloat() * 0.3F, 0.5F + random.nextFloat() * 0.3F, 0.2F};
            case 2 -> new float[] {0.2F, 0.2F, 0.7F + random.nextFloat() * 0.3F};
            case 3 -> new float[] {0.2F, 0.7F + random.nextFloat() * 0.3F, 0.2F};
            case 4 -> new float[] {0.7F + random.nextFloat() * 0.3F, 0.2F, 0.2F};
            case 5 -> new float[] {random.nextFloat() * 0.1F, random.nextFloat() * 0.1F, random.nextFloat() * 0.1F};
            case 6 -> new float[] {0.8F + random.nextFloat() * 0.2F, 0.8F + random.nextFloat() * 0.2F,
                0.8F + random.nextFloat() * 0.2F};
            case 7 -> new float[] {0.7F + random.nextFloat() * 0.3F, 0.5F + random.nextFloat() * 0.2F,
                0.3F + random.nextFloat() * 0.1F};
            default -> new float[] {1.0F, 0.0F, 0.0F};
        };
        GlowWispParticle wisp = new GlowWispParticle(level, x, y, z, size, rgb[0], rgb[1], rgb[2], dwindles, sinks,
                type == 5 ? LegacySheet.COVER : LegacySheet.GLOW);
        wisp.rCol = rgb[0];
        return wisp;
    }

    public GlowWispParticle passes() {
        this.hasPhysics = false;
        return this;
    }

    public GlowWispParticle towards(double x, double y, double z) {
        this.xd = (x - this.x) / lifetime;
        this.yd = (y - this.y) / lifetime;
        this.zd = (z - this.z) / lifetime;
        return this;
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (age++ >= lifetime) {
            remove();
            return;
        }
        yd -= 0.04 * sinks;
        move(xd, yd, zd);
        xd *= DRAG;
        yd *= DRAG;
        zd *= DRAG;
        if (onGround) {
            xd *= 0.7F;
            zd *= 0.7F;
        }
        float through;
        if (dwindles) {
            through = (lifetime - age) / (float) lifetime;
        } else {
            through = age / (float) (lifetime / 2);
            if (through > 1.0F) {
                through = 2.0F - through;
            }
        }
        quadSize = 0.5F * full * through;
    }

    @Override
    protected int getLightColor(float partial) {
        return FULL_BRIGHT;
    }
}
