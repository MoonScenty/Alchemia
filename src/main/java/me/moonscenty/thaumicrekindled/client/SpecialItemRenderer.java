package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

// original RenderSpecialItem: a burst of white-to-clear rays behind the item
public class SpecialItemRenderer extends ItemEntityRenderer {
    private static final float HALF_ROOT_3 = 0.866F;
    private static final int EDGE = 0x00FF00FF;

    public SpecialItemRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.15F;
        shadowStrength = 0.75F;
    }

    @Override
    public void render(ItemEntity item, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        float age = item.getAge() + partial;
        float bob = Mth.sin(age / 10.0F + item.bobOffs) * 0.1F + 0.1F;
        float grown = Math.min(item.getAge(), 10) / 10.0F;
        int rays = Minecraft.getInstance().options.graphicsMode().get() == GraphicsStatus.FAST ? 5 : 10;
        pose.pushPose();
        pose.translate(0.0F, bob + 0.15F, 0.0F);
        VertexConsumer buffer = buffers.getBuffer(RenderType.dragonRays());
        RandomSource random = RandomSource.create(245L);
        Quaternionf turn = new Quaternionf();
        Vector3f middle = new Vector3f();
        Vector3f a = new Vector3f();
        Vector3f b = new Vector3f();
        Vector3f c = new Vector3f();
        for (int ray = 0; ray < rays; ray++) {
            turn.rotationXYZ(random.nextFloat() * Mth.TWO_PI, random.nextFloat() * Mth.TWO_PI, random.nextFloat() * Mth.TWO_PI)
                    .rotateXYZ(random.nextFloat() * Mth.TWO_PI, random.nextFloat() * Mth.TWO_PI,
                            random.nextFloat() * Mth.TWO_PI + age / 500.0F * Mth.TWO_PI);
            pose.mulPose(turn);
            float length = (random.nextFloat() * 20.0F + 5.0F) * grown / 30.0F;
            float width = (random.nextFloat() * 2.0F + 1.0F) * grown / 30.0F;
            a.set(-HALF_ROOT_3 * width, length, -0.5F * width);
            b.set(HALF_ROOT_3 * width, length, -0.5F * width);
            c.set(0.0F, length, width);
            PoseStack.Pose at = pose.last();
            fan(buffer, at, middle, a, b);
            fan(buffer, at, middle, b, c);
            fan(buffer, at, middle, c, a);
        }
        pose.popPose();
        super.render(item, yaw, partial, pose, buffers, light);
    }

    // original RenderFollowingItem: the same shadow, no rays
    public static class Plain extends ItemEntityRenderer {
        public Plain(EntityRendererProvider.Context context) {
            super(context);
            shadowRadius = 0.15F;
            shadowStrength = 0.75F;
        }
    }

    private static void fan(VertexConsumer buffer, PoseStack.Pose at, Vector3f middle, Vector3f from, Vector3f to) {
        buffer.addVertex(at, middle).setColor(0xFFFFFFFF);
        buffer.addVertex(at, from).setColor(EDGE);
        buffer.addVertex(at, to).setColor(EDGE);
    }
}
