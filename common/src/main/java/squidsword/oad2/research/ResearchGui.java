package squidsword.oad2.research;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

import java.util.List;
import java.util.Optional;

/** Newer Minecraft draws tooltips after the frame. The Research Table queues them here and draws them last, above everything. */
final class ResearchGui {

    /** Above items, which draw up to z 232. */
    static final int OVERLAY_Z = 400;

    private static Runnable pending;

    static void tooltip(GuiGraphics graphics, Font font, Component text, int x, int y) {
        pending = () -> graphics.renderTooltip(font, text, x, y);
    }

    static void tooltip(GuiGraphics graphics, Font font, List<Component> lines, Optional<TooltipComponent> image, int x, int y) {
        pending = () -> graphics.renderTooltip(font, lines, image, x, y);
    }

    static void tooltip(GuiGraphics graphics, Font font, List<FormattedCharSequence> lines, int x, int y) {
        pending = () -> graphics.renderTooltip(font, lines, x, y);
    }

    static void tooltipComponents(GuiGraphics graphics, Font font, List<ClientTooltipComponent> components, int x, int y) {
        pending = () -> graphics.renderTooltipInternal(font, components, x, y, DefaultTooltipPositioner.INSTANCE);
    }

    static void clear() {
        pending = null;
    }

    static void flush() {
        if (pending != null) {
            pending.run();
            pending = null;
        }
    }
}
