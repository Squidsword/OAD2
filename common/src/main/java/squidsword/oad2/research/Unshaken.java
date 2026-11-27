package squidsword.oad2.research;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Empyrium's Resilience upgrade: while wearing Empyrium boots or better, fire damage neither knocks you back nor resets your momentum. */
public final class Unshaken {

    /** How much of vanilla's damage camera tilt a burn tick keeps. */
    public static final double CAMERA_TILT = 0.1;

    public static boolean protects(LivingEntity entity, DamageSource source) {
        return source.is(DamageTypeTags.IS_FIRE) && entity instanceof Player player && ResearchUpgrade.UNSHAKEN.isActive(player);
    }
}
