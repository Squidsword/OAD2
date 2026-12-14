package squidsword.oad2.registry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import squidsword.oad2.Constants;
import squidsword.oad2.research.ResearchTableMenu;

import java.util.function.BiConsumer;

public final class Oad2Menus {

    public static final MenuType<ResearchTableMenu> RESEARCH_TABLE = new MenuType<>(ResearchTableMenu::new, FeatureFlags.VANILLA_SET);

    public static void register(BiConsumer<ResourceLocation, MenuType<?>> registrar) {
        registrar.accept(Constants.id("research_table"), RESEARCH_TABLE);
    }
}
