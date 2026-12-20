package me.moonscenty.thaumicrekindled.golem;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** What a golem placer remembers of the golem it was made from. */
public record GolemBuild(int core, boolean advanced, List<Integer> upgrades, String decoration,
        List<GolemInventory.Entry> inventory) {
    public static final GolemBuild PLAIN = new GolemBuild(GolemParts.NO_CORE, false, List.of(), "", List.of());

    public static final Codec<GolemBuild> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("core", GolemParts.NO_CORE).forGetter(GolemBuild::core),
            Codec.BOOL.optionalFieldOf("advanced", false).forGetter(GolemBuild::advanced),
            Codec.INT.listOf().optionalFieldOf("upgrades", List.of()).forGetter(GolemBuild::upgrades),
            Codec.STRING.optionalFieldOf("decoration", "").forGetter(GolemBuild::decoration),
            GolemInventory.CODEC.optionalFieldOf("inventory", List.of()).forGetter(GolemBuild::inventory))
            .apply(instance, GolemBuild::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, GolemBuild> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, GolemBuild::core,
            ByteBufCodecs.BOOL, GolemBuild::advanced,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), GolemBuild::upgrades,
            ByteBufCodecs.STRING_UTF8, GolemBuild::decoration,
            GolemInventory.STREAM_CODEC, GolemBuild::inventory,
            GolemBuild::new);

    public GolemBuild withCore(int core) {
        return new GolemBuild(core, advanced, upgrades, decoration, inventory);
    }

    public GolemBuild asAdvanced() {
        return new GolemBuild(core, true, upgrades, decoration, inventory);
    }
}
