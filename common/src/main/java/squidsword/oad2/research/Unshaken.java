package squidsword.oad2.research;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.platform.Services;

/** Empyrium's Resilience upgrade: fire damage neither knocks you back nor resets your momentum. */
public final class Unshaken {

    public static boolean protects(LivingEntity entity, DamageSource source) {
        return source.is(DamageTypeTags.IS_FIRE) && entity instanceof Player player
                && Services.PLATFORM.getResearch(player).has(ResearchUpgrade.UNSHAKEN, Oad2Tier.EMPYRIUM);
    }
}
