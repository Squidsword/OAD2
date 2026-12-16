package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Herder;
import squidsword.oad2.config.Oad2Config;

@Mixin(TemptGoal.class)
public abstract class TemptGoalMixin {

    @Shadow
    @Final
    protected Mob mob;

    /** Herder: goal-based animals look for food twice as far out. */
    @ModifyExpressionValue(method = "canUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getAttributeValue(Lnet/minecraft/core/Holder;)D"))
    private double oad2$herderRange(double range) {
        return range * Oad2Config.HERDER_RANGE.get();
    }

    @ModifyReturnValue(method = "shouldFollow", at = @At("RETURN"))
    private boolean oad2$herderReach(boolean follows, LivingEntity player) {
        return follows && Herder.reaches(mob, player);
    }
}
