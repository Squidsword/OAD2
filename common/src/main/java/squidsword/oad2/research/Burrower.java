package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;
import squidsword.oad2.config.Oad2Config;

/** Mythril's Signature upgrade, worn with Mythril leggings or better: crawling through 1x1 gaps is twice as fast, stacking with Swift Sneak. */
public final class Burrower {


    public static float speed(Player player, float speed) {
        return player.isVisuallyCrawling() && ResearchUpgrade.BURROWER.isActive(player) ? speed * Oad2Config.BURROWER_SPEED.get().floatValue() : speed;
    }
}
