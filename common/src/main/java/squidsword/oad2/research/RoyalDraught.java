package squidsword.oad2.research;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Pink Sapphire's Resilience upgrade, worn with a Pink Sapphire chestplate or better: potions you drink or splash last longer. */
public final class RoyalDraught {

    public static final float DURATION_BONUS = 0.4F;

    /** Set while a drunk or splashed potion hands out its effects, so only those are lengthened. */
    private static final ThreadLocal<Boolean> APPLYING_POTION = ThreadLocal.withInitial(() -> false);

    public static void applyingPotion(boolean applying) {
        APPLYING_POTION.set(applying);
    }

    public static MobEffectInstance lengthen(LivingEntity entity, MobEffectInstance effect) {
        if (!APPLYING_POTION.get() || effect.isInfiniteDuration() || !effect.getEffect().value().isBeneficial()
                || !(entity instanceof Player player) || !ResearchUpgrade.ROYAL_DRAUGHT.isActive(player)) {
            return effect;
        }
        return new MobEffectInstance(effect.getEffect(), Math.round(effect.getDuration() * (1 + DURATION_BONUS)), effect.getAmplifier(),
                effect.isAmbient(), effect.isVisible(), effect.showIcon());
    }
}
