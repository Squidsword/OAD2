package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;

/** Pink Sapphire's Signature upgrade, worn with Pink Sapphire boots or better: dying drops all your experience instead of a little. */
public final class Afterglow {

    public static int reward(Player player, int reward) {
        return reward > 0 && ResearchUpgrade.AFTERGLOW.isActive(player) ? points(player.experienceLevel, player.experienceProgress) : reward;
    }

    private static int points(int level, float progress) {
        int points = 0;
        for (int i = 0; i < level; i++) {
            points += needed(i);
        }
        return points + Math.round(progress * needed(level));
    }

    private static int needed(int level) {
        if (level >= 30) {
            return 112 + (level - 30) * 9;
        }
        return level >= 15 ? 37 + (level - 15) * 5 : 7 + level * 2;
    }
}
