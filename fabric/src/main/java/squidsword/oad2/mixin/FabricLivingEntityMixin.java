package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.ResearchDamage;

/** NeoForge discards this method's result and applies the same reduction from LivingDamageEvent.Pre instead. */
@Mixin(LivingEntity.class)
public abstract class FabricLivingEntityMixin {

    @ModifyReturnValue(method = "getDamageAfterMagicAbsorb", at = @At("RETURN"))
    private float oad2$researchDamageReduction(float damage) {
        return ResearchDamage.reduce((LivingEntity) (Object) this, damage);
    }
}
