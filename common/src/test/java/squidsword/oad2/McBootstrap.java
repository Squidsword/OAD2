package squidsword.oad2;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

/** Vanilla's registries, which {@link Oad2Tier} touches as it loads. Mod content isn't registered, and tags stay unbound. */
public final class McBootstrap {

    private McBootstrap() {
    }

    public static void init() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
}
