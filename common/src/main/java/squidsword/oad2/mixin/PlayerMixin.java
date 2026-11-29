package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import squidsword.oad2.Oad2Tier;
import squidsword.oad2.registry.Oad2Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import squidsword.oad2.platform.Services;
import squidsword.oad2.research.Afterglow;
import squidsword.oad2.research.MoltenCore;
import squidsword.oad2.research.ResearchUpgrade;
import squidsword.oad2.research.Siphon;

@Mixin(Player.class)
public abstract class PlayerMixin {

    /** Toolmaking's XP bonus from the highest-tier OAD2 sword in the inventory, and Siphon's. Fractions round randomly so small orbs still benefit. */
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
        double multiplier = best == null ? 1 : 1 + Services.PLATFORM.getResearch(player).value(ResearchUpgrade.COMBAT, 1, best) / 100;
        if (ResearchUpgrade.SIPHON.isActive(player)) {
            multiplier *= Siphon.XP_MULTIPLIER;
        }
        if (multiplier == 1) {
            return amount;
        }
        double boosted = amount * multiplier;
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
}
