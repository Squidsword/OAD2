package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.sensing.TemptingSensor;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Herder;
import squidsword.oad2.config.Oad2Config;

@Mixin(TemptingSensor.class)
public abstract class TemptingSensorMixin {

    /** Herder: brain-based animals look for food twice as far out. */
    @ModifyExpressionValue(method = "doTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/PathfinderMob;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/PathfinderMob;getAttributeValue(Lnet/minecraft/core/Holder;)D"))
    private double oad2$herderRange(double range) {
        return range * Oad2Config.HERDER_RANGE.get();
    }

    @ModifyReturnValue(method = "playerHoldingTemptation", at = @At("RETURN"))
    private boolean oad2$herderReach(boolean holding, PathfinderMob mob, Player player) {
        return holding && Herder.reaches(mob, player);
    }
}
