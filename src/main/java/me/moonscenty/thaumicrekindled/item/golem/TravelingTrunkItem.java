package me.moonscenty.thaumicrekindled.item.golem;

import java.util.List;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.entity.golem.TravelingTrunk;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.context.UseOnContext;

public class TravelingTrunkItem extends Item {
    public TravelingTrunkItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        Integer upgrade = stack.get(ModDataComponents.TRUNK_UPGRADE.get());
        if (upgrade != null && upgrade > GolemParts.NO_UPGRADE) {
            lines.add(ModItems.GOLEM_UPGRADES.get(upgrade).get().getDescription().copy()
                    .withStyle(ChatFormatting.BLUE));
        }
        if (stack.has(ModDataComponents.TRUNK_ITEMS.get())) {
            lines.add(Component.translatable("tooltip.thaumicrekindled.traveling_trunk.items"));
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel() instanceof ServerLevel level)) {
            return InteractionResult.SUCCESS;
        }
        BlockPos clicked = context.getClickedPos();
        Direction side = context.getClickedFace();
        BlockPos at = clicked.relative(side);
        double lift = side == Direction.UP && level.getBlockState(clicked).is(BlockTags.FENCES) ? 0.5 : 0.0;
        ItemStack stack = context.getItemInHand();
        Player player = context.getPlayer();
        TravelingTrunk trunk = spawn(level, at.getX() + 0.5, at.getY() + lift, at.getZ() + 0.5, stack, player);
        if (trunk != null && (player == null || !player.getAbilities().instabuild)) {
            stack.shrink(1);
        }
        return InteractionResult.CONSUME;
    }

    @Nullable
    public static TravelingTrunk spawn(ServerLevel level, double x, double y, double z, ItemStack stack,
            @Nullable Player player) {
        TravelingTrunk trunk = ModEntities.TRAVELING_TRUNK.get().create(level);
        if (trunk == null) {
            return null;
        }
        trunk.moveTo(x, y, z, level.random.nextFloat() * 360.0F, 0.0F);
        trunk.yHeadRot = trunk.getYRot();
        trunk.yBodyRot = trunk.getYRot();
        if (player != null) {
            trunk.setOwner(player.getUUID());
        }
        if (stack.has(DataComponents.CUSTOM_NAME)) {
            trunk.setCustomName(stack.getHoverName());
        }
        trunk.setUpgrade(stack.getOrDefault(ModDataComponents.TRUNK_UPGRADE.get(), GolemParts.NO_UPGRADE));
        ItemContainerContents held = stack.get(ModDataComponents.TRUNK_ITEMS.get());
        if (held != null) {
            NonNullList<ItemStack> items = NonNullList.withSize(TravelingTrunk.SLOTS, ItemStack.EMPTY);
            held.copyInto(items);
            for (int slot = 0; slot < items.size(); slot++) {
                trunk.inventory.setItem(slot, items.get(slot));
            }
        }
        level.addFreshEntity(trunk);
        trunk.playAmbientSound();
        return trunk;
    }

    // original bell pickup: shift strips the upgrade (half the time back as an item), order keeps the contents
    public static boolean pickUp(TravelingTrunk trunk, Player player) {
        if (!trunk.isAlive() || trunk.upgrade() == GolemParts.WATER && !player.getUUID().equals(trunk
                .getOwnerUUID())) {
            return false;
        }
        if (trunk.level().isClientSide) {
            trunk.spawnAnim();
            return false;
        }
        int upgrade = trunk.upgrade();
        ItemStack stack = new ItemStack(ModItems.TRAVELING_TRUNK.get());
        boolean keep = upgrade == GolemParts.ORDER && !player.isShiftKeyDown();
        if (player.isShiftKeyDown()) {
            if (upgrade > GolemParts.NO_UPGRADE && trunk.getRandom().nextBoolean()) {
                trunk.spawnAtLocation(new ItemStack(ModItems.GOLEM_UPGRADES.get(upgrade).get()), 0.5F);
            }
        } else {
            if (trunk.hasCustomName()) {
                stack.set(DataComponents.CUSTOM_NAME, trunk.getCustomName());
            }
            stack.set(ModDataComponents.TRUNK_UPGRADE.get(), upgrade);
            if (keep) {
                stack.set(ModDataComponents.TRUNK_ITEMS.get(), ItemContainerContents.fromItems(trunk.inventory
                        .getItems()));
                trunk.inventory.clearContent();
            }
        }
        trunk.spawnAtLocation(stack, 0.5F);
        trunk.dropContents();
        trunk.playSound(me.moonscenty.thaumicrekindled.registry.ModSounds.ZAP.get(), 0.5F, 1.0F);
        trunk.discard();
        return true;
    }
}
