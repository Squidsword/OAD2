package squidsword.oad2;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import squidsword.oad2.config.ConfigEvents;
import squidsword.oad2.platform.Services;
import squidsword.oad2.compat.DetailArmorBarCompat;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import squidsword.oad2.research.Marksman;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import squidsword.oad2.registry.Oad2BlockEntities;
import squidsword.oad2.registry.Oad2Menus;
import squidsword.oad2.research.ResearchKey;
import squidsword.oad2.research.ResearchTableRenderer;
import squidsword.oad2.research.ResearchTableScreen;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
public class Oad2NeoForgeClient {

    private static final KeyMapping RESEARCH_KEY = new KeyMapping(ResearchKey.NAME, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, ResearchKey.DEFAULT, ResearchKey.CATEGORY);

    public Oad2NeoForgeClient(IEventBus eventBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> ConfigEvents.applyGear(null));
        if (Services.PLATFORM.isModLoaded(DetailArmorBarCompat.MOD_ID)) {
            eventBus.addListener(FMLClientSetupEvent.class, event -> DetailArmorBarCompat.register());
        }
        eventBus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(() ->
                ItemProperties.register(Items.BOW, ResourceLocation.withDefaultNamespace("pull"), (stack, level, entity, seed) -> Marksman.pull(stack, entity))));
        eventBus.addListener(RegisterMenuScreensEvent.class, event -> event.register(Oad2Menus.RESEARCH_TABLE, ResearchTableScreen::new));
        eventBus.addListener(EntityRenderersEvent.RegisterRenderers.class, event -> event.registerBlockEntityRenderer(Oad2BlockEntities.RESEARCH_TABLE, ResearchTableRenderer::new));
        eventBus.addListener(RegisterKeyMappingsEvent.class, event -> {
            event.register(RESEARCH_KEY);
        });
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> ResearchKey.tick(Minecraft.getInstance(), RESEARCH_KEY));
    }
}
