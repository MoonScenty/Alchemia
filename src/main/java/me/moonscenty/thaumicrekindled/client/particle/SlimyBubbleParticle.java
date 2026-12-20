package me.moonscenty.thaumicrekindled.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;

// original FXSlimyBubble: swells, wobbles upward, then pops; frames 144-150 of the sheet
public class SlimyBubbleParticle extends LegacyParticle {
    private static final int FIRST = 144;

    private int frame = FIRST;

    public SlimyBubbleParticle(ClientLevel level, double x, double y, double z, float size, float red, float green,
            float blue, float alpha) {
        super(level, x, y, z, LegacySheet.COVER);
        this.rCol = red;
        this.gCol = green;
        this.bCol = blue;
        this.alpha = alpha;
        this.hasPhysics = false;
        this.gravity = 0.0F;
        this.xd = 0.0;
        this.yd = 0.0;
        this.zd = 0.0;
        this.quadSize = size;
        this.lifetime = 15 + random.nextInt(5);
        show();
    }

    private void show() {
        cell(frame % CELLS, frame / CELLS);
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
        if (age - 1 < 6) {
            frame = FIRST + age / 2;
            if (age == 5) {
                y += 0.1;
            }
        } else if (age < lifetime - 4) {
            yd += 0.005;
            frame = FIRST + 3 + age % 4 / 2;
        } else {
            yd /= 2.0;
            frame = FIRST + 6 - (lifetime - age) / 2;
        }
        show();
        y += yd;
    }
}
