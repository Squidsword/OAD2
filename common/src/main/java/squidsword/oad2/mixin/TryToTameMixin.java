package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Kinship;

/** Kinship: wolves and cats accept a treat twice as often. */
@Mixin({Wolf.class, Cat.class})
public abstract class TryToTameMixin {

    @ModifyExpressionValue(method = "tryToTame",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"))
    private int oad2$kinship(int roll, @Local(argsOnly = true) Player player) {
        return Kinship.befriendRoll(roll, player);
    }
}
