package squidsword.oad2.research;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import squidsword.oad2.Oad2Tier;

import java.util.List;

/** The next ore before it's discovered: its two teased Signatures in full, the rest as locked "???" cards, all in its color. */
final class ResearchTeaserPane {

    private static final int SECTION_HEIGHT = 16;
    private static final int LOCKED_HEIGHT = 18;
    private static final int GEAR_ICON_STEP = 13;

    private final Font font;

    ResearchTeaserPane(ResearchTableScreen screen) {
        this.font = screen.font();
    }

    void extract(GuiGraphics graphics, Oad2Tier tier, int left, int top) {
        int color = ResearchWidgets.opaque(tier.nameColor());
        graphics.drawString(font, Component.literal("???"), left + 4, top + 8, color, false);

        int y = top + ResearchTableScreen.HEADER_HEIGHT;
        Component section = ResearchSection.SIGNATURE.displayName();
        graphics.drawString(font, section, left + 2, y + 5, color, false);
        graphics.fill(left + 4 + font.width(section), y + 9, left + ResearchTableScreen.VIEW_WIDTH, y + 10, ResearchWidgets.PANEL_BORDER);
        y += SECTION_HEIGHT;
        for (ResearchUpgrade upgrade : signatures(tier)) {
            int height = cardHeight(tier, upgrade);
            graphics.fill(left, y, left + ResearchTableScreen.VIEW_WIDTH, y + height, ResearchWidgets.CARD);
            if (teased(tier, upgrade)) {
                graphics.drawString(font, upgrade.displayName(), left + 6, y + 4, color, false);
                List<Item> gear = upgrade.gear().items(tier);
                int gearX = left + ResearchTableScreen.VIEW_WIDTH - 4 - gear.size() * GEAR_ICON_STEP;
                for (int i = 0; i < gear.size(); i++) {
                    ResearchWidgets.extractSmallItem(graphics, gear.get(i), gearX + i * GEAR_ICON_STEP, y + 4);
                }
                List<FormattedCharSequence> lines = descriptionLines(tier, upgrade);
                for (int i = 0; i < lines.size(); i++) {
                    graphics.drawString(font, lines.get(i), left + 6, y + 16 + i * 10, ResearchWidgets.TEXT_DIM, false);
                }
            } else {
                graphics.drawString(font, Component.literal("???"), left + 6, y + 5, color, false);
            }
            y += height + 2;
        }
    }

    int height(Oad2Tier tier) {
        int height = ResearchTableScreen.HEADER_HEIGHT + SECTION_HEIGHT;
        for (ResearchUpgrade upgrade : signatures(tier)) {
            height += cardHeight(tier, upgrade) + 2;
        }
        return height + 2;
    }

    /** Teased Signatures first, so the preview leads with what it shows. */
    private static List<ResearchUpgrade> signatures(Oad2Tier tier) {
        return ResearchUpgrade.byTier().stream().filter(upgrade -> upgrade.appliesTo(tier) && upgrade.onlyAt().isPresent())
                .sorted((a, b) -> Boolean.compare(teased(tier, b), teased(tier, a))).toList();
    }

    private static boolean teased(Oad2Tier tier, ResearchUpgrade upgrade) {
        return ResearchUpgrade.TEASERS.get(tier).contains(upgrade);
    }

    private int cardHeight(Oad2Tier tier, ResearchUpgrade upgrade) {
        return teased(tier, upgrade) ? 16 + descriptionLines(tier, upgrade).size() * 10 + 2 : LOCKED_HEIGHT;
    }

    private List<FormattedCharSequence> descriptionLines(Oad2Tier tier, ResearchUpgrade upgrade) {
        return font.split(upgrade.description(), ResearchTableScreen.VIEW_WIDTH - 12);
    }
}
