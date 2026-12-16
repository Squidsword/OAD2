package squidsword.oad2.research;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.ArmorItem;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.Oad2ToolType;
import squidsword.oad2.bonus.Oad2Bonuses;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.tooltip.Oad2Tooltips;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** The Stats tab: the gear the player has on them, every research bonus they own, and which of it that gear actually gets. */
final class ResearchStats {

    /** Research the shown item is too low a tier for, or that doesn't work through it. */
    private static final int INACTIVE = 0x5E5868;
    /** Vanilla gear ranks below every OAD2 tier, in this order. */
    private static final List<String> VANILLA_MATERIALS = List.of("wooden", "golden", "stone", "copper", "iron", "diamond", "netherite");
    private static final float[] EXAMPLE_HITS = {10, 20, 40};
    private static final Oad2Tier TOP = Oad2Tier.values()[Oad2Tier.values().length - 1];

    /** A card's stat line: the item's own value, plus the research that raises it. */
    private enum Stat {
        DAMAGE(ResearchUpgrade.COMBAT, 0), ATTACK_REACH(ResearchUpgrade.COMBAT, 1), EFFICIENCY(ResearchUpgrade.EXCAVATION, 0),
        BLOCK_REACH(ResearchUpgrade.EXCAVATION, 1), EXTRA_DROP(ResearchUpgrade.BONUS_ORE, 0), ARMOR(null, 0), TOUGHNESS(ResearchUpgrade.TOUGHNESS, 0),
        DAMAGE_REDUCTION(ResearchUpgrade.DAMAGE_REDUCTION, 0), GROWTH(ResearchUpgrade.CROP_HARVEST, 0), EXPERIENCE(ResearchUpgrade.CROP_HARVEST, 1);

        private final ResearchUpgrade upgrade;
        private final int effect;

        Stat(ResearchUpgrade upgrade, int effect) {
            this.upgrade = upgrade;
            this.effect = effect;
        }

        ResearchUpgrade.Effect effect() {
            return upgrade.effects().get(effect);
        }

        boolean percent() {
            return upgrade != null && effect().percent();
        }

        /** Stats that start from the player, not the item, only show once research raises them. */
        boolean fromPlayer() {
            return upgrade != null && effect().base() > 0;
        }
    }

    private enum Piece {
        SWORD(Oad2ToolType.SWORD, ItemTags.SWORDS, Stat.DAMAGE, Stat.ATTACK_REACH),
        AXE(Oad2ToolType.AXE, ItemTags.AXES, Stat.DAMAGE, Stat.BLOCK_REACH, Stat.EXTRA_DROP),
        PICKAXE(Oad2ToolType.PICKAXE, ItemTags.PICKAXES, Stat.EFFICIENCY, Stat.BLOCK_REACH, Stat.EXTRA_DROP),
        SHOVEL(Oad2ToolType.SHOVEL, ItemTags.SHOVELS, Stat.EFFICIENCY, Stat.BLOCK_REACH), HOE(Oad2ToolType.HOE, ItemTags.HOES, Stat.GROWTH, Stat.EXPERIENCE),
        HELMET(ArmorItem.Type.HELMET), CHESTPLATE(ArmorItem.Type.CHESTPLATE), LEGGINGS(ArmorItem.Type.LEGGINGS), BOOTS(ArmorItem.Type.BOOTS);

        private final Oad2ToolType tool;
        private final TagKey<Item> tag;
        private final ArmorItem.Type armor;
        private final List<Stat> stats;

        Piece(Oad2ToolType tool, TagKey<Item> tag, Stat... stats) {
            this.tool = tool;
            this.tag = tag;
            this.armor = null;
            this.stats = List.of(stats);
        }

        Piece(ArmorItem.Type armor) {
            this.tool = null;
            this.tag = null;
            this.armor = armor;
            this.stats = List.of(Stat.ARMOR, Stat.TOUGHNESS, Stat.DAMAGE_REDUCTION);
        }

        /** The top-tier item of this type, which every research and signature for the type works through. */
        ItemStack archetype() {
            return new ItemStack(tool != null ? Oad2Items.TOOLS.get(TOP).get(tool) : Oad2Items.ARMOR.get(TOP).get(armor));
        }

        /** The vanilla empty-slot icon on the block atlas, like an empty armor slot's. */
        ResourceLocation emptySprite() {
            return ResourceLocation.withDefaultNamespace((armor != null ? "item/empty_armor_slot_" : "item/empty_slot_") + name().toLowerCase(Locale.ROOT));
        }
    }

    /** An empty stack means the player has none of this piece. Details, when set, sit behind a "?" after the title. */
    record Card(ItemStack stack, ResourceLocation emptySprite, Component title, List<Line> lines, Component details) {

        Card(ItemStack stack, ResourceLocation emptySprite, Component title, List<Line> lines) {
            this(stack, emptySprite, title, lines, null);
        }

        Oad2Tier tier() {
            return Oad2Items.TIERS.get(stack.getItem());
        }
    }

    /** Stat lines carry the tally shown on hover. Unique lines have none. */
    /** A card line, with either a tally or a plain tooltip shown on hover. */
    record Line(Component text, StatTally tally, Component tooltip) {

        /** A short break between a card's sections. */
        static final Line GAP = new Line(Component.empty(), null);

        Line(Component text, StatTally tally) {
            this(text, tally, null);
        }
    }

    private final Player player;
    private final ResearchData research;

    private ResearchStats(Player player) {
        this.player = player;
        this.research = Services.PLATFORM.getResearch(player);
    }

    static List<Card> cards(Player player) {
        ResearchStats stats = new ResearchStats(player);
        List<Card> cards = new ArrayList<>(Arrays.stream(Piece.values()).map(stats::card).toList());
        cards.add(stats.defense());
        cards.add(stats.collection());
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
        for (ResearchUpgrade upgrade : ResearchUpgrade.byTier()) {
            upgrade.onlyAt().filter(onlyAt -> !stack.isEmpty() && research.level(onlyAt, upgrade) > 0 && upgrade.meetsGear(archetype))
                    .ifPresent(onlyAt -> lines.add(unique(upgrade, onlyAt, upgrade.meetsGear(stack))));
        }
        return new Card(stack, piece.emptySprite(), Component.translatable(stack.getItem().getDescriptionId()), lines);
    }

    /** Stats the Signature Collection multiplies after everything else. Its ore drops reach pickaxes, not the logs an axe's Bonus Ore covers. */
    private static boolean collected(Stat stat, ItemStack stack) {
        return !stack.isEmpty() && (stat == Stat.GROWTH || stat == Stat.EXPERIENCE || stat == Stat.EXTRA_DROP && stack.is(ItemTags.PICKAXES));
    }

    private static Line unique(ResearchUpgrade upgrade, Oad2Tier onlyAt, boolean active) {
        return new Line(upgrade.displayName().copy().withColor(active ? onlyAt.researchColor() : INACTIVE), null, upgrade.description());
    }

    /**
     * The total the shown item gets: its base plus research from tiers up to its own, left off when it comes to nothing. Base values read
     * plain and boosted ones take the tier's color. Hovering shows the tally, with researched tiers above the item's own greyed out.
     */
    private void stat(List<Line> lines, Stat stat, ItemStack stack) {
        Oad2Tier upTo = Oad2Items.TIERS.get(stack.getItem());
        List<StatTally.Row> rows = new ArrayList<>();
        double total = base(stat, stack);
        if (!stat.percent()) {
            Component label = stat.fromPlayer() ? Component.translatable("research.oad2.stats.base") : Oad2Tooltips.itemIcon(stack.getItem());
            rows.add(new StatTally.Row(label, Component.literal(Oad2Tooltips.amount(total, false)).withColor(ResearchWidgets.TEXT_DIM)));
        }
        double enchanted = enchanted(stat, stack);
        if (enchanted > 0) {
            rows.add(new StatTally.Row(Oad2Tooltips.itemIcon(Items.ENCHANTED_BOOK), Component.literal(Oad2Tooltips.amount(enchanted, false)).withColor(ResearchWidgets.TEXT_DIM)));
            total += enchanted;
        }
        boolean contributes = false;
        for (Oad2Tier step : Oad2Tier.values()) {
            int level = stat.upgrade == null ? 0 : research.level(step, stat.upgrade);
            if (level > 0) {
                double amount = stat.effect().step() * level * research.singularityMultiplier(stat.upgrade);
                boolean active = upTo != null && step.ordinal() <= upTo.ordinal();
                rows.add(new StatTally.Row(Oad2Tooltips.itemIcon(Oad2Items.MATERIALS.get(step)).copy().withColor(active ? 0xFFFFFF : INACTIVE),
                        Component.literal(Oad2Tooltips.amount(amount, stat.percent())).withColor(active ? step.researchColor() : INACTIVE)));
                total += active ? amount : 0;
                contributes |= active;
            }
        }
        double multiplier = collected(stat, stack) ? 1 + SignatureCollection.percent(research) / 100 : 1;
        if (multiplier == 1 && (total == 0 || stat.fromPlayer() && !contributes)) {
            return;
        }
        int color = contributes ? upTo.nameColor() : ResearchWidgets.TEXT;
        if (multiplier > 1) {
            rows.add(StatTally.Row.RULE);
            rows.add(new StatTally.Row(Component.empty(), Component.literal(Oad2Tooltips.amount(total, true)).withColor(ResearchWidgets.TEXT_DIM)));
            rows.add(new StatTally.Row(Oad2Tooltips.itemIcon(Items.NETHER_STAR),
                    Component.literal("×" + Oad2Tooltips.amount(multiplier, false)).withColor(ResearchWidgets.MASTERED)));
            total = ((1 + total / 100) * multiplier - 1) * 100;
        }
        Component name = name(stat);
        Component sum = Component.literal(Oad2Tooltips.amount(total, stat.percent())).withColor(color);
        lines.add(new Line(name.copy().withColor(ResearchWidgets.TEXT).append(" ").append(sum), new StatTally(rows, sum)));
    }

    /** What the worn armor adds up to, and how much of a raw hit it resists, the way the damage pipeline works it out. */
    private Card defense() {
        Defense defense = Defense.of(player);
        int color = defenseColor();
        Component armor = attributeName(Attributes.ARMOR);
        Component protection = Component.translatable("enchantment.minecraft.protection");
        Component reduction = ResearchUpgrade.DAMAGE_REDUCTION.effects().getFirst().statName();
        List<Line> lines = new ArrayList<>();
        lines.add(total(armor, Oad2Tooltips.amount(defense.armor(), false), Component.translatable("research.oad2.stats.blocks_up_to", Oad2Tooltips.amount(defense.armorBlocked() * 100, true)),
                defense.armor() > 0, color, null));
        StatTally penetration = new StatTally(List.of(
                row(Component.translatable("research.oad2.stats.base"), Oad2Tooltips.amount(CombatRules.BASE_ARMOR_TOUGHNESS, false), true),
                row(Component.translatable("research.oad2.stats.toughness_quarter"), Oad2Tooltips.amount(defense.toughness() / 4, false), defense.toughness() > 0)),
                Component.literal(Oad2Tooltips.amount(defense.penetrationResistance(), false)).withColor(color));
        lines.add(total(attributeName(Attributes.ARMOR_TOUGHNESS), Oad2Tooltips.amount(defense.toughness(), false),
                Component.translatable("research.oad2.stats.per_armor", Oad2Tooltips.amount(defense.penetrationResistance(), false)), defense.toughness() > 0, color, penetration));
        if (defense.protection() > 0) {
            lines.add(total(protection, Oad2Tooltips.amount(defense.protection(), false), Component.translatable("research.oad2.stats.blocks", Oad2Tooltips.amount(defense.protectionBlocked() * 100, true)),
                    true, color, null));
        }
        if (defense.reduction() > 0) {
            lines.add(total(reduction, Oad2Tooltips.amount(defense.reduction(), true), null, true, color, null));
        }
        lines.add(Line.GAP);
        for (float hit : EXAMPLE_HITS) {
            float taken = defense.taken(hit);
            StatTally tally = new StatTally(List.of(
                    row(Component.translatable("research.oad2.stats.hit"), Oad2Tooltips.amount(hit, false), true),
                    row(armor, Oad2Tooltips.amount(defense.afterArmor(hit) - hit, false), defense.afterArmor(hit) < hit),
                    row(protection, Oad2Tooltips.amount(defense.afterProtection(hit) - defense.afterArmor(hit), false), defense.protection() > 0),
                    row(reduction, Oad2Tooltips.amount(taken - defense.afterProtection(hit), false), defense.reduction() > 0)),
                    Component.literal(Oad2Tooltips.amount(taken, false)).withColor(color));
            lines.add(total(Component.translatable("research.oad2.stats.example", Oad2Tooltips.amount(hit, false)), Component.translatable("research.oad2.stats.taken", Oad2Tooltips.amount(taken, false)),
                    Component.translatable("research.oad2.stats.resisted", Oad2Tooltips.amount((1 - taken / hit) * 100, true)), taken < hit, color, tally));
        }
        return new Card(new ItemStack(Items.SHIELD), null, Component.translatable("research.oad2.stats.defense"), lines);
    }

    /** The Signature Collection's five final multipliers, each 1% per Signature owned. */
    private Card collection() {
        int owned = SignatureCollection.owned(research);
        String value = "+" + Oad2Tooltips.amount(SignatureCollection.percent(research), true);
        List<Line> lines = new ArrayList<>();
        for (String stat : SignatureCollection.STATS) {
            lines.add(total(Component.translatable("research.oad2.collection." + stat), value, null, owned > 0, ResearchWidgets.MASTERED, null));
        }
        return new Card(new ItemStack(Items.NETHER_STAR), null, Component.translatable("research.oad2.stats.collection", owned, SignatureCollection.signatures().size()), lines,
                SignatureCollection.details(research));
    }

    private static Line total(Component name, String value, Component detail, boolean active, int color, StatTally tally) {
        return total(name, Component.literal(value), detail, active, color, tally);
    }

    private static Line total(Component name, Component value, Component detail, boolean active, int color, StatTally tally) {
        MutableComponent text = name.copy().withColor(active ? ResearchWidgets.TEXT : INACTIVE).append(" ").append(value.copy().withColor(active ? color : INACTIVE));
        if (detail != null) {
            text.append(Component.literal(" · ").append(detail).withColor(active ? ResearchWidgets.TEXT_DIM : INACTIVE));
        }
        return new Line(text, tally);
    }

    private static StatTally.Row row(Component label, String value, boolean active) {
        return new StatTally.Row(label.copy().withColor(active ? ResearchWidgets.TEXT : INACTIVE),
                Component.literal(value).withColor(active ? ResearchWidgets.TEXT_DIM : INACTIVE));
    }

    /** The highest OAD2 tier worn, or plain text for vanilla armor. */
    private int defenseColor() {
        Oad2Tier best = null;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack piece = player.getItemBySlot(slot);
            Oad2Tier tier = Oad2Items.TIERS.get(piece.getItem());
            if (tier != null && Oad2Bonuses.isArmorIn(piece, slot) && (best == null || tier.ordinal() > best.ordinal())) {
                best = tier;
            }
        }
        return best == null ? ResearchWidgets.TEXT : best.nameColor();
    }

    private double base(Stat stat, ItemStack stack) {
        return switch (stat) {
            case DAMAGE -> attribute(stack, Attributes.ATTACK_DAMAGE);
            case EFFICIENCY -> miningSpeed(stack) + attribute(stack, Attributes.MINING_EFFICIENCY);
            case ARMOR -> attribute(stack, Attributes.ARMOR);
            case TOUGHNESS -> attribute(stack, Attributes.ARMOR_TOUGHNESS);
            case ATTACK_REACH, BLOCK_REACH -> stat.effect().base();
            case EXTRA_DROP, DAMAGE_REDUCTION, GROWTH, EXPERIENCE -> 0;
        };
    }

    /** What the stack's enchantments add to the stat, like Efficiency's mining efficiency. */
    private static double enchanted(Stat stat, ItemStack stack) {
        Holder<Attribute> attribute = switch (stat) {
            case DAMAGE -> Attributes.ATTACK_DAMAGE;
            case EFFICIENCY -> Attributes.MINING_EFFICIENCY;
            case ARMOR -> Attributes.ARMOR;
            case TOUGHNESS -> Attributes.ARMOR_TOUGHNESS;
            case ATTACK_REACH, BLOCK_REACH, EXTRA_DROP, DAMAGE_REDUCTION, GROWTH, EXPERIENCE -> null;
        };
        if (attribute == null) {
            return 0;
        }
        double[] total = {0};
        EnchantmentHelper.forEachModifier(stack, Oad2Bonuses.slotFor(stack), (holder, modifier) -> {
            if (holder.is(attribute) && modifier.operation() == AttributeModifier.Operation.ADD_VALUE) {
                total[0] += modifier.amount();
            }
        });
        return total[0];
    }

    private static Component name(Stat stat) {
        return switch (stat) {
            case DAMAGE -> attributeName(Attributes.ATTACK_DAMAGE);
            case ARMOR -> attributeName(Attributes.ARMOR);
            case TOUGHNESS -> attributeName(Attributes.ARMOR_TOUGHNESS);
            case EFFICIENCY, ATTACK_REACH, BLOCK_REACH, EXTRA_DROP, DAMAGE_REDUCTION, GROWTH, EXPERIENCE -> stat.effect().statName();
        };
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
