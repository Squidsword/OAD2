package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.ResearchDamage;
import squidsword.oad2.research.SignatureCollection;

/** NeoForge discards this method's result and applies the same boost and reduction from LivingDamageEvent.Pre instead. */
@Mixin(LivingEntity.class)
public abstract class FabricLivingEntityMixin {

    @ModifyReturnValue(method = "getDamageAfterMagicAbsorb", at = @At("RETURN"))
    private float oad2$researchDamageReduction(float damage, DamageSource source) {
        return ResearchDamage.reduce((LivingEntity) (Object) this, SignatureCollection.damage(source, damage));
    }
}
