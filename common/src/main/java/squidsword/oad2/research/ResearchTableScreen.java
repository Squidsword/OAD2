package squidsword.oad2.research;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import squidsword.oad2.config.Oad2Config;
import squidsword.oad2.Constants;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.ChatFormatting;

/** The Research Table: tabs along the top, the overview's ore chain, and a scrolling view for the open tab's pane. */
public class ResearchTableScreen extends AbstractContainerScreen<ResearchTableMenu> {

    private static final int VIEW_X = 8;
    private static final int VIEW_Y = 18;
    static final int VIEW_WIDTH = 300;
    static final int VIEW_HEIGHT = 132;
    /** Icon, name and status stacked on an overview card. */
    private static final int CARD_CONTENT_HEIGHT = 43;
    private static final int CARD_WIDTH = 96;
    static final int BUTTON_WIDTH = 84;
    static final int BUTTON_HEIGHT = 40;
    private static final int CHEVRON_WIDTH = 16;
    private static final int TAB_WIDTH = 26;
    private static final int TAB_HEIGHT = 22;
    static final int HEADER_HEIGHT = 30;
    private static final int SCROLLBAR = 3;
    static final Identifier SINGULARITY_ICON = Constants.id("icon/singularity");

    private ResearchTab tab = ResearchTab.OVERVIEW;
    private int scroll;
    private boolean draggingView;
    private boolean wasMaxed;
    /** The stat line under the mouse this frame, shown as a tally tooltip. */
    private StatTally hoveredTally;
    private Identifier hoveredTallyStyle;
    private final ResearchTierPane tierPane = new ResearchTierPane(this);
    private final ResearchSingularityPane singularityPane = new ResearchSingularityPane(this);
    private final ResearchStatsPane statsPane = new ResearchStatsPane(this);
    private final ResearchQuickstartPane quickstartPane = new ResearchQuickstartPane(this);
    private final ResearchTeaserPane teaserPane = new ResearchTeaserPane(this);
    private final ResearchTutorial tutorial = new ResearchTutorial(this, tierPane);

    /** What a click does inside an area drawn this frame. */
    private record Hotspot(ScreenRectangle area, Runnable action) {
    }

    private final List<Hotspot> hotspots = new ArrayList<>();

    record Element(Oad2Tier tier, boolean discoverButton, int x, int width) {
    }

    public ResearchTableScreen(ResearchTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, VIEW_WIDTH + 2 * VIEW_X + SCROLLBAR + 3, VIEW_Y + VIEW_HEIGHT + 14);
        tutorial.welcome();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (tutorial.isShowing()) {
            mouseX = -1;
            mouseY = -1;
        }
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        hoveredTally = null;
        tutorial.clearHoveredGuide();
        hotspots.clear();
        extractTabs(graphics, mouseX, mouseY);
        graphics.fill(leftPos - 1, topPos - 1, leftPos + imageWidth + 1, topPos + imageHeight + 1, ResearchWidgets.PANEL_BORDER);
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, ResearchWidgets.PANEL);
        extractSelectedTab(graphics);

        int viewLeft = leftPos + VIEW_X;
        int viewTop = topPos + VIEW_Y;
        if (tab == ResearchTab.OVERVIEW) {
            extractHelpButton(graphics, mouseX, mouseY);
        } else if (tab == ResearchTab.QUICKSTART) {
            extractCloseButton(graphics, mouseX, mouseY);
        }
        graphics.enableScissor(viewLeft, viewTop, viewLeft + VIEW_WIDTH, viewTop + VIEW_HEIGHT);
        if (tab == ResearchTab.OVERVIEW) {
            extractOverview(graphics, viewLeft, viewTop, mouseX, mouseY);
        } else {
            extractPane(graphics, viewLeft, viewTop - scroll, mouseX, mouseY);
        }
        graphics.disableScissor();

        if (tab == ResearchTab.OVERVIEW) {
            extractScrollbar(graphics, viewLeft, viewTop + VIEW_HEIGHT + 6, VIEW_WIDTH, maxScroll(), true);
        } else {
            extractScrollbar(graphics, viewLeft + VIEW_WIDTH + 3, viewTop, VIEW_HEIGHT, maxScroll(), false);
        }
    }

    // Tabs

    private List<ResearchTab> tabs() {
        List<ResearchTab> tabs = new ArrayList<>(List.of(ResearchTab.OVERVIEW, ResearchTab.DIAMOND));
        for (Oad2Tier tier : Oad2Tier.values()) {
            if (research().isDiscovered(tier)) {
                tabs.add(new ResearchTab.Ore(tier));
            }
        }
        if (teaserTier() != null) {
            tabs.add(ResearchTab.TEASER);
        }
        if (research().isSingularityOpen()) {
            tabs.add(ResearchTab.SINGULARITY);
        }
        tabs.add(ResearchTab.STATS);
        return tabs;
    }

    /** The tier after the highest discovered one, or null once every tier is discovered. */
    Oad2Tier teaserTier() {
        Oad2Tier[] tiers = Oad2Tier.values();
        int next = 0;
        for (Oad2Tier tier : tiers) {
            if (research().isDiscovered(tier)) {
                next = tier.ordinal() + 1;
            }
        }
        return next < tiers.length ? tiers[next] : null;
    }

    /** The tier whose tab is open, or null on any other tab, Diamond's included. */
    Oad2Tier openTier() {
        return tab instanceof ResearchTab.Ore(Oad2Tier tier) ? tier : null;
    }

    private boolean isTierTab() {
        return openTier() != null;
    }

    private void extractTabs(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        List<ResearchTab> tabs = tabs();
        for (int i = 0; i < tabs.size(); i++) {
            int x = tabX(i);
            int y = topPos - TAB_HEIGHT + 2;
            boolean hovered = ResearchWidgets.isInside(mouseX, mouseY, x, y, TAB_WIDTH, TAB_HEIGHT - 2);
            graphics.fill(x, y, x + TAB_WIDTH, y + TAB_HEIGHT, ResearchWidgets.PANEL_BORDER);
            graphics.fill(x + 1, y + 1, x + TAB_WIDTH - 1, y + TAB_HEIGHT, hovered ? ResearchWidgets.CARD_HOVER : ResearchWidgets.LOCKED);
            extractTabIcon(graphics, tabs.get(i), x + 5, y + 3);
            if (hovered && tabs.get(i) == ResearchTab.TEASER) {
                graphics.setTooltipForNextFrame(font, teaserLines(), Optional.empty(), mouseX, mouseY, teaserTier().tooltipStyle());
            } else if (hovered) {
                graphics.setTooltipForNextFrame(font, tabName(tabs.get(i)), mouseX, mouseY);
            }
            ResearchTab target = tabs.get(i);
            hotspot(new ScreenRectangle(x, topPos - TAB_HEIGHT, TAB_WIDTH, TAB_HEIGHT), () -> openTab(target));
        }
    }

    /** The guide shows under the Discover tab it opened from. */
    private void extractSelectedTab(GuiGraphicsExtractor graphics) {
        ResearchTab selected = tab == ResearchTab.QUICKSTART ? ResearchTab.OVERVIEW : tab;
        int i = tabs().indexOf(selected);
        int x = tabX(i);
        int y = topPos - TAB_HEIGHT;
        graphics.fill(x, y, x + TAB_WIDTH, topPos, ResearchWidgets.PANEL_BORDER);
        graphics.fill(x + 1, y + 1, x + TAB_WIDTH - 1, topPos + 1, ResearchWidgets.PANEL);
        extractTabIcon(graphics, selected, x + 5, y + 3);
    }

    private void extractTabIcon(GuiGraphicsExtractor graphics, ResearchTab tab, int x, int y) {
        if (tab == ResearchTab.TEASER) {
            graphics.centeredText(font, Component.literal("?"), x + 8, y + 4, ResearchWidgets.opaque(teaserTier().nameColor()));
        } else if (tab == ResearchTab.SINGULARITY) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SINGULARITY_ICON, x, y, 16, 16);
        } else {
            graphics.item(new ItemStack(tabIcon(tab)), x, y);
        }
    }

    private int tabX(int index) {
        return leftPos + 4 + index * (TAB_WIDTH + 2);
    }

    static Item tabIcon(ResearchTab tab) {
        return switch (tab) {
            case ResearchTab.Page page -> page == ResearchTab.STATS ? Items.WRITABLE_BOOK : Oad2Items.RESEARCH_TABLE;
            case ResearchTab.Ore(Oad2Tier tier) -> tier == null ? Items.DIAMOND : Oad2Items.MATERIALS.get(tier);
        };
    }

    Component tabName(ResearchTab tab) {
        if (tab == ResearchTab.TEASER) {
            Oad2Tier teaser = teaserTier();
            return research().isUnlockable(teaser)
                    ? Component.translatable("research.oad2.unlock_ore")
                    : Component.translatable("research.oad2.master_first", previousName(teaser));
        }
        if (tab == ResearchTab.SINGULARITY) {
            return Component.translatable("research.oad2.singularity");
        }
        if (tab == ResearchTab.STATS) {
            return Component.translatable("research.oad2.stats");
        }
        if (tab == ResearchTab.QUICKSTART) {
            return Component.translatable("research.oad2.quickstart");
        }
        return tab == ResearchTab.OVERVIEW ? Component.translatable("research.oad2.overview") : ResearchWidgets.name(tabIcon(tab));
    }

    /** The teaser tab's name, then a sneak peek at two of the next ore's Signatures in its color. */
    private List<Component> teaserLines() {
        Oad2Tier teaser = teaserTier();
        List<Component> lines = new ArrayList<>(List.of(tabName(ResearchTab.TEASER)));
        for (ResearchUpgrade upgrade : ResearchUpgrade.TEASERS.get(teaser)) {
            if (upgrade.enabled()) {
                lines.add(Component.literal("\u2726 ").append(upgrade.teaser()).withColor(teaser.researchColor()));
            }
        }
        return lines;
    }

    /** The ore you master to unveil this one, in its own color. */
    private static Component previousName(Oad2Tier tier) {
        MutableComponent name = ResearchWidgets.name(Oad2Items.previousMaterial(tier)).copy();
        return tier.previous().map(previous -> name.withColor(previous.nameColor())).orElseGet(() -> name.withStyle(ChatFormatting.AQUA));
    }

    void openTab(ResearchTab newTab) {
        tab = newTab;
        scroll = 0;
    }

    ScreenRectangle tabArea(ResearchTab tab) {
        return new ScreenRectangle(tabX(tabs().indexOf(tab)), topPos - TAB_HEIGHT, TAB_WIDTH, TAB_HEIGHT);
    }

    /** A plain "?" at the right of the title row, which opens the Quickstart Guide. */
    private void extractHelpButton(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        ScreenRectangle help = helpArea();
        boolean hovered = help.containsPoint(mouseX, mouseY);
        ResearchWidgets.extractQuestion(graphics, font, help, hovered);
        if (hovered) {
            graphics.setTooltipForNextFrame(font, Component.translatable("research.oad2.quickstart"), mouseX, mouseY);
        }
        hotspot(help, () -> openTab(ResearchTab.QUICKSTART));
    }

    ScreenRectangle helpArea() {
        return ResearchWidgets.questionArea(font, leftPos + VIEW_X + VIEW_WIDTH - font.width("?") - 2, topPos + titleLabelY - 2);
    }

    /** Where the "?" was, a Close back to the Discover tab. */
    private void extractCloseButton(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        Component close = Component.translatable("research.oad2.guide.close");
        int x = leftPos + VIEW_X + VIEW_WIDTH - font.width(close);
        ScreenRectangle area = new ScreenRectangle(x - 2, topPos + titleLabelY - 2, font.width(close) + 4, font.lineHeight + 3);
        graphics.text(font, close, x, topPos + titleLabelY, area.containsPoint(mouseX, mouseY) ? 0xFFFFFFFF : ResearchWidgets.DIAMOND, false);
        hotspot(area, () -> openTab(ResearchTab.OVERVIEW));
    }

    // Overview: Diamond > tier > ... > Discover next

    List<Element> overview() {
        List<Element> elements = new ArrayList<>();
        int x = 0;
        elements.add(new Element(null, false, x, CARD_WIDTH));
        x += CARD_WIDTH + CHEVRON_WIDTH;
        for (Oad2Tier tier : Oad2Tier.values()) {
            if (!research().isDiscovered(tier)) {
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
                graphics.centeredText(font, Component.literal("›"), x - CHEVRON_WIDTH / 2, top + VIEW_HEIGHT / 2 - 4, ResearchWidgets.TEXT_DIM);
            }
            if (element.discoverButton()) {
                int buttonY = top + (VIEW_HEIGHT - BUTTON_HEIGHT) / 2;
                extractDiscoverButton(graphics, element.tier(), x, buttonY, mouseX, mouseY);
                viewHotspot(new ScreenRectangle(x, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT), () -> click(ResearchTableMenu.discoverButton(element.tier())));
            } else {
                extractCard(graphics, element.tier(), x, top, ResearchWidgets.isInside(mouseX, mouseY, x, top, CARD_WIDTH, VIEW_HEIGHT));
                viewHotspot(new ScreenRectangle(x, top, CARD_WIDTH, VIEW_HEIGHT), () -> openTab(new ResearchTab.Ore(element.tier())));
            }
        }
    }

    private void extractCard(GuiGraphicsExtractor graphics, Oad2Tier tier, int x, int y, boolean hovered) {
        graphics.fill(x, y, x + CARD_WIDTH, y + VIEW_HEIGHT, hovered ? ResearchWidgets.CARD_HOVER : ResearchWidgets.CARD);
        Item icon = tier == null ? Items.DIAMOND : Oad2Items.MATERIALS.get(tier);
        int color = tier == null ? ResearchWidgets.DIAMOND : ResearchWidgets.opaque(tier.nameColor());
        int top = y + (VIEW_HEIGHT - CARD_CONTENT_HEIGHT) / 2;
        graphics.item(new ItemStack(icon), x + CARD_WIDTH / 2 - 8, top);
        graphics.centeredText(font, ResearchWidgets.name(icon), x + CARD_WIDTH / 2, top + 22, color);
        boolean mastered = tier == null || research().isMaxed(tier);
        Component status = mastered
                ? Component.translatable("research.oad2.mastered")
                : Component.translatable("research.oad2.progress", progress(tier), totalLevels(tier));
        graphics.centeredText(font, status, x + CARD_WIDTH / 2, top + 36, mastered ? ResearchWidgets.MASTERED : ResearchWidgets.TEXT_DIM);
    }

    private int progress(Oad2Tier tier) {
        int total = 0;
        for (ResearchUpgrade upgrade : ResearchUpgrade.values()) {
            total += research().level(tier, upgrade);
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
        boolean enabled = ResearchTableMenu.canDiscover(tier, minecraft.player);
        boolean hovered = enabled && ResearchWidgets.isInside(mouseX, mouseY, x, y, BUTTON_WIDTH, BUTTON_HEIGHT);
        int color = ResearchWidgets.opaque(tier.nameColor());
        ResearchWidgets.extractButtonFrame(graphics, x, y, BUTTON_WIDTH, BUTTON_HEIGHT, color, enabled, hovered ? 2 : 3);
        int textColor = enabled ? 0xFFFFFFFF : ResearchWidgets.TEXT_DIM;
        // Glyphs are 7px tall. Two lines sit 11px apart, so the pair is 18px tall.
        if (research().isUnlockable(tier)) {
            int top = y + (BUTTON_HEIGHT - 18) / 2;
            graphics.centeredText(font, Component.translatable("research.oad2.discover"), x + BUTTON_WIDTH / 2, top, textColor);
            graphics.centeredText(font, ResearchWidgets.name(Oad2Items.MATERIALS.get(tier)), x + BUTTON_WIDTH / 2, top + 11, enabled ? color : ResearchWidgets.TEXT_DIM);
        } else {
            graphics.centeredText(font, Component.literal("???"), x + BUTTON_WIDTH / 2, y + (BUTTON_HEIGHT - 7) / 2, ResearchWidgets.TEXT_DIM);
        }

        if (!research().isUnlockable(tier)) {
            if (ResearchWidgets.isInside(mouseX, mouseY, x, y, BUTTON_WIDTH, BUTTON_HEIGHT)) {
                graphics.setTooltipForNextFrame(font, Component.translatable("research.oad2.master_first", previousName(tier)), mouseX, mouseY);
            }
            return;
        }
        Item cost = Oad2Items.previousMaterial(tier);
        graphics.item(new ItemStack(cost), x + BUTTON_WIDTH / 2 - 14, y + BUTTON_HEIGHT + 4);
        graphics.text(font, String.valueOf(Oad2Config.DISCOVER_PRICE.get()), x + BUTTON_WIDTH / 2 + 4, y + BUTTON_HEIGHT + 8, textColor);
    }

    // Panes

    private void extractPane(GuiGraphicsExtractor graphics, int left, int top, int mouseX, int mouseY) {
        if (tab == ResearchTab.SINGULARITY) {
            singularityPane.extract(graphics, left, top, mouseX, mouseY);
        } else if (tab == ResearchTab.STATS) {
            statsPane.extract(graphics, left, top, mouseX, mouseY);
        } else if (tab == ResearchTab.QUICKSTART) {
            quickstartPane.extract(graphics, left, top);
        } else if (tab == ResearchTab.TEASER) {
            teaserPane.extract(graphics, teaserTier(), left, top);
        } else {
            tierPane.extract(graphics, openTier(), left, top, mouseX, mouseY);
        }
    }

    private int paneHeight() {
        if (tab == ResearchTab.SINGULARITY) {
            return singularityPane.height();
        }
        if (tab == ResearchTab.STATS) {
            return statsPane.height();
        }
        if (tab == ResearchTab.QUICKSTART) {
            return quickstartPane.height();
        }
        if (tab == ResearchTab.TEASER) {
            return teaserPane.height(teaserTier());
        }
        return tierPane.height(openTier());
    }

    void hoverTally(StatTally tally, Identifier style) {
        hoveredTally = tally;
        hoveredTallyStyle = style;
    }

    void hoverGuide(String key) {
        tutorial.hoverGuide(key);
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

    // Input

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (tutorial.mouseClicked()) {
            return true;
        }
        int mouseX = (int) event.x();
        int mouseY = (int) event.y();
        draggingView = inView(mouseX, mouseY);
        for (Hotspot hotspot : hotspots) {
            if (hotspot.area().containsPoint(mouseX, mouseY)) {
                hotspot.action().run();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (tutorial.isShowing()) {
            return true;
        }
        double amount = tab == ResearchTab.OVERVIEW && horizontal != 0 ? horizontal : vertical;
        scrollBy((int) (-amount * 24));
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (!draggingView) {
            return super.mouseDragged(event, dragX, dragY);
        }
        scrollBy((int) -(tab == ResearchTab.OVERVIEW ? dragX : dragY));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        draggingView = false;
        singularityPane.release();
        return super.mouseReleased(event);
    }

    /** Jumps to the lore the moment the last upgrade is bought. */
    @Override
    protected void containerTick() {
        super.containerTick();
        tutorial.tick();
        boolean maxed = isTierTab() && research().isMaxed(openTier());
        if (maxed && !wasMaxed && !ResearchTierPane.isReviewing(openTier())) {
            scroll = 0;
        }
        wasMaxed = maxed;
        singularityPane.tick();
    }

    boolean click(int id) {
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
        if (tab != ResearchTab.OVERVIEW) {
            return Math.max(0, paneHeight() - VIEW_HEIGHT);
        }
        List<Element> elements = overview();
        Element last = elements.getLast();
        return Math.max(0, last.x() + last.width() - VIEW_WIDTH);
    }

    int scroll() {
        return scroll;
    }

    void scrollToTop() {
        scroll = 0;
    }

    void scrollToEnd() {
        scroll = maxScroll();
    }

    // Drawing helpers

    /** While a tutorial step or guide shows, nothing under it reacts to the mouse, and it draws above everything. */
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (!tutorial.isShowing()) {
            super.extractRenderState(graphics, mouseX, mouseY, partialTick);
            return;
        }
        super.extractRenderState(graphics, -1, -1, partialTick);
        graphics.nextStratum();
        tutorial.extract(graphics, mouseX, mouseY);
    }

    /** The teaser's page has no title. How to reach the ore is in its tab's tooltip. */
    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (tab != ResearchTab.TEASER) {
            graphics.text(font, tabName(tab), titleLabelX, titleLabelY, ResearchWidgets.TEXT, false);
        }
    }

    private void extractScrollbar(GuiGraphicsExtractor graphics, int x, int y, int length, int maxScroll, boolean horizontal) {
        if (maxScroll == 0) {
            return;
        }
        int thumb = length * length / (length + maxScroll);
        int offset = (length - thumb) * scroll / maxScroll;
        if (horizontal) {
            graphics.fill(x, y, x + length, y + SCROLLBAR - 1, ResearchWidgets.LOCKED);
            graphics.fill(x + offset, y, x + offset + thumb, y + SCROLLBAR - 1, ResearchWidgets.PANEL_BORDER);
        } else {
            graphics.fill(x, y, x + SCROLLBAR - 1, y + length, ResearchWidgets.LOCKED);
            graphics.fill(x, y + offset, x + SCROLLBAR - 1, y + offset + thumb, ResearchWidgets.PANEL_BORDER);
        }
    }

    Minecraft minecraft() {
        return minecraft;
    }

    Font font() {
        return font;
    }

    ScreenRectangle window() {
        return new ScreenRectangle(leftPos, topPos, imageWidth, imageHeight);
    }

    ScreenRectangle view() {
        return new ScreenRectangle(leftPos + VIEW_X, topPos + VIEW_Y, VIEW_WIDTH, VIEW_HEIGHT);
    }

    boolean inView(int mouseX, int mouseY) {
        return view().containsPoint(mouseX, mouseY);
    }

    private void hotspot(ScreenRectangle area, Runnable action) {
        hotspots.add(new Hotspot(area, action));
    }

    /** Only the part inside the view takes clicks, since the rest is scrolled out of sight. */
    void viewHotspot(ScreenRectangle area, Runnable action) {
        ScreenRectangle shown = area.intersection(view());
        if (shown != null) {
            hotspot(shown, action);
        }
    }

    ResearchData research() {
        return Services.PLATFORM.getResearch(minecraft.player);
    }
}
