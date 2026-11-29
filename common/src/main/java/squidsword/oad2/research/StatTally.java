package squidsword.oad2.research;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;

import java.util.List;

/** A stat's research as an accounting tally: icons on the left, amounts right-aligned, a rule, then the sum. */
record StatTally(Component title, List<Row> rows, Component sum, Component note) implements ClientTooltipComponent {

    private static final int LINE = 10;
    private static final int RULE = 0xFF8C8496;

    record Row(Component label, Component value) {
    }

    @Override
    public int getHeight(Font font) {
        return LINE + 2 + rows.size() * LINE + 4 + LINE + (note == null ? 0 : LINE + 2);
    }

    @Override
    public int getWidth(Font font) {
        int labels = rows.stream().mapToInt(row -> font.width(row.label())).max().orElse(0);
        int width = Math.max(font.width(title), labels + 16 + valueWidth(font));
        return note == null ? width : Math.max(width, font.width(note));
    }

    private int valueWidth(Font font) {
        return Math.max(font.width(sum), rows.stream().mapToInt(row -> font.width(row.value())).max().orElse(0));
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        int right = x + width;
        graphics.text(font, title, x, y, -1, true);
        y += LINE + 2;
        for (Row row : rows) {
            graphics.text(font, row.label(), x, y, -1, true);
            graphics.text(font, row.value(), right - font.width(row.value()), y, -1, true);
            y += LINE;
        }
        graphics.fill(right - valueWidth(font), y, right, y + 1, RULE);
        y += 4;
        graphics.text(font, sum, right - font.width(sum), y, -1, true);
        if (note != null) {
            graphics.text(font, note, x, y + LINE + 2, -1, true);
        }
    }
}
