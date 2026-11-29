package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;

/** Pink Sapphire's Toolmaking upgrade, worn with a Pink Sapphire helmet or better: the enchanting table reveals one more enchantment for anything. */
public final class Foresight {

    public static boolean reveals(Player player) {
        return ResearchUpgrade.FORESIGHT.isActive(player);
    }

    /** Implemented on the enchanting menu by a mixin: the second enchantment each option would give, synced like vanilla's clue. */
    public interface Clues {

        int oad2$secondClue(int option);

        int oad2$secondLevel(int option);
    }
}
