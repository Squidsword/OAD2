package squidsword.oad2;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import squidsword.oad2.registry.Oad2Blocks;
import squidsword.oad2.registry.Oad2CreativeTabs;
import squidsword.oad2.registry.Oad2Items;

public class Oad2Fabric implements ModInitializer {

    @Override
    public void onInitialize() {
        Oad2Blocks.register((id, block) -> Registry.register(BuiltInRegistries.BLOCK, id, block));
        Oad2Items.register((id, item) -> Registry.register(BuiltInRegistries.ITEM, id, item));
        Oad2CreativeTabs.register((id, tab) -> Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id, tab));
        Oad2Common.init();
    }
}
