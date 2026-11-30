package squidsword.oad2.research;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import net.minecraft.world.entity.player.Player;

/** Empyrium's Signature upgrade: while wearing Empyrium leggings or better, damage over time (burning, poison, wither, drowning, starvation) and fireball blasts neither knock you back nor reset your momentum. */
public final class Unshaken {

    /** How much of vanilla's damage camera tilt a burn tick keeps. */
    public static final double CAMERA_TILT = 0.1;

    public static boolean protects(LivingEntity entity, DamageSource source) {
        return (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypes.WITHER) || source.is(DamageTypes.MAGIC) || source.is(DamageTypes.DROWN) || source.is(DamageTypes.STARVE)
                || source.is(DamageTypeTags.IS_EXPLOSION) && source.getDirectEntity() instanceof Fireball)
                && entity instanceof Player player && ResearchUpgrade.UNSHAKEN.isActive(player);
    }
}
