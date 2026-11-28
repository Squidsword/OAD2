package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.level.ServerExplosion;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Unshaken;

@Mixin(ServerExplosion.class)
public abstract class ServerExplosionMixin {

    @Shadow
    @Final
    private DamageSource damageSource;

    /** Unshaken: fireball blasts treat the player as fully explosion-knockback resistant. NeoForge moves the body into hurtEntities(List). */
    @WrapOperation(method = {"hurtEntities()V", "hurtEntities(Ljava/util/List;)V"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getAttributeValue(Lnet/minecraft/core/Holder;)D"))
    private double oad2$unshaken(LivingEntity entity, Holder<Attribute> attribute, Operation<Double> original) {
        return Unshaken.protects(entity, damageSource) ? 1.0 : original.call(entity, attribute);
    }
}
