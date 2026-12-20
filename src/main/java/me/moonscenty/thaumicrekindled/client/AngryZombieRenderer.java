package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;

public class AngryZombieRenderer extends ZombieRenderer {
    private static final ResourceLocation SKIN = ThaumicRekindled.id("textures/entity/angry_zombie.png");

    public AngryZombieRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void scale(Zombie zombie, com.mojang.blaze3d.vertex.PoseStack pose, float partial) {
        super.scale(zombie, pose, partial);
        if (zombie instanceof me.moonscenty.thaumicrekindled.entity.FuriousZombie) {
            float body = zombie.getScale();
            float drawn = Math.max(0.0F, body - me.moonscenty.thaumicrekindled.entity.FuriousZombie.BODY) / body;
            pose.scale(drawn, drawn, drawn);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(Zombie zombie) {
        return SKIN;
    }
}
