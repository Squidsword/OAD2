package squidsword.oad2.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.ChangeItemDamage;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squidsword.oad2.research.Barbed;

@Mixin(ChangeItemDamage.class)
public abstract class ChangeItemDamageMixin {

    /** Barbed: Thorns stops wearing down the armor that carries it. */
    @Inject(method = "apply", at = @At("HEAD"), cancellable = true)
    private void oad2$barbed(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 position, CallbackInfo ci) {
        if (Barbed.sparesDurability(item, entity)) {
            ci.cancel();
        }
    }
}
