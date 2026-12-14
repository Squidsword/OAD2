package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;

/** Mythril's Signature upgrade, worn with Mythril leggings or better: crawling through 1x1 gaps is twice as fast, stacking with Swift Sneak. */
public final class Burrower {

    public static final float MULTIPLIER = 2.0F;

    public static float speed(Player player, float speed) {
        return player.isVisuallyCrawling() && ResearchUpgrade.BURROWER.isActive(player) ? speed * MULTIPLIER : speed;
    }
}
