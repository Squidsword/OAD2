package squidsword.oad2.tooltip;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.bonus.NetheriteInfusion;
import squidsword.oad2.registry.Oad2Components;
import squidsword.oad2.registry.Oad2Items;

import java.util.List;

public final class Oad2Tooltips {

    private static final int NETHERITE_COLOR = 0x9E8F99;

    public static void modify(ItemStack stack, List<Component> lines) {
        Oad2Tier tier = Oad2Items.TIERS.get(stack.getItem());
        if (tier == null) {
            return;
        }

        lines.set(0, lines.get(0).copy().withColor(tier.nameColor()));

        if (stack.has(Oad2Components.NETHERITE_INFUSED)) {
            lines.add(1, Component.translatable("tooltip.oad2.netherite_infused").withColor(NETHERITE_COLOR));
            NetheriteInfusion.bonuses(stack, NetheriteInfusion.slotFor(stack)).forEach((attribute, amount) -> lines.add(Component.literal(" ")
                    .append(Component.translatable("attribute.modifier.plus.0",
                            ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(attribute.is(Attributes.KNOCKBACK_RESISTANCE) ? amount * 10 : amount),
                            Component.translatable(attribute.value().getDescriptionId())))
                    .withColor(NETHERITE_COLOR)));
        }

        if (stack.getItem() instanceof BlockItem) {
            Item pickaxeMaterial = Oad2Items.previousMaterial(tier);
            lines.add(1, Component.translatable("tooltip.oad2.requires_pickaxe", Component.translatable(pickaxeMaterial.getDescriptionId()))
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
