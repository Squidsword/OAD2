package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;

/** Eternium's Signature upgrade, worn with an Eternium helmet: Mending repairs more durability per experience point. */
public final class PrismaticMending {

    public static final int REPAIR_MULTIPLIER = 2;

    public static int repair(Player player, int repair) {
        return ResearchUpgrade.PRISMATIC_MENDING.isActive(player) ? repair * REPAIR_MULTIPLIER : repair;
    }
}
