package me.moonscenty.thaumicrekindled.aura.node;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import me.moonscenty.thaumicrekindled.aspect.AspectList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

// a node held in a jar: frozen as it was caught, its vis now also its most
public record JarredNode(AspectList aspects, NodeType type, Optional<NodeModifier> modifier, Optional<String> id) {
    public static final Codec<JarredNode> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            AspectList.CODEC.fieldOf("aspects").forGetter(JarredNode::aspects),
            NodeType.CODEC.fieldOf("type").forGetter(JarredNode::type),
            StringRepresentable.fromEnum(NodeModifier::values).optionalFieldOf("modifier")
                    .forGetter(JarredNode::modifier),
            Codec.STRING.optionalFieldOf("id").forGetter(JarredNode::id))
            .apply(instance, JarredNode::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, JarredNode> STREAM_CODEC = StreamCodec.composite(
            AspectList.STREAM_CODEC, JarredNode::aspects,
            NeoForgeStreamCodecs.enumCodec(NodeType.class), JarredNode::type,
            ByteBufCodecs.optional(NeoForgeStreamCodecs.enumCodec(NodeModifier.class)), JarredNode::modifier,
            ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8), JarredNode::id,
            JarredNode::new);
}
