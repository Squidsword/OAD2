package squidsword.oad2.research;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.equipment.ArmorType;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.Oad2ToolType;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.tooltip.Oad2Tooltips;

import java.util.ArrayList;
import java.util.List;

/** The Stats tab: each piece of the most advanced gear discovered, with the stats research raises and how each total adds up. */
final class ResearchStats {

    private static final List<Oad2ToolType> TOOL_ORDER = List.of(Oad2ToolType.SWORD, Oad2ToolType.AXE, Oad2ToolType.PICKAXE, Oad2ToolType.SHOVEL, Oad2ToolType.HOE);
    private static final List<ArmorType> ARMOR_ORDER = List.of(ArmorType.HELMET, ArmorType.CHESTPLATE, ArmorType.LEGGINGS, ArmorType.BOOTS);
    private static final List<Item> DIAMOND_GEAR = List.of(Items.DIAMOND_SWORD, Items.DIAMOND_AXE, Items.DIAMOND_PICKAXE, Items.DIAMOND_SHOVEL,
            Items.DIAMOND_HOE, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS);

    /** Diamond gear has a null tier. */
    record Card(Item item, Oad2Tier tier, List<Line> lines) {
    }

    /** Math lines sit indented under their stat's total. */
    record Line(Component text, boolean indented) {
    }

    private final ResearchTableMenu menu;
    private final Player player;
    private final Oad2Tier tier;
    private final double multiplier;

    private ResearchStats(ResearchTableMenu menu, Player player) {
        this.menu = menu;
        this.player = player;
        this.tier = highestDiscovered(menu);
        this.multiplier = 1 + menu.singularityBonus() / 100;
    }

    static List<Card> cards(ResearchTableMenu menu, Player player) {
        ResearchStats stats = new ResearchStats(menu, player);
        return stats.gear().stream().map(stats::card).toList();
    }

    /** Uniques that work through any OAD2 gear, listed once rather than on every card. */
    static List<Line> allGear(ResearchTableMenu menu) {
        List<Line> lines = new ArrayList<>();
        for (ResearchUpgrade upgrade : ResearchUpgrade.values()) {
            if (upgrade.gear() == ResearchUpgrade.Gear.ALL) {
                upgrade.onlyAt().filter(onlyAt -> menu.level(onlyAt, upgrade) > 0).ifPresent(onlyAt -> lines.add(unique(upgrade, onlyAt)));
            }
        }
        return lines;
    }

    private static Oad2Tier highestDiscovered(ResearchTableMenu menu) {
        Oad2Tier highest = null;
        for (Oad2Tier tier : Oad2Tier.values()) {
            if (menu.isDiscovered(tier)) {
                highest = tier;
            }
        }
        return highest;
    }

    private List<Item> gear() {
        if (tier == null) {
            return DIAMOND_GEAR;
        }
        List<Item> gear = new ArrayList<>();
        TOOL_ORDER.forEach(type -> gear.add(Oad2Items.TOOLS.get(tier).get(type)));
        ARMOR_ORDER.forEach(type -> gear.add(Oad2Items.ARMOR.get(tier).get(type)));
        return gear;
    }

    private Card card(Item item) {
        ItemStack stack = new ItemStack(item);
        List<Line> lines = new ArrayList<>();
        if (tier == null) {
            return new Card(item, null, lines);
        }
        for (ResearchUpgrade upgrade : Oad2Tooltips.researchFor(stack)) {
            for (int i = 0; i < upgrade.effects().size(); i++) {
                stat(lines, upgrade, i, stack);
            }
        }
        for (ResearchUpgrade upgrade : ResearchUpgrade.values()) {
            if (upgrade.gear() != ResearchUpgrade.Gear.ALL) {
                upgrade.onlyAt().filter(onlyAt -> menu.level(onlyAt, upgrade) > 0 && upgrade.meetsGear(stack))
                        .ifPresent(onlyAt -> lines.add(unique(upgrade, onlyAt)));
            }
        }
        return new Card(item, tier, lines);
    }

    private static Line unique(ResearchUpgrade upgrade, Oad2Tier onlyAt) {
        return new Line(upgrade.displayName().copy().append(":").withColor(onlyAt.researchColor())
                .append(Component.literal(" ").append(upgrade.description()).withColor(ResearchTableScreen.TEXT_DIM)), false);
    }

    /** The total in the card's tier color, then the math beneath it: the item's base, if any, and one "+ x" per tier. */
    private void stat(List<Line> lines, ResearchUpgrade upgrade, int effect, ItemStack stack) {
        ResearchUpgrade.Effect stat = upgrade.effects().get(effect);
        MutableComponent math = Component.empty().withColor(ResearchTableScreen.TEXT_DIM);
        double total = 0;
        if (!stat.percent()) {
            total = base(upgrade, stack);
            math.append(format(total, false));
        }
        boolean contributed = false;
        for (Oad2Tier step : Oad2Tier.values()) {
            int level = step.ordinal() <= tier.ordinal() ? menu.level(step, upgrade) : 0;
            if (level > 0) {
                double amount = stat.step() * level * multiplier;
                String prefix = math.getSiblings().isEmpty() ? "" : " + ";
                math.append(Component.literal(prefix + format(amount, stat.percent())).withColor(step.researchColor()));
                total += amount;
                contributed = true;
            }
        }
        if (!contributed) {
            return;
        }
        Component name = stat.percent() ? stat.displayName() : baseName(upgrade);
        lines.add(new Line(name.copy().withColor(ResearchTableScreen.TEXT)
                .append(Component.literal(" " + format(total, stat.percent())).withColor(tier.nameColor())), false));
        lines.add(new Line(math, true));
    }

    private double base(ResearchUpgrade upgrade, ItemStack stack) {
        return switch (upgrade) {
            case COMBAT -> attribute(stack, Attributes.ATTACK_DAMAGE);
            case EXCAVATION -> miningSpeed(stack);
            default -> attribute(stack, Attributes.ARMOR_TOUGHNESS);
        };
    }

    private static Component baseName(ResearchUpgrade upgrade) {
        return switch (upgrade) {
            case COMBAT -> attributeName(Attributes.ATTACK_DAMAGE);
            case EXCAVATION -> Component.translatable("research.oad2.stats.mining_speed");
            default -> attributeName(Attributes.ARMOR_TOUGHNESS);
        };
    }

    private static String format(double value, boolean percent) {
        return ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(value) + (percent ? "%" : "");
    }

    /** Summed the way vanilla's tooltip shows it, with the player's base value folded into attack damage and speed. */
    private double attribute(ItemStack stack, Holder<Attribute> attribute) {
        double total = 0;
        for (ItemAttributeModifiers.Entry entry : stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers()) {
            if (entry.attribute().is(attribute)) {
                total += entry.modifier().amount();
                if (entry.modifier().is(Item.BASE_ATTACK_DAMAGE_ID) || entry.modifier().is(Item.BASE_ATTACK_SPEED_ID)) {
                    total += player.getAttributeBaseValue(attribute);
                }
            }
        }
        return total;
    }

    private static double miningSpeed(ItemStack stack) {
        Tool tool = stack.get(DataComponents.TOOL);
        return tool == null ? 0 : tool.rules().stream()
                .filter(rule -> rule.correctForDrops().orElse(false))
                .flatMap(rule -> rule.speed().stream())
                .findFirst().orElse(tool.defaultMiningSpeed());
    }

    private static Component attributeName(Holder<Attribute> attribute) {
        return Component.translatable(attribute.value().getDescriptionId());
    }
}
