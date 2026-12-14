package squidsword.oad2.mixin;

import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Unshaken;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    /** Unshaken: burn ticks tilt the camera at a fifth of the usual strength. */
    @ModifyConstant(method = "bobHurt", constant = @Constant(doubleValue = 14.0))
    private double oad2$softenFireTilt(double strength) {
        var player = Minecraft.getInstance().player;
        DamageSource last = player == null ? null : player.getLastDamageSource();
        return last != null && Unshaken.protects(player, last) ? strength * Unshaken.CAMERA_TILT : strength;
    }
}
