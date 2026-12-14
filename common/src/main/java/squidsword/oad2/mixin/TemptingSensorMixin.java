package squidsword.oad2.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.TemptingSensor;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squidsword.oad2.research.Herder;

import java.util.Comparator;
import java.util.Optional;

@Mixin(TemptingSensor.class)
public abstract class TemptingSensorMixin {

    @Shadow
    private boolean playerHoldingTemptation(Player player) {
        throw new AssertionError();
    }

    /** Herder: brain-based animals look for food thrice as far out. Vanilla's range sits in lambdas, so this replaces the search. */
    @Inject(method = "doTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/PathfinderMob;)V", at = @At("HEAD"), cancellable = true)
    private void oad2$herder(ServerLevel level, PathfinderMob mob, CallbackInfo ci) {
        Optional<Player> tempting = level.players().stream()
                .filter(EntitySelector.NO_SPECTATORS)
                .filter(player -> Herder.reaches(mob, player))
                .filter(this::playerHoldingTemptation)
                .filter(player -> !mob.hasPassenger(player))
                .map(Player.class::cast)
                .min(Comparator.comparingDouble(mob::distanceToSqr));
        tempting.ifPresentOrElse(player -> mob.getBrain().setMemory(MemoryModuleType.TEMPTING_PLAYER, player),
                () -> mob.getBrain().eraseMemory(MemoryModuleType.TEMPTING_PLAYER));
        ci.cancel();
    }
}
