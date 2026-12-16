package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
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
    protected PathfinderMob mob;

    /** Herder: goal-based animals look for food thrice as far out. */
    @ModifyArg(method = "canUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getNearestPlayer(Lnet/minecraft/world/entity/ai/targeting/TargetingConditions;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/entity/player/Player;"))
    private TargetingConditions oad2$herderRange(TargetingConditions conditions) {
        return conditions.copy().range(Herder.VANILLA_RANGE * Oad2Config.HERDER_RANGE.get());
    }

    @ModifyReturnValue(method = "shouldFollow", at = @At("RETURN"))
    private boolean oad2$herderReach(boolean follows, LivingEntity player) {
        return follows && Herder.reaches(mob, player);
    }
}
