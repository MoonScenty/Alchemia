package me.moonscenty.thaumicrekindled.aura.node;

import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

// TC4 order; strip is the row of nodes.png drawn over the aspects
public enum NodeType implements StringRepresentable {
    NORMAL("normal", 1),
    UNSTABLE("unstable", 6),
    DARK("dark", 2),
    TAINTED("tainted", 5),
    HUNGRY("hungry", 3),
    PURE("pure", 4);

    public static final com.mojang.serialization.Codec<NodeType> CODEC = StringRepresentable.fromEnum(NodeType::values);

    private final String name;
    private final int strip;

    NodeType(String name, int strip) {
        this.name = name;
        this.strip = strip;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public int strip() {
        return strip;
    }

    public Component displayName() {
        return Component.translatable("node_type.thaumicrekindled." + name);
    }

    public static NodeType byOrdinal(int index) {
        NodeType[] all = values();
        return index >= 0 && index < all.length ? all[index] : NORMAL;
    }
}
