package squidsword.oad2;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import squidsword.oad2.registry.Oad2BlockEntities;
import squidsword.oad2.registry.Oad2Menus;
import squidsword.oad2.research.ResearchTableRenderer;
import squidsword.oad2.research.ResearchTableScreen;
import squidsword.oad2.tooltip.Oad2Tooltips;

public class Oad2FabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        MenuScreens.register(Oad2Menus.RESEARCH_TABLE, ResearchTableScreen::new);
        BlockEntityRendererRegistry.register(Oad2BlockEntities.RESEARCH_TABLE, ResearchTableRenderer::new);
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> Oad2Tooltips.modify(stack, lines, Minecraft.getInstance().player));
    }
}
