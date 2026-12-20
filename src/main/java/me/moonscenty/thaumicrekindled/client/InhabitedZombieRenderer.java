package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;

public class InhabitedZombieRenderer extends ZombieRenderer {
    private static final ResourceLocation SKIN = ThaumicRekindled.id("textures/entity/inhabited_zombie.png");

    public InhabitedZombieRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(Zombie zombie) {
        return SKIN;
    }
}
