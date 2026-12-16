package squidsword.oad2;

import fuzs.forgeconfigapiport.fabric.api.v5.client.ConfigScreenFactoryRegistry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import squidsword.oad2.network.GearSync;
import squidsword.oad2.network.VersionCheck;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import squidsword.oad2.platform.Services;
import squidsword.oad2.compat.DetailArmorBarCompat;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import squidsword.oad2.registry.Oad2BlockEntities;
import squidsword.oad2.registry.Oad2Menus;
import squidsword.oad2.research.ResearchKey;
import squidsword.oad2.research.ResearchTableRenderer;
import squidsword.oad2.research.ResearchTableScreen;
import squidsword.oad2.tooltip.Oad2Tooltips;

public class Oad2FabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientConfigurationNetworking.registerGlobalReceiver(VersionCheck.TYPE, (payload, context) -> {
        });
        ClientConfigurationNetworking.registerGlobalReceiver(GearSync.TYPE, (payload, context) -> Oad2Tier.apply(payload.stats()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, minecraft) -> Oad2Tier.apply(null));
        ConfigScreenFactoryRegistry.INSTANCE.register(Constants.MOD_ID, ConfigurationScreen::new);
        MenuScreens.register(Oad2Menus.RESEARCH_TABLE, ResearchTableScreen::new);
        BlockEntityRendererRegistry.register(Oad2BlockEntities.RESEARCH_TABLE, ResearchTableRenderer::new);
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> Oad2Tooltips.modify(stack, lines, Minecraft.getInstance().player));
        KeyMapping researchKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(ResearchKey.NAME, ResearchKey.DEFAULT,
                KeyMapping.Category.register(ResearchKey.CATEGORY)), KeyMappingContext.IN_GAME);
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> ResearchKey.tick(minecraft, researchKey));
        if (Services.PLATFORM.isModLoaded(DetailArmorBarCompat.MOD_ID)) {
            DetailArmorBarCompat.register();
        }
    }
}
