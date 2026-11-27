package squidsword.oad2.tooltip;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.objects.AtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import squidsword.oad2.Oad2Tier;

import java.util.ArrayList;
import java.util.List;

/** "Applies to", then each item with its icon, then a note that higher tiers count too. */
public final class AppliesToTooltip {

    private static final Identifier ITEMS_ATLAS = Identifier.withDefaultNamespace("items");
    private static final int DIM_GRAY = 0x8C8C8C;

    public static List<Component> lines(Oad2Tier tier, List<Item> items) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("tooltip.oad2.applies_to").withStyle(style -> style.withBold(true)).withColor(tier.nameColor()));
        for (Item item : items) {
            Identifier id = BuiltInRegistries.ITEM.getKey(item);
            lines.add(Component.literal(" ")
                    .append(Component.object(new AtlasSprite(ITEMS_ATLAS, id.withPrefix("item/"))))
                    .append(" ")
                    .append(Component.translatable(item.getDescriptionId()).withColor(tier.nameColor())));
        }
        if (tier.next().isPresent()) {
            lines.add(Component.translatable("tooltip.oad2.applies_to.future").withStyle(style -> style.withItalic(true)).withColor(DIM_GRAY));
        }
        return lines;
    }
}
