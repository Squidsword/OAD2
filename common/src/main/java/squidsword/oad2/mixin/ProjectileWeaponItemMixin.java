package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Fletcher;

@Mixin(ProjectileWeaponItem.class)
public abstract class ProjectileWeaponItemMixin {

    /** Fletcher: Infinity's free shot also covers tipped and spectral arrows. Vanilla then makes the arrow unpickupable, as with plain ones. */
    @ModifyExpressionValue(method = "useAmmo", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;processAmmoUse(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;I)I"))
    private static int oad2$fletcher(int ammoToUse, @Local(argsOnly = true, ordinal = 0) ItemStack weapon, @Local(argsOnly = true, ordinal = 1) ItemStack projectile,
            @Local(argsOnly = true) LivingEntity holder) {
        return ammoToUse > 0 && Fletcher.spares(holder, weapon, projectile) ? 0 : ammoToUse;
    }
}
