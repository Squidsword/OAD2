package squidsword.oad2.tooltip;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import squidsword.oad2.Oad2Tier;

import java.util.ArrayList;
import java.util.List;

/** "Applies to", then each item with its icon, then a note that higher tiers count too. */
public final class AppliesToTooltip {

    private static final int DIM_GRAY = 0x8C8C8C;

    public static List<Component> lines(Oad2Tier tier, List<Item> items) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("tooltip.oad2.applies_to").withStyle(style -> style.withBold(true)).withColor(tier.nameColor()));
        for (Item item : items) {
            lines.add(Component.literal(" ")
                    .append(Oad2Tooltips.itemIcon(item))
                    .append(" ")
                    .append(Component.translatable(item.getDescriptionId()).withColor(tier.nameColor())));
        }
        if (tier.next().isPresent()) {
            lines.add(Component.translatable("tooltip.oad2.applies_to.future").withStyle(style -> style.withItalic(true)).withColor(DIM_GRAY));
        }
        return lines;
    }
}
