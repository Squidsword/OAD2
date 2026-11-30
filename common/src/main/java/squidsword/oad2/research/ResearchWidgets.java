package squidsword.oad2.research;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.registry.Oad2Items;

/** Colors and small widgets shared by the Research Table screen and its panes. */
final class ResearchWidgets {

    static final int PANEL = 0xFF231C2B;
    static final int PANEL_BORDER = 0xFF4A3A5C;
    static final int CARD = 0xFF2F2639;
    static final int CARD_HOVER = 0xFF3C3148;
    static final int LOCKED = 0xFF1A1520;
    static final int BUTTON_EDGE = 0xFF0B080E;
    static final int TEXT = 0xFFE6E0EC;
    static final int TEXT_DIM = 0xFF8C8496;
    static final int MASTERED = 0xFF7FE08A;
    static final int DIAMOND = 0xFF55FFFF;
    static final int MISSING = 0xFFE0707A;

    static final int UPGRADE_BUTTON_WIDTH = 58;
    static final int UPGRADE_BUTTON_HEIGHT = 22;
    private static final float GEAR_ICON_SCALE = 0.75F;

    private ResearchWidgets() {
    }

    /** A dark outer edge, a 1px frame in the ore's color (grey when disabled), then the fill. */
    static void extractButtonFrame(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color, boolean enabled, int fillDivisor) {
        graphics.fill(x, y, x + width, y + height, BUTTON_EDGE);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, enabled ? color : PANEL_BORDER);
        graphics.fill(x + 2, y + 2, x + width - 2, y + height - 2, enabled ? dim(color, fillDivisor) : LOCKED);
    }

    /** The previous material and its count, then a small own gem and its count. A missing one's count turns red. */
    static void extractCostButton(GuiGraphicsExtractor graphics, Font font, Player player, Oad2Tier tier, int cost, boolean enabled, boolean hovered, int color, int x, int y) {
        extractButtonFrame(graphics, x, y, UPGRADE_BUTTON_WIDTH, UPGRADE_BUTTON_HEIGHT, color, enabled, hovered ? 2 : 3);
        graphics.item(new ItemStack(Oad2Items.previousMaterial(tier)), x + 3, y + 3);
        graphics.text(font, String.valueOf(cost), x + 21, y + 7, costColor(enabled, ResearchTableMenu.canAfford(tier, cost, player)), false);
        int gemX = x + UPGRADE_BUTTON_WIDTH - 22;
        extractSmallItem(graphics, Oad2Items.MATERIALS.get(tier), gemX, y + 5);
        graphics.text(font, String.valueOf(ResearchTableMenu.GEM_COST), gemX + 13, y + 7,
                costColor(enabled, ResearchTableMenu.hasGemCost(tier, player)), false);
    }

    private static int costColor(boolean enabled, boolean has) {
        return enabled ? 0xFFFFFFFF : has ? TEXT_DIM : MISSING;
    }

    /** A plain "?" button's area, starting at x, y. */
    static ScreenRectangle questionArea(Font font, int x, int y) {
        return new ScreenRectangle(x, y, font.width("?") + 4, font.lineHeight + 3);
    }

    /** The "?" itself, white while hovered. */
    static void extractQuestion(GuiGraphicsExtractor graphics, Font font, ScreenRectangle area, boolean hovered) {
        graphics.text(font, "?", area.left() + 2, area.top() + 2, hovered ? 0xFFFFFFFF : TEXT_DIM, false);
    }

    static void extractSmallItem(GuiGraphicsExtractor graphics, Item item, int x, int y) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(GEAR_ICON_SCALE, GEAR_ICON_SCALE);
        graphics.item(new ItemStack(item), 0, 0);
        graphics.pose().popMatrix();
    }

    static boolean isInside(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    static int opaque(int rgb) {
        return 0xFF000000 | rgb;
    }

    static int dim(int argb, int divisor) {
        int r = (argb >> 16 & 0xFF) / divisor;
        int g = (argb >> 8 & 0xFF) / divisor;
        int b = (argb & 0xFF) / divisor;
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    static Component name(Item item) {
        return Component.translatable(item.getDescriptionId());
    }
}
