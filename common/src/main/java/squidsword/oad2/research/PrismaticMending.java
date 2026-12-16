package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;
import squidsword.oad2.config.Oad2Config;

/** Eternium's Signature upgrade, worn with an Eternium helmet: Mending repairs more durability per experience point. */
public final class PrismaticMending {


    public static int repair(Player player, int repair) {
        return ResearchUpgrade.PRISMATIC_MENDING.isActive(player) ? repair * Oad2Config.PRISMATIC_MENDING_REPAIR.get() : repair;
    }
}
