package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.registry.Oad2Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import squidsword.oad2.platform.Services;
import squidsword.oad2.research.MoltenCore;
import squidsword.oad2.research.ResearchUpgrade;
import squidsword.oad2.research.Scavenger;

@Mixin(Player.class)
public abstract class PlayerMixin {

    /** Toolmaking: research XP bonus from the highest-tier OAD2 sword in the inventory. Fractions round randomly so small orbs still benefit. */
    @ModifyVariable(method = "giveExperiencePoints", at = @At("HEAD"), argsOnly = true)
    private int oad2$researchXp(int amount) {
        Player player = (Player) (Object) this;
        if (amount <= 0 || player.level().isClientSide()) {
            return amount;
        }
        Oad2Tier best = null;
        for (ItemStack stack : player.getInventory()) {
            Oad2Tier tier = Oad2Items.TIERS.get(stack.getItem());
            if (tier != null && stack.is(ItemTags.SWORDS) && (best == null || tier.ordinal() > best.ordinal())) {
                best = tier;
            }
        }
        if (best == null) {
            return amount;
        }
        double boosted = amount * (1 + Services.PLATFORM.getResearch(player).value(ResearchUpgrade.COMBAT, 1, best) / 100);
        int whole = (int) boosted;
        return whole + (player.getRandom().nextDouble() < boosted - whole ? 1 : 0);
    }

    /** Molten Core: hunger no longer stops the player sprinting. Vanilla checks this only on the client, which then tells the server. */
    @ModifyReturnValue(method = "hasEnoughFoodToDoExhaustiveManoeuvres", at = @At("RETURN"))
    private boolean oad2$moltenCore(boolean enough) {
        return enough || MoltenCore.sprints((Player) (Object) this);
    }

    /** Scavenger: the box the player picks things up from grows, riding or not. */
    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;inflate(DDD)Lnet/minecraft/world/phys/AABB;"))
    private AABB oad2$scavenger(AABB box, double x, double y, double z, Operation<AABB> original) {
        double reach = Scavenger.reach((Player) (Object) this);
        return original.call(box, x * reach, y * reach, z * reach);
    }
}
