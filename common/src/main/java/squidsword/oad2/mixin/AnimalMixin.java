package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import squidsword.oad2.research.Kindred;
import squidsword.oad2.research.ResearchUpgrade;

@Mixin(Animal.class)
public abstract class AnimalMixin {

    /** Kindred: animals bred by a player with the upgrade are ready to breed again sooner. */
    @ModifyConstant(method = "finalizeSpawnChildFromBreeding", constant = @Constant(intValue = 6000))
    private int oad2$kindredCooldown(int cooldown, @Local(argsOnly = true) Animal partner) {
        ServerPlayer cause = ((Animal) (Object) this).getLoveCause();
        if (cause == null) {
            cause = partner.getLoveCause();
        }
        return cause != null && ResearchUpgrade.KINDRED.isActive(cause) ? Kindred.BREED_COOLDOWN : cooldown;
    }
}
