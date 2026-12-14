package squidsword.oad2.mixin;

import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squidsword.oad2.research.MoltenEdge;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {

    /** Molten Edge: a Flame arrow it lit passes its faster fire to what it hits. */
    @Inject(method = "onHitEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;igniteForSeconds(F)V", shift = At.Shift.AFTER))
    private void oad2$moltenFlame(EntityHitResult hitResult, CallbackInfo ci) {
        if (((MoltenEdge.Burning) this).oad2$isMoltenBurning()) {
            ((MoltenEdge.Burning) hitResult.getEntity()).oad2$setMoltenBurning(true);
        }
    }
}
