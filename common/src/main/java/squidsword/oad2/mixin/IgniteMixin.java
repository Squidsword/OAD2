package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.Ignite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import squidsword.oad2.research.MoltenEdge;

@Mixin(Ignite.class)
public abstract class IgniteMixin {

    /** Molten Edge: Fire Aspect on an Empyrium sword or axe sets targets burning for longer. */
    @ModifyArg(method = "apply", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;igniteForSeconds(F)V"))
    private float oad2$moltenEdge(float seconds, @Local(argsOnly = true) EnchantedItemInUse item) {
        return MoltenEdge.burns(item) ? seconds * MoltenEdge.BURN_MULTIPLIER : seconds;
    }
}
