package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Kinship;

/** Kinship: ocelots learn to trust you, and parrots accept seeds, twice as often. */
@Mixin({Ocelot.class, Parrot.class})
public abstract class BefriendMixin {

    @ModifyExpressionValue(method = "mobInteract",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"))
    private int oad2$kinship(int roll, @Local(argsOnly = true) Player player) {
        return Kinship.befriendRoll(roll, player);
    }
}
