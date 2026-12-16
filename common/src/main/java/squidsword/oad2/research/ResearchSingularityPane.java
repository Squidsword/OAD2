package squidsword.oad2.research;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.registry.Oad2Items;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** The Singularity pane: one row per material to feed it, consumed by holding its button. */
final class ResearchSingularityPane {

    private static final int SINGULARITY_ROW_HEIGHT = 28;
    private static final int SINGULARITY_INTRO_HEIGHT = 36;
    private static final DecimalFormat PERCENT_FORMAT = new DecimalFormat("0.00");
    static final int SINGULARITY_TEXT = 0xFFE8D7FF;
    private static final int CONSUME_BUTTON_SIZE = 22;

    private final ResearchTableScreen screen;
    private final Minecraft minecraft;
    private final Font font;
    /** The consume button held, or -1. */
    private int consuming = -1;
    private int consumeTicks;

    ResearchSingularityPane(ResearchTableScreen screen) {
        this.screen = screen;
        this.minecraft = screen.minecraft();
        this.font = screen.font();
    }

    void extract(GuiGraphicsExtractor graphics, int left, int top, int mouseX, int mouseY) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ResearchTableScreen.SINGULARITY_ICON, left + 4, top + 4, 16, 16);
        graphics.text(font, Component.translatable("research.oad2.singularity"), left + 26, top + 8, SINGULARITY_TEXT, false);
        int y = top + ResearchTableScreen.HEADER_HEIGHT;
        graphics.textWithWordWrap(font, Component.translatable("research.oad2.singularity.description"), left + 4, y, ResearchTableScreen.VIEW_WIDTH - 8,
                ResearchWidgets.TEXT_DIM, false);
        y += SINGULARITY_INTRO_HEIGHT - 14;
        graphics.text(font, Component.translatable("research.oad2.singularity.global", PERCENT_FORMAT.format(screen.research().singularityBonus())), left + 4, y,
                ResearchWidgets.MASTERED, false);
        y += 14;
        for (Oad2Tier tier : rows()) {
            extractRow(graphics, tier, left, y, mouseX, mouseY);
            y += SINGULARITY_ROW_HEIGHT;
        }
    }

    int height() {
        return ResearchTableScreen.HEADER_HEIGHT + SINGULARITY_INTRO_HEIGHT + rows().size() * SINGULARITY_ROW_HEIGHT;
    }

    /** Diamond (null), the discovered tiers, then one mystery row for the next tier, so the ore count stays hidden. */
    private List<Oad2Tier> rows() {
        List<Oad2Tier> rows = new ArrayList<>();
        rows.add(null);
        for (Oad2Tier tier : Oad2Tier.values()) {
            if (screen.research().isDiscovered(tier)) {
                rows.add(tier);
            }
        }
        if (screen.teaserTier() != null) {
            rows.add(screen.teaserTier());
        }
        return rows;
    }

    /** Diamond is null. Rows stay hidden as ??? until the tier that unveils them is mastered. */
    private void extractRow(GuiGraphicsExtractor graphics, Oad2Tier tier, int left, int y, int mouseX, int mouseY) {
        int height = SINGULARITY_ROW_HEIGHT - 2;
        int buttonX = left + ResearchTableScreen.VIEW_WIDTH - CONSUME_BUTTON_SIZE - 4;
        int buttonY = y + (height - CONSUME_BUTTON_SIZE) / 2;
        boolean inView = screen.inView(mouseX, mouseY);
        if (!screen.research().isUnveiled(tier)) {
            graphics.fill(left, y, left + ResearchTableScreen.VIEW_WIDTH, y + height, ResearchWidgets.LOCKED);
            graphics.text(font, Component.literal("???"), left + 24, y + (height - 7) / 2, ResearchWidgets.TEXT_DIM, false);
            ResearchWidgets.extractButtonFrame(graphics, buttonX, buttonY, CONSUME_BUTTON_SIZE, CONSUME_BUTTON_SIZE, ResearchWidgets.PANEL_BORDER, false, 6);
            if (inView && ResearchWidgets.isInside(mouseX, mouseY, left, y, ResearchTableScreen.VIEW_WIDTH, height)) {
                Oad2Tier unveiledBy = ResearchData.unveiledBy(tier);
                Component label = screen.research().isDiscovered(unveiledBy) ? ResearchWidgets.name(Oad2Items.MATERIALS.get(unveiledBy)) : Component.literal("???");
                graphics.setTooltipForNextFrame(font, Component.translatable("research.oad2.master_first", label), mouseX, mouseY);
            }
            return;
        }
        int color = tier == null ? ResearchWidgets.DIAMOND : ResearchWidgets.opaque(tier.nameColor());
        int count = screen.research().consumed(tier);
        Item gem = ResearchTableMenu.gem(tier);
        graphics.fill(left, y, left + ResearchTableScreen.VIEW_WIDTH, y + height, ResearchWidgets.CARD);
        graphics.item(new ItemStack(gem), left + 4, y + 5);
        graphics.text(font, ResearchWidgets.name(gem), left + 24, y + 4, color, false);
        graphics.text(font, Component.translatable("research.oad2.singularity.row", count, PERCENT_FORMAT.format(ResearchData.singularityBonus(tier, count))),
                left + 24, y + 14, ResearchWidgets.TEXT_DIM, false);
        int button = ResearchTableMenu.consumeButton(tier);
        screen.viewHotspot(new ScreenRectangle(buttonX, buttonY, CONSUME_BUTTON_SIZE, CONSUME_BUTTON_SIZE), () -> {
            if (screen.click(button)) {
                consuming = button;
                consumeTicks = 0;
            }
        });
        boolean hovered = inView && ResearchWidgets.isInside(mouseX, mouseY, buttonX, buttonY, CONSUME_BUTTON_SIZE, CONSUME_BUTTON_SIZE);
        boolean enabled = ResearchTableMenu.canConsume(tier, minecraft.player);
        ResearchWidgets.extractButtonFrame(graphics, buttonX, buttonY, CONSUME_BUTTON_SIZE, CONSUME_BUTTON_SIZE, ResearchWidgets.dim(color, 2), enabled,
                consuming == button ? 3 : hovered && enabled ? 4 : 6);
        graphics.item(new ItemStack(gem), buttonX + 3, buttonY + 3);
        if (hovered) {
            graphics.setTooltipForNextFrame(font, List.of(ResearchWidgets.name(gem), Component.translatable("research.oad2.singularity.hold")),
                    Optional.empty(), mouseX, mouseY, tier == null ? null : tier.tooltipStyle());
        }
    }

    /** Keeps consuming while the button is held. */
    void tick() {
        if (consuming != -1) {
            consumeTicks++;
            for (int i = 0; i < consumeRate(consumeTicks) && consuming != -1; i++) {
                if (!screen.click(consuming)) {
                    consuming = -1;
                }
            }
        }
    }

    void release() {
        consuming = -1;
    }

    /** Consumes per tick while held: a short pause, a slow trickle, then up to 4 a tick by about three seconds in. Half-gem rates alternate ticks. */
    private static int consumeRate(int ticks) {
        if (ticks < 6) {
            return 0;
        }
        if (ticks < 20) {
            return ticks % 6 == 0 ? 1 : 0;
        }
        return (Math.min(1 + (ticks - 20) / 6, 8) + ticks % 2) / 2;
    }
}
