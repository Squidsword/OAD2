package squidsword.oad2.research;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;

/** Black Opal's Signature upgrade, worn with a Black Opal chestplate or better: Thorns deals double damage. */
public final class Barbed {

    public static final float DAMAGE = 2.0F;

    public static float damage(DamageSource source, float damage) {
        return source.is(DamageTypes.THORNS) && source.getEntity() instanceof Player wearer && ResearchUpgrade.BARBED.isActive(wearer) ? damage * DAMAGE : damage;
    }
}
