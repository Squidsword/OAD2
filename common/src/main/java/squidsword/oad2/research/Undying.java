package squidsword.oad2.research;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import squidsword.oad2.config.Oad2Config;

/** Eternium's Signature upgrade, worn with an Eternium chestplate: Totems of Undying sometimes survive being used. */
public final class Undying {


    public static boolean saves(LivingEntity entity) {
        return entity instanceof Player player && ResearchUpgrade.UNDYING.isActive(player) && entity.getRandom().nextFloat() < Oad2Config.UNDYING_SAVE_CHANCE.get().floatValue();
    }
}
