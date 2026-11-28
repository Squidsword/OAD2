package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.platform.Services;
import squidsword.oad2.research.ResearchMining;
import squidsword.oad2.research.MoltenStride;
import squidsword.oad2.research.ResearchUpgrade;
import squidsword.oad2.research.RoyalDraught;
import squidsword.oad2.research.Undying;
import squidsword.oad2.research.Unshaken;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Unique
    private boolean oad2$droppingBonusLoot;

    @Shadow
    protected abstract void dropFromLootTable(ServerLevel level, DamageSource source, boolean playerKilled);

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

    /** Economy: research chance for mobs a player kills with an OAD2 sword or axe to drop their loot again, capped at the weapon's tier. */
    @Inject(method = "dropFromLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;Z)V", at = @At("TAIL"))
    private void oad2$bonusMobLoot(ServerLevel level, DamageSource source, boolean playerKilled, CallbackInfo ci) {
        if (oad2$droppingBonusLoot || !playerKilled || !(source.getEntity() instanceof Player killer) || (Object) this instanceof Player) {
            return;
        }
        ItemStack weapon = killer.getMainHandItem();
        Oad2Tier weaponTier = Oad2Items.TIERS.get(weapon.getItem());
        if (weaponTier == null || !(weapon.is(ItemTags.SWORDS) || weapon.is(ItemTags.AXES))) {
            return;
        }
        int extra = ResearchMining.rolls(Services.PLATFORM.getResearch(killer).value(ResearchUpgrade.MOB_LOOT, 0, weaponTier), level);
        oad2$droppingBonusLoot = true;
        for (int i = 0; i < extra; i++) {
            dropFromLootTable(level, source, true);
        }
        oad2$droppingBonusLoot = false;
    }
}
