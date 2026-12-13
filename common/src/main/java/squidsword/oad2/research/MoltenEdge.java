package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;

/** Empyrium's Signature upgrade: fire lit by Fire Aspect on an Empyrium sword, axe or spear or better, or by Flame on any bow, burns 40% faster. */
public final class MoltenEdge {

    /** Ticks between burn damage, down from vanilla's 20. */
    public static final int BURN_INTERVAL = 14;

    public static boolean ignites(EnchantedItemInUse item) {
        return item.owner() instanceof Player player && ResearchUpgrade.MOLTEN_EDGE.isActive(player) && ResearchUpgrade.MOLTEN_EDGE.meetsGear(item.itemStack());
    }

    /** Implemented on every entity by a mixin: whether its current fire was lit by Molten Edge. */
    public interface Burning {

        boolean oad2$isMoltenBurning();

        void oad2$setMoltenBurning(boolean burning);
    }
}
