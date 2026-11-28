package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import squidsword.oad2.research.Marksman;

@Mixin(BowItem.class)
public abstract class BowItemMixin {

    /** Marksman: the draw counts from medium charge. */
    @ModifyArg(method = "releaseUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BowItem;getPowerForTime(I)F"))
    private int oad2$marksman(int timeHeld, @Local(argsOnly = true) ItemStack bow, @Local(argsOnly = true) LivingEntity entity) {
        return Marksman.timeHeld(entity, bow, timeHeld);
    }
}
