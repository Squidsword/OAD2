package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.PhantomSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Sleepless;

@Mixin(PhantomSpawner.class)
public abstract class PhantomSpawnerMixin {

    /** Sleepless: the spawner passes over the wearer like a spectator. */
    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;isSpectator()Z"))
    private boolean oad2$sleepless(boolean spectator, @Local ServerPlayer player) {
        return spectator || Sleepless.ignored(player);
    }
}
