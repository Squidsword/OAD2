package squidsword.oad2.research;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** The Stats pane: a card per gear piece and one for Total Defense, each line's tally shown on hover. */
final class ResearchStatsPane {

    private static final int STAT_CARD_HEADER = 25;
    private static final int STAT_LINE_HEIGHT = 12;
    private static final int STAT_SECTION_GAP = 5;
    private static final int STAT_CARD_GAP = 4;

    private final ResearchTableScreen screen;
    private final Minecraft minecraft;
    private final Font font;

    ResearchStatsPane(ResearchTableScreen screen) {
        this.screen = screen;
        this.minecraft = screen.minecraft();
        this.font = screen.font();
    }

    void extract(GuiGraphicsExtractor graphics, int left, int top, int mouseX, int mouseY) {
        graphics.item(new ItemStack(ResearchTableScreen.tabIcon(ResearchTab.STATS)), left + 4, top + 4);
        graphics.text(font, screen.tabName(ResearchTab.STATS), left + 26, top + 8, ResearchWidgets.TEXT, false);
        int y = top + ResearchTableScreen.HEADER_HEIGHT;
        boolean inView = screen.inView(mouseX, mouseY);
        for (ResearchStats.Card card : ResearchStats.cards(minecraft.player)) {
            int height = cardHeight(card);
            graphics.fill(left, y, left + ResearchTableScreen.VIEW_WIDTH, y + height, ResearchWidgets.CARD);
            if (card.stack().isEmpty()) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, card.emptySprite(), left + 4, y + 4, 16, 16);
                graphics.text(font, Component.translatable("research.oad2.stats.none"), left + 24, y + 8, ResearchWidgets.TEXT_DIM, false);
            } else {
                graphics.item(card.stack(), left + 4, y + 4);
                graphics.text(font, card.title(), left + 24, y + 8, card.tier() == null ? ResearchWidgets.TEXT : ResearchWidgets.opaque(card.tier().nameColor()), false);
            }
            if (card.details() != null) {
                ScreenRectangle help = ResearchWidgets.questionArea(font, left + 24 + font.width(card.title()) + 2, y + 6);
                boolean hovered = inView && help.containsPoint(mouseX, mouseY);
                ResearchWidgets.extractQuestion(graphics, font, help, hovered);
                if (hovered) {
                    graphics.setTooltipForNextFrame(font, font.split(card.details(), Integer.MAX_VALUE), mouseX, mouseY);
                }
            }
            int lineY = y + STAT_CARD_HEADER;
            for (ResearchStats.Line line : card.lines()) {
                if (line == ResearchStats.Line.GAP) {
                    lineY += STAT_SECTION_GAP;
                    continue;
                }
                List<FormattedCharSequence> parts = font.split(line.text(), ResearchTableScreen.VIEW_WIDTH - 12);
                boolean hovered = inView && ResearchWidgets.isInside(mouseX, mouseY, left, lineY - 2, ResearchTableScreen.VIEW_WIDTH, parts.size() * STAT_LINE_HEIGHT);
                if (hovered && line.tally() != null) {
                    screen.hoverTally(line.tally(), card.tier() == null ? null : card.tier().tooltipStyle());
                }
                if (hovered && line.tooltip() != null) {
                    graphics.setTooltipForNextFrame(font, font.split(line.tooltip(), Integer.MAX_VALUE), mouseX, mouseY,
                            card.tier() == null ? null : card.tier().tooltipStyle());
                }
                for (FormattedCharSequence part : parts) {
                    graphics.text(font, part, left + 6, lineY, ResearchWidgets.TEXT, false);
                    lineY += STAT_LINE_HEIGHT;
                }
            }
            y += height + STAT_CARD_GAP;
        }
    }

    int height() {
        int height = ResearchTableScreen.HEADER_HEIGHT;
        for (ResearchStats.Card card : ResearchStats.cards(minecraft.player)) {
            height += cardHeight(card) + STAT_CARD_GAP;
        }
        return height;
    }

    private int cardHeight(ResearchStats.Card card) {
        int height = STAT_CARD_HEADER + 2;
        for (ResearchStats.Line line : card.lines()) {
            height += line == ResearchStats.Line.GAP ? STAT_SECTION_GAP : font.split(line.text(), ResearchTableScreen.VIEW_WIDTH - 12).size() * STAT_LINE_HEIGHT;
        }
        return height;
    }
}
