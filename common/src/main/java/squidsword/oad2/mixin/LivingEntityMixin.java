package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.bonus.Oad2Bonuses;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.research.ResearchData;
import squidsword.oad2.platform.Services;
import squidsword.oad2.research.ResearchMining;
import squidsword.oad2.research.Kinship;
import squidsword.oad2.research.MoltenEdge;
import squidsword.oad2.research.ResearchUpgrade;
import squidsword.oad2.research.Undying;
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
        if ((Object) this instanceof OwnableEntity pet && pet.getOwner() instanceof Player owner && ResearchUpgrade.KINSHIP.isActive(owner)) {
            return damage * (1 - Kinship.DAMAGE_REDUCTION);
        }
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

    /** Molten Edge: burning targets take extra damage from a player's melee strikes. */
    @ModifyVariable(method = "actuallyHurt", at = @At("HEAD"), argsOnly = true)
    private float oad2$moltenEdge(float damage, ServerLevel level, DamageSource source) {
        if (((LivingEntity) (Object) this).isOnFire() && source.getDirectEntity() instanceof Player attacker && ResearchUpgrade.MOLTEN_EDGE.isActive(attacker)) {
            return damage * (1 + MoltenEdge.DAMAGE_BONUS);
        }
        return damage;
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
