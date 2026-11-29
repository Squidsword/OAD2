package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Marksman;

@Mixin(CrossbowItem.class)
public abstract class CrossbowItemMixin {

    /** Marksman: crossbows load faster. The client's pull animation reads the same duration. */
    @ModifyReturnValue(method = "getChargeDuration", at = @At("RETURN"))
    private static int oad2$marksman(int duration, ItemStack crossbow, LivingEntity user) {
        return Marksman.chargeDuration(user, duration);
    }
}
