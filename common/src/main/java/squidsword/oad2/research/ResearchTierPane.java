package squidsword.oad2.research;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.tooltip.AppliesToTooltip;
import squidsword.oad2.tooltip.Oad2Tooltips;
import squidsword.oad2.veins.OreLanes;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import squidsword.oad2.config.Oad2Config;

/** Diamond's and each tier's pane: the lore once mastered, otherwise the Discovery cards and upgrade rows. Diamond is null. */
final class ResearchTierPane {

    private static final int SECTION_HEIGHT = 16;
    private static final int DISCOVERY_HEIGHT = 38;
    static final DecimalFormat RARITY_FORMAT = new DecimalFormat("0.#");
    private static final DecimalFormat TOTAL_FORMAT = new DecimalFormat("0.0#");
    private static final int REVIEW_BUTTON_WIDTH = 100;
    /** Mastered tiers the player switched to their upgrades. They stay there until the player goes back to the lore. */
    private static final Set<Oad2Tier> REVIEWING = EnumSet.noneOf(Oad2Tier.class);
    private static final int GEAR_ICON_SIZE = 12;
    private static final int GEAR_ICON_STEP = 13;
    /** A translucent wash over gear icons so they read as secondary to the upgrade's values. */
    private static final int GEAR_DIM = 0x4D2F2639;
    /** Room for the pips row above a full-height buy button. */
    private static final int UPGRADE_ROW_HEIGHT = 12 + 22 + 3;
    private static final long GAIN_MILLIS = 1500;

    enum Kind { SECTION, UPGRADE, DISCOVERY }

    record PaneEntry(Kind kind, Component title, ResearchUpgrade upgrade, ResearchDiscovery discovery, int y, int height) {
    }

    private final ResearchTableScreen screen;
    private final Minecraft minecraft;
    private final Font font;
    /** The collection count last drawn, or -1 before the first frame, so opening the table doesn't play the gain. */
    private int seenOwned = -1;
    private long gainedAt = Long.MIN_VALUE / 2;

    ResearchTierPane(ResearchTableScreen screen) {
        this.screen = screen;
        this.minecraft = screen.minecraft();
        this.font = screen.font();
    }

    void extract(GuiGraphicsExtractor graphics, Oad2Tier tier, int left, int top, int mouseX, int mouseY) {
        Item icon = ResearchTableMenu.gem(tier);
        int color = tier == null ? ResearchWidgets.DIAMOND : ResearchWidgets.opaque(tier.nameColor());
        graphics.item(new ItemStack(icon), left + 4, top + 4);
        graphics.text(font, ResearchWidgets.name(icon), left + 26, top + 8, color, false);

        int rowY = top + ResearchTableScreen.HEADER_HEIGHT;
        if (showingLore(tier)) {
            graphics.text(font, Component.translatable("research.oad2.mastered"), left + 4, rowY, ResearchWidgets.MASTERED, false);
            rowY += 14;
            graphics.textWithWordWrap(font, lore(tier), left + 4, rowY, ResearchTableScreen.VIEW_WIDTH - 8, ResearchWidgets.TEXT, false);
            rowY += wrappedHeight(lore(tier)) + 8;
            graphics.textWithWordWrap(font, masteredInfo(tier), left + 4, rowY, ResearchTableScreen.VIEW_WIDTH - 8, ResearchWidgets.TEXT_DIM, false);
            if (tier != null) {
                rowY += wrappedHeight(masteredInfo(tier)) + 8;
                boolean hovered = ResearchWidgets.isInside(mouseX, mouseY, left + 4, rowY, REVIEW_BUTTON_WIDTH, ResearchWidgets.UPGRADE_BUTTON_HEIGHT)
                        && screen.inView(mouseX, mouseY);
                ResearchWidgets.extractButtonFrame(graphics, left + 4, rowY, REVIEW_BUTTON_WIDTH, ResearchWidgets.UPGRADE_BUTTON_HEIGHT, color, true, hovered ? 2 : 3);
                graphics.centeredText(font, Component.translatable("research.oad2.review"), left + 4 + REVIEW_BUTTON_WIDTH / 2, rowY + 7, 0xFFFFFFFF);
                screen.viewHotspot(new ScreenRectangle(left + 4, rowY, REVIEW_BUTTON_WIDTH, ResearchWidgets.UPGRADE_BUTTON_HEIGHT), () -> {
                    REVIEWING.add(tier);
                    screen.scrollToTop();
                });
                if (tier.next().isPresent() && screen.research().mined(tier.next().get()) < Oad2Config.MINED_CAP.get()) {
                    Oad2Tier next = tier.next().get();
                    Component hint = Component.translatable("research.oad2.keep_mining",
                            ResearchWidgets.name(Oad2Items.MATERIALS.get(tier)), ResearchWidgets.name(Oad2Items.MATERIALS.get(next)));
                    int hintX = left + REVIEW_BUTTON_WIDTH + 12;
                    int hintWidth = ResearchTableScreen.VIEW_WIDTH - REVIEW_BUTTON_WIDTH - 16;
                    int hintHeight = font.split(hint, hintWidth).size() * font.lineHeight;
                    graphics.textWithWordWrap(font, hint, hintX, rowY + (ResearchWidgets.UPGRADE_BUTTON_HEIGHT - hintHeight) / 2 + 1, hintWidth, ResearchWidgets.TEXT_DIM, false);
                }
            }
            return;
        }
        if (showsLoreButton(tier)) {
            int buttonX = loreButtonX(left);
            boolean hovered = ResearchWidgets.isInside(mouseX, mouseY, buttonX, top + 4, loreButtonWidth(), ResearchWidgets.UPGRADE_BUTTON_HEIGHT)
                    && screen.inView(mouseX, mouseY);
            ResearchWidgets.extractButtonFrame(graphics, buttonX, top + 4, loreButtonWidth(), ResearchWidgets.UPGRADE_BUTTON_HEIGHT, color, true, hovered ? 2 : 3);
            graphics.centeredText(font, Component.translatable("research.oad2.back_to_lore"), buttonX + loreButtonWidth() / 2, top + 11, 0xFFFFFFFF);
            screen.viewHotspot(new ScreenRectangle(buttonX, top + 4, loreButtonWidth(), ResearchWidgets.UPGRADE_BUTTON_HEIGHT), () -> {
                REVIEWING.remove(tier);
                screen.scrollToTop();
            });
        }
        for (PaneEntry entry : layout(tier)) {
            int y = top + entry.y();
            switch (entry.kind()) {
                case SECTION -> {
                    graphics.text(font, entry.title(), left + 2, y + 5, color, false);
                    int lineEnd = entry.title().equals(ResearchSection.SIGNATURE.displayName())
                            ? extractCollection(graphics, tier, left + ResearchTableScreen.VIEW_WIDTH, y, mouseX, mouseY) : left + ResearchTableScreen.VIEW_WIDTH;
                    graphics.fill(left + 4 + font.width(entry.title()), y + 9, lineEnd, y + 10, ResearchWidgets.PANEL_BORDER);
                }
                case UPGRADE -> extractUpgradeRow(graphics, tier, entry.upgrade(), left, y, entry.height(), mouseX, mouseY);
                case DISCOVERY -> extractDiscovery(graphics, tier, entry.discovery(), left, y, entry.height(), mouseX, mouseY);
            }
        }
    }

    int height(Oad2Tier tier) {
        if (showingLore(tier)) {
            return tier != null ? loreButtonY(tier) + ResearchWidgets.UPGRADE_BUTTON_HEIGHT + 4 : loreButtonY(tier) - 8;
        }
        PaneEntry last = layout(tier).getLast();
        return last.y() + last.height() + 4;
    }

    /** Whether the player switched this mastered tier back to its upgrades. */
    static boolean isReviewing(Oad2Tier tier) {
        return REVIEWING.contains(tier);
    }

    List<PaneEntry> layout(Oad2Tier tier) {
        List<PaneEntry> entries = new ArrayList<>();
        int y = ResearchTableScreen.HEADER_HEIGHT;
        entries.add(new PaneEntry(Kind.SECTION, ResearchSection.DISCOVERY.displayName(), null, null, y, SECTION_HEIGHT));
        y += SECTION_HEIGHT;
        for (ResearchDiscovery discovery : ResearchDiscovery.values()) {
            int height = discoveryHeight(tier, discovery);
            entries.add(new PaneEntry(Kind.DISCOVERY, null, null, discovery, y, height));
            y += height + 2;
        }
        ResearchSection section = ResearchSection.DISCOVERY;
        for (ResearchUpgrade upgrade : ResearchUpgrade.values()) {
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
        int width = ResearchTableScreen.VIEW_WIDTH - 6 - (ResearchWidgets.UPGRADE_BUTTON_WIDTH + 4) - 8 - gearWidth - 4;
        return font.split(upgrade.description(), width);
    }

    /**
     * The Signature Collection's count at the right end of the Signature header, with a "?" for what it gives. A "+1%" rises from it when
     * the count goes up. Returns where the header's rule should stop.
     */
    private int extractCollection(GuiGraphicsExtractor graphics, Oad2Tier tier, int right, int y, int mouseX, int mouseY) {
        int owned = SignatureCollection.owned(screen.research());
        if (seenOwned >= 0 && owned > seenOwned) {
            gainedAt = Util.getMillis();
        }
        seenOwned = owned;
        ScreenRectangle help = ResearchWidgets.questionArea(font, right - font.width("?") - 4, y + 3);
        boolean hovered = help.containsPoint(mouseX, mouseY) && screen.inView(mouseX, mouseY);
        ResearchWidgets.extractQuestion(graphics, font, help, hovered);
        if (hovered) {
            graphics.setTooltipForNextFrame(font, font.split(SignatureCollection.details(screen.research()), Integer.MAX_VALUE), mouseX, mouseY, tier.tooltipStyle());
        }
        Component count = Component.translatable("research.oad2.collection.count", owned, SignatureCollection.signatures().size());
        int countX = help.left() - font.width(count);
        graphics.text(font, count, countX, y + 5, ResearchWidgets.TEXT_DIM, false);
        long age = Util.getMillis() - gainedAt;
        if (age < GAIN_MILLIS) {
            float progress = (float) age / GAIN_MILLIS;
            Component gain = Component.translatable("research.oad2.collection.gain", Oad2Tooltips.amount(Oad2Config.COLLECTION_PERCENT_EACH.get(), true));
            int alpha = (int) ((1 - progress) * 255) << 24;
            graphics.text(font, gain, right - font.width(gain), y - 5 - (int) (progress * 10), alpha | ResearchWidgets.MASTERED & 0xFFFFFF, false);
        }
        return countX - 4;
    }

    /** A dim "?" after a card's title whose tooltip holds the details lines. */
    private void extractDetails(GuiGraphicsExtractor graphics, Oad2Tier tier, Component title, Component details, int left, int y, int mouseX, int mouseY) {
        ScreenRectangle help = ResearchWidgets.questionArea(font, left + 6 + font.width(title) + 2, y + 2);
        boolean hovered = help.containsPoint(mouseX, mouseY) && screen.inView(mouseX, mouseY);
        ResearchWidgets.extractQuestion(graphics, font, help, hovered);
        if (hovered) {
            graphics.setTooltipForNextFrame(font, font.split(details, Integer.MAX_VALUE), mouseX, mouseY, tier.tooltipStyle());
        }
    }

    private void extractUpgradeRow(GuiGraphicsExtractor graphics, Oad2Tier tier, ResearchUpgrade upgrade, int left, int y, int height, int mouseX, int mouseY) {
        int level = screen.research().level(tier, upgrade);
        int max = upgrade.maxLevel();
        boolean maxed = level >= max;
        int color = ResearchWidgets.opaque(tier.nameColor());
        graphics.fill(left, y, left + ResearchTableScreen.VIEW_WIDTH, y + height, ResearchWidgets.CARD);
        graphics.text(font, upgrade.displayName(), left + 6, y + 4, upgrade.onlyAt().map(onlyAt -> ResearchWidgets.opaque(onlyAt.nameColor())).orElse(ResearchWidgets.TEXT), false);
        upgrade.details().ifPresent(details -> extractDetails(graphics, tier, upgrade.displayName(), details, left, y, mouseX, mouseY));

        // Right column: progress pips sit above the buy button (or MAX), right-aligned.
        int buttonX = left + ResearchTableScreen.VIEW_WIDTH - ResearchWidgets.UPGRADE_BUTTON_WIDTH - 4;
        int pipRight = buttonX + ResearchWidgets.UPGRADE_BUTTON_WIDTH;
        for (int pip = 0; pip < max; pip++) {
            int pipX = pipRight - (max - pip) * 7 + 2;
            graphics.fill(pipX, y + 4, pipX + 5, y + 9, pip < level ? color : ResearchWidgets.LOCKED);
        }

        // Middle column: the gear this works through, right-aligned against the button, centered on it and slightly dimmed.
        List<Item> gear = upgrade.gear().items(tier);
        int gearRight = buttonX - 3;
        int gearX = gearRight - gear.size() * GEAR_ICON_STEP;
        int gearY = upgradeButtonY(y, height) + (ResearchWidgets.UPGRADE_BUTTON_HEIGHT - GEAR_ICON_SIZE) / 2;
        for (int i = 0; i < gear.size(); i++) {
            int iconX = gearX + i * GEAR_ICON_STEP;
            ResearchWidgets.extractSmallItem(graphics, gear.get(i), iconX, gearY);
            graphics.fill(iconX, gearY, iconX + GEAR_ICON_SIZE, gearY + GEAR_ICON_SIZE, GEAR_DIM);
        }
        if (!gear.isEmpty() && ResearchWidgets.isInside(mouseX, mouseY, gearX, gearY, gear.size() * GEAR_ICON_STEP, GEAR_ICON_SIZE)
                && screen.inView(mouseX, mouseY)) {
            graphics.setTooltipForNextFrame(font, AppliesToTooltip.lines(tier, gear), Optional.empty(), mouseX, mouseY, tier.tooltipStyle());
        }

        if (upgrade.effects().isEmpty()) {
            List<FormattedCharSequence> lines = descriptionLines(tier, upgrade);
            for (int i = 0; i < lines.size(); i++) {
                graphics.text(font, lines.get(i), left + 6, y + 16 + i * 10, maxed ? ResearchWidgets.MASTERED : ResearchWidgets.TEXT_DIM, false);
            }
        }
        int completed = screen.research().completed(upgrade, tier);
        double multiplier = screen.research().singularityMultiplier(upgrade);
        for (int i = 0; i < upgrade.effects().size(); i++) {
            ResearchUpgrade.Effect effect = upgrade.effects().get(i);
            Component line = effect.displayName().copy().append(": ").withColor(ResearchWidgets.TEXT_DIM)
                    .append(Component.literal(format(effect, completed, multiplier)).withColor(maxed ? ResearchWidgets.MASTERED : ResearchWidgets.TEXT));
            if (!maxed) {
                line = line.copy().append(Component.literal(" › ").withColor(ResearchWidgets.TEXT_DIM))
                        .append(Component.literal(format(effect, completed + 1, multiplier)).withColor(color));
            }
            graphics.text(font, line, left + 6, y + 16 + i * 10, ResearchWidgets.TEXT, false);
        }

        int buttonY = upgradeButtonY(y, height);
        screen.viewHotspot(new ScreenRectangle(buttonX, buttonY, ResearchWidgets.UPGRADE_BUTTON_WIDTH, ResearchWidgets.UPGRADE_BUTTON_HEIGHT),
                () -> screen.click(ResearchTableMenu.upgradeButton(tier, upgrade)));
        if (maxed) {
            ResearchWidgets.extractButtonFrame(graphics, buttonX, buttonY, ResearchWidgets.UPGRADE_BUTTON_WIDTH, ResearchWidgets.UPGRADE_BUTTON_HEIGHT, ResearchWidgets.MASTERED, true, 4);
            graphics.centeredText(font, Component.translatable("research.oad2.max"), buttonX + ResearchWidgets.UPGRADE_BUTTON_WIDTH / 2, buttonY + 7, ResearchWidgets.MASTERED);
            return;
        }
        boolean enabled = ResearchTableMenu.canUpgrade(tier, upgrade, minecraft.player);
        boolean over = ResearchWidgets.isInside(mouseX, mouseY, buttonX, buttonY, ResearchWidgets.UPGRADE_BUTTON_WIDTH, ResearchWidgets.UPGRADE_BUTTON_HEIGHT)
                && screen.inView(mouseX, mouseY);
        ResearchWidgets.extractCostButton(graphics, font, minecraft.player, tier, upgrade.cost(level + 1), upgrade.gemCost(level + 1), enabled, enabled && over, color, buttonX, buttonY);
        if (over && !upgrade.hasGear(minecraft.player, tier)) {
            Component requires = (upgrade.gear().tiered()
                    ? Component.translatable("research.oad2.requires_gear", ResearchWidgets.name(Oad2Items.MATERIALS.get(tier)), upgrade.gear().displayName())
                    : Component.translatable("research.oad2.requires_untiered_gear", upgrade.gear().displayName()))
                    .withColor(ResearchWidgets.MISSING);
            graphics.setTooltipForNextFrame(font, font.split(requires, Integer.MAX_VALUE), mouseX, mouseY, tier.tooltipStyle());
        }
    }

    private void extractDiscovery(GuiGraphicsExtractor graphics, Oad2Tier tier, ResearchDiscovery discovery, int left, int y, int height, int mouseX, int mouseY) {
        int mined = screen.research().mined(tier);
        int next = ResearchDiscovery.nextVeinStep(mined);
        boolean maxed = discovery == ResearchDiscovery.SPAWN_CHANCE ? ResearchDiscovery.rarity(mined) <= Oad2Config.MIN_RARITY.get() : next <= 0;
        Component max = maxed ? Component.translatable("research.oad2.discovery.maxed").withColor(ResearchWidgets.MASTERED) : Component.empty();
        graphics.fill(left, y, left + ResearchTableScreen.VIEW_WIDTH, y + height, ResearchWidgets.CARD);
        graphics.text(font, discovery.displayName(), left + 6, y + 4, ResearchWidgets.TEXT, false);
        discovery.guide().ifPresent(key -> {
            ScreenRectangle help = ResearchWidgets.questionArea(font, left + 6 + font.width(discovery.displayName()) + 2, y + 2);
            boolean hovered = help.containsPoint(mouseX, mouseY) && screen.inView(mouseX, mouseY);
            ResearchWidgets.extractQuestion(graphics, font, help, hovered);
            if (hovered) {
                screen.hoverGuide(key);
                graphics.setTooltipForNextFrame(font, Component.translatable("research.oad2.guide.open"), mouseX, mouseY);
            }
        });
        int lineY = y + 16;
        if (discovery == ResearchDiscovery.SPAWN_CHANCE) {
            Component total = Component.translatable("research.oad2.discovery.rarer", RARITY_FORMAT.format(OreLanes.rarityAgainstDiamond(screen.research(), tier)),
                            ResearchWidgets.name(Items.DIAMOND))
                    .withColor(ResearchWidgets.opaque(tier.nameColor()));
            if (tier.previous().isPresent()) {
                graphics.text(font, total, left + 6, lineY, ResearchWidgets.TEXT, false);
                lineY += 10;
                graphics.text(font, Component.translatable("research.oad2.discovery.rarer", RARITY_FORMAT.format(ResearchDiscovery.rarity(mined)),
                        ResearchWidgets.name(Oad2Items.previousMaterial(tier))).withColor(ResearchWidgets.TEXT_DIM).append(max), left + 6, lineY, ResearchWidgets.TEXT, false);
            } else {
                graphics.text(font, total.copy().append(max), left + 6, lineY, ResearchWidgets.TEXT, false);
            }
        } else {
            graphics.text(font, Component.translatable("research.oad2.discovery.blocks", Oad2Config.MIN_VEIN_SIZE.get(), ResearchDiscovery.maxVeinSize(mined))
                    .withColor(ResearchWidgets.opaque(tier.nameColor())).append(max), left + 6, lineY, ResearchWidgets.TEXT, false);
        }
        Component detail = Component.translatable("research.oad2.discovery.mined", mined, ResearchWidgets.name(previousOre(tier)));
        if (discovery == ResearchDiscovery.VEIN_SIZE && next > 0) {
            detail = detail.copy().append(Component.translatable("research.oad2.discovery.next_at", next));
        }
        graphics.text(font, detail, left + 6, lineY + 10, maxed ? ResearchWidgets.MASTERED : ResearchWidgets.TEXT_DIM, false);
    }

    private static int discoveryHeight(Oad2Tier tier, ResearchDiscovery discovery) {
        return discovery == ResearchDiscovery.SPAWN_CHANCE && tier.previous().isPresent() ? DISCOVERY_HEIGHT + 10 : DISCOVERY_HEIGHT;
    }

    static Item previousOre(Oad2Tier tier) {
        return tier.previous().map(Oad2Items.ORES::get).orElse(Items.DIAMOND_ORE);
    }

    /** Effects with a base show the total, so reach reads 3.0 › 3.2. The rest show their bonus. */
    private static String format(ResearchUpgrade.Effect effect, int completed, double multiplier) {
        double total = effect.total(completed, multiplier);
        if (effect.base() > 0) {
            return TOTAL_FORMAT.format(total);
        }
        return "+" + Oad2Tooltips.amount(total, effect.percent());
    }

    /** Mastered panes open on their lore. Diamond is always mastered, and Review Research switches to the upgrades until Back to Lore. */
    private boolean showingLore(Oad2Tier tier) {
        return tier == null || screen.research().isMaxed(tier) && !REVIEWING.contains(tier);
    }

    private boolean showsLoreButton(Oad2Tier tier) {
        return tier != null && screen.research().isMaxed(tier) && !showingLore(tier);
    }

    private int loreButtonWidth() {
        return font.width(Component.translatable("research.oad2.back_to_lore")) + 16;
    }

    private int loreButtonX(int left) {
        return left + ResearchTableScreen.VIEW_WIDTH - loreButtonWidth() - 4;
    }

    /** Empty until the tier's lore is written, so the page never shows a raw translation key. */
    private Component lore(Oad2Tier tier) {
        String key = "research.oad2.lore." + (tier != null ? tier.id() : "diamond");
        return Language.getInstance().has(key) ? Component.translatable(key).withStyle(style -> style.withItalic(true)) : Component.empty();
    }

    private Component masteredInfo(Oad2Tier tier) {
        return Component.translatable("research.oad2.mastered_info", ResearchWidgets.name(ResearchTableMenu.gem(tier)));
    }

    private int loreButtonY(Oad2Tier tier) {
        return ResearchTableScreen.HEADER_HEIGHT + 14 + wrappedHeight(lore(tier)) + 8 + wrappedHeight(masteredInfo(tier)) + 8;
    }

    private int wrappedHeight(Component text) {
        return font.split(text, ResearchTableScreen.VIEW_WIDTH - 8).size() * font.lineHeight;
    }

    /** The buy button sits under the pips, at the bottom of the row. */
    private static int upgradeButtonY(int y, int height) {
        return y + height - ResearchWidgets.UPGRADE_BUTTON_HEIGHT - 3;
    }
}
