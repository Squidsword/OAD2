package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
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
import squidsword.oad2.bonus.Oad2Bonuses;
import squidsword.oad2.platform.Services;
import squidsword.oad2.research.ResearchMining;
import squidsword.oad2.research.ResearchUpgrade;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Unique
    private boolean oad2$droppingBonusLoot;

    @Shadow
    protected abstract void dropFromLootTable(ServerLevel level, DamageSource source, boolean playerKilled);

    /** Resilience: research damage reduction for every armor piece a player wears. */
    @ModifyReturnValue(method = "getDamageAfterMagicAbsorb", at = @At("RETURN"))
    private float oad2$researchDamageReduction(float damage) {
        if (!((Object) this instanceof Player player) || damage <= 0) {
            return damage;
        }
        int pieces = 0;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (Oad2Bonuses.isArmorIn(player.getItemBySlot(slot), slot)) {
                pieces++;
            }
        }
        double percent = Services.PLATFORM.getResearch(player).value(ResearchUpgrade.DAMAGE_REDUCTION, 0) * pieces;
        return (float) (damage * Math.max(0, 1 - percent / 100));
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
