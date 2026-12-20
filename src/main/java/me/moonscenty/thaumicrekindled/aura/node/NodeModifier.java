package me.moonscenty.thaumicrekindled.aura.node;

import javax.annotation.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public enum NodeModifier implements StringRepresentable {
    BRIGHT("bright"),
    PALE("pale"),
    FADING("fading");

    private final String name;

    NodeModifier(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public Component displayName() {
        return Component.translatable("node_modifier.thaumicrekindled." + name);
    }

    @Nullable
    public static NodeModifier byOrdinal(int index) {
        NodeModifier[] all = values();
        return index >= 0 && index < all.length ? all[index] : null;
    }
}
