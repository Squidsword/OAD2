package squidsword.oad2.research;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;

/** Mythril's Signature upgrade, worn with Mythril boots or better: eating and drinking no longer slow you down. */
public final class Ravenous {

    public static boolean unslowed(Player player) {
        return player.getUseItem().has(DataComponents.CONSUMABLE) && ResearchUpgrade.RAVENOUS.isActive(player);
    }
}
