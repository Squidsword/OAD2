package squidsword.oad2.mixin;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import squidsword.oad2.platform.Services;
import squidsword.oad2.research.ResearchUpgrade;

@Mixin(Player.class)
public abstract class PlayerMixin {

    /** Toolmaking: research XP bonus while a sword is anywhere in the inventory. Fractions round randomly so small orbs still benefit. */
    @ModifyVariable(method = "giveExperiencePoints", at = @At("HEAD"), argsOnly = true)
    private int oad2$researchXp(int amount) {
        Player player = (Player) (Object) this;
        if (amount <= 0 || player.level().isClientSide() || !player.getInventory().contains(stack -> stack.is(ItemTags.SWORDS))) {
            return amount;
        }
        double boosted = amount * (1 + Services.PLATFORM.getResearch(player).value(ResearchUpgrade.COMBAT, 1) / 100);
        int whole = (int) boosted;
        return whole + (player.getRandom().nextDouble() < boosted - whole ? 1 : 0);
    }
}
