package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.PrismaticMending;
import squidsword.oad2.research.ResearchUpgrade;

@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbMixin {

    /** Prismatic Mending: each experience point repairs more, so the same orb fixes more durability. */
    @ModifyExpressionValue(method = "repairPlayerItems", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;modifyDurabilityToRepairFromXp(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;I)I"))
    private int oad2$prismaticMending(int repair, @Local(argsOnly = true) ServerPlayer player) {
        return ResearchUpgrade.PRISMATIC_MENDING.isActive(player) ? repair * PrismaticMending.REPAIR_MULTIPLIER : repair;
    }
}
