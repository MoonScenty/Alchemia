package me.moonscenty.thaumicrekindled.item.golem;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import me.moonscenty.thaumicrekindled.golem.GolemBuild;
import me.moonscenty.thaumicrekindled.golem.GolemLink;
import me.moonscenty.thaumicrekindled.golem.GolemMarker;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import me.moonscenty.thaumicrekindled.network.Notice;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class GolemBellItem extends Item {
    public GolemBellItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Nullable
    public static GolemLink link(ItemStack stack) {
        return stack.get(ModDataComponents.GOLEM_LINK.get());
    }

    public static List<GolemMarker> markers(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.GOLEM_MARKERS.get(), List.of());
    }

    // original resetMarkers: only while the linked golem is in reach of the world
    public static void clearMarkers(ItemStack stack, Player player) {
        GolemLink link = link(stack);
        if (link != null && player.level().getEntity(link.golem()) instanceof Golem golem) {
            stack.set(ModDataComponents.GOLEM_MARKERS.get(), List.of());
            golem.setMarkers(List.of());
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.7F,
                    1.0F + player.getRandom().nextFloat() * 0.1F);
        }
    }

    private static void forget(ItemStack stack) {
        stack.remove(ModDataComponents.GOLEM_LINK.get());
        stack.remove(ModDataComponents.GOLEM_MARKERS.get());
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        return player == null ? InteractionResult.PASS : ring(context.getLevel(), player, stack);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        InteractionResult result = ring(level, player, stack);
        return new InteractionResultHolder<>(result, stack);
    }

    // original traces its own ray, through to liquids
    private InteractionResult ring(Level level, Player player, ItemStack stack) {
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            changeMarkers(stack, player, level, hit.getBlockPos(), hit.getDirection());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void changeMarkers(ItemStack stack, Player player, Level level, BlockPos pos, Direction side) {
        List<GolemMarker> markers = new ArrayList<>(markers(stack));
        GolemLink link = link(stack);
        Golem golem = link != null && level.getEntity(link.golem()) instanceof Golem found ? found : null;
        boolean colours = golem != null && golem.upgradeAmount(GolemParts.ORDER) > 0;
        int count = markers.size();
        int index = -1;
        int colour = GolemMarker.ANY;
        for (int tried = GolemMarker.ANY; tried < (colours ? DyeColor.values().length : 0); tried++) {
            index = markers.indexOf(new GolemMarker(pos, level.dimension(), side, tried));
            colour = tried;
            if (index != -1) {
                break;
            }
        }
        if (index >= 0) {
            markers.remove(index);
            if (colours && !player.isShiftKeyDown() && ++colour < DyeColor.values().length) {
                markers.add(new GolemMarker(pos, level.dimension(), side, colour));
                count++;
                Notice.tell(player, Component.translatable("notice.thaumicrekindled.marker_colour",
                        Component.translatable("color.minecraft." + DyeColor.byId(colour).getName())));
            }
        } else {
            markers.add(new GolemMarker(pos, level.dimension(), side, GolemMarker.ANY));
        }
        if (count != markers.size()) {
            stack.set(ModDataComponents.GOLEM_MARKERS.get(), List.copyOf(markers));
            if (link != null) {
                if (golem != null) {
                    golem.setMarkers(markers);
                } else {
                    forget(stack);
                }
            }
        }
        level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.7F,
                1.0F + level.random.nextFloat() * 0.1F);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target,
            InteractionHand hand) {
        if (!(target instanceof Golem golem)) {
            return InteractionResult.PASS;
        }
        forget(stack);
        if (!golem.level().isClientSide) {
            stack.set(ModDataComponents.GOLEM_MARKERS.get(), List.copyOf(golem.markers()));
            stack.set(ModDataComponents.GOLEM_LINK.get(),
                    new GolemLink(golem.getId(), golem.home(), golem.homeFacing()));
            golem.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.7F, 1.0F + golem.getRandom().nextFloat() * 0.1F);
            if (player.getAbilities().instabuild) {
                player.setItemInHand(hand, stack.copy());
            }
        }
        return InteractionResult.sidedSuccess(golem.level().isClientSide);
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (entity instanceof me.moonscenty.thaumicrekindled.entity.golem.TravelingTrunk trunk) {
            return TravelingTrunkItem.pickUp(trunk, player);
        }
        if (!(entity instanceof Golem golem) || !golem.isAlive()) {
            return false;
        }
        if (golem.level().isClientSide) {
            golem.spawnAnim();
            return false;
        }
        ItemStack placer = new ItemStack(ModItems.GOLEM_PLACERS.get(golem.golemType()).get());
        if (player.isShiftKeyDown()) {
            if (golem.advanced()) {
                placer.set(ModDataComponents.GOLEM_BUILD.get(), GolemBuild.PLAIN.asAdvanced());
            }
            if (golem.core() > GolemParts.NO_CORE) {
                golem.spawnAtLocation(new ItemStack(ModItems.GOLEM_CORES.get(golem.core()).get()), 0.5F);
            }
            for (int upgrade : golem.upgradeList()) {
                if (upgrade > GolemParts.NO_UPGRADE && golem.getRandom().nextBoolean()) {
                    golem.spawnAtLocation(new ItemStack(ModItems.GOLEM_UPGRADES.get(upgrade).get()), 0.5F);
                }
            }
        } else {
            if (golem.hasCustomName()) {
                placer.set(DataComponents.CUSTOM_NAME, golem.getCustomName());
            }
            placer.set(ModDataComponents.GOLEM_BUILD.get(), new GolemBuild(golem.core(), golem.advanced(),
                    golem.upgradeList(), golem.decoration(), golem.inventory.entries()));
            placer.set(ModDataComponents.GOLEM_MARKERS.get(), List.copyOf(golem.markers()));
        }
        golem.spawnAtLocation(placer, 0.5F);
        golem.dropCarried();
        golem.playSound(ModSounds.ZAP.get(), 0.5F, 1.0F);
        golem.discard();
        return true;
    }
}
