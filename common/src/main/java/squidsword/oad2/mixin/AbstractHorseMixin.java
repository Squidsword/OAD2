package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Horsemanship;
import squidsword.oad2.research.ResearchUpgrade;

@Mixin(AbstractHorse.class)
public abstract class AbstractHorseMixin {

    /** Horsemanship: tamed horses move faster for a rider with the upgrade. */
    @ModifyReturnValue(method = "getRiddenSpeed", at = @At("RETURN"))
    private float oad2$horsemanshipSpeed(float speed, Player controller) {
        return ((AbstractHorse) (Object) this).isTamed() && ResearchUpgrade.HORSEMANSHIP.isActive(controller) ? speed * (1 + Horsemanship.HORSE_SPEED) : speed;
    }
}
