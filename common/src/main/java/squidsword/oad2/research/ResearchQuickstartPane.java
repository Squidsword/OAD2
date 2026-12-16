package squidsword.oad2.research;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import squidsword.oad2.config.Oad2Config;
import squidsword.oad2.Oad2Chat;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.registry.Oad2Items;

import java.util.List;

/**
 * The Quickstart Guide: sections of text and pictures, opened from the Discover tab's "?". Its example ore is the highest discovered one,
 * or the first, which the Discover button names anyway, so it never spoils an undiscovered one.
 */
final class ResearchQuickstartPane {

    private static final int TEXT_WIDTH = ResearchTableScreen.VIEW_WIDTH - 8;
    private static final int HEADER_HEIGHT = 22;
    private static final int BLOCK_GAP = 5;
    /** Text lines leave two blank rows under the letters, so pictures sit a pixel higher to look centered. */
    private static final int PICTURE_PADDING = 10;
    private static final int SECTION_GAP = 6;

    /** A section's header icon. */
    @FunctionalInterface
    private interface Icon {
        void extract(GuiGraphicsExtractor graphics, int x, int y);
    }

    /** An icon and a title in the section's color over its blocks. The title is research.oad2.quickstart.<id>. */
    private record Section(String id, Icon icon, int color, List<Block> blocks) {
    }

    private sealed interface Block {
    }

    private record Text(Component text, int color) implements Block {
    }

    private record Pictures(List<ResearchPicture> pictures) implements Block {
    }

    private static final int NETHERITE = 0xFF9E8F99;
    private final ResearchTableScreen screen;
    private final Font font;
    private Oad2Tier example;
    private List<Section> sections;

    ResearchQuickstartPane(ResearchTableScreen screen) {
        this.screen = screen;
        this.font = screen.font();
    }

    /** The highest discovered tier, or the first before any. */
    private Oad2Tier example() {
        Oad2Tier example = Oad2Tier.values()[0];
        for (Oad2Tier tier : Oad2Tier.values()) {
            if (screen.research().isDiscovered(tier)) {
                example = tier;
            }
        }
        return example;
    }

    /** The Singularity's section joins the guide once the Singularity opens. Rebuilt when a new tier is discovered. */
    private List<Section> visibleSections() {
        Oad2Tier tier = example();
        if (tier != example) {
            example = tier;
            sections = sections(tier);
        }
        boolean singularity = screen.research().isSingularityOpen();
        return sections.stream().filter(section -> singularity || !section.id().equals("singularity")).toList();
    }

    private static List<Section> sections(Oad2Tier tier) {
        Item gem = Oad2Items.MATERIALS.get(tier);
        Item previousGem = Oad2Items.previousMaterial(tier);
        Item pickaxe = Oad2Items.previousPickaxe(tier);
        int color = ResearchWidgets.opaque(tier.nameColor());
        int previousColor = tier.previous().map(previous -> ResearchWidgets.opaque(previous.nameColor())).orElse(ResearchWidgets.DIAMOND);
        Component key = KeyMapping.createNameSupplier(ResearchKey.NAME).get();
        int cost = Oad2Config.DISCOVER_PRICE.get();
        Component netherite = Component.literal("Netherite").withColor(NETHERITE);
        Component currentOre = Component.translatable("research.oad2.quickstart.current_ore").withColor(previousColor);
        Component nextOre = Component.translatable("research.oad2.quickstart.next_ore").withColor(color);
        return List.of(
                new Section("getting_started", item(Oad2Items.RESEARCH_TABLE), ResearchWidgets.DIAMOND, List.of(
                        text("getting_started.1", netherite, Oad2Chat.name()),
                        text("getting_started.2"),
                        pictures(ResearchPicture.researchTable()),
                        note("getting_started.3", key))),
                new Section("discovering_ores", item(previousGem), previousColor, List.of(
                        text("discovering_ores.1", currentOre, cost, nextOre),
                        pictures(ResearchPicture.row(ResearchPicture.slot(previousGem, cost), ResearchPicture.ARROW, ResearchPicture.slot(gem, 1))))),
                new Section("finding_ores", item(Oad2Items.ORES.get(tier)), color, List.of(
                        text("finding_ores.1", currentOre, nextOre),
                        text("finding_ores.2", Component.translatable("research.oad2.quickstart.previous_tier").withColor(previousColor)),
                        pictures(ResearchPicture.row(ResearchPicture.slot(pickaxe, 1), ResearchPicture.PLUS,
                                ResearchPicture.slot(Oad2Items.ORES.get(tier), 1), ResearchPicture.ARROW, ResearchPicture.slot(gem, 1))))),
                new Section("upgrading_gear", item(Oad2Items.UPGRADE_TEMPLATES.get(tier)), color, List.of(
                        text("upgrading_gear.1"),
                        pictures(ResearchPicture.template(tier)),
                        note("upgrading_gear.note"),
                        text("upgrading_gear.3"),
                        pictures(ResearchPicture.smithing(tier, "pickaxe")),
                        note("upgrading_gear.4", Oad2Chat.name(), netherite))),
                new Section("research", item(gem), color, List.of(
                        text("research.1", Component.translatable("research.oad2.quickstart.previous_ore").withColor(previousColor),
                                Component.translatable("research.oad2.quickstart.ore_itself").withColor(color)),
                        text("research.2", Component.translatable("research.oad2.section.signature").withColor(color)),
                        text("research.3", Component.translatable("research.oad2.quickstart.next_ore").withColor(tier.next().map(next -> ResearchWidgets.opaque(next.nameColor())).orElse(ResearchWidgets.TEXT))))),
                new Section("singularity", (graphics, x, y) -> graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ResearchTableScreen.SINGULARITY_ICON, x, y, 16, 16),
                        ResearchSingularityPane.SINGULARITY_TEXT, List.of(
                        text("singularity.1"),
                        text("singularity.2"),
                        note("singularity.note"))),
                new Section("stats", item(ResearchTableScreen.tabIcon(ResearchTab.STATS)), ResearchWidgets.TEXT, List.of(
                        text("stats.1"))));
    }

    void extract(GuiGraphicsExtractor graphics, int left, int top) {
        int y = top + 4;
        for (Section section : visibleSections()) {
            Component title = Component.translatable("research.oad2.quickstart." + section.id());
            section.icon().extract(graphics, left + 2, y);
            graphics.text(font, title, left + 22, y + 4, section.color(), false);
            graphics.fill(left + 24 + font.width(title), y + 8, left + ResearchTableScreen.VIEW_WIDTH, y + 9, ResearchWidgets.PANEL_BORDER);
            y += HEADER_HEIGHT;
            for (Block block : section.blocks()) {
                switch (block) {
                    case Text text -> graphics.textWithWordWrap(font, text.text(), left + 4, y, TEXT_WIDTH, text.color(), false);
                    case Pictures pictures -> ResearchWidgets.extractPictures(graphics, font, pictures.pictures(),
                            left + (ResearchTableScreen.VIEW_WIDTH - ResearchWidgets.picturesWidth(font, pictures.pictures())) / 2, y + PICTURE_PADDING - 1);
                }
                y += blockHeight(block) + BLOCK_GAP;
            }
            y += SECTION_GAP;
        }
    }

    int height() {
        int height = 4;
        for (Section section : visibleSections()) {
            height += HEADER_HEIGHT + SECTION_GAP;
            for (Block block : section.blocks()) {
                height += blockHeight(block) + BLOCK_GAP;
            }
        }
        return height;
    }

    private int blockHeight(Block block) {
        return switch (block) {
            case Text text -> font.split(text.text(), TEXT_WIDTH).size() * font.lineHeight;
            case Pictures pictures -> ResearchWidgets.picturesHeight(pictures.pictures()) + 2 * PICTURE_PADDING;
        };
    }

    private static Icon item(Item item) {
        return (graphics, x, y) -> graphics.item(new ItemStack(item), x, y);
    }

    private static Text text(String key, Object... args) {
        return new Text(Component.translatable("research.oad2.quickstart." + key, args), ResearchWidgets.TEXT);
    }

    private static Text note(String key, Object... args) {
        return new Text(Component.translatable("research.oad2.quickstart." + key, args), ResearchWidgets.TEXT_DIM);
    }

    private static Pictures pictures(ResearchPicture... pictures) {
        return new Pictures(List.of(pictures));
    }
}
