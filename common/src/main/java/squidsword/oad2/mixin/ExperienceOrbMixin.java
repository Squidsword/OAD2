package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import squidsword.oad2.research.PrismaticMending;
import squidsword.oad2.research.ResearchUpgrade;
import squidsword.oad2.research.Siphon;

@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbMixin {

    @Shadow
    private @Nullable Player followingPlayer;

    /** Prismatic Mending: each experience point repairs more, so the same orb fixes more durability. */
    @ModifyExpressionValue(method = "repairPlayerItems", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;modifyDurabilityToRepairFromXp(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;I)I"))
    private int oad2$prismaticMending(int repair, @Local(argsOnly = true) ServerPlayer player) {
        return ResearchUpgrade.PRISMATIC_MENDING.isActive(player) ? repair * PrismaticMending.REPAIR_MULTIPLIER : repair;
    }

    /** Siphon: with no player in vanilla's range, the orb looks further out for a researched one. NeoForge's targeting event result lands here too. */
    @ModifyVariable(method = "followNearbyPlayer", at = @At("STORE"))
    private @Nullable Player oad2$siphonTarget(@Nullable Player nearest) {
        return nearest != null ? nearest : Siphon.nearest((ExperienceOrb) (Object) this);
    }

    /** Siphon: the orb keeps following a researched player out to the wider range. */
    @ModifyConstant(method = "followNearbyPlayer", constant = @Constant(doubleValue = 64.0))
    private double oad2$siphonKeep(double rangeSqr) {
        double range = Siphon.range(followingPlayer);
        return range * range;
    }

    /** Siphon: the pull fades over the wider range instead of vanilla's 8 blocks. */
    @ModifyConstant(method = "followNearbyPlayer", constant = @Constant(doubleValue = 8.0, ordinal = 1))
    private double oad2$siphonFalloff(double range) {
        return Siphon.range(followingPlayer);
    }
}
