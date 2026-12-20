package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;

import me.moonscenty.thaumicrekindled.item.FortressArmorItem;
import me.moonscenty.thaumicrekindled.registry.ModArmorMaterials;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

// original RenderEventHandler.renderPlayerSpecialsEvent: a fortress or void robe chest hides the cape
public class RobedCapeLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private final RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> cape;

    private RobedCapeLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent,
            RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> cape) {
        super(parent);
        this.cape = cape;
    }

    public static void fit(PlayerRenderer renderer) {
        var layers = renderer.layers;
        for (int which = 0; which < layers.size(); which++) {
            if (layers.get(which) instanceof CapeLayer cape) {
                layers.set(which, new RobedCapeLayer(renderer, cape));
            }
        }
    }

    static boolean hides(ItemStack chest) {
        return chest.getItem() instanceof FortressArmorItem || chest.getItem() instanceof ArmorItem armor
                && armor.getMaterial().is(ModArmorMaterials.VOID_ROBE.getKey());
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing,
            float limbSwingAmount, float partial, float age, float headYaw, float headPitch) {
        if (!hides(player.getItemBySlot(EquipmentSlot.CHEST))) {
            cape.render(pose, buffers, light, player, limbSwing, limbSwingAmount, partial, age, headYaw, headPitch);
        }
    }
}
