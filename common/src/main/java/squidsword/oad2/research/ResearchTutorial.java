package squidsword.oad2.research;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import squidsword.oad2.config.Oad2Config;
import squidsword.oad2.Oad1Import;
import squidsword.oad2.Oad2Chat;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.registry.Oad2Items;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Supplier;

/** Tutorials that spotlight parts of the Research Table, and the full-page guides. Either one takes every click while it shows. */
final class ResearchTutorial {

    /** Dims everything around a tutorial step's spotlights. */
    private static final int SPOTLIGHT_DIM = 0xB00B080E;
    private static final int CALLOUT_GAP = 4;

    private final ResearchTableScreen screen;
    private final ResearchTierPane tierPane;
    private final Font font;
    /** The explainer open over the screen, as a lang key prefix, and the one under the mouse. */
    private String guide;
    private String hoveredGuide;
    /** The tutorial being shown, and its current step. Done once the step runs past the end. */
    private List<Step> steps = List.of();
    private int step;
    private boolean backHovered;
    /** Tiers whose discovery notice already showed this session, so a slow server sync can't repeat it. */
    private final Set<Oad2Tier> announcedThisSession = EnumSet.noneOf(Oad2Tier.class);
    private boolean masteryTutorialShown;

    /** A tutorial step: the tab it shows, the spotlights cut out of the dim, and the callout's text, with an optional dim footnote and pictures. */
    private record Step(ResearchTab tab, Supplier<List<ScreenRectangle>> holes, Component text, Component note, List<ResearchPicture> pictures) {
        Step(ResearchTab tab, Supplier<List<ScreenRectangle>> holes, Component text, Component note) {
            this(tab, holes, text, note, List.of());
        }

        Step(ResearchTab tab, Supplier<List<ScreenRectangle>> holes, Component text) {
            this(tab, holes, text, null);
        }
    }

    ResearchTutorial(ResearchTableScreen screen, ResearchTierPane tierPane) {
        this.screen = screen;
        this.tierPane = tierPane;
        this.font = screen.font();
    }

    /** The welcome opens by itself the first time the table does. */
    void welcome() {
        if (!screen.research().hasSeen(ResearchTableMenu.WELCOME_TUTORIAL)) {
            startTutorial(firstOpenTutorial());
            screen.click(ResearchTableMenu.seenButton(ResearchTableMenu.WELCOME_TUTORIAL));
        }
    }

    /** Each discovered tier gets its notice once, the first with its Discovery cards, then the first mastery. */
    void tick() {
        Oad2Tier first = Oad2Tier.values()[0];
        for (Oad2Tier tier : Oad2Tier.values()) {
            if (currentStep() == null && !announcedThisSession.contains(tier) && screen.research().isDiscovered(tier) && !screen.research().isMaxed(tier)
                    && !screen.research().hasSeen(ResearchTableMenu.discoveredTutorial(tier))) {
                announcedThisSession.add(tier);
                startTutorial(tier == first ? discoveryTutorial(tier) : discoveryTutorial(tier).subList(0, 1));
                screen.click(ResearchTableMenu.seenButton(ResearchTableMenu.discoveredTutorial(tier)));
            }
        }
        if (currentStep() == null && !masteryTutorialShown && screen.research().isDiscovered(first) && screen.research().isMaxed(first)
                && !screen.research().hasSeen(ResearchTableMenu.MASTERY_TUTORIAL)) {
            masteryTutorialShown = true;
            startTutorial(masteryTutorial(first));
            screen.click(ResearchTableMenu.seenButton(ResearchTableMenu.MASTERY_TUTORIAL));
        }
    }

    boolean isShowing() {
        return currentStep() != null || guide != null;
    }

    void hoverGuide(String key) {
        hoveredGuide = key;
    }

    void clearHoveredGuide() {
        hoveredGuide = null;
    }

    /** Closes the open guide, opens the hovered one, or moves to the previous step from Back and the next step from anywhere else. */
    boolean mouseClicked() {
        if (guide != null) {
            guide = null;
            return true;
        }
        if (hoveredGuide != null) {
            guide = hoveredGuide;
            return true;
        }
        if (currentStep() != null) {
            if (backHovered) {
                step--;
                showStep();
            } else {
                nextStep();
            }
            return true;
        }
        return false;
    }

    void extract(GuiGraphics graphics, int mouseX, int mouseY) {
        if (guide != null) {
            extractGuide(graphics, mouseX, mouseY);
        } else {
            extractTutorial(graphics, currentStep(), mouseX, mouseY);
        }
    }

    private List<Step> firstOpenTutorial() {
        Component key = KeyMapping.createNameSupplier(ResearchKey.NAME).get();
        Step welcome = new Step(ResearchTab.OVERVIEW, this::viewSpotlight, Component.translatable("research.oad2.tutorial.welcome", Oad2Chat.name()));
        Step quickstart = new Step(ResearchTab.OVERVIEW, this::helpSpotlight, Component.translatable("research.oad2.tutorial.quickstart"));
        if (screen.research().hasSeen(Oad1Import.IMPORTED)) {
            Oad2Tier next = Arrays.stream(Oad2Tier.values()).filter(screen.research()::isUnlockable).findFirst().orElseThrow();
            return List.of(welcome, new Step(ResearchTab.OVERVIEW, this::discoverSpotlights, Component.translatable("research.oad2.tutorial.imported"),
                    Component.translatable("research.oad2.tutorial.hotkey", key), List.of(ResearchPicture.row(
                    ResearchPicture.slot(Oad2Items.previousMaterial(next), Oad2Config.DISCOVER_PRICE.get()), ResearchPicture.ARROW,
                    ResearchPicture.slot(Oad2Items.MATERIALS.get(next), 1)))), quickstart);
        }
        return List.of(
                welcome,
                new Step(ResearchTab.OVERVIEW, this::discoverSpotlights, Component.translatable("research.oad2.tutorial.discover"),
                        Component.translatable("research.oad2.tutorial.hotkey", key), List.of(ResearchPicture.row(
                        ResearchPicture.slot(Items.DIAMOND, Oad2Config.DISCOVER_PRICE.get()), ResearchPicture.ARROW,
                        ResearchPicture.slot(Oad2Items.MATERIALS.get(Oad2Tier.values()[0]), 1)))),
                quickstart);
    }

    private List<ScreenRectangle> viewSpotlight() {
        ScreenRectangle view = screen.view();
        return List.of(spotlight(view.left(), view.top(), view.width(), view.height()));
    }

    /** The overview's tab and, while there's an ore left, its Discover button with the cost under it. */
    private List<ScreenRectangle> discoverSpotlights() {
        List<ScreenRectangle> holes = new ArrayList<>(List.of(tabSpotlight(ResearchTab.OVERVIEW)));
        ResearchTableScreen.Element last = screen.overview().getLast();
        if (last.discoverButton()) {
            ScreenRectangle view = screen.view();
            holes.add(spotlight(view.left() + last.x() - screen.scroll(), view.top() + (ResearchTableScreen.VIEW_HEIGHT - ResearchTableScreen.BUTTON_HEIGHT) / 2,
                    ResearchTableScreen.BUTTON_WIDTH, ResearchTableScreen.BUTTON_HEIGHT + (screen.research().isUnlockable(last.tier()) ? 20 : 0)));
        }
        return holes;
    }

    private List<Step> discoveryTutorial(Oad2Tier tier) {
        Component gem = ResearchWidgets.name(Oad2Items.MATERIALS.get(tier)).copy().withColor(ResearchWidgets.opaque(tier.nameColor()));
        ResearchTab tierTab = new ResearchTab.Ore(tier);
        return List.of(
                new Step(ResearchTab.OVERVIEW, () -> List.of(tabSpotlight(tierTab)), Component.translatable("research.oad2.tutorial.discovered", gem),
                        Component.translatable("research.oad2.tutorial.discovered.pickaxe", gem, ResearchWidgets.name(Oad2Items.previousPickaxe(tier)))),
                new Step(tierTab, this::discoverySpotlights, veinsStep(tier, gem)),
                new Step(tierTab, List::of, Component.translatable("research.oad2.tutorial.upgrade", ResearchWidgets.name(Oad2Items.UPGRADE_TEMPLATES.get(tier)),
                        Component.literal(gem.getString() + "s").withColor(ResearchWidgets.opaque(tier.nameColor())), gem,
                        tier.previous().map(previous -> ResearchWidgets.name(Oad2Items.MATERIALS.get(previous))).orElse(Component.literal("Netherite")),
                        ResearchWidgets.name(tier.previous().map(Oad2Items.UPGRADE_TEMPLATES::get).orElse(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE))),
                        Component.translatable("research.oad2.tutorial.upgrade.note"),
                        List.of(ResearchPicture.template(tier), ResearchPicture.smithing(tier, "pickaxe"))));
    }

    /** Ores mined before the tier unlocked already count, so a head start says how far they brought its rarity down. */
    private Component veinsStep(Oad2Tier tier, Component gem) {
        int mined = screen.research().mined(tier);
        Item material = Oad2Items.previousMaterial(tier);
        Item ore = ResearchTierPane.previousOre(tier);
        if (mined == 0) {
            return Component.translatable("research.oad2.tutorial.discovered.veins", plural(material), plural(ore));
        }
        String oreName = ResearchWidgets.name(ore).getString();
        return Component.translatable("research.oad2.tutorial.discovered.head_start", mined, mined == 1 ? oreName : oreName + "s", gem,
                ResearchTierPane.RARITY_FORMAT.format(ResearchDiscovery.rarity(mined)), ResearchWidgets.name(material),
                ResearchTierPane.RARITY_FORMAT.format(ResearchDiscovery.rarity(0)));
    }

    /** Both steps stay on the mastered tier's lore and point at tabs. */
    private List<Step> masteryTutorial(Oad2Tier tier) {
        ResearchTab tab = new ResearchTab.Ore(tier);
        return List.of(
                new Step(tab, () -> List.of(tabSpotlight(ResearchTab.OVERVIEW)), Component.translatable("research.oad2.tutorial.mastered",
                        ResearchWidgets.name(Oad2Items.MATERIALS.get(tier)).copy().withColor(ResearchWidgets.opaque(tier.nameColor())))),
                new Step(tab, () -> List.of(tabSpotlight(ResearchTab.SINGULARITY)),
                        Component.translatable("research.oad2.tutorial.singularity", plural(Oad2Items.previousMaterial(tier))),
                        Component.translatable("research.oad2.tutorial.singularity.note")));
    }

    private List<ScreenRectangle> helpSpotlight() {
        ScreenRectangle help = screen.helpArea();
        return List.of(spotlight(help.left(), help.top(), help.width(), help.height()));
    }

    private ScreenRectangle tabSpotlight(ResearchTab tab) {
        ScreenRectangle area = screen.tabArea(tab);
        return spotlight(area.left(), area.top(), area.width(), area.height());
    }

    /** The Spawn Chance and Vein Size cards on the open tier's pane. */
    private List<ScreenRectangle> discoverySpotlights() {
        List<ResearchTierPane.PaneEntry> cards = tierPane.layout(screen.openTier()).stream().filter(entry -> entry.kind() == ResearchTierPane.Kind.DISCOVERY).toList();
        ScreenRectangle view = screen.view();
        int top = view.top() - screen.scroll() + cards.getFirst().y();
        int bottom = view.top() - screen.scroll() + cards.getLast().y() + cards.getLast().height();
        return List.of(spotlight(view.left(), top, ResearchTableScreen.VIEW_WIDTH, bottom - top));
    }

    private static ScreenRectangle spotlight(int x, int y, int width, int height) {
        return new ScreenRectangle(x - 2, y - 2, width + 4, height + 4);
    }

    private Step currentStep() {
        return step < steps.size() ? steps.get(step) : null;
    }

    private void startTutorial(List<Step> tutorial) {
        steps = tutorial;
        step = 0;
        showStep();
    }

    private void nextStep() {
        step++;
        if (currentStep() != null) {
            showStep();
        }
    }

    /** The overview scrolls to its end, where the Discover button is. */
    private void showStep() {
        ResearchTab tab = currentStep().tab();
        screen.openTab(tab);
        if (tab == ResearchTab.OVERVIEW) {
            screen.scrollToEnd();
        }
    }

    /** A page over the dimmed screen with a title, wrapped paragraphs and a Close. */
    private void extractGuide(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.fill(0, 0, screen.width, screen.height, SPOTLIGHT_DIM);
        int textWidth = ResearchTableScreen.VIEW_WIDTH - 12;
        Component title = Component.translatable(guide + ".title");
        List<FormattedCharSequence> body = font.split(Component.translatable(guide + ".body"), textWidth);
        Component close = Component.translatable("research.oad2.guide.close");
        int boxHeight = 6 + font.lineHeight + 6 + body.size() * font.lineHeight + 6 + font.lineHeight + 6;
        ScreenRectangle window = screen.window();
        int left = screen.view().left();
        int top = window.top() + (window.height() - boxHeight) / 2;
        graphics.fill(left, top, left + ResearchTableScreen.VIEW_WIDTH, top + boxHeight, ResearchWidgets.PANEL_BORDER);
        graphics.fill(left + 1, top + 1, left + ResearchTableScreen.VIEW_WIDTH - 1, top + boxHeight - 1, ResearchWidgets.PANEL);
        graphics.drawString(font, title, left + 6, top + 6, ResearchWidgets.DIAMOND, false);
        for (int i = 0; i < body.size(); i++) {
            graphics.drawString(font, body.get(i), left + 6, top + 6 + font.lineHeight + 6 + i * font.lineHeight, ResearchWidgets.TEXT, false);
        }
        int closeX = left + ResearchTableScreen.VIEW_WIDTH - 6 - font.width(close);
        int closeY = top + boxHeight - 6 - font.lineHeight;
        boolean hovered = ResearchWidgets.isInside(mouseX, mouseY, closeX - 2, closeY - 2, font.width(close) + 4, font.lineHeight + 2);
        graphics.drawString(font, close, closeX, closeY, hovered ? 0xFFFFFFFF : ResearchWidgets.DIAMOND, false);
    }

    /** Dims the whole screen around the step's spotlights, outlines them, then draws the callout beside them. */
    private void extractTutorial(GuiGraphics graphics, Step current, int mouseX, int mouseY) {
        List<ScreenRectangle> holes = current.holes().get();
        fillAround(graphics, new ScreenRectangle(0, 0, screen.width, screen.height), holes, SPOTLIGHT_DIM);
        for (ScreenRectangle hole : holes) {
            graphics.renderOutline(hole.left(), hole.top(), hole.width(), hole.height(), ResearchWidgets.DIAMOND);
        }

        Component next = Component.translatable(step == steps.size() - 1 ? "research.oad2.tutorial.done" : "research.oad2.tutorial.next");
        int textWidth = ResearchTableScreen.VIEW_WIDTH - 12;
        List<ResearchPicture> pictures = current.pictures();
        int pictureWidth = ResearchWidgets.picturesWidth(font, pictures);
        int pictureHeight = ResearchWidgets.picturesHeight(pictures);
        // Pictures no taller than the text float beside it. Taller ones go below it, above the footnote.
        List<FormattedCharSequence> besideLines = font.split(current.text(), textWidth - pictureWidth - 8);
        boolean beside = !pictures.isEmpty() && besideLines.size() * font.lineHeight >= pictureHeight;
        List<FormattedCharSequence> lines = beside ? besideLines : font.split(current.text(), textWidth);
        int pictureSpace = pictures.isEmpty() || beside ? 0 : pictureHeight + 6;
        List<FormattedCharSequence> notes = current.note() == null ? List.of() : font.split(current.note(), textWidth);
        int noteGap = notes.isEmpty() ? 0 : 4;
        FormattedCharSequence last = notes.isEmpty() ? lines.getLast() : notes.getLast();
        // Back shares Next's row, so Next only joins the last line of text on the first step.
        boolean nextFits = step == 0 && (pictures.isEmpty() || !notes.isEmpty()) && font.width(last) + 8 + font.width(next) <= textWidth;
        int rows = lines.size() + notes.size() + (nextFits ? 0 : 1);
        int buttonGap = nextFits ? 0 : 3;
        ScreenRectangle box = callout(holes, rows * font.lineHeight + noteGap + pictureSpace + buttonGap + 10);
        graphics.fill(box.left(), box.top(), box.right(), box.bottom(), ResearchWidgets.PANEL_BORDER);
        graphics.fill(box.left() + 1, box.top() + 1, box.right() - 1, box.bottom() - 1, ResearchWidgets.PANEL);
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), box.left() + 6, box.top() + 6 + i * font.lineHeight, ResearchWidgets.TEXT, false);
        }
        if (beside) {
            ResearchWidgets.extractPictures(graphics, font, pictures, box.right() - 6 - pictureWidth,
                    box.top() + 6 + (lines.size() * font.lineHeight - 1 - pictureHeight) / 2);
        } else if (!pictures.isEmpty()) {
            ResearchWidgets.extractPictures(graphics, font, pictures, box.left() + (box.width() - pictureWidth) / 2, box.top() + 6 + lines.size() * font.lineHeight + 2);
        }
        for (int i = 0; i < notes.size(); i++) {
            graphics.drawString(font, notes.get(i), box.left() + 6, box.top() + 6 + noteGap + pictureSpace + (lines.size() + i) * font.lineHeight, ResearchWidgets.TEXT_DIM, false);
        }
        int nextX = box.right() - 6 - font.width(next);
        int nextY = box.top() + 6 + noteGap + pictureSpace + buttonGap + (rows - 1) * font.lineHeight;
        boolean hovered = ResearchWidgets.isInside(mouseX, mouseY, nextX - 2, nextY - 2, font.width(next) + 4, font.lineHeight + 2);
        graphics.drawString(font, next, nextX, nextY, hovered ? 0xFFFFFFFF : ResearchWidgets.DIAMOND, false);
        Component back = Component.translatable("research.oad2.tutorial.back");
        int backX = box.left() + 6;
        backHovered = step > 0 && ResearchWidgets.isInside(mouseX, mouseY, backX - 2, nextY - 2, font.width(back) + 4, font.lineHeight + 2);
        if (step > 0) {
            graphics.drawString(font, back, backX, nextY, backHovered ? 0xFFFFFFFF : ResearchWidgets.DIAMOND, false);
        }
    }

    /** As wide as the view, just below or above a spotlight, inside the window if it fits there and the screen if not. Centered when there's no spotlight. */
    private ScreenRectangle callout(List<ScreenRectangle> holes, int calloutHeight) {
        ScreenRectangle window = screen.window();
        int viewWidth = ResearchTableScreen.VIEW_WIDTH;
        for (ScreenRectangle bounds : List.of(new ScreenRectangle(window.left() + 4, window.top() + 4, window.width() - 8, window.height() - 8),
                new ScreenRectangle(4, 4, screen.width - 8, screen.height - 8))) {
            for (ScreenRectangle hole : holes) {
                int x = Mth.clamp(hole.left() + (hole.width() - viewWidth) / 2, bounds.left(), bounds.right() - viewWidth);
                for (int y : new int[] {hole.bottom() + CALLOUT_GAP, hole.top() - CALLOUT_GAP - calloutHeight}) {
                    ScreenRectangle callout = new ScreenRectangle(x, y, viewWidth, calloutHeight);
                    if (encompasses(bounds, callout) && holes.stream().noneMatch(other -> callout.intersection(other) != null)) {
                        return callout;
                    }
                }
            }
        }
        return new ScreenRectangle(window.left() + (window.width() - viewWidth) / 2, window.top() + (window.height() - calloutHeight) / 2, viewWidth, calloutHeight);
    }

    /** Fills the area band by band, skipping the holes that span each band. */
    private static void fillAround(GuiGraphics graphics, ScreenRectangle area, List<ScreenRectangle> holes, int color) {
        List<ScreenRectangle> sorted = holes.stream().sorted(Comparator.comparingInt(ScreenRectangle::left)).toList();
        TreeSet<Integer> edges = new TreeSet<>(List.of(area.bottom()));
        for (ScreenRectangle hole : holes) {
            edges.add(hole.top());
            edges.add(hole.bottom());
        }
        int top = area.top();
        for (int bottom : edges.subSet(area.top(), false, area.bottom(), true)) {
            int x = area.left();
            for (ScreenRectangle hole : sorted) {
                if (hole.top() <= top && hole.bottom() >= bottom) {
                    if (hole.left() > x) {
                        graphics.fill(x, top, hole.left(), bottom, color);
                    }
                    x = Math.max(x, hole.right());
                }
            }
            if (x < area.right()) {
                graphics.fill(x, top, area.right(), bottom, color);
            }
            top = bottom;
        }
    }

    private static Component plural(Item item) {
        return Component.literal(ResearchWidgets.name(item).getString().toLowerCase(Locale.ROOT) + "s");
    }

    private static boolean encompasses(ScreenRectangle outer, ScreenRectangle inner) {
        return inner.left() >= outer.left() && inner.top() >= outer.top() && inner.right() <= outer.right() && inner.bottom() <= outer.bottom();
    }
}
