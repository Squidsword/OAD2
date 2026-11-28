package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;

/** Empyrium's Toolmaking upgrade: Fire Aspect on an Empyrium sword or axe or better burns twice as long. */
public final class MoltenEdge {

    public static final float BURN_MULTIPLIER = 2;

    public static boolean burns(EnchantedItemInUse item) {
        return item.owner() instanceof Player player && ResearchUpgrade.MOLTEN_EDGE.isActive(player) && ResearchUpgrade.MOLTEN_EDGE.meetsGear(item.itemStack());
    }
}
