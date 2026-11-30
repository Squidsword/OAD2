package squidsword.oad2.research;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Eternium's Signature upgrade, worn with an Eternium chestplate: Totems of Undying sometimes survive being used. */
public final class Undying {

    public static final float SAVE_CHANCE = 0.4F;

    public static boolean saves(LivingEntity entity) {
        return entity instanceof Player player && ResearchUpgrade.UNDYING.isActive(player) && entity.getRandom().nextFloat() < SAVE_CHANCE;
    }
}
