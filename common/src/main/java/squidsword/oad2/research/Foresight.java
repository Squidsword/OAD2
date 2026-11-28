package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Pink Sapphire's Toolmaking upgrade: the enchanting table reveals one more enchantment for Pink Sapphire gear or better. */
public final class Foresight {

    public static boolean reveals(Player player, ItemStack item) {
        return ResearchUpgrade.FORESIGHT.isActive(player) && ResearchUpgrade.FORESIGHT.meetsGear(item);
    }

    /** Implemented on the enchanting menu by a mixin: the second enchantment each option would give, synced like vanilla's clue. */
    public interface Clues {

        int oad2$secondClue(int option);

        int oad2$secondLevel(int option);
    }
}
