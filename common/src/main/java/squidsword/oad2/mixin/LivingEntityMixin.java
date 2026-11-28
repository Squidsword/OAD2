package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import net.minecraft.world.item.ItemStack;
import squidsword.oad2.research.MoltenStride;
import squidsword.oad2.research.ResearchUpgrade;
import squidsword.oad2.research.RoyalDraught;
import squidsword.oad2.research.Undying;
import squidsword.oad2.research.Unshaken;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    /** Molten Stride: Depth Strider speeds the player through lava as it does through water. */
    @ModifyConstant(method = "travelInLava", constant = @Constant(floatValue = 0.02F))
    private float oad2$moltenStrideSpeed(float speed) {
        return MoltenStride.speed((LivingEntity) (Object) this, speed);
    }

    /** Molten Stride: lava's drag eases toward land's. */
    @ModifyConstant(method = "travelInLava", constant = @Constant(doubleValue = 0.5))
    private double oad2$moltenStrideDrag(double drag) {
        return MoltenStride.drag((LivingEntity) (Object) this);
    }

    /** Royal Draught: beneficial effects from a drunk or splashed potion last longer. */
    @ModifyVariable(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), argsOnly = true)
    private MobEffectInstance oad2$royalDraught(MobEffectInstance effect) {
        return RoyalDraught.lengthen((LivingEntity) (Object) this, effect);
    }

    /** Undying: a Totem of Undying sometimes isn't used up. */
    @WrapWithCondition(method = "checkTotemDeathProtection", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private boolean oad2$undying(ItemStack totem, int amount) {
        LivingEntity self = (LivingEntity) (Object) this;
        return !(self instanceof Player player && ResearchUpgrade.UNDYING.isActive(player) && self.getRandom().nextFloat() < Undying.SAVE_CHANCE);
    }

    /** Unshaken: fire damage doesn't re-send velocity, which would otherwise cut sprint momentum every burn tick. */
    @WrapWithCondition(method = "hurtServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;markHurt()V"))
    private boolean oad2$unshakenStride(LivingEntity self, ServerLevel level, DamageSource source, float damage) {
        return !Unshaken.protects(self, source);
    }

    /** Unshaken: fire attacks like blaze fireballs don't knock the player back. */
    @WrapWithCondition(method = "hurtServer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;dealDefaultKnockback(Lnet/minecraft/world/damagesource/DamageSource;FZ)V"))
    private boolean oad2$unshakenKnockback(LivingEntity self, DamageSource knockbackSource, float knockbackDamage, boolean blocked, ServerLevel level, DamageSource source, float damage) {
        return !Unshaken.protects(self, source);
    }

}
