package squidsword.oad2;

import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.client.ConfigScreenFactoryRegistry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import squidsword.oad2.config.ConfigEvents;
import squidsword.oad2.network.GearSync;
import squidsword.oad2.network.VersionCheck;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import squidsword.oad2.platform.Services;
import squidsword.oad2.compat.DetailArmorBarCompat;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import squidsword.oad2.research.Marksman;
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
        ClientConfigurationNetworking.registerGlobalReceiver(GearSync.TYPE, (payload, context) -> context.client().execute(() -> ConfigEvents.applyGear(payload.stats())));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, minecraft) -> ConfigEvents.applyGear(null));
        ConfigScreenFactoryRegistry.INSTANCE.register(Constants.MOD_ID, ConfigurationScreen::new);
        MenuScreens.register(Oad2Menus.RESEARCH_TABLE, ResearchTableScreen::new);
        ItemProperties.register(Items.BOW, ResourceLocation.withDefaultNamespace("pull"), (stack, level, entity, seed) -> Marksman.pull(stack, entity));
        BlockEntityRendererRegistry.register(Oad2BlockEntities.RESEARCH_TABLE, ResearchTableRenderer::new);
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> Oad2Tooltips.modify(stack, lines, Minecraft.getInstance().player));
        KeyMapping researchKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(ResearchKey.NAME, ResearchKey.DEFAULT, ResearchKey.CATEGORY));
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> ResearchKey.tick(minecraft, researchKey));
        if (Services.PLATFORM.isModLoaded(DetailArmorBarCompat.MOD_ID)) {
            DetailArmorBarCompat.register();
        }
    }
}
