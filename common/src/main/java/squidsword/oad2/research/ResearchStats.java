package squidsword.oad2.research;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.objects.AtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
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
import squidsword.oad2.bonus.Oad2Bonuses;
import squidsword.oad2.registry.Oad2Items;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** The Stats tab: the gear the player has on them, every research bonus they own, and which of it that gear actually gets. */
final class ResearchStats {

    private static final Identifier ITEMS_ATLAS = Identifier.withDefaultNamespace("items");
    /** Research the shown item is too low a tier for, or that doesn't work through it. */
    private static final int INACTIVE = 0x5E5868;
    /** Vanilla gear ranks below every OAD2 tier, in this order. */
    private static final List<String> VANILLA_MATERIALS = List.of("wooden", "golden", "stone", "copper", "iron", "diamond", "netherite");
    private static final float[] EXAMPLE_HITS = {10, 20, 40};
    private static final Oad2Tier TOP = Oad2Tier.values()[Oad2Tier.values().length - 1];

    /** A card's stat line: the item's own value, plus the research that raises it. */
    private enum Stat {
        DAMAGE(ResearchUpgrade.COMBAT), EFFICIENCY(ResearchUpgrade.EXCAVATION), ARMOR(null), TOUGHNESS(ResearchUpgrade.TOUGHNESS),
        DAMAGE_REDUCTION(ResearchUpgrade.DAMAGE_REDUCTION), GROWTH(ResearchUpgrade.CROP_HARVEST);

        private final ResearchUpgrade upgrade;

        Stat(ResearchUpgrade upgrade) {
            this.upgrade = upgrade;
        }

        boolean percent() {
            return upgrade != null && upgrade.effects().getFirst().percent();
        }
    }

    private enum Piece {
        SWORD(Oad2ToolType.SWORD, ItemTags.SWORDS, Stat.DAMAGE), SPEAR(Oad2ToolType.SPEAR, ItemTags.SPEARS, Stat.DAMAGE), AXE(Oad2ToolType.AXE, ItemTags.AXES, Stat.DAMAGE),
        PICKAXE(Oad2ToolType.PICKAXE, ItemTags.PICKAXES, Stat.EFFICIENCY), SHOVEL(Oad2ToolType.SHOVEL, ItemTags.SHOVELS, Stat.EFFICIENCY), HOE(Oad2ToolType.HOE, ItemTags.HOES, Stat.GROWTH),
        HELMET(ArmorType.HELMET), CHESTPLATE(ArmorType.CHESTPLATE), LEGGINGS(ArmorType.LEGGINGS), BOOTS(ArmorType.BOOTS);

        private final Oad2ToolType tool;
        private final TagKey<Item> tag;
        private final ArmorType armor;
        private final List<Stat> stats;

        Piece(Oad2ToolType tool, TagKey<Item> tag, Stat stat) {
            this.tool = tool;
            this.tag = tag;
            this.armor = null;
            this.stats = List.of(stat);
        }

        Piece(ArmorType armor) {
            this.tool = null;
            this.tag = null;
            this.armor = armor;
            this.stats = List.of(Stat.ARMOR, Stat.TOUGHNESS, Stat.DAMAGE_REDUCTION);
        }

        /** The top-tier item of this type, which every research and signature for the type works through. */
        ItemStack archetype() {
            return new ItemStack(tool != null ? Oad2Items.TOOLS.get(TOP).get(tool) : Oad2Items.ARMOR.get(TOP).get(armor));
        }

        Identifier emptySprite() {
            return Identifier.withDefaultNamespace("container/slot/" + name().toLowerCase(Locale.ROOT));
        }
    }

    /** An empty stack means the player has none of this piece. */
    record Card(ItemStack stack, Identifier emptySprite, Component title, List<Line> lines) {

        Oad2Tier tier() {
            return Oad2Items.TIERS.get(stack.getItem());
        }
    }

    /** Stat lines carry the tally shown on hover. Unique lines have none. */
    record Line(Component text, StatTally tally) {

        /** A short break between a card's sections. */
        static final Line GAP = new Line(Component.empty(), null);
    }

    private final ResearchTableMenu menu;
    private final Player player;
    private final double multiplier;

    private ResearchStats(ResearchTableMenu menu, Player player) {
        this.menu = menu;
        this.player = player;
        this.multiplier = 1 + menu.singularityBonus() / 100;
    }

    static List<Card> cards(ResearchTableMenu menu, Player player) {
        ResearchStats stats = new ResearchStats(menu, player);
        List<Card> cards = new ArrayList<>(Arrays.stream(Piece.values()).map(stats::card).toList());
        cards.add(stats.defense());
        return cards;
    }

    /** Armor is what's worn. Tools are the best of that type anywhere on the player, hands included. */
    private ItemStack shown(Piece piece) {
        if (piece.armor != null) {
            return player.getItemBySlot(piece.armor.getSlot());
        }
        Inventory inventory = player.getInventory();
        ItemStack best = ItemStack.EMPTY;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(piece.tag) && (best.isEmpty() || rank(stack) > rank(best))) {
                best = stack;
            }
        }
        return best;
    }

    private static int rank(ItemStack stack) {
        Oad2Tier tier = Oad2Items.TIERS.get(stack.getItem());
        if (tier != null) {
            return VANILLA_MATERIALS.size() + tier.ordinal();
        }
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        for (int i = VANILLA_MATERIALS.size() - 1; i >= 0; i--) {
            if (path.startsWith(VANILLA_MATERIALS.get(i) + "_")) {
                return i;
            }
        }
        return -1;
    }

    private Card card(Piece piece) {
        ItemStack stack = shown(piece);
        ItemStack archetype = piece.archetype();
        List<Line> lines = new ArrayList<>();
        for (Stat stat : piece.stats) {
            stat(lines, stat, stack);
        }
        for (ResearchUpgrade upgrade : ResearchUpgrade.values()) {
            upgrade.onlyAt().filter(onlyAt -> !stack.isEmpty() && menu.level(onlyAt, upgrade) > 0 && upgrade.meetsGear(archetype))
                    .ifPresent(onlyAt -> lines.add(unique(upgrade, onlyAt, upgrade.meetsGear(stack))));
        }
        return new Card(stack, piece.emptySprite(), Component.translatable(stack.getItem().getDescriptionId()), lines);
    }

    private static Line unique(ResearchUpgrade upgrade, Oad2Tier onlyAt, boolean active) {
        return new Line(upgrade.displayName().copy().append(":").withColor(active ? onlyAt.researchColor() : INACTIVE)
                .append(Component.literal(" ").append(upgrade.description()).withColor(active ? ResearchTableScreen.TEXT_DIM : INACTIVE)), null);
    }

    /**
     * The total the shown item gets: its base plus research from tiers up to its own, left off when it comes to nothing. Hovering shows
     * the tally, with every tier the player has researched, those above the item's tier greyed out.
     */
    private void stat(List<Line> lines, Stat stat, ItemStack stack) {
        Oad2Tier upTo = Oad2Items.TIERS.get(stack.getItem());
        List<StatTally.Row> rows = new ArrayList<>();
        double total = base(stat, stack);
        if (!stat.percent()) {
            rows.add(new StatTally.Row(icon(stack.getItem()), Component.literal(format(total, false)).withColor(ResearchTableScreen.TEXT_DIM)));
        }
        boolean contributes = false;
        for (Oad2Tier step : Oad2Tier.values()) {
            int level = stat.upgrade == null ? 0 : menu.level(step, stat.upgrade);
            if (level > 0) {
                double amount = stat.upgrade.effects().getFirst().step() * level * (stat == Stat.DAMAGE_REDUCTION ? 1 : multiplier);
                boolean active = upTo != null && step.ordinal() <= upTo.ordinal();
                rows.add(new StatTally.Row(icon(Oad2Items.MATERIALS.get(step)).copy().withColor(active ? 0xFFFFFF : INACTIVE),
                        Component.literal(format(amount, stat.percent())).withColor(active ? step.researchColor() : INACTIVE)));
                total += active ? amount : 0;
                contributes |= active;
            }
        }
        if (total == 0) {
            return;
        }
        int color = !contributes ? INACTIVE : upTo.nameColor();
        Component name = name(stat);
        Component sum = Component.literal(format(total, stat.percent())).withColor(color);
        lines.add(new Line(name.copy().withColor(contributes ? ResearchTableScreen.TEXT : INACTIVE).append(" ").append(sum),
                new StatTally(rows, sum)));
    }

    /** What the worn armor adds up to, and how much of a raw hit it resists, the way the damage pipeline works it out. */
    private Card defense() {
        Defense defense = Defense.of(player);
        int color = defenseColor();
        Component armor = attributeName(Attributes.ARMOR);
        Component protection = Component.translatable("enchantment.minecraft.protection");
        Component reduction = ResearchUpgrade.DAMAGE_REDUCTION.effects().getFirst().statName();
        List<Line> lines = new ArrayList<>();
        lines.add(total(armor, format(defense.armor(), false), Component.translatable("research.oad2.stats.blocks_up_to", format(defense.armorBlocked() * 100, true)),
                defense.armor() > 0, color, null));
        StatTally penetration = new StatTally(List.of(
                row(Component.translatable("research.oad2.stats.base"), format(CombatRules.BASE_ARMOR_TOUGHNESS, false), true),
                row(Component.translatable("research.oad2.stats.toughness_quarter"), format(defense.toughness() / 4, false), defense.toughness() > 0)),
                Component.literal(format(defense.penetrationResistance(), false)).withColor(color));
        lines.add(total(attributeName(Attributes.ARMOR_TOUGHNESS), format(defense.toughness(), false),
                Component.translatable("research.oad2.stats.per_armor", format(defense.penetrationResistance(), false)), defense.toughness() > 0, color, penetration));
        if (defense.protection() > 0) {
            lines.add(total(protection, format(defense.protection(), false), Component.translatable("research.oad2.stats.blocks", format(defense.protectionBlocked() * 100, true)),
                    true, color, null));
        }
        if (defense.reduction() > 0) {
            lines.add(total(reduction, format(defense.reduction(), true), null, true, color, null));
        }
        lines.add(Line.GAP);
        for (float hit : EXAMPLE_HITS) {
            float taken = defense.taken(hit);
            StatTally tally = new StatTally(List.of(
                    row(Component.translatable("research.oad2.stats.hit"), format(hit, false), true),
                    row(armor, format(defense.afterArmor(hit) - hit, false), defense.afterArmor(hit) < hit),
                    row(protection, format(defense.afterProtection(hit) - defense.afterArmor(hit), false), defense.protection() > 0),
                    row(reduction, format(taken - defense.afterProtection(hit), false), defense.reduction() > 0)),
                    Component.literal(format(taken, false)).withColor(color));
            lines.add(total(Component.translatable("research.oad2.stats.example", format(hit, false)), Component.translatable("research.oad2.stats.taken", format(taken, false)),
                    Component.translatable("research.oad2.stats.resisted", format((1 - taken / hit) * 100, true)), taken < hit, color, tally));
        }
        return new Card(new ItemStack(Items.SHIELD), null, Component.translatable("research.oad2.stats.defense"), lines);
    }

    private static Line total(Component name, String value, Component detail, boolean active, int color, StatTally tally) {
        return total(name, Component.literal(value), detail, active, color, tally);
    }

    private static Line total(Component name, Component value, Component detail, boolean active, int color, StatTally tally) {
        MutableComponent text = name.copy().withColor(active ? ResearchTableScreen.TEXT : INACTIVE).append(" ").append(value.copy().withColor(active ? color : INACTIVE));
        if (detail != null) {
            text.append(Component.literal(" · ").append(detail).withColor(active ? ResearchTableScreen.TEXT_DIM : INACTIVE));
        }
        return new Line(text, tally);
    }

    private static StatTally.Row row(Component label, String value, boolean active) {
        return new StatTally.Row(label.copy().withColor(active ? ResearchTableScreen.TEXT : INACTIVE),
                Component.literal(value).withColor(active ? ResearchTableScreen.TEXT_DIM : INACTIVE));
    }

    /** The highest OAD2 tier worn, or plain text for vanilla armor. */
    private int defenseColor() {
        Oad2Tier best = null;
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            ItemStack piece = player.getItemBySlot(slot);
            Oad2Tier tier = Oad2Items.TIERS.get(piece.getItem());
            if (tier != null && Oad2Bonuses.isArmorIn(piece, slot) && (best == null || tier.ordinal() > best.ordinal())) {
                best = tier;
            }
        }
        return best == null ? ResearchTableScreen.TEXT : best.nameColor();
    }

    private static Component icon(Item item) {
        return Component.object(new AtlasSprite(ITEMS_ATLAS, BuiltInRegistries.ITEM.getKey(item).withPrefix("item/")));
    }

    private double base(Stat stat, ItemStack stack) {
        return switch (stat) {
            case DAMAGE -> attribute(stack, Attributes.ATTACK_DAMAGE);
            case EFFICIENCY -> miningSpeed(stack) + NetheriteInfusion.bonuses(stack, NetheriteInfusion.slotFor(stack)).getOrDefault(Attributes.MINING_EFFICIENCY, 0.0);
            case ARMOR -> attribute(stack, Attributes.ARMOR);
            case TOUGHNESS -> attribute(stack, Attributes.ARMOR_TOUGHNESS);
            case DAMAGE_REDUCTION, GROWTH -> 0;
        };
    }

    private static Component name(Stat stat) {
        return switch (stat) {
            case DAMAGE -> attributeName(Attributes.ATTACK_DAMAGE);
            case ARMOR -> attributeName(Attributes.ARMOR);
            case TOUGHNESS -> attributeName(Attributes.ARMOR_TOUGHNESS);
            case EFFICIENCY, DAMAGE_REDUCTION, GROWTH -> stat.upgrade.effects().getFirst().statName();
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
        return total + NetheriteInfusion.bonuses(stack, NetheriteInfusion.slotFor(stack)).getOrDefault(attribute, 0.0);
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
