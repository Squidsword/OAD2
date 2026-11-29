package squidsword.oad2.tooltip;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.objects.AtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import squidsword.oad2.Constants;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.bonus.NetheriteInfusion;
import squidsword.oad2.platform.Services;
import squidsword.oad2.registry.Oad2Components;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.research.ResearchData;
import squidsword.oad2.research.ResearchUpgrade;

import java.util.List;

/** Tooltip layout from docs/tooltip-design.md: bold tier name, tier line, ore requirement, infusion and research bonus lines. */
public final class Oad2Tooltips {

    private static final int NETHERITE_COLOR = 0x9E8F99;
    private static final int WINGED_COLOR = 0xB4A7D6;
    private static final int LABEL_GRAY = 0xAAAAAA;
    private static final int DIM_GRAY = 0x8C8C8C;
    private static final int DIAMOND_AQUA = 0x55FFFF;
    private static final Identifier ITEMS_ATLAS = Identifier.withDefaultNamespace("items");
    private static final Identifier GUI_ATLAS = Identifier.withDefaultNamespace("gui");

    public static void modify(ItemStack stack, List<Component> lines, Player player) {
        Oad2Tier tier = Oad2Items.TIERS.get(stack.getItem());
        if (tier == null) {
            return;
        }
        lines.set(0, lines.get(0).copy().withStyle(style -> style.withBold(true)).withColor(tier.nameColor()));
        lines.add(1, Component.translatable("tooltip.oad2.tier." + kind(stack), tier.numeral()).withColor(tier.subColor()));
        int next = 2;

        if (stack.getItem() instanceof BlockItem) {
            lines.add(next++, requiresPickaxe(tier));
        }

        if (stack.has(DataComponents.GLIDER)) {
            lines.add(next++, Component.translatable("tooltip.oad2.winged").withColor(WINGED_COLOR));
        }

        if (stack.has(Oad2Components.NETHERITE_INFUSED)) {
            lines.add(next, Component.translatable("tooltip.oad2.netherite_infused").withColor(NETHERITE_COLOR));
            NetheriteInfusion.bonuses(stack, NetheriteInfusion.slotFor(stack)).forEach((attribute, amount) -> lines.add(Component.literal(" ")
                    .append(Component.translatable("attribute.modifier.plus.0",
                            ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(attribute.is(Attributes.KNOCKBACK_RESISTANCE) ? amount * 10 : amount),
                            Component.translatable(attribute.value().getDescriptionId())))
                    .withColor(NETHERITE_COLOR)));
        }

        if (player != null) {
            ResearchData research = Services.PLATFORM.getResearch(player);
            for (ResearchUpgrade upgrade : ResearchUpgrade.values()) {
                if (upgrade.meetsGear(stack) && hasUnique(research, upgrade)) {
                    lines.add(uniqueLine(upgrade, tier));
                }
            }
            for (ResearchUpgrade upgrade : researchFor(stack)) {
                for (int i = 0; i < upgrade.effects().size(); i++) {
                    double value = research.value(upgrade, i, tier);
                    if (value > 0) {
                        lines.add(researchLine(upgrade.effects().get(i), value, tier));
                    }
                }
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

    private static Component uniqueLine(ResearchUpgrade upgrade, Oad2Tier tier) {
        return Component.literal(" ").append(Component.object(new AtlasSprite(GUI_ATLAS, Constants.id("icon/research"))))
                .append(" ")
                .append(upgrade.displayName().copy().withColor(tier.researchColor()))
                .append(Component.translatable("tooltip.oad2.research").withColor(DIM_GRAY));
    }

    private static String kind(ItemStack stack) {
        if (stack.getItem() instanceof SmithingTemplateItem) {
            return "upgrade";
        }
        if (stack.getItem() instanceof BlockItem) {
            return "ore";
        }
        if (Oad2Items.MATERIALS.containsValue(stack.getItem())) {
            return "gem";
        }
        return NetheriteInfusion.slotFor(stack).isArmor() ? "armor" : "tool";
    }

    private static Component requiresPickaxe(Oad2Tier tier) {
        Identifier sprite = tier.previous()
                .map(previous -> Constants.id("item/" + previous.id() + "_pickaxe"))
                .orElse(Identifier.withDefaultNamespace("item/diamond_pickaxe"));
        int color = tier.previous().map(Oad2Tier::nameColor).orElse(DIAMOND_AQUA);
        Component pickaxe = Component.translatable("tooltip.oad2.pickaxe", Component.translatable(Oad2Items.previousMaterial(tier).getDescriptionId()))
                .withColor(color);
        return Component.translatable("tooltip.oad2.requires").withColor(LABEL_GRAY)
                .append(Component.object(new AtlasSprite(ITEMS_ATLAS, sprite)))
                .append(" ")
                .append(pickaxe);
    }

    /** The research upgrades that act on this item while it's held or worn. */
    public static List<ResearchUpgrade> researchFor(ItemStack stack) {
        if (NetheriteInfusion.slotFor(stack).isArmor()) {
            return List.of(ResearchUpgrade.TOUGHNESS, ResearchUpgrade.DAMAGE_REDUCTION);
        }
        if (stack.is(ItemTags.SWORDS)) {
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
        String amount = "+" + ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(value) + (effect.percent() ? "%" : "");
        MutableComponent line = Component.literal(" ").append(Component.object(new AtlasSprite(GUI_ATLAS, Constants.id("icon/research"))))
                .append(" ");
        return line.append(Component.literal(amount + " ").append(effect.displayName()).withColor(tier.researchColor()))
                .append(Component.translatable("tooltip.oad2.research").withColor(DIM_GRAY));
    }
}
