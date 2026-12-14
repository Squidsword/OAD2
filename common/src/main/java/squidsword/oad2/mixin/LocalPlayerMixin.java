package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Ravenous;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {

    /** Ravenous: eating and drinking keep most of the player's speed. */
    @ModifyReturnValue(method = "itemUseSpeedMultiplier", at = @At("RETURN"))
    private float oad2$ravenous(float multiplier) {
        return Ravenous.unslowed((LocalPlayer) (Object) this) ? Ravenous.SPEED : multiplier;
    }
}
