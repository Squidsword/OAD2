package squidsword.oad2.tooltip;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import java.util.function.Consumer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.core.Holder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.objects.AtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import squidsword.oad2.Constants;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.bonus.Oad2Bonuses;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Blocks;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.research.ResearchData;
import squidsword.oad2.research.ResearchUpgrade;
import squidsword.oad2.research.Symbiosis;
import squidsword.oad2.research.Salvage;

import java.util.List;

/** Tooltip layout from docs/tooltip-design.md: bold tier name, tier line, ore requirement, infusion and research bonus lines. */
public final class Oad2Tooltips {

    private static final int NETHERITE_COLOR = 0x9E8F99;
    private static final int WINGED_COLOR = 0xB4A7D6;
    private static final int LABEL_GRAY = 0xAAAAAA;
    private static final Identifier ITEMS_ATLAS = Identifier.withDefaultNamespace("items");
    private static final Identifier GUI_ATLAS = Identifier.withDefaultNamespace("gui");

    public static void modify(ItemStack stack, List<Component> lines, Player player) {
        int salvage = Salvage.shownRefund(stack, player);
        if (salvage > 0) {
            lines.add(Component.literal(" ").append(Component.object(new AtlasSprite(GUI_ATLAS, Constants.id("icon/research")))).append(" ")
                    .append(Component.translatable("tooltip.oad2.salvage", salvage).withColor(Oad2Tier.PINK_SAPPHIRE.researchColor())));
        }
        Oad2Tier tier = Oad2Items.TIERS.get(stack.getItem());
        if (tier == null) {
            if (player != null) {
                uniqueLines(stack, lines, Services.PLATFORM.getResearch(player));
            }
            return;
        }
        lines.set(0, lines.get(0).copy().withStyle(style -> style.withBold(true)).withColor(tier.nameColor()));
        lines.add(1, Component.translatable("tooltip.oad2.tier." + kind(stack), tier.numeral()).withColor(tier.subColor()));
        int next = 2;

        if (kind(stack).equals("ore")) {
            lines.add(next++, requiresPickaxe(tier));
        }

        if (kind(stack).equals("gem")) {
            Component gear = tier.previous().map(previous -> Component.translatable(Oad2Items.MATERIALS.get(previous).getDescriptionId()).withColor(previous.nameColor()))
                    .orElse(Component.literal("Netherite").withColor(NETHERITE_COLOR));
            lines.add(next++, Component.translatable("tooltip.oad2.upgrades", gear).withColor(LABEL_GRAY));
        }

        if (stack.has(DataComponents.GLIDER)) {
            lines.add(next++, Component.translatable("tooltip.oad2.winged").withColor(WINGED_COLOR));
        }

        if (stack.has(DataComponents.DAMAGE_RESISTANT)) {
            lines.add(next, Component.translatable("tooltip.oad2.netherite_infused").withColor(NETHERITE_COLOR));
        }

        if (player != null) {
            ResearchData research = Services.PLATFORM.getResearch(player);
            for (ResearchUpgrade upgrade : researchFor(stack)) {
                if (Oad2Bonuses.ATTRIBUTE_RESEARCH.contains(upgrade)) {
                    continue;
                }
                for (int i = 0; i < upgrade.effects().size(); i++) {
                    double value = research.value(upgrade, i, tier);
                    if (value > 0) {
                        lines.add(researchLine(upgrade.effects().get(i), value, tier));
                    }
                }
            }
            uniqueLines(stack, lines, research);
            if (Symbiosis.isLinked(player, stack)) {
                lines.add(Component.literal(" ").append(Component.translatable("tooltip.oad2.symbiosis_active").withStyle(ChatFormatting.GREEN)));
            } else if (Symbiosis.isSeeking(player, stack)) {
                lines.add(Component.literal(" ").append(Component.translatable("tooltip.oad2.symbiosis_seeking").withStyle(ChatFormatting.YELLOW)));
            }
        }
    }

    /** Signatures show on any gear they work through, vanilla bows and crossbows included. */
    private static void uniqueLines(ItemStack stack, List<Component> lines, ResearchData research) {
        for (ResearchUpgrade upgrade : ResearchUpgrade.byTier()) {
            if (upgrade.meetsGear(stack) && hasUnique(research, upgrade)) {
                lines.add(uniqueLine(upgrade));
            }
        }
    }

    private static boolean hasUnique(ResearchData research, ResearchUpgrade upgrade) {
        for (Oad2Tier tier : Oad2Tier.values()) {
            if (upgrade.appliesTo(tier) && research.has(upgrade, tier)) {
                return true;
            }
        }
        return false;
    }

    /** In the color of the tier the Signature comes from, not the item's. */
    private static Component uniqueLine(ResearchUpgrade upgrade) {
        return uniqueLine(upgrade.displayName(), upgrade.onlyAt().orElseThrow());
    }

    private static Component uniqueLine(Component name, Oad2Tier from) {
        return Component.literal(" ").append(Component.object(new AtlasSprite(GUI_ATLAS, Constants.id("icon/research"))))
                .append(" ")
                .append(name.copy().withColor(from.researchColor()));
    }

    private static String kind(ItemStack stack) {
        if (stack.getItem() instanceof SmithingTemplateItem) {
            return "upgrade";
        }
        if (stack.getItem() instanceof BlockItem blockItem) {
            return Oad2Blocks.GEM_BLOCKS.containsValue(blockItem.getBlock()) ? "block" : "ore";
        }
        if (Oad2Items.MATERIALS.containsValue(stack.getItem())) {
            return "gem";
        }
        return Oad2Bonuses.slotFor(stack).isArmor() ? "armor" : "tool";
    }

    private static Component requiresPickaxe(Oad2Tier tier) {
        Item sprite = Oad2Items.previousPickaxe(tier);
        int color = tier.previous().map(Oad2Tier::nameColor).orElse(NETHERITE_COLOR);
        Component pickaxe = Component.translatable(sprite.getDescriptionId()).withColor(color);
        return Component.translatable("tooltip.oad2.requires").withColor(LABEL_GRAY)
                .append(itemIcon(sprite))
                .append(" ")
                .append(pickaxe);
    }

    /** The crossbow has no plain texture, only its draw states. */
    public static Component itemIcon(Item item) {
        String suffix = item == Items.CROSSBOW ? "_standby" : "";
        return Component.object(new AtlasSprite(ITEMS_ATLAS, BuiltInRegistries.ITEM.getKey(item).withPath(path -> "item/" + path + suffix)));
    }

    /** A stat amount the way vanilla's attribute lines print it, with a % for percent stats. */
    public static String amount(double value, boolean percent) {
        return ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(value) + (percent ? "%" : "");
    }

    /** The research upgrades that act on this item while it's held or worn. */
    public static List<ResearchUpgrade> researchFor(ItemStack stack) {
        if (Oad2Bonuses.slotFor(stack).isArmor()) {
            return List.of(ResearchUpgrade.TOUGHNESS, ResearchUpgrade.DAMAGE_REDUCTION);
        }
        if (stack.is(ItemTags.SWORDS) || stack.is(ItemTags.SPEARS)) {
            return List.of(ResearchUpgrade.COMBAT);
        }
        if (stack.is(ItemTags.AXES)) {
            return List.of(ResearchUpgrade.COMBAT, ResearchUpgrade.EXCAVATION, ResearchUpgrade.BONUS_ORE);
        }
        if (stack.is(ItemTags.PICKAXES)) {
            return List.of(ResearchUpgrade.EXCAVATION, ResearchUpgrade.BONUS_ORE);
        }
        if (stack.is(ItemTags.SHOVELS)) {
            return List.of(ResearchUpgrade.EXCAVATION);
        }
        if (stack.is(ItemTags.HOES)) {
            return List.of(ResearchUpgrade.CROP_HARVEST);
        }
        return List.of();
    }

    private static Component researchLine(ResearchUpgrade.Effect effect, double value, Oad2Tier tier) {
        String amount = "+" + amount(value, effect.percent());
        MutableComponent line = Component.literal(" ").append(Component.object(new AtlasSprite(GUI_ATLAS, Constants.id("icon/research"))))
                .append(" ");
        return line.append(Component.literal(amount + " ").append(effect.statName()).withColor(tier.researchColor()));
    }

    /** A stat vanilla gear never shows, like mining efficiency or step height: a research-style line, with Mining Efficiency read as Efficiency. */
    public static ItemAttributeModifiers.Display researched(ItemAttributeModifiers.Display display) {
        return new ItemAttributeModifiers.Display() {
            @Override
            public ItemAttributeModifiers.Display.Type type() {
                return display.type();
            }

            @Override
            public void apply(Consumer<Component> consumer, @Nullable Player player, Holder<Attribute> attribute, AttributeModifier modifier) {
                Consumer<Component> marked = line -> consumer.accept(Component.literal(" ").append(Component.object(new AtlasSprite(GUI_ATLAS, Constants.id("icon/research"))))
                        .append(" ").append(line));
                if (attribute.is(Attributes.MINING_EFFICIENCY)) {
                    marked.accept(Component.translatable("attribute.modifier.plus.0", ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(modifier.amount()),
                            Component.translatable("research.oad2.effect.excavation_efficiency")).withStyle(ChatFormatting.BLUE));
                } else {
                    display.apply(line -> marked.accept(trimmed(line)), player, attribute, modifier);
                }
            }
        };
    }

    /** Vanilla indents base-value lines with a leading space; the research mark replaces it. */
    private static Component trimmed(Component line) {
        return line.getContents() instanceof net.minecraft.network.chat.contents.PlainTextContents.LiteralContents literal && literal.text().equals(" ") && !line.getSiblings().isEmpty()
                ? line.getSiblings().getFirst().copy().withStyle(line.getStyle()) : line;
    }
}
