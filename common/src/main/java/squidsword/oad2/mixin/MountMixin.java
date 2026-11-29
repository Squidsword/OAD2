package squidsword.oad2.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import squidsword.oad2.research.Horsemanship;

/** Every mount that works out its own ridden speed: horses, donkeys, mules and llamas, camels, pigs, striders and nautiluses. */
@Mixin({AbstractHorse.class, Camel.class, Pig.class, Strider.class, AbstractNautilus.class})
public abstract class MountMixin {

    /** Horsemanship: mounts move faster for a rider with the upgrade. */
    @ModifyReturnValue(method = "getRiddenSpeed", at = @At("RETURN"))
    private float oad2$horsemanship(float speed, Player controller) {
        return Horsemanship.speed(controller, speed);
    }
}
