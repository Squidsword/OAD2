package squidsword.oad2.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.Ignite;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squidsword.oad2.research.MoltenEdge;

@Mixin(Ignite.class)
public abstract class IgniteMixin {

    /** Molten Edge: Fire Aspect lights a fire that burns faster, and Flame lights an arrow that passes it on. */
    @Inject(method = "apply", at = @At("TAIL"))
    private void oad2$moltenEdge(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 position, CallbackInfo ci) {
        if (MoltenEdge.ignites(item)) {
            ((MoltenEdge.Burning) entity).oad2$setMoltenBurning(true);
        }
    }
}
