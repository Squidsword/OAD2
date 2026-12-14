package squidsword.oad2.research;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.registry.Oad2Items;

import java.util.List;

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

    static final int SLOT = 18;
    private static final int PICTURE_GAP = 16;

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
    static void extractCostButton(GuiGraphicsExtractor graphics, Font font, Player player, Oad2Tier tier, int cost, int gemCost, boolean enabled, boolean hovered, int color, int x, int y) {
        extractButtonFrame(graphics, x, y, UPGRADE_BUTTON_WIDTH, UPGRADE_BUTTON_HEIGHT, color, enabled, hovered ? 2 : 3);
        graphics.item(new ItemStack(Oad2Items.previousMaterial(tier)), x + 3, y + 3);
        graphics.text(font, String.valueOf(cost), x + 21, y + 7, costColor(enabled, ResearchTableMenu.canAfford(tier, cost, player)), false);
        int gemX = x + UPGRADE_BUTTON_WIDTH - 22;
        extractSmallItem(graphics, Oad2Items.MATERIALS.get(tier), gemX, y + 5);
        graphics.text(font, String.valueOf(gemCost), gemX + 13, y + 7,
                costColor(enabled, ResearchTableMenu.hasGemCost(tier, gemCost, player)), false);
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

    /** Pictures side by side, PICTURE_GAP apart. */
    static int picturesWidth(Font font, List<ResearchPicture> pictures) {
        return pictures.stream().mapToInt(picture -> pictureWidth(font, picture)).sum() + PICTURE_GAP * Math.max(0, pictures.size() - 1);
    }

    static int picturesHeight(List<ResearchPicture> pictures) {
        return pictures.stream().mapToInt(ResearchWidgets::pictureHeight).max().orElse(0);
    }

    /** Pictures side by side from x, each centered on the tallest. */
    static void extractPictures(GuiGraphicsExtractor graphics, Font font, List<ResearchPicture> pictures, int x, int y) {
        int height = picturesHeight(pictures);
        for (ResearchPicture picture : pictures) {
            extractPicture(graphics, font, picture, x, y + (height - pictureHeight(picture)) / 2);
            x += pictureWidth(font, picture) + PICTURE_GAP;
        }
    }

    private static int pictureWidth(Font font, ResearchPicture picture) {
        return switch (picture) {
            case ResearchPicture.Row row -> row.cells().stream().mapToInt(cell -> cellWidth(font, cell)).sum();
            case ResearchPicture.Grid grid -> 3 * SLOT + cellWidth(font, ResearchPicture.ARROW) + SLOT;
            case ResearchPicture.Smithing smithing -> pictureWidth(font, smithing.row());
        };
    }

    private static int pictureHeight(ResearchPicture picture) {
        return picture instanceof ResearchPicture.Grid ? 3 * SLOT : SLOT;
    }

    private static void extractPicture(GuiGraphicsExtractor graphics, Font font, ResearchPicture picture, int x, int y) {
        switch (picture) {
            case ResearchPicture.Row row -> {
                for (ResearchPicture.Cell cell : row.cells()) {
                    extractCell(graphics, font, cell, x, y);
                    x += cellWidth(font, cell);
                }
            }
            case ResearchPicture.Grid grid -> {
                for (int i = 0; i < grid.slots().size(); i++) {
                    extractSlot(graphics, font, new ResearchPicture.Slot(grid.slots().get(i), 1), x + i % 3 * SLOT, y + i / 3 * SLOT);
                }
                extractPicture(graphics, font, ResearchPicture.row(ResearchPicture.ARROW, grid.result()), x + 3 * SLOT, y + SLOT);
            }
            case ResearchPicture.Smithing smithing -> extractPicture(graphics, font, smithing.row(), x, y);
        }
    }

    /** Glyphs get 4px either side. Slots sit flush, like an inventory's. */
    private static int cellWidth(Font font, ResearchPicture.Cell cell) {
        return cell instanceof ResearchPicture.Glyph(String text) ? font.width(text) + 8 : SLOT;
    }

    private static void extractCell(GuiGraphicsExtractor graphics, Font font, ResearchPicture.Cell cell, int x, int y) {
        switch (cell) {
            case ResearchPicture.Glyph(String text) -> graphics.text(font, text, x + 4, y + 5, TEXT_DIM, false);
            case ResearchPicture.Slot slot -> extractSlot(graphics, font, slot, x, y);
        }
    }

    /** A dark inset square, shaded like a vanilla inventory slot, holding the item and its count. */
    private static void extractSlot(GuiGraphicsExtractor graphics, Font font, ResearchPicture.Slot slot, int x, int y) {
        graphics.fill(x, y, x + SLOT, y + SLOT, PANEL_BORDER);
        graphics.fill(x, y, x + SLOT - 1, y + SLOT - 1, BUTTON_EDGE);
        graphics.fill(x + 1, y + 1, x + SLOT - 1, y + SLOT - 1, LOCKED);
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.getValue(slot.item()), slot.count());
        graphics.item(stack, x + 1, y + 1);
        graphics.itemDecorations(font, stack, x + 1, y + 1);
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
