package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import squidsword.oad2.research.Weightless;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import squidsword.oad2.bonus.Oad2Bonuses;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import squidsword.oad2.research.Afterglow;
import squidsword.oad2.research.MoltenCore;
import squidsword.oad2.research.ResearchUpgrade;
import squidsword.oad2.research.Siphon;

@Mixin(Player.class)
public abstract class PlayerMixin {

    /** Siphon: more experience. Fractions round randomly so small orbs still benefit. */
    @ModifyVariable(method = "giveExperiencePoints", at = @At("HEAD"), argsOnly = true)
    private int oad2$researchXp(int amount) {
        Player player = (Player) (Object) this;
        if (amount <= 0 || player.level().isClientSide()) {
            return amount;
        }
        if (!ResearchUpgrade.SIPHON.isActive(player)) {
            return amount;
        }
        double boosted = amount * Siphon.XP_MULTIPLIER;
        int whole = (int) boosted;
        return whole + (player.getRandom().nextDouble() < boosted - whole ? 1 : 0);
    }

    /** Molten Core: hunger no longer stops the player sprinting. Vanilla checks this only on the client, which then tells the server. */
    @ModifyReturnValue(method = "hasEnoughFoodToDoExhaustiveManoeuvres", at = @At("RETURN"))
    private boolean oad2$moltenCore(boolean enough) {
        return enough || MoltenCore.sprints((Player) (Object) this);
    }

    /** Afterglow: every point of experience drops on death, not vanilla's capped handful. */
    @ModifyReturnValue(method = "getBaseExperienceReward", at = @At("RETURN"))
    private int oad2$afterglow(int reward) {
        return Afterglow.reward((Player) (Object) this, reward);
    }

    /** Reach research follows the inventory, so it's rechecked every second. */
    @Inject(method = "tick", at = @At("TAIL"))
    private void oad2$refreshReach(CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (!player.level().isClientSide() && player.tickCount % 20 == 0) {
            Oad2Bonuses.refreshReach(player);
        }
    }

    /** Weightless: mining off the ground skips vanilla's 5x slowdown. NeoForge moves the body into the two-argument overload. */
    @ModifyExpressionValue(method = {"getDestroySpeed(Lnet/minecraft/world/level/block/state/BlockState;)F",
            "getDestroySpeed(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)F"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;onGround()Z"))
    private boolean oad2$weightless(boolean onGround) {
        return Weightless.grounded((Player) (Object) this, onGround);
    }
}
