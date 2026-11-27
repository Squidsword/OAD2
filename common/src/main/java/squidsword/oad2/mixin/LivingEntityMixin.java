package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.item.ItemStack;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.bonus.Oad2Bonuses;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.research.ResearchData;
import squidsword.oad2.platform.Services;
import squidsword.oad2.research.ResearchMining;
import squidsword.oad2.research.ResearchUpgrade;
import squidsword.oad2.research.Unshaken;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Unique
    private boolean oad2$droppingBonusLoot;

    @Shadow
    protected abstract void dropFromLootTable(ServerLevel level, DamageSource source, boolean playerKilled);

    /** Resilience: research damage reduction for every OAD2 armor piece a player wears, each counting research up to its own tier. */
    @ModifyReturnValue(method = "getDamageAfterMagicAbsorb", at = @At("RETURN"))
    private float oad2$researchDamageReduction(float damage) {
        if (!((Object) this instanceof Player player) || damage <= 0) {
            return damage;
        }
        ResearchData research = Services.PLATFORM.getResearch(player);
        double percent = 0;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack piece = player.getItemBySlot(slot);
            Oad2Tier tier = Oad2Items.TIERS.get(piece.getItem());
            if (tier != null && Oad2Bonuses.isArmorIn(piece, slot)) {
                percent += research.value(ResearchUpgrade.DAMAGE_REDUCTION, 0, tier);
            }
        }
        return (float) (damage * Math.max(0, 1 - percent / 100));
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

    /** Unshaken, client side: burn ticks still make the hurt sound, but don't tilt the camera. */
    @Inject(method = "handleDamageEvent", at = @At("TAIL"))
    private void oad2$unshakenCamera(DamageSource source, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (Unshaken.protects(self, source)) {
            self.hurtTime = 0;
        }
    }

    /** Economy: research chance for mobs a player kills to drop their loot again. */
    @Inject(method = "dropFromLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;Z)V", at = @At("TAIL"))
    private void oad2$bonusMobLoot(ServerLevel level, DamageSource source, boolean playerKilled, CallbackInfo ci) {
        if (oad2$droppingBonusLoot || !playerKilled || !(source.getEntity() instanceof Player killer) || (Object) this instanceof Player) {
            return;
        }
        int extra = ResearchMining.rolls(Services.PLATFORM.getResearch(killer).value(ResearchUpgrade.MOB_LOOT, 0), level);
        oad2$droppingBonusLoot = true;
        for (int i = 0; i < extra; i++) {
            dropFromLootTable(level, source, true);
        }
        oad2$droppingBonusLoot = false;
    }
}
