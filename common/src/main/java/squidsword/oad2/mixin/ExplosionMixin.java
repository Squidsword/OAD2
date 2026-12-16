package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Pacify;
import squidsword.oad2.research.Unshaken;

@Mixin(Explosion.class)
public abstract class ExplosionMixin {

    @Shadow
    @Final
    private DamageSource damageSource;
    @Shadow
    @Final
    private Level level;
    @Shadow
    @Final
    @Nullable
    private Entity source;

    @Shadow
    public abstract Vec3 center();

    /** Pacify: a creeper blast near a researched player leaves blocks alone. */
    @ModifyReturnValue(method = "interactsWithBlocks", at = @At("RETURN"))
    private boolean oad2$pacify(boolean interacts) {
        return interacts && !(level instanceof ServerLevel server && Pacify.spares(server, source, center()));
    }

    /** Unshaken: fireball blasts treat the player as fully explosion-knockback resistant. */
    @WrapOperation(method = "explode", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getAttributeValue(Lnet/minecraft/core/Holder;)D"))
    private double oad2$unshaken(LivingEntity entity, Holder<Attribute> attribute, Operation<Double> original) {
        return Unshaken.protects(entity, damageSource) ? 1.0 : original.call(entity, attribute);
    }
}
