package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.component.AttackRange;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.bonus.Oad2Bonuses;

@Mixin(AttackRange.class)
public abstract class AttackRangeMixin {

    /** Attack reach research stretches a held OAD2 spear's own range. Client aim and server checks both read it here. */
    @ModifyReturnValue(method = "effectiveMaxRange", at = @At("RETURN"))
    private float oad2$spearReach(float range, @Local(argsOnly = true) Entity entity) {
        return range + Oad2Bonuses.spearReach(entity);
    }
}
