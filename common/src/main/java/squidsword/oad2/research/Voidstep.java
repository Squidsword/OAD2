package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;

/** Black Opal's Resilience upgrade, worn with Black Opal boots or better: ender pearls no longer hurt you when you land. */
public final class Voidstep {

    public static boolean protects(Player player) {
        return ResearchUpgrade.VOIDSTEP.isActive(player);
    }
}
