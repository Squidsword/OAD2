package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Horsemanship;

@Mixin(HappyGhast.class)
public abstract class HappyGhastMixin {

    /** Horsemanship: a happy ghast flies faster. Its ridden speed lives in the input it scales, not getRiddenSpeed. */
    @ModifyReturnValue(method = "getRiddenInput", at = @At("RETURN"))
    private Vec3 oad2$horsemanship(Vec3 input, Player controller) {
        return input.scale(Horsemanship.speed(controller, 1));
    }
}
