package squidsword.oad2.research;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** A stat's research as an accounting tally: icons on the left, amounts right-aligned, a rule, then the sum. Rule rows split it into stages. */
record StatTally(List<Row> rows, Component sum) implements ClientTooltipComponent {

    private static final int LINE = 10;
    private static final int RULE = 0xFF8C8496;
    private static final int ICON = 8;

    /** A row labelled by a word, or by an item drawn at text height and tinted, since 1.21.1 text can't hold sprites. */
    record Row(@Nullable Item icon, int tint, Component label, Component value) {

        /** A rule mid-tally, under a subtotal's parts. */
        static final Row RULE = new Row(Component.empty(), Component.empty());

        Row(Component label, Component value) {
            this(null, 0xFFFFFF, label, value);
        }

        Row(Item icon, int tint, Component value) {
            this(icon, tint, Component.empty(), value);
        }

        int labelWidth(Font font) {
            return icon == null ? font.width(label) : ICON;
        }
    }

    @Override
    public int getHeight() {
        return rows.stream().mapToInt(row -> row == Row.RULE ? 4 : LINE).sum() + 4 + LINE;
    }

    @Override
    public int getWidth(Font font) {
        int labels = rows.stream().mapToInt(row -> row.labelWidth(font)).max().orElse(0);
        return labels + 16 + valueWidth(font);
    }

    private int valueWidth(Font font) {
        return Math.max(font.width(sum), rows.stream().mapToInt(row -> font.width(row.value())).max().orElse(0));
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
        int right = x + getWidth(font);
        for (Row row : rows) {
            if (row == Row.RULE) {
                graphics.fill(right - valueWidth(font), y, right, y + 1, RULE);
                y += 4;
                continue;
            }
            if (row.icon() != null) {
                icon(graphics, row, x, y);
            } else {
                graphics.drawString(font, row.label(), x, y, -1, true);
            }
            graphics.drawString(font, row.value(), right - font.width(row.value()), y, -1, true);
            y += LINE;
        }
        graphics.fill(right - valueWidth(font), y, right, y + 1, RULE);
        y += 4;
        graphics.drawString(font, sum, right - font.width(sum), y, -1, true);
    }

    private static void icon(GuiGraphics graphics, Row row, int x, int y) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(0.5F, 0.5F, 1);
        RenderSystem.setShaderColor((row.tint() >> 16 & 0xFF) / 255F, (row.tint() >> 8 & 0xFF) / 255F, (row.tint() & 0xFF) / 255F, 1);
        graphics.renderItem(new ItemStack(row.icon()), 0, 0);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        graphics.pose().popPose();
    }
}
