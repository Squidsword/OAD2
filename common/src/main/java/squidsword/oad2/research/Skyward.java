package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;

/** Aetherite's Signature upgrade, worn with an Aetherite helmet or better: elytra boosts sometimes don't use up the firework. */
public final class Skyward {

    public static final float SAVE_CHANCE = 0.4F;

    public static boolean saves(Player player) {
        return ResearchUpgrade.SKYWARD.isActive(player) && player.getRandom().nextFloat() < SAVE_CHANCE;
    }
}
