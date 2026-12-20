package me.moonscenty.thaumicrekindled.item;

import java.util.ArrayList;
import java.util.List;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.essentia.EssentiaTransport;
import me.moonscenty.thaumicrekindled.block.entity.BufferTubeBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

// runs before the block's own use, so pipes and jars can be read without being worked
public class EssentiaResonatorItem extends Item {
    public EssentiaResonatorItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        List<Component> report = report(level, pos, context.getClickedFace());
        if (report.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && context.getPlayer() != null) {
            report.forEach(line -> context.getPlayer().sendSystemMessage(line));
            level.playSound(null, pos, ModSounds.ALEMBIC_KNOCK.get(), SoundSource.BLOCKS, 0.5F,
                    1.9F + level.random.nextFloat() * 0.1F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    // original ItemResonator: what the face holds, then how hard and for what it pulls
    public static List<Component> report(Level level, BlockPos pos, Direction side) {
        List<Component> lines = new ArrayList<>();
        if (!(level.getBlockEntity(pos) instanceof EssentiaTransport transport)) {
            return lines;
        }
        if (transport instanceof BufferTubeBlockEntity buffer) {
            for (Holder<Aspect> aspect : buffer.held().sortedByAmount()) {
                lines.add(contains(buffer.held().get(aspect), aspect));
            }
        } else if (transport.essentiaType(side) != null) {
            lines.add(contains(transport.essentiaAmount(side), transport.essentiaType(side)));
        }
        Holder<Aspect> type = transport.suctionType(side);
        Component what = type == null ? Component.translatable("item.thaumicrekindled.essentia_resonator.untyped")
                : type.value().displayName();
        lines.add(Component.translatable("item.thaumicrekindled.essentia_resonator.suction", transport.suctionAmount(side), what)
                .withStyle(ChatFormatting.DARK_PURPLE));
        return lines;
    }

    private static Component contains(int amount, Holder<Aspect> aspect) {
        return Component.translatable("item.thaumicrekindled.essentia_resonator.contains", amount, aspect.value().displayName())
                .withStyle(ChatFormatting.BLUE);
    }
}
