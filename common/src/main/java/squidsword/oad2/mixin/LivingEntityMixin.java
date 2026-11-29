package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import squidsword.oad2.research.Barbed;
import squidsword.oad2.research.Kinship;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import net.minecraft.world.item.ItemStack;
import squidsword.oad2.research.MoltenStride;
import squidsword.oad2.research.ResearchUpgrade;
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

    /** Barbed: Thorns from a researched wearer hits harder. */
    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
    private float oad2$barbed(float damage, ServerLevel level, DamageSource source) {
        return Barbed.damage(source, damage);
    }

    /** Kinship: a researched owner's attacks pass through their pets, before any loader damage event or side effect like a wolf standing up. */
    @ModifyReturnValue(method = "isInvulnerableTo", at = @At("RETURN"))
    private boolean oad2$kinship(boolean invulnerable, ServerLevel level, DamageSource source) {
        return invulnerable || Kinship.sparesPet((LivingEntity) (Object) this, source);
    }

    /** Undying: a Totem of Undying sometimes isn't used up. */
    @WrapWithCondition(method = "checkTotemDeathProtection", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private boolean oad2$undying(ItemStack totem, int amount) {
        LivingEntity self = (LivingEntity) (Object) this;
        return !(self instanceof Player player && ResearchUpgrade.UNDYING.isActive(player) && self.getRandom().nextFloat() < Undying.SAVE_CHANCE);
    }

    /** Unshaken: damage over time doesn't re-send velocity, which would otherwise cut sprint momentum every tick. */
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
