package squidsword.oad2.registry;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Unit;
import squidsword.oad2.Constants;

import java.util.function.BiConsumer;

public final class Oad2Components {

    /** Unused since every OAD2 item is infused. Still registered so items saved with it keep loading. */
    public static final DataComponentType<Unit> NETHERITE_INFUSED = DataComponentType.<Unit>builder()
            .persistent(Unit.CODEC)
            .networkSynchronized(StreamCodec.unit(Unit.INSTANCE))
            .build();
    /** The experience points paid on an item at enchanting tables and anvils, for Salvage. */
    public static final DataComponentType<Integer> EXPERIENCE_SPENT = DataComponentType.<Integer>builder()
            .persistent(ExtraCodecs.NON_NEGATIVE_INT)
            .networkSynchronized(ByteBufCodecs.VAR_INT)
            .build();

    public static void register(BiConsumer<ResourceLocation, DataComponentType<?>> registrar) {
        registrar.accept(Constants.id("netherite_infused"), NETHERITE_INFUSED);
        registrar.accept(Constants.id("experience_spent"), EXPERIENCE_SPENT);
    }
}
