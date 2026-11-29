package squidsword.oad2.research;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.ItemTags;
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
import squidsword.oad2.bonus.NetheriteInfusion;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.tooltip.Oad2Tooltips;

import java.util.ArrayList;
import java.util.List;

/** The Stats tab: each piece of the most advanced gear discovered, with its base stats and the research stacked on them. */
final class ResearchStats {

    private static final List<Oad2ToolType> TOOL_ORDER = List.of(Oad2ToolType.SWORD, Oad2ToolType.AXE, Oad2ToolType.PICKAXE, Oad2ToolType.SHOVEL, Oad2ToolType.HOE);
    private static final List<ArmorType> ARMOR_ORDER = List.of(ArmorType.HELMET, ArmorType.CHESTPLATE, ArmorType.LEGGINGS, ArmorType.BOOTS);
    private static final List<Item> DIAMOND_GEAR = List.of(Items.DIAMOND_SWORD, Items.DIAMOND_AXE, Items.DIAMOND_PICKAXE, Items.DIAMOND_SHOVEL,
            Items.DIAMOND_HOE, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS);

    /** Diamond gear has a null tier. */
    record Card(Item item, Oad2Tier tier, List<Component> lines) {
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
        List<ResearchUpgrade> research = tier == null ? List.of() : Oad2Tooltips.researchFor(stack);
        List<Component> lines = new ArrayList<>();
        if (NetheriteInfusion.slotFor(stack).isArmor()) {
            stat(lines, attributeName(Attributes.ARMOR), attribute(stack, Attributes.ARMOR), Component.empty());
            stat(lines, attributeName(Attributes.ARMOR_TOUGHNESS), attribute(stack, Attributes.ARMOR_TOUGHNESS), bonus(research, ResearchUpgrade.TOUGHNESS, 0));
            stat(lines, attributeName(Attributes.KNOCKBACK_RESISTANCE), attribute(stack, Attributes.KNOCKBACK_RESISTANCE) * 10, Component.empty());
        } else {
            stat(lines, attributeName(Attributes.ATTACK_DAMAGE), attribute(stack, Attributes.ATTACK_DAMAGE), bonus(research, ResearchUpgrade.COMBAT, 0));
            stat(lines, attributeName(Attributes.ATTACK_SPEED), attribute(stack, Attributes.ATTACK_SPEED), Component.empty());
            if (!stack.is(ItemTags.SWORDS)) {
                stat(lines, Component.translatable("research.oad2.stats.mining_speed"), miningSpeed(stack), bonus(research, ResearchUpgrade.EXCAVATION, 0));
            }
        }
        stat(lines, Component.translatable("research.oad2.stats.durability"), stack.getMaxDamage(), Component.empty());

        for (ResearchUpgrade upgrade : research) {
            for (int i = 0; i < upgrade.effects().size(); i++) {
                MutableComponent segments = segments(upgrade, i);
                if (upgrade.effects().get(i).percent() && !segments.getSiblings().isEmpty()) {
                    lines.add(upgrade.effects().get(i).displayName().copy().withColor(ResearchTableScreen.TEXT_DIM).append(segments));
                }
            }
        }

        for (ResearchUpgrade upgrade : ResearchUpgrade.values()) {
            upgrade.onlyAt().filter(onlyAt -> menu.level(onlyAt, upgrade) > 0 && upgrade.meetsGear(stack))
                    .ifPresent(onlyAt -> lines.add(upgrade.displayName().copy().append(":").withColor(onlyAt.researchColor())
                            .append(Component.literal(" ").append(upgrade.description()).withColor(ResearchTableScreen.TEXT_DIM))));
        }
        return new Card(item, tier, lines);
    }

    private static void stat(List<Component> lines, Component label, double base, Component bonus) {
        if (base == 0 && bonus.getSiblings().isEmpty()) {
            return;
        }
        lines.add(label.copy().withColor(ResearchTableScreen.TEXT_DIM)
                .append(Component.literal(" " + ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(base)).withColor(ResearchTableScreen.TEXT))
                .append(bonus));
    }

    private MutableComponent bonus(List<ResearchUpgrade> research, ResearchUpgrade upgrade, int effect) {
        return research.contains(upgrade) ? segments(upgrade, effect) : Component.empty();
    }

    /** One "+x" per tier that has researched this, up to the card's tier, in that tier's research color. */
    private MutableComponent segments(ResearchUpgrade upgrade, int effect) {
        ResearchUpgrade.Effect stat = upgrade.effects().get(effect);
        MutableComponent segments = Component.empty();
        for (Oad2Tier step : Oad2Tier.values()) {
            int level = step.ordinal() <= tier.ordinal() ? menu.level(step, upgrade) : 0;
            if (level > 0) {
                String amount = " +" + ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(stat.step() * level * multiplier) + (stat.percent() ? "%" : "");
                segments.append(Component.literal(amount).withColor(step.researchColor()));
            }
        }
        return segments;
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
