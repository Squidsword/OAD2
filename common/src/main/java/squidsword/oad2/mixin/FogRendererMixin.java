package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.MoltenCrown;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {

    /** Molten Crown: lava clears to what a spectator sees. The HUD adds back its tint. */
    @ModifyExpressionValue(method = "setupFog", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isSpectator()Z", ordinal = 0))
    private static boolean oad2$moltenCrown(boolean spectator, Camera camera) {
        return spectator || MoltenCrown.sees(camera.getEntity());
    }
}
