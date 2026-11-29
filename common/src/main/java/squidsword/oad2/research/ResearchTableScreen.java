package squidsword.oad2.research;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import squidsword.oad2.Constants;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.tooltip.AppliesToTooltip;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.Optional;

public class ResearchTableScreen extends AbstractContainerScreen<ResearchTableMenu> {

    private static final int VIEW_X = 8;
    private static final int VIEW_Y = 18;
    private static final int VIEW_WIDTH = 300;
    private static final int VIEW_HEIGHT = 132;
    /** Icon, name and status stacked on an overview card. */
    private static final int CARD_CONTENT_HEIGHT = 43;
    private static final int CARD_WIDTH = 96;
    private static final int BUTTON_WIDTH = 84;
    private static final int BUTTON_HEIGHT = 40;
    private static final int CHEVRON_WIDTH = 16;
    private static final int TAB_WIDTH = 26;
    private static final int TAB_HEIGHT = 22;
    private static final int HEADER_HEIGHT = 30;
    private static final int ROW_HEIGHT = 24;
    private static final int SCROLLBAR = 3;
    private static final int UPGRADE_BUTTON_WIDTH = 58;
    private static final int SECTION_HEIGHT = 16;
    private static final int DISCOVERY_HEIGHT = 38;
    private static final DecimalFormat RARITY_FORMAT = new DecimalFormat("0.#");
    private static final int UPGRADE_BUTTON_HEIGHT = 22;

    private static final int PANEL = 0xFF231C2B;
    private static final int PANEL_BORDER = 0xFF4A3A5C;
    private static final int CARD = 0xFF2F2639;
    private static final int CARD_HOVER = 0xFF3C3148;
    private static final int LOCKED = 0xFF1A1520;
    private static final int BUTTON_EDGE = 0xFF0B080E;
    static final int TEXT = 0xFFE6E0EC;
    static final int TEXT_DIM = 0xFF8C8496;
    private static final int MASTERED = 0xFF7FE08A;
    private static final int DIAMOND = 0xFF55FFFF;
    private static final int MISSING = 0xFFE0707A;

    private static final int REVIEW_BUTTON_WIDTH = 100;
    /** Mastered tiers the player switched to their upgrades. They stay there until the player goes back to the lore. */
    private static final Set<Oad2Tier> REVIEWING = EnumSet.noneOf(Oad2Tier.class);
    private static final float GEAR_ICON_SCALE = 0.75F;
    private static final int GEAR_ICON_SIZE = 12;
    private static final int GEAR_ICON_STEP = 13;
    /** A translucent wash over gear icons so they read as secondary to the upgrade's values. */
    private static final int GEAR_DIM = 0x4D2F2639;
    /** Room for the pips row above a full-height buy button. */
    private static final int UPGRADE_ROW_HEIGHT = 12 + 22 + 3;
    private static final Identifier SINGULARITY_ICON = Constants.id("icon/singularity");
    private static final int SINGULARITY_TAB = Oad2Tier.values().length + 1;
    /** A locked tab teasing the next undiscovered tier. It never opens. */
    private static final int TEASER_TAB = SINGULARITY_TAB + 1;
    private static final int STATS_TAB = TEASER_TAB + 1;
    private static final int STAT_CARD_HEADER = 25;
    private static final int STAT_LINE_HEIGHT = 12;
    /** Upgrades grouped by section, so a tier's Signature uniques come first. */
    private static final List<ResearchUpgrade> PANE_ORDER = Arrays.stream(ResearchUpgrade.values())
            .sorted(Comparator.comparing(ResearchUpgrade::section)
                    .thenComparing(upgrade -> upgrade.section() == ResearchSection.SIGNATURE ? upgrade.gear().ordinal() : 0))
            .toList();
    private static final int STAT_CARD_GAP = 4;
    private static final int SINGULARITY_ROW_HEIGHT = 28;
    private static final int SINGULARITY_INTRO_HEIGHT = 36;
    static final DecimalFormat PERCENT_FORMAT = new DecimalFormat("0.00");
    private static final int SINGULARITY_TEXT = 0xFFE8D7FF;
    private static final int CONSUME_BUTTON_SIZE = 22;
    /** The "?" at the top right of the title row, which reopens the tutorial. */
    private static final int HELP_SIZE = 11;
    /** Singularity has no item, so it shows its sprite. */
    private static final List<TutorialPage> TUTORIAL = List.of(
            new TutorialPage("welcome", Oad2Items.RESEARCH_TABLE),
            new TutorialPage("discovery", Items.DIAMOND_ORE),
            new TutorialPage("upgrades", Items.DIAMOND),
            new TutorialPage("signatures", Items.DIAMOND_CHESTPLATE),
            new TutorialPage("mastery", Items.ENCHANTED_BOOK),
            new TutorialPage("stats", Items.WRITABLE_BOOK),
            new TutorialPage("singularity", null));

    /** -1 is the overview, 0 is Diamond, and 1 onward are tiers by ordinal + 1. */
    private int tab = -1;
    private int scroll;
    private boolean draggingView;
    private boolean wasMaxed;
    /** The consume button held, or -1. */
    private int consuming = -1;
    private int consumeTicks;
    /** The stat line under the mouse this frame, shown as a tally tooltip. */
    private StatTally hoveredTally;
    private Identifier hoveredTallyStyle;
    /** The tutorial page shown in place of the tabs' content, or -1. */
    private int tutorialPage = -1;

    private record Element(Oad2Tier tier, boolean discoverButton, int x, int width) {
    }

    private record TutorialPage(String id, Item icon) {
    }

    public ResearchTableScreen(ResearchTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, VIEW_WIDTH + 2 * VIEW_X + SCROLLBAR + 3, VIEW_Y + VIEW_HEIGHT + 14);
        if (!Services.PLATFORM.getResearch(minecraft.player).tutorialSeen()) {
            tutorialPage = 0;
            click(ResearchTableMenu.TUTORIAL_BUTTON);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        hoveredTally = null;
        extractTabs(graphics, mouseX, mouseY);
        graphics.fill(leftPos - 1, topPos - 1, leftPos + imageWidth + 1, topPos + imageHeight + 1, PANEL_BORDER);
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, PANEL);
        extractSelectedTab(graphics);

        int viewLeft = leftPos + VIEW_X;
        int viewTop = topPos + VIEW_Y;
        extractHelpButton(graphics, mouseX, mouseY);
        if (tutorialPage >= 0) {
            extractTutorial(graphics, viewLeft, viewTop, mouseX, mouseY);
            return;
        }
        graphics.enableScissor(viewLeft, viewTop, viewLeft + VIEW_WIDTH, viewTop + VIEW_HEIGHT);
        if (tab == -1) {
            extractOverview(graphics, viewLeft, viewTop, mouseX, mouseY);
        } else {
            extractPane(graphics, viewLeft, viewTop - scroll, mouseX, mouseY);
        }
        graphics.disableScissor();

        if (tab == -1) {
            extractScrollbar(graphics, viewLeft, viewTop + VIEW_HEIGHT + 6, VIEW_WIDTH, maxScroll(), true);
        } else {
            extractScrollbar(graphics, viewLeft + VIEW_WIDTH + 3, viewTop, VIEW_HEIGHT, maxScroll(), false);
        }
    }

    // Tabs

    private List<Integer> tabs() {
        List<Integer> tabs = new ArrayList<>(List.of(-1, 0));
        for (Oad2Tier tier : Oad2Tier.values()) {
            if (menu.isDiscovered(tier)) {
                tabs.add(tier.ordinal() + 1);
            }
        }
        if (teaserTier() != null) {
            tabs.add(TEASER_TAB);
        }
        tabs.add(STATS_TAB);
        if (menu.isSingularityOpen()) {
            tabs.add(SINGULARITY_TAB);
        }
        return tabs;
    }

    /** The tier after the highest discovered one, or null once every tier is discovered. */
    private Oad2Tier teaserTier() {
        Oad2Tier[] tiers = Oad2Tier.values();
        int next = 0;
        for (Oad2Tier tier : tiers) {
            if (menu.isDiscovered(tier)) {
                next = tier.ordinal() + 1;
            }
        }
        return next < tiers.length ? tiers[next] : null;
    }

    private boolean isTierTab() {
        return tab > 0 && tab < SINGULARITY_TAB;
    }

    private void extractTabs(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        List<Integer> tabs = tabs();
        for (int i = 0; i < tabs.size(); i++) {
            int x = tabX(i);
            int y = topPos - TAB_HEIGHT + 2;
            boolean hovered = isInside(mouseX, mouseY, x, y, TAB_WIDTH, TAB_HEIGHT - 2);
            graphics.fill(x, y, x + TAB_WIDTH, y + TAB_HEIGHT, PANEL_BORDER);
            graphics.fill(x + 1, y + 1, x + TAB_WIDTH - 1, y + TAB_HEIGHT, hovered ? CARD_HOVER : LOCKED);
            extractTabIcon(graphics, tabs.get(i), x + 5, y + 3);
            if (hovered) {
                graphics.setTooltipForNextFrame(font, tabName(tabs.get(i)), mouseX, mouseY);
            }
        }
    }

    private void extractSelectedTab(GuiGraphicsExtractor graphics) {
        int i = tabs().indexOf(tab);
        int x = tabX(i);
        int y = topPos - TAB_HEIGHT;
        graphics.fill(x, y, x + TAB_WIDTH, topPos, PANEL_BORDER);
        graphics.fill(x + 1, y + 1, x + TAB_WIDTH - 1, topPos + 1, PANEL);
        extractTabIcon(graphics, tab, x + 5, y + 3);
    }

    private void extractTabIcon(GuiGraphicsExtractor graphics, int tab, int x, int y) {
        if (tab == TEASER_TAB) {
            graphics.centeredText(font, Component.literal("?"), x + 8, y + 4, TEXT_DIM);
        } else if (tab == SINGULARITY_TAB) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SINGULARITY_ICON, x, y, 16, 16);
        } else {
            graphics.item(new ItemStack(tabIcon(tab)), x, y);
        }
    }

    private int tabX(int index) {
        return leftPos + 4 + index * (TAB_WIDTH + 2);
    }

    private static Item tabIcon(int tab) {
        if (tab == -1) {
            return Oad2Items.RESEARCH_TABLE;
        }
        if (tab == STATS_TAB) {
            return Items.WRITABLE_BOOK;
        }
        return tab == 0 ? Items.DIAMOND : Oad2Items.MATERIALS.get(Oad2Tier.values()[tab - 1]);
    }

    private Component tabName(int tab) {
        if (tab == TEASER_TAB) {
            Oad2Tier teaser = teaserTier();
            return menu.isUnlockable(teaser)
                    ? Component.translatable("research.oad2.unlock_ore")
                    : Component.translatable("research.oad2.master_first", name(Oad2Items.previousMaterial(teaser)));
        }
        if (tab == SINGULARITY_TAB) {
            return Component.translatable("research.oad2.singularity");
        }
        if (tab == STATS_TAB) {
            return Component.translatable("research.oad2.stats");
        }
        return tab == -1 ? title : name(tabIcon(tab));
    }

    private void openTab(int newTab) {
        tab = newTab;
        scroll = 0;
        tutorialPage = -1;
    }

    // Tutorial

    private void extractHelpButton(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int x = helpX();
        int y = topPos + 4;
        boolean hovered = isInside(mouseX, mouseY, x, y, HELP_SIZE, HELP_SIZE);
        extractButtonFrame(graphics, x, y, HELP_SIZE, HELP_SIZE, tutorialPage >= 0 ? DIAMOND : TEXT_DIM, true, hovered ? 2 : 3);
        graphics.centeredText(font, Component.literal("?"), x + 6, y + 2, hovered ? 0xFFFFFFFF : TEXT);
        if (hovered) {
            graphics.setTooltipForNextFrame(font, Component.translatable("research.oad2.tutorial"), mouseX, mouseY);
        }
    }

    private int helpX() {
        return leftPos + VIEW_X + VIEW_WIDTH - HELP_SIZE;
    }

    /** An icon and title like a pane's header, the page's text, then Back, the page pips and Next along the bottom. */
    private void extractTutorial(GuiGraphicsExtractor graphics, int left, int top, int mouseX, int mouseY) {
        TutorialPage page = TUTORIAL.get(tutorialPage);
        if (page.icon() == null) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SINGULARITY_ICON, left + 4, top + 4, 16, 16);
        } else {
            graphics.item(new ItemStack(page.icon()), left + 4, top + 4);
        }
        String key = "research.oad2.tutorial." + page.id();
        graphics.text(font, Component.translatable(key), left + 26, top + 8, DIAMOND, false);
        Component keyName = KeyMapping.createNameSupplier(ResearchKey.NAME).get();
        graphics.textWithWordWrap(font, Component.translatable(key + ".text", keyName), left + 4, top + HEADER_HEIGHT, VIEW_WIDTH - 8, TEXT, false);

        int y = tutorialButtonY();
        boolean last = tutorialPage == TUTORIAL.size() - 1;
        extractTutorialButton(graphics, left + 4, y, tutorialPage == 0 ? "skip" : "back", TEXT_DIM, mouseX, mouseY);
        extractTutorialButton(graphics, tutorialNextX(), y, last ? "done" : "next", last ? MASTERED : DIAMOND, mouseX, mouseY);
        int pipX = left + (VIEW_WIDTH - TUTORIAL.size() * 7 + 2) / 2;
        for (int i = 0; i < TUTORIAL.size(); i++) {
            graphics.fill(pipX + i * 7, y + 9, pipX + i * 7 + 5, y + 14, i <= tutorialPage ? DIAMOND : LOCKED);
        }
    }

    private void extractTutorialButton(GuiGraphicsExtractor graphics, int x, int y, String label, int color, int mouseX, int mouseY) {
        boolean hovered = isInside(mouseX, mouseY, x, y, UPGRADE_BUTTON_WIDTH, UPGRADE_BUTTON_HEIGHT);
        extractButtonFrame(graphics, x, y, UPGRADE_BUTTON_WIDTH, UPGRADE_BUTTON_HEIGHT, color, true, hovered ? 2 : 3);
        graphics.centeredText(font, Component.translatable("research.oad2.tutorial." + label), x + UPGRADE_BUTTON_WIDTH / 2, y + 7, 0xFFFFFFFF);
    }

    private int tutorialButtonY() {
        return topPos + VIEW_Y + VIEW_HEIGHT - UPGRADE_BUTTON_HEIGHT - 4;
    }

    private int tutorialNextX() {
        return leftPos + VIEW_X + VIEW_WIDTH - UPGRADE_BUTTON_WIDTH - 4;
    }

    // Overview: Diamond > tier > ... > Discover next

    private List<Element> overview() {
        List<Element> elements = new ArrayList<>();
        int x = 0;
        elements.add(new Element(null, false, x, CARD_WIDTH));
        x += CARD_WIDTH + CHEVRON_WIDTH;
        for (Oad2Tier tier : Oad2Tier.values()) {
            if (!menu.isDiscovered(tier)) {
                elements.add(new Element(tier, true, x, BUTTON_WIDTH));
                break;
            }
            elements.add(new Element(tier, false, x, CARD_WIDTH));
            x += CARD_WIDTH + CHEVRON_WIDTH;
        }
        return elements;
    }

    private void extractOverview(GuiGraphicsExtractor graphics, int left, int top, int mouseX, int mouseY) {
        List<Element> elements = overview();
        for (int i = 0; i < elements.size(); i++) {
            Element element = elements.get(i);
            int x = left + element.x() - scroll;
            if (i > 0) {
                graphics.centeredText(font, Component.literal("›"), x - CHEVRON_WIDTH / 2, top + VIEW_HEIGHT / 2 - 4, TEXT_DIM);
            }
            if (element.discoverButton()) {
                extractDiscoverButton(graphics, element.tier(), x, top + (VIEW_HEIGHT - BUTTON_HEIGHT) / 2, mouseX, mouseY);
            } else {
                extractCard(graphics, element.tier(), x, top, isInside(mouseX, mouseY, x, top, CARD_WIDTH, VIEW_HEIGHT));
            }
        }
    }

    private void extractCard(GuiGraphicsExtractor graphics, Oad2Tier tier, int x, int y, boolean hovered) {
        graphics.fill(x, y, x + CARD_WIDTH, y + VIEW_HEIGHT, hovered ? CARD_HOVER : CARD);
        Item icon = tier == null ? Items.DIAMOND : Oad2Items.MATERIALS.get(tier);
        int color = tier == null ? DIAMOND : opaque(tier.nameColor());
        int top = y + (VIEW_HEIGHT - CARD_CONTENT_HEIGHT) / 2;
        graphics.item(new ItemStack(icon), x + CARD_WIDTH / 2 - 8, top);
        graphics.centeredText(font, name(icon), x + CARD_WIDTH / 2, top + 22, color);
        boolean mastered = tier == null || menu.isMaxed(tier);
        Component status = mastered
                ? Component.translatable("research.oad2.mastered")
                : Component.translatable("research.oad2.progress", progress(tier), totalLevels(tier));
        graphics.centeredText(font, status, x + CARD_WIDTH / 2, top + 36, mastered ? MASTERED : TEXT_DIM);
    }

    private int progress(Oad2Tier tier) {
        int total = 0;
        for (ResearchUpgrade upgrade : ResearchUpgrade.values()) {
            total += menu.level(tier, upgrade);
        }
        return total;
    }

    private static int totalLevels(Oad2Tier tier) {
        int total = 0;
        for (ResearchUpgrade upgrade : ResearchUpgrade.values()) {
            if (upgrade.appliesTo(tier)) {
                total += upgrade.maxLevel();
            }
        }
        return total;
    }

    private void extractDiscoverButton(GuiGraphicsExtractor graphics, Oad2Tier tier, int x, int y, int mouseX, int mouseY) {
        boolean enabled = menu.canDiscover(tier, minecraft.player);
        boolean hovered = enabled && isInside(mouseX, mouseY, x, y, BUTTON_WIDTH, BUTTON_HEIGHT);
        int color = opaque(tier.nameColor());
        extractButtonFrame(graphics, x, y, BUTTON_WIDTH, BUTTON_HEIGHT, color, enabled, hovered ? 2 : 3);
        int textColor = enabled ? 0xFFFFFFFF : TEXT_DIM;
        // Glyphs are 7px tall. Two lines sit 11px apart, so the pair is 18px tall.
        if (menu.isUnlockable(tier)) {
            int top = y + (BUTTON_HEIGHT - 18) / 2;
            graphics.centeredText(font, Component.translatable("research.oad2.discover"), x + BUTTON_WIDTH / 2, top, textColor);
            graphics.centeredText(font, name(Oad2Items.MATERIALS.get(tier)), x + BUTTON_WIDTH / 2, top + 11, enabled ? color : TEXT_DIM);
        } else {
            graphics.centeredText(font, Component.literal("???"), x + BUTTON_WIDTH / 2, y + (BUTTON_HEIGHT - 7) / 2, TEXT_DIM);
        }

        if (!menu.isUnlockable(tier)) {
            if (isInside(mouseX, mouseY, x, y, BUTTON_WIDTH, BUTTON_HEIGHT)) {
                graphics.setTooltipForNextFrame(font, Component.translatable("research.oad2.master_first", name(Oad2Items.previousMaterial(tier))), mouseX, mouseY);
            }
            return;
        }
        Item cost = Oad2Items.previousMaterial(tier);
        graphics.item(new ItemStack(cost), x + BUTTON_WIDTH / 2 - 14, y + BUTTON_HEIGHT + 4);
        graphics.text(font, String.valueOf(ResearchTableMenu.DISCOVER_COST), x + BUTTON_WIDTH / 2 + 4, y + BUTTON_HEIGHT + 8, textColor);
    }

    // Panes

    private void extractPane(GuiGraphicsExtractor graphics, int left, int top, int mouseX, int mouseY) {
        if (tab == SINGULARITY_TAB) {
            extractSingularity(graphics, left, top, mouseX, mouseY);
            return;
        }
        if (tab == STATS_TAB) {
            extractStats(graphics, left, top, mouseX, mouseY);
            return;
        }
        Item icon = tabIcon(tab);
        int color = tab == 0 ? DIAMOND : opaque(Oad2Tier.values()[tab - 1].nameColor());
        graphics.item(new ItemStack(icon), left + 4, top + 4);
        graphics.text(font, name(icon), left + 26, top + 8, color, false);

        int rowY = top + HEADER_HEIGHT;
        if (showingLore()) {
            graphics.text(font, Component.translatable("research.oad2.mastered"), left + 4, rowY, MASTERED, false);
            rowY += 14;
            graphics.textWithWordWrap(font, lore(), left + 4, rowY, VIEW_WIDTH - 8, TEXT, false);
            rowY += wrappedHeight(lore()) + 8;
            graphics.textWithWordWrap(font, masteredInfo(), left + 4, rowY, VIEW_WIDTH - 8, TEXT_DIM, false);
            if (isTierTab()) {
                rowY += wrappedHeight(masteredInfo()) + 8;
                boolean hovered = isInside(mouseX, mouseY, left + 4, rowY, REVIEW_BUTTON_WIDTH, UPGRADE_BUTTON_HEIGHT)
                        && isInside(mouseX, mouseY, leftPos + VIEW_X, topPos + VIEW_Y, VIEW_WIDTH, VIEW_HEIGHT);
                extractButtonFrame(graphics, left + 4, rowY, REVIEW_BUTTON_WIDTH, UPGRADE_BUTTON_HEIGHT, color, true, hovered ? 2 : 3);
                graphics.centeredText(font, Component.translatable("research.oad2.review"), left + 4 + REVIEW_BUTTON_WIDTH / 2, rowY + 7, 0xFFFFFFFF);
                Oad2Tier mastered = Oad2Tier.values()[tab - 1];
                if (mastered.next().isPresent() && menu.mined(mastered.next().get()) < ResearchDiscovery.MAX_MINED) {
                    Oad2Tier next = mastered.next().get();
                    Component hint = Component.translatable("research.oad2.keep_mining",
                            name(Oad2Items.MATERIALS.get(mastered)), name(Oad2Items.MATERIALS.get(next)));
                    int hintX = left + REVIEW_BUTTON_WIDTH + 12;
                    int hintWidth = VIEW_WIDTH - REVIEW_BUTTON_WIDTH - 16;
                    int hintHeight = font.split(hint, hintWidth).size() * font.lineHeight;
                    graphics.textWithWordWrap(font, hint, hintX, rowY + (UPGRADE_BUTTON_HEIGHT - hintHeight) / 2 + 1, hintWidth, TEXT_DIM, false);
                }
            }
            return;
        }
        Oad2Tier tier = Oad2Tier.values()[tab - 1];
        if (showsLoreButton()) {
            int buttonX = loreButtonX(left);
            boolean hovered = isInside(mouseX, mouseY, buttonX, top + 4, loreButtonWidth(), UPGRADE_BUTTON_HEIGHT)
                    && isInside(mouseX, mouseY, leftPos + VIEW_X, topPos + VIEW_Y, VIEW_WIDTH, VIEW_HEIGHT);
            extractButtonFrame(graphics, buttonX, top + 4, loreButtonWidth(), UPGRADE_BUTTON_HEIGHT, color, true, hovered ? 2 : 3);
            graphics.centeredText(font, Component.translatable("research.oad2.back_to_lore"), buttonX + loreButtonWidth() / 2, top + 11, 0xFFFFFFFF);
        }
        for (PaneEntry entry : paneLayout()) {
            int y = top + entry.y();
            switch (entry.kind()) {
                case SECTION -> {
                    graphics.text(font, entry.title(), left + 2, y + 5, color, false);
                    graphics.fill(left + 4 + font.width(entry.title()), y + 9, left + VIEW_WIDTH, y + 10, PANEL_BORDER);
                }
                case UPGRADE -> extractUpgradeRow(graphics, tier, entry.upgrade(), left, y, entry.height(), mouseX, mouseY);
                case DISCOVERY -> extractDiscovery(graphics, tier, entry.discovery(), left, y, entry.height());
            }
        }
    }

    private enum Kind { SECTION, UPGRADE, DISCOVERY }

    private record PaneEntry(Kind kind, Component title, ResearchUpgrade upgrade, ResearchDiscovery discovery, int y, int height) {
    }

    private List<PaneEntry> paneLayout() {
        List<PaneEntry> entries = new ArrayList<>();
        int y = HEADER_HEIGHT;
        entries.add(new PaneEntry(Kind.SECTION, ResearchSection.DISCOVERY.displayName(), null, null, y, SECTION_HEIGHT));
        y += SECTION_HEIGHT;
        Oad2Tier tier = Oad2Tier.values()[tab - 1];
        for (ResearchDiscovery discovery : ResearchDiscovery.values()) {
            int height = discoveryHeight(tier, discovery);
            entries.add(new PaneEntry(Kind.DISCOVERY, null, null, discovery, y, height));
            y += height + 2;
        }
        ResearchSection section = ResearchSection.DISCOVERY;
        for (ResearchUpgrade upgrade : PANE_ORDER) {
            if (!upgrade.appliesTo(tier)) {
                continue;
            }
            if (upgrade.section() != section) {
                section = upgrade.section();
                entries.add(new PaneEntry(Kind.SECTION, section.displayName(), null, null, y, SECTION_HEIGHT));
                y += SECTION_HEIGHT;
            }
            int contentHeight = (upgrade.effects().isEmpty() ? descriptionLines(tier, upgrade).size() : upgrade.effects().size()) * 10;
            int height = Math.max(UPGRADE_ROW_HEIGHT, 16 + contentHeight + 2);
            entries.add(new PaneEntry(Kind.UPGRADE, null, upgrade, null, y, height));
            y += height + 2;
        }
        return entries;
    }

    /** A unique's description, wrapped to the space left of its gear icons. */
    private List<FormattedCharSequence> descriptionLines(Oad2Tier tier, ResearchUpgrade upgrade) {
        int gearWidth = upgrade.gear().items(tier).size() * GEAR_ICON_STEP;
        int width = VIEW_WIDTH - 6 - (UPGRADE_BUTTON_WIDTH + 4) - 8 - gearWidth - 4;
        return font.split(upgrade.description(), width);
    }

    private void extractUpgradeRow(GuiGraphicsExtractor graphics, Oad2Tier tier, ResearchUpgrade upgrade, int left, int y, int height, int mouseX, int mouseY) {
        int level = menu.level(tier, upgrade);
        int max = upgrade.maxLevel();
        boolean maxed = level >= max;
        int color = opaque(tier.nameColor());
        graphics.fill(left, y, left + VIEW_WIDTH, y + height, CARD);
        graphics.text(font, upgrade.displayName(), left + 6, y + 4, upgrade.onlyAt().map(onlyAt -> opaque(onlyAt.nameColor())).orElse(TEXT), false);

        // Right column: progress pips sit above the buy button (or MAX), right-aligned.
        int buttonX = left + VIEW_WIDTH - UPGRADE_BUTTON_WIDTH - 4;
        int pipRight = buttonX + UPGRADE_BUTTON_WIDTH;
        for (int pip = 0; pip < max; pip++) {
            int pipX = pipRight - (max - pip) * 7 + 2;
            graphics.fill(pipX, y + 4, pipX + 5, y + 9, pip < level ? color : LOCKED);
        }

        // Middle column: the gear this works through, right-aligned against the button, centered on it and slightly dimmed.
        List<Item> gear = upgrade.gear().items(tier);
        int gearRight = buttonX - 3;
        int gearX = gearRight - gear.size() * GEAR_ICON_STEP;
        int gearY = upgradeButtonY(y, height) + (UPGRADE_BUTTON_HEIGHT - GEAR_ICON_SIZE) / 2;
        for (int i = 0; i < gear.size(); i++) {
            int iconX = gearX + i * GEAR_ICON_STEP;
            extractSmallItem(graphics, gear.get(i), iconX, gearY);
            graphics.fill(iconX, gearY, iconX + GEAR_ICON_SIZE, gearY + GEAR_ICON_SIZE, GEAR_DIM);
        }
        if (!gear.isEmpty() && isInside(mouseX, mouseY, gearX, gearY, gear.size() * GEAR_ICON_STEP, GEAR_ICON_SIZE)
                && isInside(mouseX, mouseY, leftPos + VIEW_X, topPos + VIEW_Y, VIEW_WIDTH, VIEW_HEIGHT)) {
            graphics.setTooltipForNextFrame(font, AppliesToTooltip.lines(tier, gear), Optional.empty(), mouseX, mouseY, tier.tooltipStyle());
        }

        if (upgrade.effects().isEmpty()) {
            List<FormattedCharSequence> lines = descriptionLines(tier, upgrade);
            for (int i = 0; i < lines.size(); i++) {
                graphics.text(font, lines.get(i), left + 6, y + 16 + i * 10, maxed ? MASTERED : TEXT_DIM, false);
            }
        }
        int completed = tier.ordinal() * max + level;
        for (int i = 0; i < upgrade.effects().size(); i++) {
            ResearchUpgrade.Effect effect = upgrade.effects().get(i);
            Component line = effect.displayName().copy().append(": ").withColor(TEXT_DIM)
                    .append(Component.literal(format(effect, completed)).withColor(maxed ? MASTERED : TEXT));
            if (!maxed) {
                line = line.copy().append(Component.literal(" › ").withColor(TEXT_DIM))
                        .append(Component.literal(format(effect, completed + 1)).withColor(color));
            }
            graphics.text(font, line, left + 6, y + 16 + i * 10, TEXT, false);
        }

        int buttonY = upgradeButtonY(y, height);
        if (maxed) {
            extractButtonFrame(graphics, buttonX, buttonY, UPGRADE_BUTTON_WIDTH, UPGRADE_BUTTON_HEIGHT, MASTERED, true, 4);
            graphics.centeredText(font, Component.translatable("research.oad2.max"), buttonX + UPGRADE_BUTTON_WIDTH / 2, buttonY + 7, MASTERED);
            return;
        }
        extractCostButton(graphics, tier, upgrade.cost(level + 1), menu.canUpgrade(tier, upgrade, minecraft.player), color, buttonX, buttonY, mouseX, mouseY);
    }

    private void extractDiscovery(GuiGraphicsExtractor graphics, Oad2Tier tier, ResearchDiscovery discovery, int left, int y, int height) {
        int mined = menu.mined(tier);
        int next = ResearchDiscovery.nextVeinStep(mined);
        boolean maxed = discovery == ResearchDiscovery.SPAWN_CHANCE ? ResearchDiscovery.rarity(mined) <= ResearchDiscovery.MIN_RARITY : next <= 0;
        Component max = maxed ? Component.translatable("research.oad2.discovery.maxed").withColor(MASTERED) : Component.empty();
        graphics.fill(left, y, left + VIEW_WIDTH, y + height, CARD);
        graphics.text(font, discovery.displayName(), left + 6, y + 4, TEXT, false);
        int lineY = y + 16;
        if (discovery == ResearchDiscovery.SPAWN_CHANCE) {
            Component total = Component.translatable("research.oad2.discovery.rarer", RARITY_FORMAT.format(totalRarity(tier)), name(Items.DIAMOND))
                    .withColor(opaque(tier.nameColor()));
            if (tier.previous().isPresent()) {
                graphics.text(font, total, left + 6, lineY, TEXT, false);
                lineY += 10;
                graphics.text(font, Component.translatable("research.oad2.discovery.rarer", RARITY_FORMAT.format(ResearchDiscovery.rarity(mined)),
                        name(Oad2Items.previousMaterial(tier))).withColor(TEXT_DIM).append(max), left + 6, lineY, TEXT, false);
            } else {
                graphics.text(font, total.copy().append(max), left + 6, lineY, TEXT, false);
            }
        } else {
            graphics.text(font, Component.translatable("research.oad2.discovery.blocks", ResearchDiscovery.MIN_VEIN_SIZE, ResearchDiscovery.maxVeinSize(mined))
                    .withColor(opaque(tier.nameColor())).append(max), left + 6, lineY, TEXT, false);
        }
        Component detail = Component.translatable("research.oad2.discovery.mined", mined, name(previousOre(tier)));
        if (discovery == ResearchDiscovery.VEIN_SIZE && next > 0) {
            detail = detail.copy().append(Component.translatable("research.oad2.discovery.next_at", next));
        }
        graphics.text(font, detail, left + 6, lineY + 10, maxed ? MASTERED : TEXT_DIM, false);
    }

    /** Rarity against diamond: every tier's research multiplied up the chain. */
    private double totalRarity(Oad2Tier tier) {
        double rarity = 1;
        for (Oad2Tier step : Oad2Tier.values()) {
            rarity *= ResearchDiscovery.rarity(menu.mined(step));
            if (step == tier) {
                return rarity;
            }
        }
        return rarity;
    }

    private static int discoveryHeight(Oad2Tier tier, ResearchDiscovery discovery) {
        return discovery == ResearchDiscovery.SPAWN_CHANCE && tier.previous().isPresent() ? DISCOVERY_HEIGHT + 10 : DISCOVERY_HEIGHT;
    }

    private static Item previousOre(Oad2Tier tier) {
        return tier.previous().map(Oad2Items.ORES::get).orElse(Items.DIAMOND_ORE);
    }

    /** A dark outer edge, a 1px frame in the ore's color (grey when disabled), then the fill. */
    private static void extractButtonFrame(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color, boolean enabled, int fillDivisor) {
        graphics.fill(x, y, x + width, y + height, BUTTON_EDGE);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, enabled ? color : PANEL_BORDER);
        graphics.fill(x + 2, y + 2, x + width - 2, y + height - 2, enabled ? dim(color, fillDivisor) : LOCKED);
    }

    /** The previous material and its count, then a small own gem and its count. A missing one's count turns red. */
    private void extractCostButton(GuiGraphicsExtractor graphics, Oad2Tier tier, int cost, boolean enabled, int color, int x, int y, int mouseX, int mouseY) {
        boolean hovered = enabled && isInside(mouseX, mouseY, x, y, UPGRADE_BUTTON_WIDTH, UPGRADE_BUTTON_HEIGHT)
                && isInside(mouseX, mouseY, leftPos + VIEW_X, topPos + VIEW_Y, VIEW_WIDTH, VIEW_HEIGHT);
        extractButtonFrame(graphics, x, y, UPGRADE_BUTTON_WIDTH, UPGRADE_BUTTON_HEIGHT, color, enabled, hovered ? 2 : 3);
        graphics.item(new ItemStack(Oad2Items.previousMaterial(tier)), x + 3, y + 3);
        graphics.text(font, String.valueOf(cost), x + 21, y + 7, costColor(enabled, ResearchTableMenu.canAfford(tier, cost, minecraft.player)), false);
        int gemX = x + UPGRADE_BUTTON_WIDTH - 22;
        extractSmallItem(graphics, Oad2Items.MATERIALS.get(tier), gemX, y + 5);
        graphics.text(font, String.valueOf(ResearchTableMenu.GEM_COST), gemX + 13, y + 7,
                costColor(enabled, ResearchTableMenu.hasGemCost(tier, minecraft.player)), false);
    }

    private static int costColor(boolean enabled, boolean has) {
        return enabled ? 0xFFFFFFFF : has ? TEXT_DIM : MISSING;
    }

    private static String format(ResearchUpgrade.Effect effect, int completed) {
        String value = "+" + ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(effect.step() * completed);
        return effect.percent() ? value + "%" : value;
    }

    private void extractSingularity(GuiGraphicsExtractor graphics, int left, int top, int mouseX, int mouseY) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SINGULARITY_ICON, left + 4, top + 4, 16, 16);
        graphics.text(font, Component.translatable("research.oad2.singularity"), left + 26, top + 8, SINGULARITY_TEXT, false);
        int y = top + HEADER_HEIGHT;
        graphics.textWithWordWrap(font, Component.translatable("research.oad2.singularity.description"), left + 4, y, VIEW_WIDTH - 8, TEXT_DIM, false);
        y += SINGULARITY_INTRO_HEIGHT - 14;
        graphics.text(font, Component.translatable("research.oad2.singularity.global", PERCENT_FORMAT.format(menu.singularityBonus())), left + 4, y, MASTERED, false);
        y += 14;
        for (Oad2Tier tier : singularityRows()) {
            extractSingularityRow(graphics, tier, left, y, mouseX, mouseY);
            y += SINGULARITY_ROW_HEIGHT;
        }
    }

    /** Diamond (null), the discovered tiers, then one mystery row for the next tier, so the ore count stays hidden. */
    private List<Oad2Tier> singularityRows() {
        List<Oad2Tier> rows = new ArrayList<>();
        rows.add(null);
        for (Oad2Tier tier : Oad2Tier.values()) {
            if (menu.isDiscovered(tier)) {
                rows.add(tier);
            }
        }
        if (teaserTier() != null) {
            rows.add(teaserTier());
        }
        return rows;
    }

    /** Diamond is null. Rows stay hidden as ??? until the tier that unveils them is mastered. */
    private void extractSingularityRow(GuiGraphicsExtractor graphics, Oad2Tier tier, int left, int y, int mouseX, int mouseY) {
        int height = SINGULARITY_ROW_HEIGHT - 2;
        int buttonX = left + VIEW_WIDTH - CONSUME_BUTTON_SIZE - 4;
        int buttonY = y + (height - CONSUME_BUTTON_SIZE) / 2;
        boolean inView = isInside(mouseX, mouseY, leftPos + VIEW_X, topPos + VIEW_Y, VIEW_WIDTH, VIEW_HEIGHT);
        if (!menu.isUnveiled(tier)) {
            graphics.fill(left, y, left + VIEW_WIDTH, y + height, LOCKED);
            graphics.text(font, Component.literal("???"), left + 24, y + (height - 7) / 2, TEXT_DIM, false);
            extractButtonFrame(graphics, buttonX, buttonY, CONSUME_BUTTON_SIZE, CONSUME_BUTTON_SIZE, PANEL_BORDER, false, 6);
            if (inView && isInside(mouseX, mouseY, left, y, VIEW_WIDTH, height)) {
                Oad2Tier unveiledBy = ResearchTableMenu.unveiledBy(tier);
                Component label = menu.isDiscovered(unveiledBy) ? name(Oad2Items.MATERIALS.get(unveiledBy)) : Component.literal("???");
                graphics.setTooltipForNextFrame(font, Component.translatable("research.oad2.master_first", label), mouseX, mouseY);
            }
            return;
        }
        int color = tier == null ? DIAMOND : opaque(tier.nameColor());
        int count = menu.consumed(tier);
        Item gem = ResearchTableMenu.gem(tier);
        graphics.fill(left, y, left + VIEW_WIDTH, y + height, CARD);
        graphics.item(new ItemStack(gem), left + 4, y + 5);
        graphics.text(font, name(gem), left + 24, y + 4, color, false);
        graphics.text(font, Component.translatable("research.oad2.singularity.row", count, PERCENT_FORMAT.format(ResearchData.singularityBonus(tier, count))),
                left + 24, y + 14, TEXT_DIM, false);
        int button = ResearchTableMenu.consumeButton(tier);
        boolean hovered = inView && isInside(mouseX, mouseY, buttonX, buttonY, CONSUME_BUTTON_SIZE, CONSUME_BUTTON_SIZE);
        boolean enabled = menu.canConsume(tier, minecraft.player);
        extractButtonFrame(graphics, buttonX, buttonY, CONSUME_BUTTON_SIZE, CONSUME_BUTTON_SIZE, dim(color, 2), enabled,
                consuming == button ? 3 : hovered && enabled ? 4 : 6);
        graphics.item(new ItemStack(gem), buttonX + 3, buttonY + 3);
        if (hovered) {
            graphics.setTooltipForNextFrame(font, List.of(name(gem), Component.translatable("research.oad2.singularity.hold")),
                    Optional.empty(), mouseX, mouseY, tier == null ? null : tier.tooltipStyle());
        }
    }

    private void extractStats(GuiGraphicsExtractor graphics, int left, int top, int mouseX, int mouseY) {
        graphics.item(new ItemStack(tabIcon(STATS_TAB)), left + 4, top + 4);
        graphics.text(font, tabName(STATS_TAB), left + 26, top + 8, TEXT, false);
        int y = top + HEADER_HEIGHT;
        if (menu.singularityBonus() > 0) {
            graphics.text(font, Component.translatable("research.oad2.stats.singularity", PERCENT_FORMAT.format(menu.singularityBonus())), left + 4, y, SINGULARITY_TEXT, false);
            y += 14;
        }
        boolean inView = isInside(mouseX, mouseY, leftPos + VIEW_X, topPos + VIEW_Y, VIEW_WIDTH, VIEW_HEIGHT);
        for (ResearchStats.Card card : ResearchStats.cards(menu, minecraft.player)) {
            int height = statCardHeight(card);
            graphics.fill(left, y, left + VIEW_WIDTH, y + height, CARD);
            if (card.stack().isEmpty()) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, card.emptySprite(), left + 4, y + 4, 16, 16);
                graphics.text(font, Component.translatable("research.oad2.stats.none"), left + 24, y + 8, TEXT_DIM, false);
            } else {
                graphics.item(card.stack(), left + 4, y + 4);
                graphics.text(font, name(card.stack().getItem()), left + 24, y + 8, card.tier() == null ? TEXT : opaque(card.tier().nameColor()), false);
            }
            int lineY = y + STAT_CARD_HEADER;
            for (ResearchStats.Line line : card.lines()) {
                List<FormattedCharSequence> parts = font.split(line.text(), VIEW_WIDTH - 12);
                if (line.tally() != null && inView && isInside(mouseX, mouseY, left, lineY - 2, VIEW_WIDTH, parts.size() * STAT_LINE_HEIGHT)) {
                    hoveredTally = line.tally();
                    hoveredTallyStyle = card.tier() == null ? null : card.tier().tooltipStyle();
                }
                for (FormattedCharSequence part : parts) {
                    graphics.text(font, part, left + 6, lineY, TEXT, false);
                    lineY += STAT_LINE_HEIGHT;
                }
            }
            y += height + STAT_CARD_GAP;
        }
    }

    private int statCardHeight(ResearchStats.Card card) {
        int lines = 0;
        for (ResearchStats.Line line : card.lines()) {
            lines += font.split(line.text(), VIEW_WIDTH - 12).size();
        }
        return STAT_CARD_HEADER + lines * STAT_LINE_HEIGHT + 2;
    }

    private int statsHeight() {
        int height = HEADER_HEIGHT + (menu.singularityBonus() > 0 ? 14 : 0);
        for (ResearchStats.Card card : ResearchStats.cards(menu, minecraft.player)) {
            height += statCardHeight(card) + STAT_CARD_GAP;
        }
        return height;
    }

    /** The tally is a custom tooltip component, so it's drawn here, above everything, instead of through setTooltipForNextFrame. */
    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        if (hoveredTally != null) {
            graphics.nextStratum();
            graphics.tooltip(font, List.of(hoveredTally), mouseX, mouseY, DefaultTooltipPositioner.INSTANCE, hoveredTallyStyle, false);
        }
    }

    /** Mastered panes open on their lore. Diamond is always mastered, and Review Research switches to the upgrades until Back to Lore. */
    private boolean showingLore() {
        return tab == 0 || isTierTab() && menu.isMaxed(Oad2Tier.values()[tab - 1]) && !REVIEWING.contains(Oad2Tier.values()[tab - 1]);
    }

    private boolean showsLoreButton() {
        return isTierTab() && menu.isMaxed(Oad2Tier.values()[tab - 1]) && !showingLore();
    }

    private int loreButtonWidth() {
        return font.width(Component.translatable("research.oad2.back_to_lore")) + 16;
    }

    private int loreButtonX(int left) {
        return left + VIEW_WIDTH - loreButtonWidth() - 4;
    }

    /** Empty until the tier's lore is written, so the page never shows a raw translation key. */
    private Component lore() {
        String key = "research.oad2.lore." + (tab == 0 ? "diamond" : Oad2Tier.values()[tab - 1].id());
        return Language.getInstance().has(key) ? Component.translatable(key).withStyle(style -> style.withItalic(true)) : Component.empty();
    }

    private Component masteredInfo() {
        return Component.translatable("research.oad2.mastered_info", name(tabIcon(tab)));
    }

    private int loreButtonY() {
        return HEADER_HEIGHT + 14 + wrappedHeight(lore()) + 8 + wrappedHeight(masteredInfo()) + 8;
    }

    private int paneHeight() {
        if (tab == SINGULARITY_TAB) {
            return HEADER_HEIGHT + SINGULARITY_INTRO_HEIGHT + singularityRows().size() * SINGULARITY_ROW_HEIGHT;
        }
        if (tab == STATS_TAB) {
            return statsHeight();
        }
        if (showingLore()) {
            return tab == 0 ? loreButtonY() - 8 : loreButtonY() + UPGRADE_BUTTON_HEIGHT + 4;
        }
        PaneEntry last = paneLayout().getLast();
        return last.y() + last.height() + 4;
    }

    private int wrappedHeight(Component text) {
        return font.split(text, VIEW_WIDTH - 8).size() * font.lineHeight;
    }

    // Input

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int mouseX = (int) event.x();
        int mouseY = (int) event.y();
        draggingView = isInside(mouseX, mouseY, leftPos + VIEW_X, topPos + VIEW_Y, VIEW_WIDTH, VIEW_HEIGHT);

        if (isInside(mouseX, mouseY, helpX(), topPos + 4, HELP_SIZE, HELP_SIZE)) {
            tutorialPage = 0;
            return true;
        }
        List<Integer> tabs = tabs();
        for (int i = 0; i < tabs.size(); i++) {
            if (tabs.get(i) != TEASER_TAB && isInside(mouseX, mouseY, tabX(i), topPos - TAB_HEIGHT, TAB_WIDTH, TAB_HEIGHT)) {
                openTab(tabs.get(i));
                return true;
            }
        }
        if (tutorialPage >= 0) {
            if (isInside(mouseX, mouseY, leftPos + VIEW_X + 4, tutorialButtonY(), UPGRADE_BUTTON_WIDTH, UPGRADE_BUTTON_HEIGHT)) {
                tutorialPage--;
                return true;
            }
            if (isInside(mouseX, mouseY, tutorialNextX(), tutorialButtonY(), UPGRADE_BUTTON_WIDTH, UPGRADE_BUTTON_HEIGHT)) {
                tutorialPage = tutorialPage == TUTORIAL.size() - 1 ? -1 : tutorialPage + 1;
                return true;
            }
            return super.mouseClicked(event, doubleClick);
        }

        if (tab == -1 && isInside(mouseX, mouseY, leftPos + VIEW_X, topPos + VIEW_Y, VIEW_WIDTH, VIEW_HEIGHT)) {
            int top = topPos + VIEW_Y;
            for (Element element : overview()) {
                int x = leftPos + VIEW_X + element.x() - scroll;
                if (element.discoverButton()) {
                    int id = ResearchTableMenu.discoverButton(element.tier());
                    if (isInside(mouseX, mouseY, x, top + (VIEW_HEIGHT - BUTTON_HEIGHT) / 2, BUTTON_WIDTH, BUTTON_HEIGHT)
                            && menu.clickMenuButton(minecraft.player, id)) {
                        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
                        return true;
                    }
                } else if (isInside(mouseX, mouseY, x, top, CARD_WIDTH, VIEW_HEIGHT)) {
                    openTab(element.tier() == null ? 0 : element.tier().ordinal() + 1);
                    return true;
                }
            }
        }
        if (tab == SINGULARITY_TAB && isInside(mouseX, mouseY, leftPos + VIEW_X, topPos + VIEW_Y, VIEW_WIDTH, VIEW_HEIGHT)) {
            int y = topPos + VIEW_Y - scroll + HEADER_HEIGHT + SINGULARITY_INTRO_HEIGHT;
            int buttonX = leftPos + VIEW_X + VIEW_WIDTH - CONSUME_BUTTON_SIZE - 4;
            for (Oad2Tier tier : singularityRows()) {
                int button = ResearchTableMenu.consumeButton(tier);
                int buttonY = y + (SINGULARITY_ROW_HEIGHT - 2 - CONSUME_BUTTON_SIZE) / 2;
                if (isInside(mouseX, mouseY, buttonX, buttonY, CONSUME_BUTTON_SIZE, CONSUME_BUTTON_SIZE) && click(button)) {
                    consuming = button;
                    consumeTicks = 0;
                    return true;
                }
                y += SINGULARITY_ROW_HEIGHT;
            }
        }
        if (isTierTab() && showingLore() && isInside(mouseX, mouseY, leftPos + VIEW_X, topPos + VIEW_Y, VIEW_WIDTH, VIEW_HEIGHT)
                && isInside(mouseX, mouseY, leftPos + VIEW_X + 4, topPos + VIEW_Y - scroll + loreButtonY(), REVIEW_BUTTON_WIDTH, UPGRADE_BUTTON_HEIGHT)) {
            REVIEWING.add(Oad2Tier.values()[tab - 1]);
            scroll = 0;
            return true;
        }
        if (showsLoreButton() && isInside(mouseX, mouseY, leftPos + VIEW_X, topPos + VIEW_Y, VIEW_WIDTH, VIEW_HEIGHT)
                && isInside(mouseX, mouseY, loreButtonX(leftPos + VIEW_X), topPos + VIEW_Y - scroll + 4, loreButtonWidth(), UPGRADE_BUTTON_HEIGHT)) {
            REVIEWING.remove(Oad2Tier.values()[tab - 1]);
            scroll = 0;
            return true;
        }
        if (isTierTab() && !showingLore() && isInside(mouseX, mouseY, leftPos + VIEW_X, topPos + VIEW_Y, VIEW_WIDTH, VIEW_HEIGHT)) {
            Oad2Tier tier = Oad2Tier.values()[tab - 1];
            int buttonX = leftPos + VIEW_X + VIEW_WIDTH - UPGRADE_BUTTON_WIDTH - 4;
            int top = topPos + VIEW_Y - scroll;
            for (PaneEntry entry : paneLayout()) {
                int y = top + entry.y();
                if (entry.kind() == Kind.UPGRADE) {
                    int buttonY = upgradeButtonY(y, entry.height());
                    if (press(mouseX, mouseY, buttonX, buttonY, ResearchTableMenu.upgradeButton(tier, entry.upgrade()))) {
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        double amount = tab == -1 && horizontal != 0 ? horizontal : vertical;
        scrollBy((int) (-amount * 24));
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (!draggingView) {
            return super.mouseDragged(event, dragX, dragY);
        }
        scrollBy((int) -(tab == -1 ? dragX : dragY));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        draggingView = false;
        consuming = -1;
        return super.mouseReleased(event);
    }

    /** Jumps to the lore the moment the last upgrade is bought. */
    @Override
    protected void containerTick() {
        super.containerTick();
        boolean maxed = isTierTab() && menu.isMaxed(Oad2Tier.values()[tab - 1]);
        if (maxed && !wasMaxed && !REVIEWING.contains(Oad2Tier.values()[tab - 1])) {
            scroll = 0;
        }
        wasMaxed = maxed;
        if (consuming != -1) {
            consumeTicks++;
            for (int i = 0; i < consumeRate(consumeTicks) && consuming != -1; i++) {
                if (!click(consuming)) {
                    consuming = -1;
                }
            }
        }
    }

    /** Consumes per tick while held: a short pause, a slow trickle, then up to 8 a tick by about two seconds in. */
    private static int consumeRate(int ticks) {
        if (ticks < 6) {
            return 0;
        }
        if (ticks < 16) {
            return ticks % 3 == 0 ? 1 : 0;
        }
        return Math.min(1 + (ticks - 16) / 4, 8);
    }

    private boolean press(int mouseX, int mouseY, int x, int y, int id) {
        return isInside(mouseX, mouseY, x, y, UPGRADE_BUTTON_WIDTH, UPGRADE_BUTTON_HEIGHT) && click(id);
    }

    private boolean click(int id) {
        if (menu.clickMenuButton(minecraft.player, id)) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
            return true;
        }
        return false;
    }

    private void scrollBy(int amount) {
        scroll = Mth.clamp(scroll + amount, 0, maxScroll());
    }

    private int maxScroll() {
        if (tab != -1) {
            return Math.max(0, paneHeight() - VIEW_HEIGHT);
        }
        List<Element> elements = overview();
        Element last = elements.getLast();
        return Math.max(0, last.x() + last.width() - VIEW_WIDTH);
    }

    // Drawing helpers

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, tutorialPage >= 0 ? Component.translatable("research.oad2.tutorial") : tabName(tab), titleLabelX, titleLabelY, TEXT, false);
    }

    private void extractScrollbar(GuiGraphicsExtractor graphics, int x, int y, int length, int maxScroll, boolean horizontal) {
        if (maxScroll == 0) {
            return;
        }
        int thumb = length * length / (length + maxScroll);
        int offset = (length - thumb) * scroll / maxScroll;
        if (horizontal) {
            graphics.fill(x, y, x + length, y + SCROLLBAR - 1, LOCKED);
            graphics.fill(x + offset, y, x + offset + thumb, y + SCROLLBAR - 1, PANEL_BORDER);
        } else {
            graphics.fill(x, y, x + SCROLLBAR - 1, y + length, LOCKED);
            graphics.fill(x, y + offset, x + SCROLLBAR - 1, y + offset + thumb, PANEL_BORDER);
        }
    }

    private static boolean isInside(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    private static int opaque(int rgb) {
        return 0xFF000000 | rgb;
    }

    private static int dim(int argb, int divisor) {
        int r = (argb >> 16 & 0xFF) / divisor;
        int g = (argb >> 8 & 0xFF) / divisor;
        int b = (argb & 0xFF) / divisor;
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    /** The buy button sits under the pips, at the bottom of the row. */
    private static int upgradeButtonY(int y, int height) {
        return y + height - UPGRADE_BUTTON_HEIGHT - 3;
    }

    private static void extractSmallItem(GuiGraphicsExtractor graphics, Item item, int x, int y) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(GEAR_ICON_SCALE, GEAR_ICON_SCALE);
        graphics.item(new ItemStack(item), 0, 0);
        graphics.pose().popMatrix();
    }

    private static Component name(Item item) {
        return Component.translatable(item.getDescriptionId());
    }
}
