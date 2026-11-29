package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Ravenous;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {

    /** Ravenous: eating keeps full speed and sprint. */
    @ModifyReturnValue(method = "itemUseSpeedMultiplier", at = @At("RETURN"))
    private float oad2$ravenousSpeed(float multiplier) {
        return Ravenous.unslowed((LocalPlayer) (Object) this) ? 1.0F : multiplier;
    }

    @ModifyReturnValue(method = "isSlowDueToUsingItem", at = @At("RETURN"))
    private boolean oad2$ravenousSprint(boolean slow) {
        return slow && !Ravenous.unslowed((LocalPlayer) (Object) this);
    }
}
