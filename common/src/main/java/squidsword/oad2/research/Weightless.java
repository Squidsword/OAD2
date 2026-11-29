package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;

/** Aetherite's Signature upgrade, worn with Aetherite leggings or better: mining at full speed off the ground. */
public final class Weightless {

    public static boolean grounded(Player player, boolean onGround) {
        return onGround || ResearchUpgrade.WEIGHTLESS.isActive(player);
    }
}
