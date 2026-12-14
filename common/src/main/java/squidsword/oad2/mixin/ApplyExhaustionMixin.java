package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.effects.ApplyExhaustion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.SecondWind;

@Mixin(ApplyExhaustion.class)
public abstract class ApplyExhaustionMixin {

    /** Second Wind: Lunge, vanilla's only exhaustion effect, costs no hunger. */
    @WrapWithCondition(method = "apply", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;causeFoodExhaustion(F)V"))
    private boolean oad2$secondWind(Player player, float exhaustion) {
        return !SecondWind.spares(player);
    }
}
