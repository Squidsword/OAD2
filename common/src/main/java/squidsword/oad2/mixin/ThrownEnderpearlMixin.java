package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Voidstep;

@Mixin(ThrownEnderpearl.class)
public abstract class ThrownEnderpearlMixin {

    /** Voidstep: the landing doesn't hurt. */
    @WrapOperation(method = "onHit", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private boolean oad2$voidstep(Entity entity, DamageSource source, float damage, Operation<Boolean> original) {
        return !(entity instanceof ServerPlayer player && Voidstep.protects(player)) && original.call(entity, source, damage);
    }
}
