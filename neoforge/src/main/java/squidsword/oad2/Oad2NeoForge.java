package squidsword.oad2;

import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;
import squidsword.oad2.registry.Oad2Blocks;
import squidsword.oad2.registry.Oad2CreativeTabs;
import squidsword.oad2.registry.Oad2Items;

@Mod(Constants.MOD_ID)
public class Oad2NeoForge {

    public Oad2NeoForge(IEventBus eventBus) {
        eventBus.addListener(RegisterEvent.class, event -> {
            event.register(Registries.BLOCK, helper -> Oad2Blocks.register(helper::register));
            event.register(Registries.ITEM, helper -> Oad2Items.register(helper::register));
            event.register(Registries.CREATIVE_MODE_TAB, helper -> Oad2CreativeTabs.register(helper::register));
        });
        Oad2Common.init();
    }
}
