package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.research.ScanTarget;
import me.moonscenty.thaumicrekindled.research.Scanning;
import net.minecraft.client.Minecraft;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

// original ItemThaumometer.doScan: runes rise from whatever is still worth scanning
@EventBusSubscriber(modid = ThaumicRekindled.MODID, value = Dist.CLIENT)
public final class ThaumometerRunes {
    private static final float FALL = 0.03F;

    private ThaumometerRunes() {
    }

    @SubscribeEvent
    public static void ticked(ClientTickEvent.Post event) {
        Player player = Minecraft.getInstance().player;
        if (player == null || Minecraft.getInstance().isPaused() || !player.isUsingItem()
                || !player.getUseItem().is(ModItems.THAUMOMETER.get())) {
            return;
        }
        ScanTarget target = Scanning.lookingAt(player).orElse(null);
        if (target == null || !Scanning.hasAnythingToTeach(player, target)) {
            return;
        }
        RandomSource random = player.getRandom();
        float r = 0.3F + random.nextFloat() * 0.7F;
        float b = 0.3F + random.nextFloat() * 0.7F;
        net.minecraft.world.entity.Entity shown = target instanceof ScanTarget.OfEntity(var entity) ? entity : null;
        if (target instanceof ScanTarget.OfItem(var stack)) {
            shown = player.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                    player.getBoundingBox().inflate(16.0), item -> item.getItem() == stack).stream().findFirst()
                    .orElse(null);
        }
        if (shown != null) {
            var entity = shown;
            EldritchEffects.rune(player.level(), entity.getX(), entity.getY() + entity.getEyeHeight() / 2.0F + 0.5,
                    entity.getZ(), r, 0.0F, b, (int) (entity.getBbHeight() * 15.0F), FALL);
        } else if (target instanceof ScanTarget.OfBlock block) {
            EldritchEffects.rune(player.level(), block.pos().getX() + 0.5, block.pos().getY() + 0.75,
                    block.pos().getZ() + 0.5, r, 0.0F, b, 15, FALL);
        } else if (target instanceof ScanTarget.OfNode(var node)) {
            EldritchEffects.rune(player.level(), node.getBlockPos().getX() + 0.5, node.getBlockPos().getY() + 0.75,
                    node.getBlockPos().getZ() + 0.5, r, 0.0F, b, 15, FALL);
        }
    }
}
