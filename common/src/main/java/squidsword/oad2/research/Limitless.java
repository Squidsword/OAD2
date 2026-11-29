package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;

/** Eternium's Toolmaking upgrade, worn with Eternium leggings: anvil work is no longer capped at 40 levels. */
public final class Limitless {

    public static boolean uncapped(Player player) {
        return ResearchUpgrade.LIMITLESS.isActive(player);
    }
}
