package squidsword.oad2;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Chat messages from the mod, tagged so players know where they came from. */
public final class Oad2Chat {

    private static final Component PREFIX = Component.literal("[OAD2] ").withColor(Oad2Tier.ETERNIUM.nameColor());

    /** The mod's name in its signature Eternium color. */
    public static Component name() {
        return Component.literal("OAD2").withColor(Oad2Tier.ETERNIUM.nameColor());
    }

    public static MutableComponent message(Component body) {
        return Component.empty().append(PREFIX).append(body);
    }
}
