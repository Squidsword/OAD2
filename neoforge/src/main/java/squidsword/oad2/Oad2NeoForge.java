package squidsword.oad2;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class Oad2NeoForge {

    public Oad2NeoForge(IEventBus eventBus) {
        Oad2Common.init();
    }
}
