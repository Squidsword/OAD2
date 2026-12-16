package squidsword.oad2.mixin;

import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Ravenous;
import squidsword.oad2.research.MoltenCore;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import squidsword.oad2.config.Oad2Config;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {

    /** Ravenous: eating and drinking keep most of the player's speed. */
    @ModifyConstant(method = "aiStep", constant = @Constant(floatValue = 0.2F))
    private float oad2$ravenous(float multiplier) {
        return Ravenous.unslowed((LocalPlayer) (Object) this) ? Oad2Config.RAVENOUS_SPEED.get().floatValue() : multiplier;
    }

    /** Molten Core: hunger no longer stops the player sprinting. Vanilla checks this only on the client, which then tells the server. */
    @ModifyReturnValue(method = "hasEnoughFoodToStartSprinting", at = @At("RETURN"))
    private boolean oad2$moltenCore(boolean enough) {
        return enough || MoltenCore.sprints((LocalPlayer) (Object) this);
    }
}
