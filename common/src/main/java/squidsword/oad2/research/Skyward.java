package squidsword.oad2.research;

import net.minecraft.world.entity.player.Player;
import squidsword.oad2.config.Oad2Config;

/** Aetherite's Signature upgrade, worn with an Aetherite helmet or better: elytra boosts sometimes don't use up the firework. */
public final class Skyward {


    public static boolean saves(Player player) {
        return ResearchUpgrade.SKYWARD.isActive(player) && player.getRandom().nextFloat() < Oad2Config.SKYWARD_SAVE_CHANCE.get().floatValue();
    }
}
