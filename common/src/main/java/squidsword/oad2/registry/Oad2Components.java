package squidsword.oad2.registry;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import squidsword.oad2.Constants;

import java.util.function.BiConsumer;

public final class Oad2Components {

    /** Unused since every OAD2 item is infused. Still registered so items saved with it keep loading. */
    public static final DataComponentType<Unit> NETHERITE_INFUSED = DataComponentType.<Unit>builder()
            .persistent(Unit.CODEC)
            .networkSynchronized(Unit.STREAM_CODEC)
            .build();

    public static void register(BiConsumer<Identifier, DataComponentType<?>> registrar) {
        registrar.accept(Constants.id("netherite_infused"), NETHERITE_INFUSED);
    }
}
