package squidsword.oad2.research;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;

import java.util.List;

/** A stat's research as an accounting tally: icons on the left, amounts right-aligned, a rule, then the sum. Rule rows split it into stages. */
record StatTally(List<Row> rows, Component sum) implements ClientTooltipComponent {

    private static final int LINE = 10;
    private static final int RULE = 0xFF8C8496;

    record Row(Component label, Component value) {

        /** A rule mid-tally, under a subtotal's parts. */
        static final Row RULE = new Row(Component.empty(), Component.empty());
    }

    @Override
    public int getHeight(Font font) {
        return rows.stream().mapToInt(row -> row == Row.RULE ? 4 : LINE).sum() + 4 + LINE;
    }

    @Override
    public int getWidth(Font font) {
        int labels = rows.stream().mapToInt(row -> font.width(row.label())).max().orElse(0);
        return labels + 16 + valueWidth(font);
    }

    private int valueWidth(Font font) {
        return Math.max(font.width(sum), rows.stream().mapToInt(row -> font.width(row.value())).max().orElse(0));
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        int right = x + width;
        for (Row row : rows) {
            if (row == Row.RULE) {
                graphics.fill(right - valueWidth(font), y, right, y + 1, RULE);
                y += 4;
                continue;
            }
            graphics.text(font, row.label(), x, y, -1, true);
            graphics.text(font, row.value(), right - font.width(row.value()), y, -1, true);
            y += LINE;
        }
        graphics.fill(right - valueWidth(font), y, right, y + 1, RULE);
        y += 4;
        graphics.text(font, sum, right - font.width(sum), y, -1, true);
    }
}
