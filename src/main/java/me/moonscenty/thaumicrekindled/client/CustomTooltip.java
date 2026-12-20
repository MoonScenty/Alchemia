package me.moonscenty.thaumicrekindled.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

// original UtilsFX.drawCustomTooltip(..., 11): first line aqua, the rest grey unless they say otherwise
public final class CustomTooltip {
    private CustomTooltip() {
    }

    public static List<Component> tinted(List<Component> lines) {
        List<Component> tinted = new ArrayList<>(lines.size());
        for (int i = 0; i < lines.size(); i++) {
            tinted.add(i == 0 ? lines.get(i).copy().withStyle(ChatFormatting.AQUA)
                    : Component.empty().withStyle(ChatFormatting.GRAY).append(lines.get(i)));
        }
        return tinted;
    }
}
