package me.moonscenty.thaumicrekindled.item.golem;

import java.util.List;

import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import me.moonscenty.thaumicrekindled.golem.GolemBuild;
import me.moonscenty.thaumicrekindled.golem.GolemMarker;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import me.moonscenty.thaumicrekindled.golem.GolemType;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class GolemPlacerItem extends Item {
    private final GolemType type;

    public GolemPlacerItem(GolemType type, Properties properties) {
        super(properties.stacksTo(1));
        this.type = type;
    }

    public GolemType type() {
        return type;
    }

    public static GolemBuild build(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.GOLEM_BUILD.get(), GolemBuild.PLAIN);
    }

    @Override
    public boolean doesSneakBypassUse(ItemStack stack, LevelReader level, BlockPos pos, Player player) {
        return true;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (!(context.getLevel() instanceof ServerLevel level)) {
            return InteractionResult.SUCCESS;
        }
        BlockPos clicked = context.getClickedPos();
        BlockState block = level.getBlockState(clicked);
        Direction side = context.getClickedFace();
        BlockPos at = clicked.relative(side);
        // original lifts onto any nether brick fence but onto a wooden fence only from the top
        double lift = side == Direction.UP && block.is(BlockTags.WOODEN_FENCES) || block.is(Blocks.NETHER_BRICK_FENCE)
                ? 0.5 : 0.0;
        ItemStack stack = context.getItemInHand();
        Golem golem = spawn(level, at.getX() + 0.5, at.getY() + lift, at.getZ() + 0.5, side, stack, player);
        if (golem != null && (player == null || !player.getAbilities().instabuild)) {
            stack.shrink(1);
        }
        return InteractionResult.CONSUME;
    }

    private Golem spawn(ServerLevel level, double x, double y, double z, Direction side, ItemStack stack,
            Player player) {
        Golem golem = ModEntities.GOLEM.get().create(level);
        if (golem == null) {
            return null;
        }
        GolemBuild build = build(stack);
        golem.moveTo(x, y, z, level.random.nextFloat() * 360.0F, 0.0F);
        golem.setHome(BlockPos.containing(x, y, z));
        golem.build(type, build.advanced(), build.core(), build.upgrades(), build.decoration(), side);
        golem.playAmbientSound();
        if (player != null) {
            golem.setOwner(player.getUUID());
        }
        golem.setMarkers(stack.getOrDefault(ModDataComponents.GOLEM_MARKERS.get(), List.of()));
        if (stack.has(DataComponents.CUSTOM_NAME)) {
            golem.setCustomName(stack.getHoverName());
        }
        golem.inventory.load(build.inventory());
        level.addFreshEntity(golem);
        return golem;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        if (!stack.has(ModDataComponents.GOLEM_BUILD.get()) && !stack.has(ModDataComponents.GOLEM_MARKERS.get())) {
            return;
        }
        GolemBuild build = build(stack);
        if (build.core() != GolemParts.NO_CORE) {
            lines.add(Component.translatable("tooltip.thaumicrekindled.golem_placer.core",
                    GolemCoreItem.coreName(build.core()).withStyle(ChatFormatting.GOLD)));
        }
        if (build.advanced()) {
            lines.add(Component.translatable("tooltip.thaumicrekindled.golem_placer.advanced"));
        }
        MutableComponent upgrades = Component.empty().withStyle(ChatFormatting.BLUE);
        build.upgrades().stream().filter(upgrade -> upgrade > GolemParts.NO_UPGRADE).forEach(upgrade -> upgrades
                .append(ModItems.GOLEM_UPGRADES.get(upgrade).get().getDescription()).append(" "));
        if (!upgrades.getSiblings().isEmpty()) {
            lines.add(upgrades);
        }
        List<GolemMarker> markers = stack.get(ModDataComponents.GOLEM_MARKERS.get());
        if (markers != null) {
            lines.add(Component.translatable("tooltip.thaumicrekindled.golem_placer.markers", markers.size())
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
        MutableComponent worn = Component.empty().withStyle(ChatFormatting.DARK_GREEN);
        // original leaves the mace arm off this list
        for (int index = 0; index < GolemParts.ACCESSORIES.length; index++) {
            char accessory = GolemParts.ACCESSORIES[index];
            if (accessory != GolemParts.MACE && build.decoration().indexOf(accessory) >= 0) {
                worn.append(ModItems.GOLEM_ACCESSORIES.get(index).get().getDescription()).append(" ");
            }
        }
        if (!worn.getSiblings().isEmpty()) {
            lines.add(worn);
        }
    }
}
