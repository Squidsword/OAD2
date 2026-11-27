package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.bonus.NetheriteInfusion;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {

    @ModifyReturnValue(method = "processDurabilityChange", at = @At("RETURN"))
    private static int oad2$applyInfusedDurability(int damage, ServerLevel level, ItemStack stack) {
        return NetheriteInfusion.durabilityDamage(stack, damage, level.getRandom());
    }
}
