package squidsword.oad2;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import squidsword.oad2.registry.Oad2BlockEntities;
import squidsword.oad2.registry.Oad2Menus;
import squidsword.oad2.research.ResearchTableRenderer;
import squidsword.oad2.research.ResearchTableScreen;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
public class Oad2NeoForgeClient {

    public Oad2NeoForgeClient(IEventBus eventBus) {
        eventBus.addListener(RegisterMenuScreensEvent.class, event -> event.register(Oad2Menus.RESEARCH_TABLE, ResearchTableScreen::new));
        eventBus.addListener(EntityRenderersEvent.RegisterRenderers.class, event -> event.registerBlockEntityRenderer(Oad2BlockEntities.RESEARCH_TABLE, ResearchTableRenderer::new));
    }
}
